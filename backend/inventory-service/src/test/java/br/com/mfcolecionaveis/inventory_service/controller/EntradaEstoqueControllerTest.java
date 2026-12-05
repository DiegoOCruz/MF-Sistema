package br.com.mfcolecionaveis.inventory_service.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import br.com.mfcolecionaveis.inventory_service.exception.CatalogoIndisponivelException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.mfcolecionaveis.inventory_service.model.LocalizacaoEstoque;
import br.com.mfcolecionaveis.inventory_service.service.EntradaEstoqueService;

/** Testa a conversão HTTP sem iniciar Catálogo ou banco de dados. */
@WebMvcTest(EntradaEstoqueController.class)
class EntradaEstoqueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EntradaEstoqueService entradaEstoqueService;

    @Test
    void deveRegistrarEntradaEDevolverAsLocalizacoes() throws Exception {
        UUID produtoId = UUID.randomUUID();

        when(entradaEstoqueService.registrarEntrada(produtoId, 2))
                .thenReturn(List.of(
                        new LocalizacaoEstoque(1, 1),
                        new LocalizacaoEstoque(1, 2)
                ));

        mockMvc.perform(post("/estoque/entradas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "produtoId": "%s",
                          "quantidade": 2
                        }
                        """.formatted(produtoId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].numeroCaixa").value(1))
                .andExpect(jsonPath("$[0].numeroPosicao").value(1))
                .andExpect(jsonPath("$[1].numeroCaixa").value(1))
                .andExpect(jsonPath("$[1].numeroPosicao").value(2));

        verify(entradaEstoqueService).registrarEntrada(produtoId, 2);
    }
    @Test
    void deveRetornar503QuandoCatalogoEstiverIndisponivel() throws Exception {
        UUID produtoId = UUID.randomUUID();
        String mensagem = "Não foi possível consultar o Catálogo no momento";

        when(entradaEstoqueService.registrarEntrada(produtoId, 1)).thenThrow(
                new CatalogoIndisponivelException(
                        mensagem,
                        new IllegalStateException("Sem instâncias no Eureka")
                )
        );

        mockMvc.perform(post("/estoque/entradas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                      "produtoId": "%s",
                      "quantidade": 1
                    }
                    """.formatted(produtoId)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.mensagem").value(mensagem));
    }

    @Test
    void deveRetornar400QuandoIdDoProdutoNaoForInformado() throws Exception {
        mockMvc.perform(post("/estoque/entradas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "quantidade": 1
                            }
                            """))
                .andExpect(status().isBadRequest());

        // O request inválido não deve chegar ao caso de uso.
        verifyNoInteractions(entradaEstoqueService);
    }

    @Test
    void deveRetornar400QuandoQuantidadeForZero() throws Exception {
        UUID produtoId = UUID.randomUUID();

        mockMvc.perform(post("/estoque/entradas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "produtoId": "%s",
                              "quantidade": 0
                            }
                            """.formatted(produtoId)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(entradaEstoqueService);
    }

    @Test
    void deveRetornar400QuandoRegraDeEntradaNaoForAtendida() throws Exception {
        UUID produtoId = UUID.randomUUID();
        String mensagem = "Este fluxo aceita somente produtos FUNKO_NORMAL";

        when(entradaEstoqueService.registrarEntrada(produtoId, 1))
                .thenThrow(new IllegalArgumentException(mensagem));

        mockMvc.perform(post("/estoque/entradas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "produtoId": "%s",
                              "quantidade": 1
                            }
                            """.formatted(produtoId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value(mensagem));
    }
}