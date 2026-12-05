package br.com.mfcolecionaveis.catalogservice.exception;

public class EanJaCadastradoException extends RuntimeException{

    public EanJaCadastradoException(String mensagem) {
        super(mensagem);
    }
}
