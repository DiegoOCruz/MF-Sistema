package br.com.mfcolecionaveis.inventory_service.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.mfcolecionaveis.inventory_service.dto.EntradaEstoqueRequestDTO;
import br.com.mfcolecionaveis.inventory_service.dto.LocalizacaoEstoqueResponseDTO;
import br.com.mfcolecionaveis.inventory_service.service.EntradaEstoqueService;

/**
 * Recebe comandos HTTP e os encaminha ao caso de uso de entrada no estoque.
 */
@RestController
@RequestMapping("/estoque/entradas")
public class EntradaEstoqueController {

    private final EntradaEstoqueService entradaEstoqueService;

    public EntradaEstoqueController(
            EntradaEstoqueService entradaEstoqueService) {
        this.entradaEstoqueService = entradaEstoqueService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public List<LocalizacaoEstoqueResponseDTO> registrarEntrada(
            @Valid @RequestBody EntradaEstoqueRequestDTO request) {

        return entradaEstoqueService
                .registrarEntrada(request.produtoId(), request.quantidade())
                .stream()
                .map(localizacao -> new LocalizacaoEstoqueResponseDTO(
                        localizacao.numeroCaixa(),
                        localizacao.numeroPosicao()))
                .toList();
    }
}