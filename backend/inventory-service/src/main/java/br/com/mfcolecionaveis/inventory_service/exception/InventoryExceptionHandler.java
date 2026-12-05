package br.com.mfcolecionaveis.inventory_service.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Centraliza a tradução das exceções do Inventory para respostas HTTP. */
@RestControllerAdvice
public class InventoryExceptionHandler {

    @ExceptionHandler(CatalogoIndisponivelException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, String> tratarCatalogoIndisponivel(
            CatalogoIndisponivelException excecao) {

        return Map.of("mensagem", excecao.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> tratarEntradaInvalida(
            IllegalArgumentException excecao) {

        return Map.of("mensagem", excecao.getMessage());
    }
}