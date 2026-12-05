package br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.entity.PosicaoEstoqueEntity;
import br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.entity.PosicaoEstoqueId;

/**
 * O Spring Data implementa as operações básicas de persistência.
 * O segundo tipo é a chave composta usada pela entidade.
 */
public interface PosicaoEstoqueJpaRepository
        extends JpaRepository<PosicaoEstoqueEntity, PosicaoEstoqueId> {
}