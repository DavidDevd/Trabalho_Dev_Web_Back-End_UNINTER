package br.com.uninter.baozistore;

import br.com.uninter.baozistore.repository.ClienteRepository;
import br.com.uninter.baozistore.repository.PedidoRepository;
import br.com.uninter.baozistore.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:baozitestdb;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class BaoziStoreApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @BeforeEach
    void limparBanco() {
        pedidoRepository.deleteAll();
        produtoRepository.deleteAll();
        clienteRepository.deleteAll();
    }

    @Test
    @DisplayName("Deve executar o fluxo completo do estudo de caso (Cliente, Produto e Pedido)")
    void fluxoCompletoEstudoDeCaso() throws Exception {
        // 1. POST /clientes
        String clienteResp = mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "PauloDavi4578287",
                                  "clienteDesde": "2026-11-30"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("PauloDavi4578287"))
                .andExpect(jsonPath("$.clienteDesde").value("2026-11-30"))
                .andReturn().getResponse().getContentAsString();

        Long clienteId = extrairId(clienteResp);

        // 2. POST /produtos
        String produtoResp = mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Baozi Tradicional",
                                  "preco": 6.50,
                                  "estoque": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Baozi Tradicional"))
                .andExpect(jsonPath("$.preco").value(6.50))
                .andExpect(jsonPath("$.estoque").value(true))
                .andReturn().getResponse().getContentAsString();

        Long produtoId = extrairId(produtoResp);

        // 3. POST /pedidos
        String pedidoResp = mockMvc.perform(post("/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": %d,
                                  "produtoId": %d,
                                  "quantidade": 12
                                }
                                """.formatted(clienteId, produtoId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.cliente.nome").value("PauloDavi4578287"))
                .andExpect(jsonPath("$.produto.nome").value("Baozi Tradicional"))
                .andExpect(jsonPath("$.quantidade").value(12))
                .andReturn().getResponse().getContentAsString();

        Long pedidoId = extrairId(pedidoResp);

        // 4. GET geral de todas as entidades
        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("PauloDavi4578287"));

        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("Baozi Tradicional"));

        mockMvc.perform(get("/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].quantidade").value(12));

        // 5. GET por ID de todas as entidades
        mockMvc.perform(get("/clientes/{id}", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("PauloDavi4578287"));

        mockMvc.perform(get("/produtos/{id}", produtoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Baozi Tradicional"));

        mockMvc.perform(get("/pedidos/{id}", pedidoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(12));

        // 6. PUT opcional de atualização
        mockMvc.perform(put("/pedidos/{id}", pedidoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": %d,
                                  "produtoId": %d,
                                  "quantidade": 15
                                }
                                """.formatted(clienteId, produtoId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(15));

        // 7. Integridade referencial: não deve apagar cliente/produto com pedido ativo (409)
        mockMvc.perform(delete("/clientes/{id}", clienteId))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/produtos/{id}", produtoId))
                .andExpect(status().isConflict());

        // 8. DELETE do pedido e depois de produto e cliente (204)
        mockMvc.perform(delete("/pedidos/{id}", pedidoId))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/produtos/{id}", produtoId))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/clientes/{id}", clienteId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Deve retornar 404 para IDs inexistentes e 400 para dados inválidos")
    void deveValidarErros400E404() throws Exception {
        mockMvc.perform(get("/clientes/999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/produtos/999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/pedidos/999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "",
                                  "preco": -5.00
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": 999,
                                  "produtoId": 999,
                                  "quantidade": 1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    private Long extrairId(String json) {
        String marker = "\"id\":";
        int start = json.indexOf(marker) + marker.length();
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        return Long.parseLong(json.substring(start, end));
    }
}
