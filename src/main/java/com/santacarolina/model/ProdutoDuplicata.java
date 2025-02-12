package com.santacarolina.model;

import com.santacarolina.enums.FluxoCaixa;

/**
 * ProdutoDuplicata
 */
public class ProdutoDuplicata {

    private Produto produto;
    private Duplicata duplicata;

    public ProdutoDuplicata(Produto produto, Duplicata duplicata) {
        this.produto = produto;
        this.duplicata = duplicata;
    }

    public ProdutoDuplicata() { }

    public Produto getProduto() { return produto; }
    public Duplicata getDuplicata() { return duplicata; }

    public String getNomePasta() {
        if (duplicata.getDocumento() == null) return null;
        if (duplicata.getDocumento().getPasta() == null) return null;
        return duplicata.getDocumento().getPasta().getNome();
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
