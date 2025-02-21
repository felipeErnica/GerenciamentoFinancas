package com.santacarolina.model;

import java.time.LocalDate;

import com.santacarolina.enums.FluxoCaixa;

/**
 * ProdutoDuplicata
 */
public class ProdutoDuplicata {

    private LocalDate dataVencimento;
    private int numDup;
    private Produto produto;

    public ProdutoDuplicata(Produto produto, LocalDate dataVencimento, int numDup) {
        this.produto = produto;
        this.dataVencimento = dataVencimento;
        this.numDup = numDup;
    }

    public LocalDate getDataVencimento() { return dataVencimento; }
    public Produto getProduto() { return produto; }
    public int getNumDup() { return numDup; }

    public String getNomePasta() {
        if (produto.getDocumento() == null) return null;
        if (produto.getDocumento().getPasta() == null) return null;
        return produto.getDocumento().getPasta().getNome();
    }

    public String getNomeClassificacao() {
        if (produto.getClassificacao() == null) return null;
        return produto.getClassificacao().getNomeClassificacao();
    }

    public String getNomeEmissor() {
        if (produto.getDocumento() == null) return null;
        if (produto.getDocumento().getEmissor() == null) return null;
        return produto.getDocumento().getEmissor().getNome();
    }

    public FluxoCaixa getFluxoCaixa() { return produto.getFluxoCaixa(); }

}
