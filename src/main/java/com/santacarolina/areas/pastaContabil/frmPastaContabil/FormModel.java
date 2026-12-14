package com.santacarolina.areas.pastaContabil.frmPastaContabil;

import java.beans.PropertyChangeListener;

import com.santacarolina.interfaces.ViewUpdater;
import com.santacarolina.model.ContaBancaria;
import com.santacarolina.model.PastaContabil;
import com.santacarolina.util.PropertyFirer;

public class FormModel implements ViewUpdater {

    public static final String CONTA = "conta";
    public static final String NOME_PASTA = "nomePasta";
    public static final String CAMINHO = "caminho";
    public static final String CAMINHO_BOLETO = "caminhoBoleto";

    private PastaContabil pastaContabil;
    private String nomePasta;
    private String folderPath;
    private String pastaBoleto;
    private ContaBancaria contaBancaria;
    private PropertyFirer pf;

    public FormModel(PastaContabil p) {
        this.pastaContabil = p;
        pf = new PropertyFirer(this);
        init();
    }

    private void init() {
        nomePasta = pastaContabil.getNome();
        folderPath = pastaContabil.getCaminhoPasta();
        contaBancaria = pastaContabil.getConta();
        pastaBoleto = pastaContabil.getCaminhoPastaBoletos();
    }

    public PastaContabil getPastaContabil() { return pastaContabil; }
    public String getNomePasta() { return nomePasta; }
    public String getFolderPath() { return folderPath; }
    public String getPastaBoleto() { return pastaBoleto; }
    public ContaBancaria getContaBancaria() { return contaBancaria; }

    public void setNomePasta(String nomePasta) {
        this.nomePasta = nomePasta.toUpperCase();
        pastaContabil.setNome(this.nomePasta);
        pf.firePropertyChange(NOME_PASTA, this.nomePasta);
    }

    public void setFolderPath(String folderPath) {
        this.folderPath = folderPath;
        pastaContabil.setCaminhoPasta(folderPath);
        pf.firePropertyChange(CAMINHO, this.folderPath);
    }

    public void setPastaBoleto(String pastaBoleto) {
        this.pastaBoleto = pastaBoleto;
        pastaContabil.setCaminhoPastaBoletos(pastaBoleto);
        pf.firePropertyChange(CAMINHO_BOLETO, this.pastaBoleto);
    }

    public void setContaBancaria(ContaBancaria contaBancaria) {
        this.contaBancaria = contaBancaria;
        pastaContabil.setConta(contaBancaria);
    }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) { pf.addPropertyChangeListener(listener); }

    @Override
    public void fireInitialChanges() {
        pf.firePropertyChange(NOME_PASTA, this.nomePasta);
        pf.firePropertyChange(CAMINHO, this.folderPath);
        pf.firePropertyChange(CONTA, this.contaBancaria);
    }

}
