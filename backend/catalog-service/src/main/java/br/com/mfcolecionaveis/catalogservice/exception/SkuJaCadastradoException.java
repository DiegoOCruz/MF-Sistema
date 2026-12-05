package br.com.mfcolecionaveis.catalogservice.exception;

public class SkuJaCadastradoException extends RuntimeException{

    public SkuJaCadastradoException(String mensagem) {
        super(mensagem);
    }
}
