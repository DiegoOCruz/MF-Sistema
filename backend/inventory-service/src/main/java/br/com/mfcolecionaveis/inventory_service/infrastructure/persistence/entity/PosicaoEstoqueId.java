package br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;

/**
 * Identifica uma posição usando a chave composta:
 * número da caixa + número da posição dentro dela.
 */
@Getter
@Embeddable
public class PosicaoEstoqueId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "caixa_numero", nullable = false)
    private Integer caixaNumero;

    // Short corresponde ao tipo SMALLINT usado pela coluna no PostgreSQL.
    @Column(name = "numero_posicao", nullable = false)
    private Short numeroPosicao;

    // O JPA precisa deste construtor para reconstruir a chave ao ler do banco.
    protected PosicaoEstoqueId() {
    }

    public PosicaoEstoqueId(Integer caixaNumero, Short numeroPosicao) {
        this.caixaNumero = Objects.requireNonNull(caixaNumero);
        this.numeroPosicao = Objects.requireNonNull(numeroPosicao);
    }

    // Chaves compostas precisam comparar pelos valores que as formam.
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof PosicaoEstoqueId outra)) {
            return false;
        }
        return Objects.equals(caixaNumero, outra.caixaNumero)
                && Objects.equals(numeroPosicao, outra.numeroPosicao);
    }

    @Override
    public int hashCode() {
        return Objects.hash(caixaNumero, numeroPosicao);
    }
}