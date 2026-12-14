package com.santacarolina.areas.pgProdutos;

import java.beans.PropertyChangeListener;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.santacarolina.interfaces.ViewUpdater;
import com.santacarolina.model.PastaContabil;
import com.santacarolina.model.Produto;
import com.santacarolina.util.PropertyFirer;
import com.santacarolina.util.StringConversor;

/**
 * FilterModel
 */
public class FilterModel implements ViewUpdater {

    public static final String TOTAL = "total";
    public static final String DATA_INICIO = "dataInicio";
    public static final String DATA_FIM = "dataFim";
    public static final String EMISSOR = "emissor";
    public static final String DESCRICAO = "descricao";
    public static final String TIPO = "tipoMercadoria";
    public static final String PASTA = "pastaContabil";

    private static String emissor;
    private static String descricao;
    private static String tipoMercadoria;
    private static PastaContabil pastaContabil;
    private static LocalDate dataInicio;
    private static LocalDate dataFim;
    private double totalValue;

    private PropertyFirer pf;
    private ProdTableModel tableModel;
    private List<Produto> filteredList;

    public FilterModel(ProdTableModel tableModel) {
        this.tableModel = tableModel;
        pf = new PropertyFirer(this);
        filteredList = new ArrayList<>(tableModel.getList());
    }

    public void setEmissor(String emissor) {
        FilterModel.emissor = emissor;
        setFilters();
    }

    public void setDescricao(String descricao) {
        FilterModel.descricao = descricao;
        setFilters();
    }

    public void setTipoMercadoria(String tipoMercadoria) {
        FilterModel.tipoMercadoria = tipoMercadoria;
        setFilters();
    }

    public void setPastaContabil(PastaContabil pastaContabil) {
        FilterModel.pastaContabil = pastaContabil;
        setFilters();
    }

    public void setDataInicio(String dataInicio) {
        try {
            FilterModel.dataInicio = StringConversor.transformDate(dataInicio);
        } catch (DateTimeException e) {
            FilterModel.dataInicio = null;
        }
        setFilters();
        pf.firePropertyChange(DATA_INICIO, FilterModel.dataInicio);
    }

    public void setDataFim(String dataFim) {
        try {
            FilterModel.dataFim = StringConversor.transformDate(dataFim);
        } catch (DateTimeException e) {
            FilterModel.dataFim = null;
        }
        setFilters();
        pf.firePropertyChange(DATA_FIM, FilterModel.dataFim);
    }

    public void setFilters() {
        filteredList = new ArrayList<>(tableModel.getList());
        if (!StringUtils.isBlank(emissor)) filterEmissor();
        if (!StringUtils.isBlank(tipoMercadoria)) filterTipo();
        if (!StringUtils.isBlank(descricao)) filterDescricao();
        if (dataInicio != null) filterInicio();
        if (dataFim != null) filterFim();
        if (pastaContabil != null) filterPasta();
        tableModel.getBaseModel().setList(filteredList);
        totalValue = filteredList.stream()
            .mapToDouble(prod -> prod.getValorTotal())
            .sum();
        pf.firePropertyChange(TOTAL, totalValue);
    }

    private void filterEmissor() {
        filteredList = filteredList.stream()
            .filter(prod -> prod.getDocumento() != null)
            .filter(prod -> prod.getDocumento().getEmissor() != null)
            .filter(prod -> !StringUtils.isBlank(prod.getDocumento().getEmissor().getNome()))
            .filter(prod -> prod.getDocumento().getEmissor().getNome().contains(emissor.toUpperCase()))
            .collect(Collectors.toList());
    }

    private void filterTipo() {
        filteredList = filteredList.stream()
            .filter(prod -> prod.getClassificacao() != null)
            .filter(prod -> !StringUtils.isBlank(prod.getClassificacao().getNomeClassificacao()))
            .filter(prod -> prod.getClassificacao().getNomeClassificacao().contains(tipoMercadoria.toUpperCase()))
            .collect(Collectors.toList());
    }

    private void filterDescricao() {
        filteredList = filteredList.stream()
            .filter(prod -> !StringUtils.isBlank(prod.getDescricao()))
            .filter(prod -> prod.getDescricao().contains(descricao.toUpperCase()))
            .collect(Collectors.toList());
    }

    private void filterInicio() {
        filteredList = filteredList.stream()
            .filter(prod -> prod.getDocumento() != null)
            .filter(prod -> prod.getDocumento().getDataEmissao() != null)
            .filter(prod -> prod.getDocumento().getDataEmissao().isAfter(dataInicio.minusDays(1)))
            .collect(Collectors.toList());
    }

    private void filterFim() {
        filteredList = filteredList.stream()
            .filter(prod -> prod.getDocumento() != null)
            .filter(prod -> prod.getDocumento().getDataEmissao() != null)
            .filter(prod -> prod.getDocumento().getDataEmissao().isBefore(dataFim.plusDays(1)))
            .collect(Collectors.toList());
    }

    private void filterPasta() {
        filteredList = filteredList.stream()
            .filter(prod -> prod.getDocumento() != null)
            .filter(prod -> prod.getDocumento().getPasta() != null)
            .filter(prod -> prod.getDocumento().getPasta().getId() == pastaContabil.getId())
            .collect(Collectors.toList());
    }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) { pf.addPropertyChangeListener(listener); }

    @Override
    public void fireInitialChanges() {
        pf.firePropertyChange(DATA_FIM, dataFim);
        pf.firePropertyChange(DATA_INICIO, dataInicio);
        pf.firePropertyChange(EMISSOR, emissor);
        pf.firePropertyChange(TIPO, tipoMercadoria);
        pf.firePropertyChange(DESCRICAO, descricao);
        pf.firePropertyChange(PASTA, pastaContabil);
        setFilters();
    }
    
}
