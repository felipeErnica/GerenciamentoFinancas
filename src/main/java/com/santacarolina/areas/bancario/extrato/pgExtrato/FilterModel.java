package com.santacarolina.areas.bancario.extrato.pgExtrato;

import java.beans.PropertyChangeListener;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.santacarolina.interfaces.ViewUpdater;
import com.santacarolina.model.Extrato;
import com.santacarolina.util.PropertyFirer;
import com.santacarolina.util.StringConversor;

/**
 * FilterModel
 */
public class FilterModel implements ViewUpdater {

    public static final String DATA_FIM = "dataFim";
    public static final String DATA_INICIO = "dataInicio";

    private static LocalDate dataInicio;
    private static LocalDate dataFim;

    private PropertyFirer pf;
    private List<Extrato> filteredList;
    private ExtratoTableModel tableModel;

    public FilterModel(ExtratoTableModel tableModel) {
        this.tableModel = tableModel;
        filteredList = new ArrayList<>(tableModel.getList());
        pf = new PropertyFirer(this);
        setData();
    }

    public void setData() {
        filteredList = new ArrayList<>(tableModel.getList());
        if (!filteredList.isEmpty()) {
            if (dataInicio == null) dataInicio = filteredList.getLast().getDataTransacao();
            if (dataFim == null) dataFim = filteredList.getFirst().getDataTransacao();
        } 
        fireInitialChanges();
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
        if (dataInicio != null) filterInicio();
        if (dataFim != null) filterFim();
        tableModel.getBaseModel().setList(filteredList);
    }

    private void filterInicio() {
        filteredList = filteredList.stream()
            .filter(extrato -> extrato.getDataTransacao() != null)
            .filter(extrato -> extrato.getDataTransacao().isAfter(dataInicio.minusDays(1)))
            .collect(Collectors.toList());
    }

    private void filterFim() {
        filteredList = filteredList.stream()
            .filter(extrato -> extrato.getDataTransacao() != null)
            .filter(extrato -> extrato.getDataTransacao().isBefore(dataFim.plusDays(1)))
            .collect(Collectors.toList());
    }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) { pf.addPropertyChangeListener(listener); }

    @Override
    public void fireInitialChanges() {
        pf.firePropertyChange(DATA_FIM, dataFim);
        pf.firePropertyChange(DATA_INICIO, dataInicio);
    }

}
