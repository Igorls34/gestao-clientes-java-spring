package com.dio.cliente;

import com.dio.cliente.dominio.Cliente;
import com.dio.cliente.dominio.ConstrutorCliente;
import com.dio.cliente.infraestrutura.persistencia.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa a interface web (Thymeleaf) — as páginas devem renderizar HTML.
 */
@SpringBootTest
class WebUiTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ClienteRepository clienteRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void raizRedirecionaParaListaWeb() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/clientes"));
    }

    @Test
    void listaRetornaHtml() throws Exception {
        mvc.perform(get("/web/clientes"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Clientes")))
                .andExpect(content().string(containsString("Novo cliente")));
    }

    @Test
    void formularioNovoRetornaHtml() throws Exception {
        mvc.perform(get("/web/clientes/novo"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nome")))
                .andExpect(content().string(containsString("Documento")));
    }

    @Test
    void notasRetornamHtml() throws Exception {
        Cliente cliente = new ConstrutorCliente()
                .nome("Maria Silva")
                .documento("12345678909")
                .construir();
        clienteRepository.save(cliente);

        mvc.perform(get("/web/clientes/" + cliente.getId() + "/notas"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Maria Silva")))
                .andExpect(content().string(containsString("Notas")));
    }

    @Test
    void cssEstaticoEhServido() throws Exception {
        mvc.perform(get("/css/style.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(":root")));
    }
}
