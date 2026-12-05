package br.com.mfcolecionaveis.inventory_service.service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.mfcolecionaveis.inventory_service.model.Estoque;
import br.com.mfcolecionaveis.inventory_service.model.LocalizacaoEstoque;
import br.com.mfcolecionaveis.inventory_service.repository.CaixaNumeradaRepository;

/** Coordena consultas de localização no estoque. */
@Service
public class ConsultaEstoqueService {

    private final CaixaNumeradaRepository caixaNumeradaRepository;

    public ConsultaEstoqueService(
            CaixaNumeradaRepository caixaNumeradaRepository) {
        this.caixaNumeradaRepository = caixaNumeradaRepository;
    }

    public List<LocalizacaoEstoque> buscarLocalizacoes(UUID produtoId) {
        Objects.requireNonNull(produtoId, "ID do produto não pode ser nulo");

        Estoque estoque = new Estoque(caixaNumeradaRepository.listarTodas());
        return estoque.localizar(produtoId);
    }
}