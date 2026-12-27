package com.dio.cliente;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração da API (sobe o contexto Spring completo + H2 em memória).
 *
 * <p>O MockMvc é montado manualmente a partir do {@link WebApplicationContext},
 * evitando a anotação {@code @AutoConfigureMockMvc}, que no Spring Boot 4 mudou
 * de pacote.
 */
@SpringBootTest
class ClienteApiTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void criaEBuscaCliente() throws Exception {
        String corpo = """
                {"nome":"Maria Silva","documento":"111.444.777-35","telefone":"11999998888","email":"maria@exemplo.com","origem":"SITE"}
                """;

        MvcResult resultado = mvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Maria Silva"))
                .andExpect(jsonPath("$.documento").value("11144477735"))
                .andExpect(jsonPath("$.status").value("LEAD"))
                .andReturn();

        int id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");
        mvc.perform(get("/clientes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Maria Silva"));
    }

    @Test
    void documentoDuplicadoRetorna409() throws Exception {
        String corpo = """
                {"nome":"Empresa X","documento":"11.222.333/0001-81"}
                """;

        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated());
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict());
    }

    @Test
    void clienteInexistenteRetorna404() throws Exception {
        mvc.perform(get("/clientes/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void nomeVazioRetorna400ComDetalheDoCampo() throws Exception {
        String corpo = "{\"nome\":\"\",\"documento\":\"111.444.777-35\"}";

        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists());
    }

    @Test
    void arquivaEReativaCliente() throws Exception {
        String corpo = """
                {"nome":"Joao Pereira","documento":"529.982.247-25"}
                """;

        MvcResult resultado = mvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andReturn();
        int id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");

        mvc.perform(post("/clientes/" + id + "/arquivar"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/clientes/" + id))
                .andExpect(jsonPath("$.ativo").value(false));

        mvc.perform(post("/clientes/" + id + "/reativar"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/clientes/" + id))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void exportaCsvEJson() throws Exception {
        mvc.perform(get("/exportacoes/clientes?formato=csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", startsWith("text/csv")));

        mvc.perform(get("/exportacoes/clientes?formato=json"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", startsWith("application/json")));
    }
}
