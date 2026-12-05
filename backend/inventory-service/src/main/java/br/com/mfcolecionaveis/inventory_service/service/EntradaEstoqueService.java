package br.com.mfcolecionaveis.inventory_service.service;

import br.com.mfcolecionaveis.inventory_service.client.CatalogClient;
import br.com.mfcolecionaveis.inventory_service.client.dto.ProdutoCatalogoResponse;
import br.com.mfcolecionaveis.inventory_service.model.CaixaNumerada;
import br.com.mfcolecionaveis.inventory_service.model.Estoque;
import br.com.mfcolecionaveis.inventory_service.model.LocalizacaoEstoque;
import br.com.mfcolecionaveis.inventory_service.repository.CaixaNumeradaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EntradaEstoqueService {

    private final CatalogClient catalogClient;
    private final CaixaNumeradaRepository caixaNumeradaRepository;


    public EntradaEstoqueService(
            CatalogClient catalogClient,
            CaixaNumeradaRepository caixaNumeradaRepository) {
        this.catalogClient = catalogClient;
        this.caixaNumeradaRepository = caixaNumeradaRepository;
    }

    public List<LocalizacaoEstoque> registrarEntrada(UUID produtoId, int quantidade) {
        Objects.requireNonNull(produtoId, "ID do produto não pode ser nulo");

        if (quantidade < 1) {
            throw new IllegalArgumentException("Quantidade deve ser positiva");
        }

        ProdutoCatalogoResponse produto = catalogClient.buscarPorId(produtoId);

        if (!produto.ativo()) {
            throw new IllegalArgumentException(
                    "Produto inativo não pode entrar no estoque");
        }

        // Caixas numeradas armazenam apenas Funkos normais neste fluxo.
        if (!"FUNKO_NORMAL".equals(produto.tipoProduto())) {
            throw new IllegalArgumentException(
                    "Este fluxo aceita somente produtos FUNKO_NORMAL");
        }

        Estoque estoque = new Estoque(caixaNumeradaRepository.listarTodas());
        List<LocalizacaoEstoque> localizacoes =
                estoque.alocar(produtoId, quantidade);

        // Uma caixa pode receber várias unidades; persistimos cada caixa alterada uma vez.
        Set<Integer> numerosCaixasAlteradas = localizacoes.stream()
                .map(LocalizacaoEstoque::numeroCaixa)
                .collect(Collectors.toSet());

        List<CaixaNumerada> caixasAlteradas = estoque.getCaixasNumeradas().stream()
                .filter(caixa -> numerosCaixasAlteradas.contains(caixa.getNumero()))
                .toList();

        caixaNumeradaRepository.salvarTodas(caixasAlteradas);
        return localizacoes;
    }

}
