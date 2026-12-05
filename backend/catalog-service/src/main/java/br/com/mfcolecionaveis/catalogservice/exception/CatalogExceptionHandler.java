package br.com.mfcolecionaveis.catalogservice.exception;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

import org.springframework.http.HttpStatus;


@RestControllerAdvice
public class CatalogExceptionHandler {

    @ExceptionHandler(ProdutoNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> tratarProdutoNaoEncontrado(
            ProdutoNaoEncontradoException e) {
        return Map.of("mensagem", e.getMessage());
    }

    @ExceptionHandler(SkuJaCadastradoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> tratarSkuJaCadastrada(
           SkuJaCadastradoException e) {
        return Map.of("mensagem", e.getMessage());
    }

    @ExceptionHandler(EanJaCadastradoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> tratarEanJaCadastrado(
        EanJaCadastradoException e) {
            return Map.of("mensagem", e.getMessage());
    }


}
