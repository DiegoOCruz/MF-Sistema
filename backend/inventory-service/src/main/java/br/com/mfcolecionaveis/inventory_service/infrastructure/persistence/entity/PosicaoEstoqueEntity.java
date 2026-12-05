package br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.entity;

import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "posicoes_estoque")
@Getter
public class PosicaoEstoqueEntity {

    // A chave combina caixaNumero e numeroPosicao.
    @EmbeddedId
    private PosicaoEstoqueId id;

    // Reusa caixaNumero da chave composta como vínculo com a entidade da caixa.
    @MapsId("caixaNumero")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "caixa_numero", nullable = false)
    private CaixaNumeradaEntity caixa;

    // Nulo significa que a posição está livre. O UUID pertence ao Catalog,
    // então não criamos uma chave estrangeira entre os bancos.
    @Column(name = "produto_id")
    private UUID produtoId;

    // Construtor exigido pelo JPA para reconstruir a entidade ao ler do banco.
    protected PosicaoEstoqueEntity() {
    }

    public PosicaoEstoqueEntity(
            CaixaNumeradaEntity caixa,
            Short numeroPosicao,
            UUID produtoId) {

        this.caixa = Objects.requireNonNull(caixa, "Caixa não pode ser nula");
        this.id = new PosicaoEstoqueId(
                caixa.getNumero(),
                Objects.requireNonNull(numeroPosicao, "Número da posição não pode ser nulo")
        );
        this.produtoId = produtoId;
    }
}