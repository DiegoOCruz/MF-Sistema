package br.com.mfcolecionaveis.inventory_service.model;

import java.util.*;
import java.util.stream.IntStream;

/**
 * Representa uma caixa física numerada do estoque.
 * A caixa é responsável por criar e controlar suas seis posições.
 */
public class CaixaNumerada {

    /** Regra de negócio: uma caixa numerada comporta seis Funkos normais. */
    public static final int CAPACIDADE = 6;

    private final int numero;
    private final List<PosicaoEstoque> posicoes;

    public CaixaNumerada(int numero) {
        if (numero < 1) {
            throw new IllegalArgumentException("Número da caixa deve ser positivo");
        }

        this.numero = numero;
        // As posições nascem junto com a caixa; não existe posição sem uma caixa proprietária.
        this.posicoes = IntStream.rangeClosed(1, CAPACIDADE)
                .mapToObj(PosicaoEstoque::new)
                .toList();
    }

    public int getNumero() {
        return numero;
    }

    public List<PosicaoEstoque> getPosicoes() {
        // A lista pode ser consultada, mas não pode ser alterada por quem usa a caixa.
        return posicoes;
    }

    public boolean temPosicaoLivre() {
        return posicoes.stream().anyMatch(PosicaoEstoque::estaLivre);
    }

    public Optional<PosicaoEstoque> alocar(UUID produtoId) {
        Objects.requireNonNull(produtoId, "ID do produto não pode ser nulo");

        // Ocupa a primeira vaga livre. Se não houver vaga, o chamador poderá criar outra caixa.
        return posicoes.stream()
                .filter(PosicaoEstoque::estaLivre)
                .findFirst()
                .map(posicao -> {
                    posicao.ocupar(produtoId);
                    return posicao;
                });
    }

    public void liberarPosicao(int numeroPosicao) {
        // Mantemos a posição registrada e apenas a liberamos para uma entrada futura.
        PosicaoEstoque posicao = posicoes.stream()
                .filter(p -> p.getNumero() == numeroPosicao)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Posição não existe nesta caixa"));

        posicao.liberar();
    }

    /**
     * Reconstrói uma caixa já persistida, restaurando os produtos nas posições
     * que estavam ocupadas. As posições ausentes no mapa permanecem livres.
     */
    public static CaixaNumerada reconstituir(
            int numero,
            Map<Integer, UUID> produtosPorPosicao) {

        Objects.requireNonNull(
                produtosPorPosicao,
                "Mapa de produtos por posição não pode ser nulo");

        CaixaNumerada caixa = new CaixaNumerada(numero);

        produtosPorPosicao.forEach((numeroPosicao, produtoId) -> {
            PosicaoEstoque posicao = caixa.posicoes.stream()
                    .filter(p -> p.getNumero() == numeroPosicao)
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Posição não existe nesta caixa: " + numeroPosicao));

            posicao.ocupar(produtoId);
        });

        return caixa;
    }
}
