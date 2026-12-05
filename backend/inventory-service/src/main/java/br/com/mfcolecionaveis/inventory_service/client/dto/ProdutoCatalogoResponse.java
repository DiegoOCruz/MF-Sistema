package br.com.mfcolecionaveis.inventory_service.client.dto;

import java.util.UUID;

public record ProdutoCatalogoResponse(
    UUID id,
    String nome,
    String sku,
    String ean,
    String franquia,
    String tipoProduto,
    String numeroFigura,
    boolean ativo
) {

}
