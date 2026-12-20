package br.com.mamede.financeiro.api;

import static org.hamcrest.Matchers.closeTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FinanceiroApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fluxoCompletoDeControleFinanceiro() throws Exception {
        long contaId = criar("/api/contas", """
                {"nome":"Conta principal","tipo":"CORRENTE","saldoInicial":1000.00,"ativa":true}
                """);
        long salarioId = criar("/api/categorias", """
                {"nome":"Salário","tipo":"RECEITA","cor":"#16a34a","ativa":true}
                """);
        long mercadoId = criar("/api/categorias", """
                {"nome":"Mercado","tipo":"DESPESA","cor":"#dc2626","ativa":true}
                """);

        criar("/api/transacoes", """
                {"descricao":"Salário de dezembro","valor":8000.00,"tipo":"RECEITA",
                 "data":"2026-12-05","paga":true,"contaId":%d,"categoriaId":%d}
                """.formatted(contaId, salarioId));
        criar("/api/transacoes", """
                {"descricao":"Compra semanal","valor":600.00,"tipo":"DESPESA",
                 "data":"2026-12-10","paga":true,"contaId":%d,"categoriaId":%d}
                """.formatted(contaId, mercadoId));
        criar("/api/orcamentos", """
                {"categoriaId":%d,"ano":2026,"mes":12,"limite":1000.00}
                """.formatted(mercadoId));

        mockMvc.perform(get("/api/contas/{id}", contaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoAtual", closeTo(8400.00, 0.001)));

        mockMvc.perform(get("/api/orcamentos").param("ano", "2026").param("mes", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gasto", closeTo(600.00, 0.001)))
                .andExpect(jsonPath("$[0].restante", closeTo(400.00, 0.001)))
                .andExpect(jsonPath("$[0].percentualUtilizado", closeTo(60.00, 0.001)))
                .andExpect(jsonPath("$[0].estourou").value(false));

        mockMvc.perform(get("/api/dashboard/resumo").param("ano", "2026").param("mes", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalReceitas", closeTo(8000.00, 0.001)))
                .andExpect(jsonPath("$.totalDespesas", closeTo(600.00, 0.001)))
                .andExpect(jsonPath("$.saldoDoMes", closeTo(7400.00, 0.001)))
                .andExpect(jsonPath("$.saldoDasContas", closeTo(8400.00, 0.001)))
                .andExpect(jsonPath("$.porCategoria.length()").value(2));
    }

    @Test
    void rejeitaValorNegativo() throws Exception {
        mockMvc.perform(post("/api/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Inválida","valor":-10.00,"tipo":"DESPESA",
                                 "data":"2026-12-10","contaId":1,"categoriaId":1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.valor").exists());
    }

    private long criar(String path, String json) throws Exception {
        MvcResult result = mockMvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }
}
