package com.santacarolina.exceptions;

public class OFXTransformerException extends Exception implements CustomException {

    @Override
    public String getMessageTitle() { return "Falha na importação do OFX!"; }

    @Override
    public String getMessage() { return """
        Falha na Importação! Verifique o documento OFX:
        1 - Verifique se o tipo de OFX é o mais atual.
        2 - Verifique a codificação do documento (deve estar em UTF-8).
        3 - Alguns caracteres (&, >, <, ", ', /) são inválidos em certos tipos de OFX e podem causar erros, verifique o arquivo e remova estes caracteres.
        4 - Verifique se o OFX do banco emissor segue os padrões dos bancos aceitos.
        """; }

}
