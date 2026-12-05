package br.com.mfcolecionaveis.inventory_service.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Dados necessários para registrar a entrada de um produto no estoque. */
public record EntradaEstoqueRequestDTO(
        @NotNull(message = "ID do produto é obrigatório")
        UUID produtoId,

        @Positive(message = "Quantidade deve ser maior que zero")
        int quantidade
) {
}