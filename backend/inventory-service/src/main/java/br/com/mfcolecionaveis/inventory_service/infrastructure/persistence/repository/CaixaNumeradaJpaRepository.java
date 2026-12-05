package br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.entity.CaixaNumeradaEntity;

/**
 * O Spring Data implementa as operações básicas para caixas numeradas.
 * O número da caixa é sua chave primária.
 */
public interface CaixaNumeradaJpaRepository
        extends JpaRepository<CaixaNumeradaEntity, Integer> {
}