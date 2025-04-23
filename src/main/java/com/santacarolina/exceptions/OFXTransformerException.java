package com.santacarolina.exceptions;

public class OFXTransformerException extends Exception implements CustomException {

    @Override
    public String getMessageTitle() { return "Falha na importação do OFX!"; }

    @Override
    public String getMessage() { return """
        Falha na Importação! Verifique o documento OFX:
        1 - Verifique se o tipo de OFX é o mais atual.
        2 - Verifique a codificação do documento (deve estar em ANSI). 
        3 - Verifique se o OFX do banco emissor segue os padrões dos bancos aceitos.
        """; }

}
