package com.santacarolina.areas.pgProdutos;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.TableColumnModel;

import com.santacarolina.areas.mainFrame.common.MainPaneView;
import com.santacarolina.areas.mainFrame.common.MainPaneViewImpl;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.util.StringConversor;

public class ProdView implements MainPaneView, PropertyChangeListener {

    private MainPaneViewImpl baseView;
    private FilterView filterView;
    private JTextField totalTextField;

    public ProdView() throws FetchFailException { 
        this.baseView = new MainPaneViewImpl(this); 
        filterView = new FilterView(baseView.getFilterPanel());
    }

    @Override
    public JPanel getPane() { return baseView.getPane(); }

    @Override
    public JTable getTable() { return baseView.getTable(); }

    @Override
    public MainPaneViewImpl getBaseView() { return baseView; }

    @Override
    public JScrollPane getScrollPane() { return baseView.getScrollPane(); }

    public FilterView getFilterView() { return filterView; }

    @Override
    public void formatColumns() {
        int tableWidth = (getScrollPane().getWidth())/20;
        TableColumnModel columnModel = getTable().getColumnModel();

        columnModel.getColumn(0).setPreferredWidth(tableWidth*2);
        columnModel.getColumn(1).setPreferredWidth(tableWidth*2);
        columnModel.getColumn(2).setPreferredWidth(tableWidth*5);
        columnModel.getColumn(3).setPreferredWidth(tableWidth*4);
        columnModel.getColumn(4).setPreferredWidth(tableWidth*5);
        columnModel.getColumn(5).setPreferredWidth(tableWidth);
        columnModel.getColumn(6).setPreferredWidth(tableWidth*2);
        columnModel.getColumn(7).setPreferredWidth(tableWidth*2);
        columnModel.getColumn(8).setPreferredWidth(tableWidth + 50);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getPropertyName().equals(ProdTableModel.TOTAL)) {
            double totalValue = (double) evt.getNewValue();
            totalTextField.setText(StringConversor.getCurrency(totalValue));
        }
    }

}
