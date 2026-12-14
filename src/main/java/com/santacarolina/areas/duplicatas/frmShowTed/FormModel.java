package com.santacarolina.areas.duplicatas.frmShowTed;

import com.santacarolina.model.DadoBancario;

public class FormModel {

    private String banco;
    private String agencia;
    private String numConta;

    public FormModel(DadoBancario dadoBancario) {
        banco = dadoBancario.getNomeBanco();
        agencia = dadoBancario.getAgencia();
        numConta = dadoBancario.getNumeroConta();
    }

    public String getBanco() { return banco; }
    public String getAgencia() { return agencia; }
    public String getNumConta() { return numConta; }

}
