package br.com.mfcolecionaveis.inventory_service.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Estoque {

    private final List<CaixaNumerada> caixasNumeradas;

    public Estoque(List<CaixaNumerada> caixasNumeradas) {
        Objects.requireNonNull(caixasNumeradas, "Lista de caixas não pode ser nula");
        this.caixasNumeradas = new ArrayList<>(caixasNumeradas);
    }

    public List<CaixaNumerada> getCaixasNumeradas() {
        return List.copyOf(caixasNumeradas);
    }

    public LocalizacaoEstoque alocar(UUID produtoId) {
        Objects.requireNonNull(produtoId, "ID do produto não pode ser nulo");

        return tentarAlocarNasCaixasExistentes(produtoId)
                .orElseGet(() -> criarProximaCaixaEAlocar(produtoId));
    }

    /**
     * Aloca a quantidade recebida, respeitando a capacidade e a ordem das caixas.
     */
    public List<LocalizacaoEstoque> alocar(UUID produtoId, int quantidade) {
        Objects.requireNonNull(produtoId, "ID do produto não pode ser nulo");

        if (quantidade < 1) {
            throw new IllegalArgumentException("Quantidade deve ser positiva");
        }

        List<LocalizacaoEstoque> localizacoes = new ArrayList<>(quantidade);

        // Cada unidade ocupa uma posição; a próxima chamada reutiliza o estado atualizado.
        for (int unidade = 0; unidade < quantidade; unidade++) {
            localizacoes.add(alocar(produtoId));
        }

        return List.copyOf(localizacoes);
    }

    private Optional<LocalizacaoEstoque> tentarAlocarNasCaixasExistentes(
            UUID produtoId) {

        return caixasNumeradas.stream()
                .filter(CaixaNumerada::temPosicaoLivre)
                .findFirst()
                .flatMap(caixa -> caixa.alocar(produtoId)
                        .map(posicao -> new LocalizacaoEstoque(
                                caixa.getNumero(),
                                posicao.getNumero()
                        )));
    }

    private LocalizacaoEstoque criarProximaCaixaEAlocar(UUID produtoId) {
        CaixaNumerada novaCaixa =
                new CaixaNumerada(calcularProximoNumeroDaCaixa());

        caixasNumeradas.add(novaCaixa);

        return novaCaixa.alocar(produtoId)
                .map(posicao -> new LocalizacaoEstoque(
                        novaCaixa.getNumero(),
                        posicao.getNumero()
                ))
                .orElseThrow(() -> new IllegalStateException(
                        "A caixa recém-criada deveria ter posições livres"));
    }

    private int calcularProximoNumeroDaCaixa() {
        return caixasNumeradas.stream()
                .mapToInt(CaixaNumerada::getNumero)
                .max()
                .orElse(0) + 1;
    }

    /**
     * Encontra todas as posições ocupadas pelo produto no estoque carregado.
     */
    public List<LocalizacaoEstoque> localizar(UUID produtoId) {
        Objects.requireNonNull(produtoId, "ID do produto não pode ser nulo");

        return caixasNumeradas.stream()
                .flatMap(caixa -> caixa.getPosicoes().stream()
                        .filter(posicao -> produtoId.equals(posicao.getProdutoId()))
                        .map(posicao -> new LocalizacaoEstoque(
                                caixa.getNumero(),
                                posicao.getNumero())))
                .toList();
    }




}