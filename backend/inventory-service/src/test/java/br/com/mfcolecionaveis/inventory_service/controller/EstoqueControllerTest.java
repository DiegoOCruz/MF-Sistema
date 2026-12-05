package br.com.mfcolecionaveis.inventory_service.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.mfcolecionaveis.inventory_service.model.LocalizacaoEstoque;
import br.com.mfcolecionaveis.inventory_service.service.ConsultaEstoqueService;

@WebMvcTest(EstoqueController.class)
class EstoqueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsultaEstoqueService consultaEstoqueService;

    @Test
    void deveRetornarLocalizacoesDoProduto() throws Exception {
        UUID produtoId = UUID.randomUUID();
        when(consultaEstoqueService.buscarLocalizacoes(produtoId))
                .thenReturn(List.of(
                        new LocalizacaoEstoque(1, 1),
                        new LocalizacaoEstoque(1, 2)
                ));

        mockMvc.perform(get("/estoque/produtos/{produtoId}/localizacoes", produtoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numeroCaixa").value(1))
                .andExpect(jsonPath("$[0].numeroPosicao").value(1))
                .andExpect(jsonPath("$[1].numeroCaixa").value(1))
                .andExpect(jsonPath("$[1].numeroPosicao").value(2));

        verify(consultaEstoqueService).buscarLocalizacoes(produtoId);
    }

    @Test
    void deveRetornarListaVaziaQuandoProdutoNaoTemSaldo() throws Exception {
        UUID produtoId = UUID.randomUUID();
        when(consultaEstoqueService.buscarLocalizacoes(produtoId))
                .thenReturn(List.of());

        mockMvc.perform(get("/estoque/produtos/{produtoId}/localizacoes", produtoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(consultaEstoqueService).buscarLocalizacoes(produtoId);
    }
}