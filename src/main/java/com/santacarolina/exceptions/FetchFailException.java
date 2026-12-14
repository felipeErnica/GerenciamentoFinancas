package com.santacarolina.exceptions;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FetchFailException extends Exception implements CustomException {

    private static Logger logger = LogManager.getLogger();

    public FetchFailException(Throwable e) {
        super("ERRO: Não foi possível recuperar os dados no servidor!", e);
        logger.error("Falha na comunicação com o servidor: {}", e.getMessage(), e);
    }

    public FetchFailException(Throwable e, Logger logger) {
        super("ERRO: Não foi possível recuperar os dados no servidor!", e);
        logger.error("Falha na comunicação com o servidor: {}", e.getMessage(), e);
    }
    public FetchFailException(Throwable e, String msg, Logger logger) {
        super(msg, e);
        logger.error("{}: {}", msg, e.getMessage(), e);
    }

    public String getMessageTitle(){
        return "Falha na Comunicação!";
    }

}
