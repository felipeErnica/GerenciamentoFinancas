package com.santacarolina.enums;

public enum FluxoCaixa {
    DESPESA (0, "DESPESA"),
    RECEITA (1, "RECEITA"),
    VENDA_PATRIMONIO (2, "VENDA DE PATRIMÔNIO"),
    DISTRIBUICAO_LUCRO (3, "DISTRIBUIÇÃO DE LUCROS");

    private final int fluxoCaixa;
    private final String nome;

    FluxoCaixa(int fluxoCaixa, String nome) { 
        this.fluxoCaixa = fluxoCaixa; 
        this.nome = nome;
    }

    public int getValue() { return fluxoCaixa; }
    public String getNome() { return nome; }

    public String print() { return nome; }

    @Override
    public String toString() { return (fluxoCaixa + 1) + " - " + nome; }

}
