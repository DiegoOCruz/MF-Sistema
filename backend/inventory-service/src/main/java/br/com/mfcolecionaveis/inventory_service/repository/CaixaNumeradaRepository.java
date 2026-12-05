package br.com.mfcolecionaveis.inventory_service.repository;

import java.util.List;

import br.com.mfcolecionaveis.inventory_service.model.CaixaNumerada;

/**
 * Define as operações de persistência que o domínio precisa para trabalhar
 * com as caixas, sem expor detalhes do JPA.
 */
public interface CaixaNumeradaRepository {

    /** Carrega as caixas com suas posições para montar o estoque atual. */
    List<CaixaNumerada> listarTodas();

    /**
     * Persiste juntas as caixas alteradas durante uma entrada de mercadoria.
     */
    List<CaixaNumerada> salvarTodas(List<CaixaNumerada> caixas);
}