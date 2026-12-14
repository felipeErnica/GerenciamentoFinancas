package com.santacarolina.areas.bancario.pix.frmPix;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.santacarolina.enums.TipoPix;
import com.santacarolina.model.Contato;
import com.santacarolina.model.DadoBancario;
import com.santacarolina.ui.AddView;
import com.santacarolina.util.AppIcon;

import net.miginfocom.swing.MigLayout;

public class FormView implements PropertyChangeListener {

    private JButton addButton;
    private JDialog dialog;
    private JPanel centerPanel;

    private JLabel contatoLabel;
    private JComboBox<Contato> contatoComboBox;
    private JCheckBox contaCheckBox;
    private JLabel contaLabel;
    private JComboBox<DadoBancario> contaComboBox;
    private JLabel bancoLabel;
    private JTextField bancoTextField;
    private JLabel tipoChaveLabel;
    private JComboBox<TipoPix> tipoPixComboBox;
    private JLabel chaveLabel;
    private JTextField chaveTextField;
    private JButton addDadoBancarioButton;

    public FormView(String dialogTitle, String buttonText) {
        AddView addView = new AddView();
        dialog = addView.getDialog();
        addButton = addView.getAddButton();
        dialog.setTitle(dialogTitle);
        addButton.setText(buttonText);
        centerPanel = addView.getCenterPanel();
        initComponents();
    }

    private void initComponents() {
        dialog.setIconImage(AppIcon.paintIcon(new FlatSVGIcon("icon/pix_menu_icon.svg")).getImage());

        contatoLabel = new JLabel("Nome do Contato:");
        contatoComboBox = new JComboBox<>();
        AutoCompleteDecorator.decorate(contatoComboBox);
        contatoLabel.setLabelFor(contatoComboBox);

        contaCheckBox = new JCheckBox("Adicionar a Conta Báncaria");
        contaCheckBox.setSelected(true);

        contaLabel = new JLabel("Conta Bancária:");
        contaComboBox = new JComboBox<>();
        contaLabel.setLabelFor(contaComboBox);
        contaComboBox.setEnabled(false);
        AutoCompleteDecorator.decorate(contaComboBox);

        tipoChaveLabel = new JLabel("Tipo de Chave:");
        tipoPixComboBox = new JComboBox<>();
        tipoChaveLabel.setLabelFor(tipoPixComboBox);
        tipoPixComboBox.setEnabled(false);
        AutoCompleteDecorator.decorate(tipoPixComboBox);

        chaveLabel = new JLabel("Chave Pix:");
        chaveTextField = new JTextField();
        chaveTextField.setEnabled(false);
        chaveLabel.setLabelFor(chaveTextField);

        bancoLabel = new JLabel("Banco:");
        bancoTextField = new JTextField();
        bancoTextField.setEnabled(false);
        bancoLabel.setLabelFor(bancoTextField);

        addDadoBancarioButton = new JButton("Nova Conta Bancária");
        addDadoBancarioButton.setFocusable(false);

        centerPanel.setLayout(new MigLayout("insets 20",
                "[right][fill, grow][grow]",
                "[]30[][]30[][][]"));

        centerPanel.add(contatoLabel);
        centerPanel.add(contatoComboBox, "span, wrap");
        centerPanel.add(contaCheckBox, "wrap,skip");
        centerPanel.add(contaLabel);
        centerPanel.add(contaComboBox);
        centerPanel.add(addDadoBancarioButton, "wrap");
        centerPanel.add(tipoChaveLabel);
        centerPanel.add(tipoPixComboBox,"wrap");
        centerPanel.add(chaveLabel);
        centerPanel.add(chaveTextField, "wrap");
        centerPanel.add(bancoLabel);
        centerPanel.add(bancoTextField);
    }

    public JButton getAddDadoBancarioButton() { return addDadoBancarioButton; }
    public JDialog getDialog() { return dialog; }
    public JComboBox<Contato> getContatoComboBox() { return contatoComboBox; }
    public JComboBox<DadoBancario> getContaComboBox() { return contaComboBox; }
    public JTextField getBancoTextField() { return bancoTextField; }
    public JComboBox<TipoPix> getTipoPixComboBox() { return tipoPixComboBox; }
    public JTextField getChaveTextField() { return chaveTextField; }
    public JButton getAddButton() { return addButton; }
    public JCheckBox getContaCheckBox() { return contaCheckBox; }

    @SuppressWarnings("unchecked")
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case FormModel.CONTATO -> contatoComboBox.setSelectedItem(evt.getNewValue());
            case FormModel.CONTA_ENABLED -> contaComboBox.setEnabled((Boolean) evt.getNewValue());
            case FormModel.CONTA_CHECKBOX -> contaCheckBox.setSelected((Boolean) evt.getNewValue());
            case FormModel.CONTA -> contaComboBox.setSelectedItem(evt.getNewValue());
            case FormModel.PIX_ENABLED -> {
                Boolean pixEnabled = (Boolean) evt.getNewValue();
                chaveTextField.setEnabled(pixEnabled);
                tipoPixComboBox.setEnabled(pixEnabled);
            }
            case FormModel.TIPO_PIX -> tipoPixComboBox.setSelectedItem(evt.getNewValue());
            case FormModel.CHAVE_INVALID -> {
                Boolean chaveInvalid = (Boolean) evt.getNewValue();
                if (chaveInvalid) chaveTextField.putClientProperty(FlatClientProperties.OUTLINE,"error");
                else chaveTextField.putClientProperty(FlatClientProperties.OUTLINE, null);
            }
            case FormModel.CONTA_LIST -> {
                List<DadoBancario> list = (List<DadoBancario>) evt.getNewValue();
                if (list == null) break;
                list.forEach(dado -> contaComboBox.addItem(dado));
            }
            case FormModel.CHAVE -> {
                System.out.println((String) evt.getNewValue());
                chaveTextField.setText((String) evt.getNewValue());
            }
            case FormModel.BANCO -> bancoTextField.setText((String) evt.getNewValue());
        }
    }

}
