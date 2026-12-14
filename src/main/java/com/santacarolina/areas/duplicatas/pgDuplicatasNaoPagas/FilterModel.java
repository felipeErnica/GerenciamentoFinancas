package com.santacarolina.areas.duplicatas.pgDuplicatasNaoPagas;

import java.beans.PropertyChangeListener;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.santacarolina.enums.TipoPagamento;
import com.santacarolina.interfaces.ViewUpdater;
import com.santacarolina.model.ContaBancaria;
import com.santacarolina.model.Duplicata;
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
    public static final String TIPO_PAGAMENTO = "tipoPagamento";
    public static final String CONTA = "contaBancaria";

    private static String emissor; 
    private static TipoPagamento tipoPagamento;
    private static ContaBancaria contaBancaria;
    private static LocalDate dataInicio;
    private static LocalDate dataFim;
    private double totalValue;

    private PropertyFirer pf;
    private List<Duplicata> filteredList;
    private DupNaoPagaTableModel tableModel;
    private boolean isUpdating;

    public FilterModel(DupNaoPagaTableModel tableModel) {
        this.tableModel = tableModel;
        filteredList = new ArrayList<>(tableModel.getList());

        if (filteredList.isEmpty()) {
            dataInicio = null;
            dataFim = null;
        } else if (filteredList.getFirst().isPaga()) {
            dataInicio = filteredList.getLast().getDataVencimento();
            dataFim = filteredList.getFirst().getDataVencimento();
        } else {
            dataInicio = filteredList.getFirst().getDataVencimento();
            dataFim = filteredList.getLast().getDataVencimento();
        }
        pf = new PropertyFirer(this);
    }

    public void setEmissor(String emissor) {
        FilterModel.emissor = emissor;
        setFilters();
    }

    public void setTipoPagamento(TipoPagamento tipoPagamento) {
        FilterModel.tipoPagamento = tipoPagamento;
        setFilters();
    }

    public void setContaBancaria(ContaBancaria contaBancaria) {
        FilterModel.contaBancaria = contaBancaria;
        setFilters();
    }

    public void setDataInicio(String dataInicio) {
        if (isUpdating) return;
        try {
            FilterModel.dataInicio = StringConversor.transformDate(dataInicio);
        } catch (DateTimeException e) {
            FilterModel.dataInicio = null;
        }
        isUpdating = true;
        setFilters();
        pf.firePropertyChange(DATA_INICIO, FilterModel.dataInicio);
        isUpdating = false;
    }

    public void setDataFim(String dataFim) {
        if (isUpdating) return;
        try {
            FilterModel.dataFim = StringConversor.transformDate(dataFim);
        } catch (DateTimeException e) {
            FilterModel.dataFim = null;
        }
        isUpdating = true;
        setFilters();
        pf.firePropertyChange(DATA_FIM, FilterModel.dataFim);
        isUpdating = false;
    }

    public void setFilters() {
        filteredList = new ArrayList<>(tableModel.getList()); 
        if (!StringUtils.isBlank(emissor)) filterEmissor();
        if (tipoPagamento != null) filterTipo();
        if (contaBancaria != null) filterConta();
        if (dataInicio != null) filterInicio();
        if (dataFim != null) filterFim();
        tableModel.getBaseModel().setList(filteredList);
        totalValue = filteredList.stream()
            .mapToDouble(dup -> dup.getValor())
            .sum();
        pf.firePropertyChange(TOTAL, totalValue);
    }

    private void filterEmissor() {
        filteredList = filteredList.stream()
            .filter(dup -> dup.getDocumento() != null)
            .filter(dup -> dup.getDocumento().getEmissor() != null)
            .filter(dup -> !StringUtils.isBlank(dup.getDocumento().getEmissor().getNome()))
            .filter(dup -> dup.getDocumento().getEmissor().getNome().contains(emissor.toUpperCase()))
            .collect(Collectors.toList());
    }

    private void filterTipo() {
        filteredList = filteredList.stream()
            .filter(dup -> dup.getTipoPagamento() != null)
            .filter(dup -> dup.getTipoPagamento() == tipoPagamento)
            .collect(Collectors.toList());
    }

    private void filterConta() {
        filteredList = filteredList.stream()
            .filter(dup -> dup.getDocumento() != null)
            .filter(dup -> dup.getDocumento().getPasta() != null)
            .filter(dup -> dup.getDocumento().getPasta().getConta() != null)
            .filter(dup -> dup.getDocumento().getPasta().getConta().getId() == contaBancaria.getId())
            .collect(Collectors.toList());
    }

    private void filterInicio() {
        filteredList = filteredList.stream()
            .filter(dup -> dup.getDataVencimento() != null)
            .filter(dup -> dup.getDataVencimento().isAfter(dataInicio.minusDays(1)))
            .collect(Collectors.toList());
    }

    private void filterFim() {
        filteredList = filteredList.stream()
            .filter(dup -> dup.getDataVencimento() != null)
            .filter(dup -> dup.getDataVencimento().isBefore(dataFim.plusDays(1)))
            .collect(Collectors.toList());
    }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) { pf.addPropertyChangeListener(listener); }

    @Override
    public void fireInitialChanges() {
        pf.firePropertyChange(DATA_FIM, dataFim);
        pf.firePropertyChange(DATA_INICIO, dataInicio);
        pf.firePropertyChange(EMISSOR, emissor);
        pf.firePropertyChange(CONTA, contaBancaria);
        pf.firePropertyChange(TIPO_PAGAMENTO, tipoPagamento);
        setFilters();
    }

}
