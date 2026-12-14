package com.santacarolina.areas.duplicatas.frmShowPix;

import com.santacarolina.model.ChavePix;
import com.santacarolina.util.DocConversor;

public class FormModel {

    private ChavePix pix;
    private String chave;
    private String banco;
    private String agencia;
    private String numConta;

    public FormModel(ChavePix pix) {
        this.pix = pix;
        chave = buildChave(pix.getChave());

        if (pix.getDado() != null) {
            banco = pix.getDado().getNomeBanco();
            agencia = pix.getDado().getAgencia();
            numConta = pix.getDado().getNumeroConta();
        }

    }

    private String buildChave(String chave) {
        switch (pix.getTipoPix()) {
            case CPF -> {
                if (!DocConversor.isValidFormat(chave, DocConversor.CPF_FORMAT)) return chave;
                return DocConversor.docFormat(chave, DocConversor.CPF_FORMAT);
            }
            case CNPJ -> {
                if (!DocConversor.isValidFormat(chave, DocConversor.CNPJ_FORMAT)) return chave;
                return DocConversor.docFormat(chave, DocConversor.CNPJ_FORMAT);
            }
            case TELEFONE -> {
                if (!DocConversor.isValidFormat(chave, DocConversor.PHONE_FORMAT)) return chave;
                return DocConversor.docFormat(chave, DocConversor.PHONE_FORMAT);
            }
            default -> { return chave; }
        }
    }

    public String getChave() { return chave; }
    public String getBanco() { return banco; }
    public String getAgencia() { return agencia; }
    public String getNumConta() { return numConta; }

}
