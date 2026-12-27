package com.dio.cliente.interfaces.web;

import com.dio.cliente.aplicacao.dto.AtualizarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarClienteRequest;
import com.dio.cliente.aplicacao.dto.CriarNotaRequest;
import com.dio.cliente.aplicacao.dto.FiltroBuscaCliente;
import com.dio.cliente.aplicacao.dto.RespostaCliente;
import com.dio.cliente.aplicacao.servico.ServicoCliente;
import com.dio.cliente.dominio.StatusCliente;
import com.dio.cliente.dominio.excecao.ExcecaoDominio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Interface web (server-side rendering com Thymeleaf).
 *
 * <p>Diferente do {@code ControladorCliente} (que devolve JSON), este controller
 * devolve <b>views HTML</b>. Ele reutiliza o mesmo {@code ServicoCliente}, sem
 * regra de negócio — apenas traduz HTTP/formulário <-> serviço.
 */
@Controller
@RequestMapping("/web/clientes")
public class ControladorWebCliente {

    private final ServicoCliente servico;

    public ControladorWebCliente(ServicoCliente servico) {
        this.servico = servico;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String termo,
                         @RequestParam(required = false) StatusCliente status,
                         @RequestParam(required = false) Boolean ativo,
                         Model model) {
        model.addAttribute("clientes", servico.listar(new FiltroBuscaCliente(termo, status, ativo)));
        model.addAttribute("termo", termo == null ? "" : termo);
        model.addAttribute("status", status);
        model.addAttribute("ativo", ativo);
        model.addAttribute("statusList", StatusCliente.values());
        return "clientes/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new ClienteForm());
        return formulario(model, "Novo cliente", "/web/clientes");
    }

    @PostMapping
    public String criar(@Valid @ModelAttribute("form") ClienteForm form,
                        BindingResult result, Model model) {
        if (result.hasErrors()) {
            return formulario(model, "Novo cliente", "/web/clientes");
        }
        try {
            servico.criar(paraCriarRequest(form));
            return "redirect:/web/clientes";
        } catch (ExcecaoDominio e) {
            model.addAttribute("erro", e.getMessage());
            return formulario(model, "Novo cliente", "/web/clientes");
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        RespostaCliente c = servico.buscarPorId(id);
        ClienteForm form = new ClienteForm();
        form.setNome(c.nome());
        form.setDocumento(c.documento());
        form.setTelefone(c.telefone());
        form.setEmail(c.email());
        form.setOrigem(c.origem());
        form.setStatus(c.status());
        model.addAttribute("form", form);
        return formulario(model, "Editar cliente #" + id, "/web/clientes/" + id);
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
                            @Valid @ModelAttribute("form") ClienteForm form,
                            BindingResult result, Model model) {
        if (result.hasErrors()) {
            return formulario(model, "Editar cliente #" + id, "/web/clientes/" + id);
        }
        try {
            servico.atualizar(id, paraAtualizarRequest(form));
            return "redirect:/web/clientes";
        } catch (ExcecaoDominio e) {
            model.addAttribute("erro", e.getMessage());
            return formulario(model, "Editar cliente #" + id, "/web/clientes/" + id);
        }
    }

    @PostMapping("/{id}/arquivar")
    public String arquivar(@PathVariable Long id) {
        servico.arquivar(id);
        return "redirect:/web/clientes";
    }

    @PostMapping("/{id}/reativar")
    public String reativar(@PathVariable Long id) {
        servico.reativar(id);
        return "redirect:/web/clientes";
    }

    @GetMapping("/{id}/notas")
    public String notas(@PathVariable Long id, Model model) {
        model.addAttribute("cliente", servico.buscarPorId(id));
        model.addAttribute("notas", servico.listarNotas(id));
        return "clientes/notas";
    }

    @PostMapping("/{id}/notas")
    public String registrarNota(@PathVariable Long id, @RequestParam String texto) {
        servico.registrarNota(id, new CriarNotaRequest(texto));
        return "redirect:/web/clientes/" + id + "/notas";
    }

    private String formulario(Model model, String titulo, String formAction) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("formAction", formAction);
        model.addAttribute("statusList", StatusCliente.values());
        return "clientes/form";
    }

    private CriarClienteRequest paraCriarRequest(ClienteForm form) {
        return new CriarClienteRequest(form.getNome(), form.getDocumento(), form.getTelefone(),
                form.getEmail(), form.getOrigem(), form.getStatus());
    }

    private AtualizarClienteRequest paraAtualizarRequest(ClienteForm form) {
        return new AtualizarClienteRequest(form.getNome(), form.getDocumento(), form.getTelefone(),
                form.getEmail(), form.getOrigem(), form.getStatus());
    }
}
