package com.santacarolina.areas.bancario.conciliacao.frmManageConciliados;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;
import org.jdesktop.swingx.combobox.EnumComboBoxModel;

import com.formdev.flatlaf.FlatClientProperties;
import com.santacarolina.enums.TipoMovimento;
import com.santacarolina.model.PastaContabil;

import net.miginfocom.swing.MigLayout;

/**
 * FilterView
 */
public class FilterView implements PropertyChangeListener {

    private JTextField dataInicio;
    private JTextField dataFim;
    private JComboBox<PastaContabil> pastaContabil;
    private JTextField emissor;
    private JComboBox<TipoMovimento> tipoMovimento;

    public FilterView(JPanel filterPanel) { init(filterPanel); }

    @SuppressWarnings("unchecked")
    private void init(JPanel filterPanel) {
        
        JLabel dataInicioLabel = new JLabel("Data Inicial:");
        dataInicio = new JTextField();
        dataInicio.putClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY, "always");
        dataInicioLabel.setLabelFor(dataInicio);
        
        JLabel dataFimLabel = new JLabel("Data Final:");
        dataFim = new JTextField();
        dataFim.putClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY, "always");
        dataFimLabel.setLabelFor(dataFim);

        pastaContabil = new JComboBox<>();
        AutoCompleteDecorator.decorate(pastaContabil);
        pastaContabil.putClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY, "always");
        pastaContabil.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Selecionar pasta...");

        emissor = new JTextField();
        emissor.putClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY, "always");
        emissor.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Pesquisar emissor...");

        tipoMovimento = new JComboBox<>(new EnumComboBoxModel<>(TipoMovimento.class));
        AutoCompleteDecorator.decorate(tipoMovimento);
        tipoMovimento.putClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY, "always");
        tipoMovimento.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Selecionar tipo de movimento...");

        filterPanel.setLayout(new MigLayout("",
            "[grow, fill]10[grow, fill]10[][grow, fill]",
            "[]15[]"));

        filterPanel.add(tipoMovimento);
        filterPanel.add(pastaContabil);
        filterPanel.add(dataInicioLabel);
        filterPanel.add(dataInicio, "wrap");
        filterPanel.add(emissor, "span 2, grow");
        filterPanel.add(dataFimLabel);
        filterPanel.add(dataFim);
    }

    public JTextField getDataInicio() { return dataInicio; }
    public JTextField getDataFim() { return dataFim; }
    public JComboBox<PastaContabil> getPastaContabil() { return pastaContabil; }
    public JTextField getEmissor() { return emissor; }
    public JComboBox<TipoMovimento> getTipoMovimento() { return tipoMovimento; }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case FilterModel.DATA_INICIO-> {
                LocalDate localDate = (LocalDate) evt.getNewValue();
                if (localDate == null) return;
                dataInicio.setText(localDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
            case FilterModel.DATA_FIM -> {
                LocalDate localDate = (LocalDate) evt.getNewValue();
                if (localDate == null) return;
                dataFim.setText(localDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        }
    }

}   
