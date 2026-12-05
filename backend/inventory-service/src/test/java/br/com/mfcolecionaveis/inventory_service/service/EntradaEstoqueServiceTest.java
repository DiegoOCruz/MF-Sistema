package br.com.mfcolecionaveis.inventory_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import br.com.mfcolecionaveis.inventory_service.exception.CatalogoIndisponivelException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.mfcolecionaveis.inventory_service.client.CatalogClient;
import br.com.mfcolecionaveis.inventory_service.client.dto.ProdutoCatalogoResponse;
import br.com.mfcolecionaveis.inventory_service.model.CaixaNumerada;
import br.com.mfcolecionaveis.inventory_service.model.LocalizacaoEstoque;
import br.com.mfcolecionaveis.inventory_service.repository.CaixaNumeradaRepository;

@ExtendWith(MockitoExtension.class)
class EntradaEstoqueServiceTest {

    @Mock
    private CatalogClient catalogClient;

    @Mock
    private CaixaNumeradaRepository caixaNumeradaRepository;

    @InjectMocks
    private EntradaEstoqueService entradaEstoqueService;

    @Test
    void naoDeveConsultarDependenciasQuandoIdDoProdutoForNulo() {
        assertThrows(
                NullPointerException.class,
                () -> entradaEstoqueService.registrarEntrada(null, 1)
        );

        verifyNoInteractions(catalogClient, caixaNumeradaRepository);
    }

    @Test
    void naoDeveConsultarDependenciasQuandoQuantidadeForZero() {
        assertThrows(
                IllegalArgumentException.class,
                () -> entradaEstoqueService.registrarEntrada(UUID.randomUUID(), 0)
        );

        verifyNoInteractions(catalogClient, caixaNumeradaRepository);
    }

    @Test
    void naoDeveRegistrarEntradaDeProdutoInativo() {
        UUID produtoId = UUID.randomUUID();
        when(catalogClient.buscarPorId(produtoId))
                .thenReturn(produto(produtoId, "FUNKO_NORMAL", false));

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> entradaEstoqueService.registrarEntrada(produtoId, 1)
        );

        assertEquals(
                "Produto inativo não pode entrar no estoque",
                erro.getMessage()
        );
        verifyNoInteractions(caixaNumeradaRepository);
    }

    @Test
    void naoDeveRegistrarEntradaDeProdutoDeOutroTipo() {
        UUID produtoId = UUID.randomUUID();
        when(catalogClient.buscarPorId(produtoId))
                .thenReturn(produto(produtoId, "FUNKO_GRANDE", true));

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> entradaEstoqueService.registrarEntrada(produtoId, 1)
        );

        assertEquals(
                "Este fluxo aceita somente produtos FUNKO_NORMAL",
                erro.getMessage()
        );
        verifyNoInteractions(caixaNumeradaRepository);
    }

    @Test
    void deveAlocarProdutoNaPrimeiraPosicaoLivreESalvarCaixa() {
        UUID produtoId = UUID.randomUUID();
        when(catalogClient.buscarPorId(produtoId))
                .thenReturn(produto(produtoId, "FUNKO_NORMAL", true));
        when(caixaNumeradaRepository.listarTodas())
                .thenReturn(List.of(new CaixaNumerada(1)));

        List<LocalizacaoEstoque> localizacoes =
                entradaEstoqueService.registrarEntrada(produtoId, 1);

        assertEquals(List.of(new LocalizacaoEstoque(1, 1)), localizacoes);
        verify(caixaNumeradaRepository).salvarTodas(argThat(caixas ->
                caixas.size() == 1
                        && caixas.get(0).getNumero() == 1
                        && produtoId.equals(
                        caixas.get(0).getPosicoes().get(0).getProdutoId())
        ));
    }

    @Test
    void deveReutilizarPosicaoLivreAntesDeCriarOutraCaixa() {
        UUID produtoId = UUID.randomUUID();
        when(catalogClient.buscarPorId(produtoId))
                .thenReturn(produto(produtoId, "FUNKO_NORMAL", true));

        CaixaNumerada caixaQuaseCheia = new CaixaNumerada(1);

        // Ocupa cinco espaços para deixar livre somente a posição 6.
        for (int i = 0; i < CaixaNumerada.CAPACIDADE - 1; i++) {
            caixaQuaseCheia.alocar(UUID.randomUUID());
        }
        when(caixaNumeradaRepository.listarTodas())
                .thenReturn(List.of(caixaQuaseCheia));

        List<LocalizacaoEstoque> localizacoes =
                entradaEstoqueService.registrarEntrada(produtoId, 1);

        assertEquals(List.of(new LocalizacaoEstoque(1, 6)), localizacoes);
        verify(caixaNumeradaRepository).salvarTodas(argThat(caixas ->
                caixas.size() == 1
                        && caixas.get(0) == caixaQuaseCheia
                        && produtoId.equals(
                        caixas.get(0).getPosicoes().get(5).getProdutoId())
        ));
    }

    @Test
    void deveCriarCaixaUmQuandoEstoqueAindaNaoTemCaixas() {
        UUID produtoId = UUID.randomUUID();
        when(catalogClient.buscarPorId(produtoId))
                .thenReturn(produto(produtoId, "FUNKO_NORMAL", true));
        when(caixaNumeradaRepository.listarTodas()).thenReturn(List.of());

        List<LocalizacaoEstoque> localizacoes =
                entradaEstoqueService.registrarEntrada(produtoId, 1);

        assertEquals(List.of(new LocalizacaoEstoque(1, 1)), localizacoes);
        verify(caixaNumeradaRepository).salvarTodas(argThat(caixas ->
                caixas.size() == 1
                        && caixas.get(0).getNumero() == 1
                        && produtoId.equals(
                        caixas.get(0).getPosicoes().get(0).getProdutoId())
        ));
    }

    @Test
    void deveDistribuirQuantidadeEntreCaixasESalvarAsCaixasAlteradasJuntas() {
        UUID produtoId = UUID.randomUUID();
        when(catalogClient.buscarPorId(produtoId))
                .thenReturn(produto(produtoId, "FUNKO_NORMAL", true));
        when(caixaNumeradaRepository.listarTodas()).thenReturn(List.of());

        List<LocalizacaoEstoque> localizacoes =
                entradaEstoqueService.registrarEntrada(produtoId, 7);

        assertEquals(7, localizacoes.size());
        assertEquals(new LocalizacaoEstoque(1, 1), localizacoes.get(0));
        assertEquals(new LocalizacaoEstoque(1, 6), localizacoes.get(5));
        assertEquals(new LocalizacaoEstoque(2, 1), localizacoes.get(6));

        // A caixa 1 recebe seis unidades; a caixa 2 recebe a sétima.
        verify(caixaNumeradaRepository).salvarTodas(argThat(caixas ->
                caixas.size() == 2
                        && caixas.stream().anyMatch(caixa ->
                        caixa.getNumero() == 1
                                && produtoId.equals(caixa.getPosicoes()
                                .get(5).getProdutoId()))
                        && caixas.stream().anyMatch(caixa ->
                        caixa.getNumero() == 2
                                && produtoId.equals(caixa.getPosicoes()
                                .get(0).getProdutoId()))
        ));
    }

    /**
     * Cria a resposta simulada do Catálogo para os cenários do serviço.
     */
    private ProdutoCatalogoResponse produto(
            UUID id,
            String tipoProduto,
            boolean ativo) {
        return new ProdutoCatalogoResponse(
                id,
                "Funko Demon Slayer",
                "SKU-1264",
                "7900000000000",
                "Demon Slayer",
                tipoProduto,
                "1264",
                ativo
        );
    }
    @Test
    void naoDeveAlterarEstoqueQuandoCatalogoEstiverIndisponivel() {
        UUID produtoId = UUID.randomUUID();

        when(catalogClient.buscarPorId(produtoId)).thenThrow(
                new CatalogoIndisponivelException(
                        "Não foi possível consultar o Catálogo no momento",
                        new IllegalStateException("Sem instâncias no Eureka")
                )
        );

        assertThrows(
                CatalogoIndisponivelException.class,
                () -> entradaEstoqueService.registrarEntrada(produtoId, 1)
        );

        verifyNoInteractions(caixaNumeradaRepository);
    }
}