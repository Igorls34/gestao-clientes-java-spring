package com.dio.cliente;

import javax.swing.JOptionPane;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Launcher gráfico (popup) para escolher qual projeto iniciar.
 *
 * <p>É Java puro (usa apenas Swing, que faz parte do JDK — sem dependências).
 * Ao escolher uma opção, abre uma <em>nova janela de terminal</em> com o comando
 * Maven correspondente. Inicie pelo {@code launcher.bat} na raiz do projeto.
 *
 * <p><b>Atenção:</b> o mecanismo de abrir terminal é específico do Windows
 * ({@code cmd /c start}). Em Linux/macOS use {@code ./run.sh}.
 */
public class Launcher {

    private static final String TITULO = "Sistema de Gestão de Clientes";

    public static void main(String[] args) {
        String raiz = raizDoProjeto(args);

        String[] opcoes = {"Java puro (JDK)", "Spring (API)"};
        int escolha = JOptionPane.showOptionDialog(
                null,
                "Qual projeto você deseja iniciar?",
                TITULO,
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcoes,
                opcoes[0]);

        if (escolha == 0) {
            iniciarJavaPuro(raiz);
        } else if (escolha == 1) {
            iniciarSpring(raiz);
        }
        // escolha == -1 (fechou a janela): não faz nada.
    }

    /** Raiz do projeto: vinda de args[0] (launcher.bat) ou, por segurança, do user.dir. */
    private static String raizDoProjeto(String[] args) {
        String raiz = (args.length > 0 && args[0] != null) ? args[0].trim() : "";
        if (raiz.isEmpty()) {
            raiz = System.getProperty("user.dir");
        }
        while (raiz.endsWith("\\") || raiz.endsWith("/") || raiz.endsWith("\"")) {
            raiz = raiz.substring(0, raiz.length() - 1);
        }
        return raiz;
    }

    private static void iniciarJavaPuro(String raiz) {
        String[] modos = {"SQLite (persistir em arquivo)", "Memória (só para testar)"};
        int modo = JOptionPane.showOptionDialog(
                null,
                "Como você quer persistir os dados?",
                TITULO,
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                modos,
                modos[0]);
        if (modo < 0) {
            return;
        }
        String persistencia = (modo == 1) ? "memoria" : "sqlite";
        abrirTerminal(raiz, "cliente-core-java", "mvn -q compile exec:java -Dexec.args=" + persistencia);
    }

    private static void iniciarSpring(String raiz) {
        if (!Files.isDirectory(Path.of(raiz, "cliente-api-spring"))) {
            JOptionPane.showMessageDialog(null,
                    "O projeto Spring ainda não foi criado (será feito na Fase 3).",
                    TITULO, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        abrirTerminal(raiz, "cliente-api-spring", "mvn spring-boot:run");
    }

    /**
     * Abre uma nova janela de terminal já apontando para a pasta do projeto.
     * Usa {@code start /D <pasta> cmd /k "<comando>"} para manter a janela aberta.
     */
    private static void abrirTerminal(String raiz, String pasta, String comando) {
        String caminho = raiz + "\\" + pasta;
        String linha = "start \"\" /D \"" + caminho + "\" cmd /k \"" + comando + "\"";
        try {
            new ProcessBuilder("cmd", "/c", linha).start();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Não foi possível iniciar o terminal: " + e.getMessage(),
                    TITULO, JOptionPane.ERROR_MESSAGE);
        }
    }
}
