package com.santacarolina.areas.bancario.contaBancaria.frmContaBancaria;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.icons.FlatFileChooserNewFolderIcon;
import com.santacarolina.model.Banco;
import com.santacarolina.ui.ActionSVGButton;
import com.santacarolina.ui.AddView;

import net.miginfocom.swing.MigLayout;

public class FormView implements PropertyChangeListener {

    private JDialog dialog;
    private JPanel centerPane;

    private JComboBox<Banco> bancoComboBox;
    private JTextField agenciaTextField;
    private JTextField numeroContaTextField;
    private JTextField apelidoContaTextField;
    private JTextField abreviacaoText;
    private JTextField caminhoExtratosField;
    private JButton caminhoExtratosButton;
    private JButton addBanco;
    private JButton addConta;

    public FormView(String dialogTitle, String buttonText) {
        AddView view = new AddView();
        dialog = view.getDialog();
        addConta = view.getAddButton();
        dialog.setTitle(dialogTitle);
        addConta.setText(buttonText);
        centerPane = view.getCenterPanel();
        initComponents();
    }

    private void initComponents() {
        bancoComboBox = new JComboBox<>();
        AutoCompleteDecorator.decorate(bancoComboBox);
        JLabel bancoLabel = new JLabel("Banco:");
        bancoLabel.setLabelFor(bancoComboBox);

        agenciaTextField = new JTextField();
        JLabel agenciaLabel = new JLabel("Agência:");
        agenciaTextField.putClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY, "always");
        agenciaLabel.setLabelFor(agenciaTextField);

        numeroContaTextField = new JTextField();
        JLabel numeroLabel = new JLabel("Número da Conta:");
        numeroContaTextField.putClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY, "always");
        numeroLabel.setLabelFor(numeroContaTextField);

        apelidoContaTextField = new JTextField();
        JLabel apelidoLabel = new JLabel("Apelido da Conta:");
        apelidoContaTextField.putClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY, "always");
        apelidoLabel.setLabelFor(apelidoContaTextField);

        caminhoExtratosButton = new JButton(new FlatFileChooserNewFolderIcon());
        caminhoExtratosField = new JTextField();
        JLabel caminhoLabel = new JLabel("Caminha da Pasta de Extratos:");
        caminhoExtratosField.putClientProperty("JTextField.trailingComponent", caminhoExtratosButton);
        caminhoLabel.setLabelFor(caminhoExtratosField);

        JLabel abreviacaoLabel = new JLabel("Abreviação da Conta:");
        abreviacaoText = new JTextField();
        abreviacaoText.putClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY, "always");
        abreviacaoLabel.setLabelFor(abreviacaoText);

        addBanco = new ActionSVGButton("Adicionar Novo Banco", new FlatSVGIcon("icon/add_icon.svg"));
        addBanco.setFocusable(false);

        centerPane.setLayout(new MigLayout("insets 20",
                "[right][grow 30, fill][grow 70, fill][]",
                "[][]20[][][]"
        ));

        centerPane.add(bancoLabel);
        centerPane.add(bancoComboBox, "span 2, wmax 400");
        centerPane.add(addBanco, "wrap");
        centerPane.add(caminhoLabel);
        centerPane.add(caminhoExtratosField, "span, wrap");
        centerPane.add(agenciaLabel);
        centerPane.add(agenciaTextField, "wrap");
        centerPane.add(numeroLabel);
        centerPane.add(numeroContaTextField, "wrap");
        centerPane.add(apelidoLabel);
        centerPane.add(apelidoContaTextField, "wrap");
        centerPane.add(abreviacaoLabel);
        centerPane.add(abreviacaoText);
    }

    public JDialog getDialog() { return dialog; }
    public JComboBox<Banco> getBancoComboBox() { return bancoComboBox; }
    public JTextField getAgenciaTextField() { return agenciaTextField; }
    public JTextField getNumeroContaTextField() { return numeroContaTextField; }
    public JTextField getApelidoContaTextField() { return apelidoContaTextField; }
    public JTextField getAbreviacaoText() { return abreviacaoText; }
    public JButton getAddConta() { return addConta; }
    public JButton getAddBanco() { return addBanco; }
    public JTextField getCaminhoExtratosField() { return caminhoExtratosField; }
    public JButton getCaminhoExtratosButton() { return caminhoExtratosButton; }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case FormModel.CAMINHO -> caminhoExtratosField.setText((String) evt.getNewValue());
            case FormModel.ABREVIACAO -> abreviacaoText.setText((String) evt.getNewValue());
            case FormModel.APELIDO -> apelidoContaTextField.setText((String) evt.getNewValue());
            case FormModel.BANCO -> {
                Banco banco = (Banco) evt.getNewValue();
                bancoComboBox.setSelectedItem(banco);
            }
            case FormModel.AGENCIA -> agenciaTextField.setText((String) evt.getNewValue());
            case FormModel.NUMERO -> numeroContaTextField.setText((String) evt.getNewValue());
        }
    }

}
