package br.com.mfcolecionaveis.catalogservice;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.mfcolecionaveis.catalogservice.controller.ProdutoController;
import br.com.mfcolecionaveis.catalogservice.controller.mapper.ProdutoApiMapper;
import br.com.mfcolecionaveis.catalogservice.dto.ProdutoRequestDTO;
import br.com.mfcolecionaveis.catalogservice.exception.EanJaCadastradoException;
import br.com.mfcolecionaveis.catalogservice.exception.ProdutoNaoEncontradoException;
import br.com.mfcolecionaveis.catalogservice.exception.SkuJaCadastradoException;
import br.com.mfcolecionaveis.catalogservice.model.Produto;
import br.com.mfcolecionaveis.catalogservice.model.TipoProduto;
import br.com.mfcolecionaveis.catalogservice.model.vo.Ean;
import br.com.mfcolecionaveis.catalogservice.model.vo.Franquia;
import br.com.mfcolecionaveis.catalogservice.model.vo.Nome;
import br.com.mfcolecionaveis.catalogservice.model.vo.NumeroFigura;
import br.com.mfcolecionaveis.catalogservice.model.vo.Sku;
import br.com.mfcolecionaveis.catalogservice.service.ProdutoService;

@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdutoService produtoService;

    @MockitoBean
    private ProdutoApiMapper produtoApiMapper;

    @Test
    void deveRetornar404QuandoProdutoNaoForEncontrado() throws Exception {
        UUID id = UUID.randomUUID();
        String mensagem = "Produto não encontrado: " + id;

        when(produtoService.findById(id))
                .thenThrow(new ProdutoNaoEncontradoException(mensagem));

        mockMvc.perform(get("/produtos/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(mensagem));
    }

    @Test
    void deveRetornar409QuandoSkuJaEstiverCadastrado() throws Exception {
        Produto produto = produtoValido();
        String mensagem = "SKU já cadastrado";
        when(produtoApiMapper.toDomain(any(ProdutoRequestDTO.class))).thenReturn(produto);
        when(produtoService.save(produto)).thenThrow(new SkuJaCadastradoException(mensagem));

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Produto teste",
                                  "sku": "produto-teste-123",
                                  "ean": "0000000000000",
                                  "franquia": "Teste",
                                  "tipoProduto": "FUNKO_NORMAL",
                                  "numeroFigura": "1234"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value(mensagem));
    }

    @Test
    void deveRetornar409QuandoEanJaEstiverCadastrado() throws Exception {
        Produto produto = produtoValido();
        String mensagem = "EAN já cadastrado";
        when(produtoApiMapper.toDomain(any(ProdutoRequestDTO.class))).thenReturn(produto);
        when(produtoService.save(produto)).thenThrow(new EanJaCadastradoException(mensagem));

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Produto teste",
                                  "sku": "produto-teste-123",
                                  "ean": "0000000000000",
                                  "franquia": "Teste",
                                  "tipoProduto": "FUNKO_NORMAL",
                                  "numeroFigura": "1234"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value(mensagem));
    }

    private Produto produtoValido() {
        return new Produto(
                new Nome("Produto teste"),
                new Sku("produto-teste-123"),
                new Ean("0000000000000"),
                TipoProduto.FUNKO_NORMAL,
                new NumeroFigura("1234"),
                new Franquia("Teste"),
                true);
    }
}
