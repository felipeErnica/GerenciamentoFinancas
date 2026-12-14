package com.santacarolina.areas.documentos.frmDoc.docPanel;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;
import org.jdesktop.swingx.combobox.EnumComboBoxModel;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.santacarolina.enums.FluxoCaixa;
import com.santacarolina.enums.TipoDoc;
import com.santacarolina.model.Contato;
import com.santacarolina.model.PastaContabil;
import com.santacarolina.ui.ActionSVGButton;
import com.santacarolina.util.FowardKeysUpdater;

import net.miginfocom.swing.MigLayout;

public class DocView implements PropertyChangeListener {

    private JPanel mainPanel;
    private JButton addNewContactButton;

    private JComboBox<Contato> senderComboBox;
    private JComboBox<PastaContabil> userFolderComboBox;
    private JComboBox<TipoDoc> docTypeComboBox;
    private JComboBox<FluxoCaixa> fluxoComboBox;

    private JTextField emissionDate;
    private JTextField docValue;
    private JTextField docPath;
    private JTextField docNumber;

    public DocView() { initComponents(); }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        JLabel senderLabel = new JLabel("Emissor:");
        senderLabel.setLabelFor(senderComboBox);

        senderComboBox = new JComboBox<>();
        senderComboBox.putClientProperty("JTextField.selectAllOnFocusPolicy", "always");
        AutoCompleteDecorator.decorate(senderComboBox);

        addNewContactButton = new ActionSVGButton("Adicionar Contato",new FlatSVGIcon("icon/contato_add_icon.svg"));
        addNewContactButton.setFocusable(false);

        JLabel docPathLabel = new JLabel("Caminho do Arquivo:");
        docPath = new JTextField();
        docPath.putClientProperty("JTextField.selectAllOnFocusPolicy", "always");
        docPathLabel.setLabelFor(docPath);

        JLabel fluxoLabel = new JLabel("Fluxo de Caixa:");
        fluxoComboBox = new JComboBox<>(new EnumComboBoxModel<>(FluxoCaixa.class));
        fluxoComboBox.putClientProperty("JTextField.selectAllOnFocusPolicy", "always");
        AutoCompleteDecorator.decorate(fluxoComboBox);
        fluxoLabel.setLabelFor(fluxoComboBox);

        JLabel docNumberLabel = new JLabel("Número do Documento:");
        docNumber = new JTextField();
        docNumber.putClientProperty("JTextField.selectAllOnFocusPolicy", "always");
        docNumberLabel.setLabelFor(docNumber);

        JLabel docTypeLabel = new JLabel("Tipo de Documento:");
        docTypeComboBox = new JComboBox<>(new EnumComboBoxModel<TipoDoc>(TipoDoc.class));
        docTypeComboBox.putClientProperty("JTextField.selectAllOnFocusPolicy", "always");
        AutoCompleteDecorator.decorate(docTypeComboBox);
        docTypeLabel.setLabelFor(docTypeComboBox);

        JLabel userFolderLabel = new JLabel("Pasta Contábil:");
        userFolderComboBox = new JComboBox<>();
        userFolderComboBox.putClientProperty("JTextField.selectAllOnFocusPolicy", "always");
        AutoCompleteDecorator.decorate(userFolderComboBox);
        userFolderLabel.setLabelFor(userFolderComboBox);

        JLabel emissionDateLabel = new JLabel("Data de Emissão:");
        emissionDate = new JTextField();
        emissionDate.putClientProperty("JTextField.selectAllOnFocusPolicy", "always");
        emissionDateLabel.setLabelFor(emissionDate);

        JLabel docValueLabel = new JLabel("Valor do Documento:");
        docValue = new JTextField();
        docValue.putClientProperty("JTextField.selectAllOnFocusPolicy", "always");
        docValueLabel.setLabelFor(docValue);

        mainPanel = new JPanel(new MigLayout("insets 20",
                "[right][fill, grow 60][fill, grow 40][]",
                "[]30[][][][][][]20[]"
        ));

        mainPanel.add(senderLabel);
        mainPanel.add(senderComboBox, "span 2");
        mainPanel.add(addNewContactButton, "wrap");

        mainPanel.add(fluxoLabel);
        mainPanel.add(fluxoComboBox, "wrap");
        mainPanel.add(docTypeLabel);
        mainPanel.add(docTypeComboBox, "wrap");
        mainPanel.add(docNumberLabel);
        mainPanel.add(docNumber, "wrap");
        mainPanel.add(userFolderLabel);
        mainPanel.add(userFolderComboBox, "wrap");
        mainPanel.add(emissionDateLabel);
        mainPanel.add(emissionDate, "wrap");
        mainPanel.add(docValueLabel);
        mainPanel.add(docValue, "wrap");
        mainPanel.add(docPathLabel);
        mainPanel.add(docPath, "span 3");
        
        FowardKeysUpdater.addEnterKey(mainPanel);
    }

    public JButton getAddNewContactButton() { return addNewContactButton; }
    public JComboBox<Contato> getSenderComboBox() { return senderComboBox; }
    public JComboBox<PastaContabil> getUserFolderComboBox() { return userFolderComboBox; }
    public JComboBox<TipoDoc> getDocTypeComboBox() { return docTypeComboBox; }
    public JComboBox<FluxoCaixa> getFluxoComboBox() { return fluxoComboBox; }
    public JTextField getEmissionDate() { return emissionDate; }
    public JTextField getDocValue() { return docValue; }
    public JTextField getDocPath() { return docPath; }
    public JTextField getDocNumber() { return docNumber; }
    public JPanel getMainPanel() { return mainPanel; }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        String textValue = evt.getNewValue() != null ? String.valueOf(evt.getNewValue()) : null;
        switch (evt.getPropertyName()) {
            case DocModel.FLUXO_CAIXA -> {
                FluxoCaixa fluxoCaixa = (FluxoCaixa) evt.getNewValue();
                fluxoComboBox.setSelectedItem(fluxoCaixa);
            }
            case DocModel.EMISSOR -> senderComboBox.setSelectedItem(evt.getNewValue());
            case DocModel.PASTA -> userFolderComboBox.setSelectedItem(evt.getNewValue());
            case DocModel.TIPO_DOC -> docTypeComboBox.setSelectedItem(evt.getNewValue());
            case DocModel.DATA_EMISSAO -> emissionDate.setText(textValue);
            case DocModel.INVALID_DATE -> {
                boolean invalidDate = (Boolean) evt.getNewValue();
                if (invalidDate) emissionDate.putClientProperty(FlatClientProperties.OUTLINE, "error");
                else emissionDate.putClientProperty(FlatClientProperties.OUTLINE, null);
            }
            case DocModel.VALOR -> docValue.setText(textValue);
            case DocModel.VALOR_INVALID -> {
                boolean invalidValue = (Boolean) evt.getNewValue();
                if (invalidValue) docValue.putClientProperty(FlatClientProperties.OUTLINE, "error");
                else docValue.putClientProperty(FlatClientProperties.OUTLINE, null);
            }
            case DocModel.CAMINHO -> docPath.setText(textValue);
            case DocModel.NUM_DOC -> docNumber.setText(textValue);
            case DocModel.NUM_DOC_ENABLE -> docNumber.setEnabled((Boolean) evt.getNewValue());
            case DocModel.NUM_DOC_INVALID -> {
                boolean numDocInvalid = (boolean) evt.getNewValue();
                if (numDocInvalid) docNumber.putClientProperty(FlatClientProperties.OUTLINE, "error");
                else docNumber.putClientProperty(FlatClientProperties.OUTLINE, null);
            }
        }
    }

}

