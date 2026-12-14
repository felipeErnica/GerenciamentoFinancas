package com.santacarolina.areas.duplicatas.common;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.icons.FlatSearchIcon;
import com.santacarolina.dao.ContaDAO;
import com.santacarolina.enums.TipoPagamento;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.model.ContaBancaria;
import com.santacarolina.util.StringConversor;

import net.miginfocom.swing.MigLayout;

/**
 * FilterView
 */
public class FilterView implements PropertyChangeListener {

    private JTextField dataInicio;
    private JTextField dataFim;
    private JComboBox<TipoPagamento> tipoPagamentoField;
    private JComboBox<ContaBancaria> contaField;
    private JTextField emissorField;
    private JTextField totalTextField;

    public FilterView(JPanel filterPanel) throws FetchFailException {
        init(filterPanel);
    }

    private void init(JPanel filterPanel) throws FetchFailException {
        emissorField = new JTextField();
        emissorField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Pesquisar emissor...");
        emissorField.putClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY, "always");
        emissorField.putClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_ICON, new FlatSearchIcon());

        tipoPagamentoField = new JComboBox<>(TipoPagamento.values());
        tipoPagamentoField.setSelectedItem(null);
        AutoCompleteDecorator.decorate(tipoPagamentoField);
        tipoPagamentoField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Selecionar Tipo de pagamento...");

        contaField = new JComboBox<>();
        new ContaDAO().findAll().forEach(conta -> contaField.addItem(conta));
        contaField.setSelectedItem(null);
        AutoCompleteDecorator.decorate(contaField);
        contaField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Selecionar conta...");

        JLabel inicioLabel = new JLabel("Data Inicial:");
        dataInicio = new JTextField();
        dataInicio.putClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY, "always");
        inicioLabel.setLabelFor(dataInicio);

        JLabel fimLabel = new JLabel("Data Final:");
        dataFim = new JTextField();
        dataFim.putClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY, "always");
        fimLabel.setLabelFor(dataFim);

        JLabel totalLabel = new JLabel("Valor Total:");
        totalTextField = new JTextField();
        totalTextField.setEditable(false);
        totalLabel.setLabelFor(totalTextField);

        filterPanel.setLayout(new MigLayout("insets 10",
                "[grow 40, fill][grow 40, fill]10[][grow 20, fill]",
                "[][]"));

        filterPanel.add(emissorField, "span 2");
        filterPanel.add(inicioLabel);
        filterPanel.add(dataInicio, "wrap");
        filterPanel.add(tipoPagamentoField);
        filterPanel.add(contaField);
        filterPanel.add(fimLabel);
        filterPanel.add(dataFim, "wrap");
        filterPanel.add(totalLabel, "skip 2");
        filterPanel.add(totalTextField);
    }

    public JTextField getDataInicio() { return dataInicio; }
    public JTextField getDataFim() { return dataFim; }
    public JComboBox<TipoPagamento> getTipoPagamentoField() { return tipoPagamentoField; }
    public JComboBox<ContaBancaria> getContaField() { return contaField; }
    public JTextField getEmissorField() { return emissorField; }

    @Override 
    public void propertyChange(PropertyChangeEvent evt) { 
        switch (evt.getPropertyName()) { 
            case FilterModel.DATA_INICIO -> {
                LocalDate date = (LocalDate) evt.getNewValue();
                if (date == null) dataInicio.setText(null);
                else dataInicio.setText(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
            case FilterModel.DATA_FIM -> {
                LocalDate date = (LocalDate) evt.getNewValue();
                if (date == null) dataFim.setText(null);
                else dataFim.setText(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
            case FilterModel.EMISSOR -> emissorField.setText((String) evt.getNewValue());
            case FilterModel.TIPO_PAGAMENTO -> {
                TipoPagamento tipoPagamento = (TipoPagamento) evt.getNewValue();
                tipoPagamentoField.setSelectedItem(tipoPagamento);
            }
            case FilterModel.TOTAL -> {
                double totalValue = (double) evt.getNewValue();
                totalTextField.setText(StringConversor.getCurrency(totalValue));
            }
            case FilterModel.CONTA -> {
                ContaBancaria contaBancaria = (ContaBancaria) evt.getNewValue();
                contaField.setSelectedItem(contaBancaria);
            }
        }
    }

}
