package com.dio.cliente.interfaces.cli;

import com.dio.cliente.aplicacao.dto.AtualizarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarNotaRequest;
import com.dio.cliente.aplicacao.dto.FiltroBuscaCliente;
import com.dio.cliente.aplicacao.dto.RespostaCliente;
import com.dio.cliente.aplicacao.dto.RespostaNota;
import com.dio.cliente.aplicacao.servico.ServicoCliente;
import com.dio.cliente.dominio.StatusCliente;
import com.dio.cliente.dominio.excecao.ExcecaoDominio;
import com.dio.cliente.infraestrutura.exportacao.EstrategiaExportacao;
import com.dio.cliente.infraestrutura.exportacao.EstrategiaExportacaoCsv;
import com.dio.cliente.infraestrutura.exportacao.EstrategiaExportacaoJson;
import com.dio.cliente.infraestrutura.exportacao.ExportadorCliente;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * CLI (menu em loop) — a "interface" da aplicação pura.
 *
 * <p>Só orquestra entrada/saída e delega ao serviço. Não contém regra de negócio.
 */
public class MenuCliente {

    private final ServicoCliente servico;
    private final Scanner scanner = new Scanner(System.in);

    public MenuCliente(ServicoCliente servico) {
        this.servico = servico;
    }

    public void executar() {
        while (true) {
            imprimirMenu();
            String opcao = scanner.nextLine().trim();
            try {
                switch (opcao) {
                    case "1" -> criar();
                    case "2" -> editar();
                    case "3" -> buscarPorId();
                    case "4" -> listar();
                    case "5" -> arquivar();
                    case "6" -> reativar();
                    case "7" -> registrarNota();
                    case "8" -> listarNotas();
                    case "9" -> exportarCsv();
                    case "10" -> exportarJson();
                    case "0" -> {
                        System.out.println("Até logo!");
                        return;
                    }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (ExcecaoDominio e) {
                System.out.println("Erro: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Erro: valor numérico inválido.");
            }
        }
    }

    private void imprimirMenu() {
        System.out.println();
        System.out.println("1. Criar cliente");
        System.out.println("2. Editar cliente");
        System.out.println("3. Buscar por id");
        System.out.println("4. Listar (com filtro)");
        System.out.println("5. Arquivar cliente");
        System.out.println("6. Reativar cliente");
        System.out.println("7. Registrar nota");
        System.out.println("8. Listar notas");
        System.out.println("9. Exportar CSV");
        System.out.println("10. Exportar JSON");
        System.out.println("0. Sair");
        System.out.print("Escolha: ");
    }

    private void criar() {
        String nome = ler("Nome");
        String documento = ler("Documento (CPF/CNPJ)");
        String telefone = ler("Telefone (opcional)");
        String email = ler("E-mail (opcional)");
        String origem = ler("Origem (opcional)");
        StatusCliente status = lerStatus("Status (Enter = LEAD)");
        RespostaCliente r = servico.criar(new CriarClienteRequest(nome, documento, telefone, email, origem, status));
        System.out.println("Criado: id=" + r.id() + " — " + r.nome());
    }

    private void editar() {
        Long id = lerId();
        RespostaCliente atual = servico.buscarPorId(id);
        String nome = lerComPadrao("Nome", atual.nome());
        String documento = lerComPadrao("Documento", atual.documento());
        String telefone = lerComPadrao("Telefone", atual.telefone());
        String email = lerComPadrao("E-mail", atual.email());
        String origem = lerComPadrao("Origem", atual.origem());
        StatusCliente status = lerStatus("Status (Enter = manter " + atual.status() + ")");
        RespostaCliente r = servico.atualizar(id,
                new AtualizarClienteRequest(nome, documento, telefone, email, origem, status));
        System.out.println("Atualizado: " + r.nome());
    }

    private void buscarPorId() {
        Long id = lerId();
        imprimirCliente(servico.buscarPorId(id));
    }

    private void listar() {
        String termo = ler("Buscar (nome/documento/contato; Enter = todos)");
        StatusCliente status = lerStatus("Filtrar status (Enter = todos)");
        Boolean ativo = lerAtivo();
        List<RespostaCliente> lista = servico.listar(new FiltroBuscaCliente(termo, status, ativo));
        if (lista.isEmpty()) {
            System.out.println("Nenhum cliente encontrado.");
            return;
        }
        lista.forEach(this::imprimirCliente);
    }

    private void arquivar() {
        servico.arquivar(lerId());
        System.out.println("Cliente arquivado.");
    }

    private void reativar() {
        servico.reativar(lerId());
        System.out.println("Cliente reativado.");
    }

    private void registrarNota() {
        Long id = lerId();
        String texto = ler("Texto da nota");
        RespostaNota nota = servico.registrarNota(id, new CriarNotaRequest(texto));
        System.out.println("Nota registrada: id=" + nota.id());
    }

    private void listarNotas() {
        Long id = lerId();
        List<RespostaNota> notas = servico.listarNotas(id);
        if (notas.isEmpty()) {
            System.out.println("Nenhuma nota para este cliente.");
            return;
        }
        notas.forEach(n -> System.out.printf("[%s] %s%n", n.criadoEm(), n.texto()));
    }

    private void exportarCsv() {
        exportar(new EstrategiaExportacaoCsv());
    }

    private void exportarJson() {
        exportar(new EstrategiaExportacaoJson());
    }

    private void exportar(EstrategiaExportacao estrategia) {
        List<RespostaCliente> lista = servico.listar(new FiltroBuscaCliente(null, null, null));
        ExportadorCliente exportador = new ExportadorCliente(estrategia);
        String conteudo = exportador.exportar(lista);
        try {
            Files.createDirectories(Path.of("export"));
            Path arquivo = Path.of("export", "clientes." + exportador.extensao());
            Files.writeString(arquivo, conteudo);
            System.out.println("Exportado para " + arquivo.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Erro ao exportar: " + e.getMessage());
        }
    }

    private void imprimirCliente(RespostaCliente c) {
        System.out.printf("id=%d | %s | doc=%s | %s | %s | status=%s%n",
                c.id(), c.nome(), c.documento(),
                c.email() == null ? "-" : c.email(),
                c.ativo() ? "ativo" : "arquivado",
                c.status());
    }

    private String ler(String rotulo) {
        System.out.print(rotulo + ": ");
        return scanner.nextLine().trim();
    }

    private String lerComPadrao(String rotulo, String padrao) {
        System.out.print(rotulo + " [" + (padrao == null ? "" : padrao) + "]: ");
        String valor = scanner.nextLine().trim();
        return valor.isEmpty() ? padrao : valor;
    }

    private Long lerId() {
        String valor = ler("ID");
        return valor.isEmpty() ? null : Long.parseLong(valor);
    }

    private StatusCliente lerStatus(String rotulo) {
        System.out.println("  0=LEAD 1=ATIVO 2=PAUSADO 3=ENCERRADO");
        System.out.print(rotulo + ": ");
        String valor = scanner.nextLine().trim();
        if (valor.isEmpty()) {
            return null;
        }
        return StatusCliente.values()[Integer.parseInt(valor)];
    }

    private Boolean lerAtivo() {
        System.out.print("Situação (1=ativos 0=arquivados Enter=todos): ");
        String valor = scanner.nextLine().trim();
        return switch (valor) {
            case "1" -> Boolean.TRUE;
            case "0" -> Boolean.FALSE;
            default -> null;
        };
    }
}
