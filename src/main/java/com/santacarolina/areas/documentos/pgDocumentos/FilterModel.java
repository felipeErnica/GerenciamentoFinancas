package com.santacarolina.areas.documentos.pgDocumentos;

import java.beans.PropertyChangeListener;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.santacarolina.enums.TipoDoc;
import com.santacarolina.interfaces.ViewUpdater;
import com.santacarolina.model.DocumentoFiscal;
import com.santacarolina.model.PastaContabil;
import com.santacarolina.util.PropertyFirer;
import com.santacarolina.util.StringConversor;

/**
 * FilterModel
 */
public class FilterModel implements ViewUpdater {

    public static final String TOTAL = "total";
    public static final String DATA_FIM = "dataFim";
    public static final String DATA_INICIO = "dataInicio";
    public static final String EMISSOR = "emissor";
    public static final String NUM_DOC = "numDoc";
    public static final String PASTA = "pastaContabil";
    public static final String TIPO_DOC = "tipoDoc";

    private static String emissor;
    private static String numDoc;
    private static PastaContabil pastaContabil;
    private static TipoDoc tipoDoc;
    private static LocalDate dataFim;
    private static LocalDate dataInicio;
    private double totalValue;

    private List<DocumentoFiscal> filteredList;
    private DocTableModel tableModel;
    private PropertyFirer pf;

    public FilterModel(DocTableModel tableModel) {
        this.tableModel = tableModel;
        filteredList = new ArrayList<>(tableModel.getList());
        if (!filteredList.isEmpty()) {
            if (dataInicio == null) dataInicio = filteredList.getLast().getDataEmissao();
            if (dataFim == null) dataFim = filteredList.getFirst().getDataEmissao();
        }
        pf = new PropertyFirer(this);
    }

    public void setEmissor(String emissor) {
        FilterModel.emissor = emissor;
        setFilters();
    }

    public void setNumDoc(String numDoc) {
        FilterModel.numDoc = numDoc;
        setFilters();
    }

    public void setPastaContabil(PastaContabil pastaContabil) {
        FilterModel.pastaContabil = pastaContabil;
        setFilters();
    }

    public void setTipoDoc(TipoDoc tipoDoc) {
        FilterModel.tipoDoc = tipoDoc;
        setFilters();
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

    public void setDataInicio(String dataInicio) {
        try {
            FilterModel.dataInicio = StringConversor.transformDate(dataInicio);
        } catch (DateTimeException e) {
            FilterModel.dataInicio = null;
        }
        setFilters();
        pf.firePropertyChange(DATA_INICIO, FilterModel.dataInicio)
        ;
    }

    public void setFilters() {
        filteredList = new ArrayList<>(tableModel.getList());
        if (pastaContabil != null) filterPasta();
        if (tipoDoc != null) filterTipo();
        if (!StringUtils.isBlank(emissor)) filterEmissor();
        if (!StringUtils.isBlank(numDoc)) filterNumDoc();
        if (dataInicio != null) filterInicio();
        if (dataFim != null) filterFim();
        tableModel.getBaseModel().setList(filteredList);
        totalValue = filteredList.stream()
            .mapToDouble(doc -> doc.getValor())
            .sum();
        pf.firePropertyChange(TOTAL, totalValue);
    }

    private void filterPasta() {
        filteredList = filteredList.stream()
            .filter(doc -> doc.getPasta() != null)
            .filter(doc -> doc.getPasta().getId() == pastaContabil.getId())
            .collect(Collectors.toList());
    }

    private void filterTipo() {
        filteredList = filteredList.stream()
            .filter(doc -> doc.getTipoDoc() == tipoDoc)
            .collect(Collectors.toList());
    }

    private void filterEmissor() {
        filteredList = filteredList.stream()
            .filter(doc -> doc.getEmissor() != null)
            .filter(doc -> !StringUtils.isBlank(doc.getEmissor().getNome()))
            .filter(doc -> doc.getEmissor().getNome().contains(emissor.toUpperCase()))
            .collect(Collectors.toList());
    }

    private void filterNumDoc() {
        filteredList = filteredList.stream()
            .filter(doc -> doc.getNumDoc() != null)
            .filter(doc -> doc.getNumDoc().toString().contains(numDoc))
            .collect(Collectors.toList());
    }

    private void filterInicio() {
        filteredList = filteredList.stream()
            .filter(doc -> doc.getDataEmissao() != null)
            .filter(doc -> doc.getDataEmissao().isAfter(dataInicio.minusDays(1)))
            .collect(Collectors.toList());
    }

    private void filterFim() {
        filteredList = filteredList.stream()
            .filter(doc -> doc.getDataEmissao() != null)
            .filter(doc -> doc.getDataEmissao().isBefore(dataFim.plusDays(1)))
            .collect(Collectors.toList());
    }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) { pf.addPropertyChangeListener(listener); }

    @Override
    public void fireInitialChanges() {
        pf.firePropertyChange(DATA_FIM, dataFim);
        pf.firePropertyChange(DATA_INICIO, dataInicio);
        pf.firePropertyChange(EMISSOR, emissor);
        pf.firePropertyChange(NUM_DOC, numDoc);
        pf.firePropertyChange(TIPO_DOC, tipoDoc);
        pf.firePropertyChange(PASTA, pastaContabil);
        setFilters();
    }

}
