package br.com.mfcolecionaveis.inventory_service.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Representa um único espaço dentro de uma caixa numerada.
 * Um produtoId nulo significa que o espaço está livre.
 */
public class PosicaoEstoque {

    private final int numero;
    // Guardamos apenas a referência ao produto do Catalog, não uma cópia do objeto Produto.
    private UUID produtoId;

    // O construtor não é público: a CaixaNumerada cria suas próprias posições.
    PosicaoEstoque(int numero) {
        if (numero < 1 || numero > CaixaNumerada.CAPACIDADE) {
            throw new IllegalArgumentException("Número da posição deve estar entre 1 e 6");
        }
        this.numero = numero;
    }

    public int getNumero() {
        return numero;
    }

    public UUID getProdutoId() {
        return produtoId;
    }

    public boolean estaLivre() {
        return produtoId == null;
    }

    // Alterar o conteúdo é uma ação de negócio controlada pela caixa, não um setter público.
    void ocupar(UUID produtoId) {
        Objects.requireNonNull(produtoId, "ID do produto não pode ser nulo");

        if (!estaLivre()) {
            throw new IllegalStateException("Posição já está ocupada");
        }

        this.produtoId = produtoId;
    }

    void liberar() {
        if (estaLivre()) {
            throw new IllegalStateException("Posição já está livre");
        }

        this.produtoId = null;
    }
}
