package com.santacarolina.exceptions;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FetchFailException extends Exception implements CustomException {

    private static Logger logger = LogManager.getLogger();

    public FetchFailException(Throwable e) {
        super("ERRO: Não foi possível recuperar os dados no servidor!");
        logger.error(e);
    }

    public FetchFailException(Throwable e, Logger logger) {
        super("ERRO: Não foi possível recuperar os dados no servidor!");
        logger.error(e);
    }
    public FetchFailException(Throwable e, String msg, Logger logger) {
        super(msg);
        logger.error(e);
    }

    public String getMessageTitle(){
        return "Falha na Comunicação!";
    }

}
