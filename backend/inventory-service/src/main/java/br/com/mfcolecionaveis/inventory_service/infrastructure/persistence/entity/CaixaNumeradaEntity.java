package br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "caixas_numeradas")
@Getter
public class CaixaNumeradaEntity {

    @Id
    @Column(name = "numero", nullable = false)
    private Integer numero;

    protected CaixaNumeradaEntity() {
        // Construtor exigido pelo JPA.
    }

    public CaixaNumeradaEntity(Integer numero) {
        this.numero = numero;
    }
}
