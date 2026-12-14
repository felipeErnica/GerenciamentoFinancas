package com.santacarolina.areas.duplicatas.frmShowPix;

import java.awt.Dimension;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.santacarolina.interfaces.OnFocus;

import net.miginfocom.swing.MigLayout;

public class FormView {

    private JDialog dialog;

    private JTextField chaveField;
    private JTextField agenciaField;
    private JTextField bancoField;
    private JTextField numContaField;

    private JButton closeButton;

    public FormView() {
        init();
    }

    private void init() {
        dialog = new JDialog();
        dialog.setTitle("Mostrar Dados Pix");

        closeButton = new JButton("Fechar");
        closeButton.setPreferredSize(new Dimension(200, 30));
        closeButton.addActionListener(e -> dialog.dispose());

        JLabel chaveLabel = new JLabel("Chave:");
        chaveField = new JTextField();
        chaveField.setPreferredSize(new Dimension(500, 0));;
        chaveField.addFocusListener((OnFocus) e -> chaveField.selectAll());
        chaveField.setEditable(false);
        chaveLabel.setLabelFor(chaveField);

        JLabel agenciaLabel = new JLabel("Agência");
        agenciaField = new JTextField();
        agenciaField.setEditable(false);
        agenciaField.addFocusListener((OnFocus) e -> agenciaField.selectAll());
        agenciaLabel.setLabelFor(agenciaField);

        JLabel bancoLabel = new JLabel("Banco:");
        bancoField = new JTextField();
        bancoField.addFocusListener((OnFocus) e -> bancoField.selectAll());
        bancoField.setEditable(false);
        bancoLabel.setLabelFor(bancoField);

        JLabel numContaLabel = new JLabel("Numéro da Conta:");
        numContaField = new JTextField();
        numContaField.addFocusListener((OnFocus) e -> numContaField.selectAll());
        numContaField.setEditable(false);
        numContaLabel.setLabelFor(numContaField);

        JPanel panel = new JPanel(new MigLayout("insets 10", 
            "[][grow]", 
            "[][][][]20[]"));

        panel.add(chaveLabel);
        panel.add(chaveField, "wrap, grow");
        panel.add(bancoLabel);
        panel.add(bancoField, "wrap, grow");
        panel.add(agenciaLabel);
        panel.add(agenciaField, "wrap, grow");
        panel.add(numContaLabel);
        panel.add(numContaField, "wrap, grow");
        panel.add(closeButton, "span, al center");
        dialog.add(panel);

    }

    public JDialog getDialog() { return dialog; }
    public JTextField getChaveField() { return chaveField; }
    public JTextField getAgenciaField() { return agenciaField; }
    public JTextField getBancoField() { return bancoField; }
    public JTextField getNumContaField() { return numContaField; }
    
}
