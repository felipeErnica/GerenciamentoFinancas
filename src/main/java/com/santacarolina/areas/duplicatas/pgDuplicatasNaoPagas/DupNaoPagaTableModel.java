package com.santacarolina.areas.duplicatas.pgDuplicatasNaoPagas;

import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.util.List;

import com.santacarolina.dao.DuplicataDAO;
import com.santacarolina.exceptions.SaveFailException;
import com.santacarolina.interfaces.CustomTableModel;
import com.santacarolina.interfaces.ViewUpdater;
import com.santacarolina.model.Duplicata;
import com.santacarolina.ui.CustomTableModelImpl;
import com.santacarolina.util.CustomErrorThrower;
import com.santacarolina.util.PropertyFirer;

public class DupNaoPagaTableModel implements CustomTableModel<Duplicata>, ViewUpdater {

    public final static String TABLE = "table";
    public final static String TOTAL = "total";

    private CustomTableModelImpl<Duplicata> baseModel;
    private List<Duplicata> list;
    private FilterModel filterModel;
    private PropertyFirer pf;

    private String[] columnNames = {
        "Agendado",
        "Nº da Parcela",
        "Data de Vencimento",
        "Forma de Pagamento",
        "Conta Bancária",
        "Fornecedor",
        "Valor",
    };

    public DupNaoPagaTableModel(List<Duplicata> duplicataList) {
        pf = new PropertyFirer(this);
        this.list = duplicataList;
        this.baseModel = new CustomTableModelImpl<>(this, duplicataList);
        filterModel = new FilterModel(this);
    }

    public CustomTableModelImpl<Duplicata> getBaseModel() { return baseModel; }

    @Override
    public int getRowCount() { return baseModel.getRowCount(); }

    @Override
    public int getColumnCount() { return columnNames.length; }

    public void setList(List<Duplicata> list) {
        this.list = list;
        baseModel.setList(list);
        filterModel.setFilters();
        pf.firePropertyChange(TOTAL, getTotalValue());
    }

    @Override
    public String getColumnName(int column) { return columnNames[column]; }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) { 
        if (columnIndex == 0) return true;
        return false; 
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Duplicata d = getObject(rowIndex);
        return switch (columnIndex) {
            case 0 -> d.isAgendada();
            case 1 -> d.getNumDup();
            case 2 -> d.getDataVencimento();
            case 3 -> d.getTipoPagamento() != null ? d.getTipoPagamento().toString() : "";
            case 4 -> {
                if (d.getDocumento() == null) yield null;
                if (d.getDocumento().getPasta() == null) yield null;
                if (d.getDocumento().getPasta().getConta() == null) yield null;
                yield d.getDocumento().getPasta().getConta().getAbreviacaoConta();
            }
            case 5 -> {
                if (d.getDocumento() == null) yield null;
                if (d.getDocumento().getEmissor() == null) yield null;
                yield d.getDocumento().getEmissor().getNome();
            }
            case 6 -> d.getValor();
            default -> throw new IllegalStateException("Unexpected value: " + columnIndex);
        };
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        Duplicata d = getObject(rowIndex);
        if (columnIndex == 0) {
            d.setAgendada((boolean) aValue);
            try {
                new DuplicataDAO().save(d);
            } catch (SaveFailException e) {
                CustomErrorThrower.throwError(e);
            }
        }
    }

    @Override
    public Duplicata getObject(int rowIndex) { return baseModel.getObject(rowIndex); }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 0 -> Boolean.class;
            case 1 -> Integer.class;
            case 2 -> LocalDate.class;
            case 3,4,5 -> String.class;
            case 6 -> Double.class;
            default -> throw new IllegalStateException("Unexpected value: " + columnIndex);
        };
    }

    public List<Duplicata> getList() { return list; }
    public FilterModel getFilterModel() { return filterModel; }

    public double getTotalValue() {
        double totalValue = list.stream()
            .mapToDouble(dup -> dup.getValor())
            .sum();
        return totalValue;
    }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pf.addPropertyChangeListener(listener);
    }

    @Override
    public void fireInitialChanges() {
        pf.firePropertyChange(TOTAL, getTotalValue());
    }

}
