package br.com.mfcolecionaveis.inventory_service.exception;

/** Indica que o Inventory não conseguiu consultar o serviço de Catálogo. */
public class CatalogoIndisponivelException extends RuntimeException {

    public CatalogoIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}