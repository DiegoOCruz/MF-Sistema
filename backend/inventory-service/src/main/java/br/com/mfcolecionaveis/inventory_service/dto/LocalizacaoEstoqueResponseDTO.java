package br.com.mfcolecionaveis.inventory_service.dto;

/** Local físico atribuído a uma unidade recebida. */
public record LocalizacaoEstoqueResponseDTO(
        int numeroCaixa,
        int numeroPosicao
) {
}