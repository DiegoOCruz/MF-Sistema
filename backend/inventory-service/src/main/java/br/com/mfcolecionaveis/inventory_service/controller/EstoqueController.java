package br.com.mfcolecionaveis.inventory_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.mfcolecionaveis.inventory_service.dto.LocalizacaoEstoqueResponseDTO;
import br.com.mfcolecionaveis.inventory_service.service.ConsultaEstoqueService;

/** Expõe consultas sobre a localização física dos produtos. */
@RestController
@RequestMapping("/estoque/produtos")
public class EstoqueController {

    private final ConsultaEstoqueService consultaEstoqueService;

    public EstoqueController(ConsultaEstoqueService consultaEstoqueService) {
        this.consultaEstoqueService = consultaEstoqueService;
    }

    @GetMapping("/{produtoId}/localizacoes")
    public List<LocalizacaoEstoqueResponseDTO> buscarLocalizacoes(
            @PathVariable UUID produtoId) {

        return consultaEstoqueService.buscarLocalizacoes(produtoId).stream()
                .map(localizacao -> new LocalizacaoEstoqueResponseDTO(
                        localizacao.numeroCaixa(),
                        localizacao.numeroPosicao()))
                .toList();
    }
}