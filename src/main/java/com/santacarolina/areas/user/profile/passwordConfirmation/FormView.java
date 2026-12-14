package com.santacarolina.areas.user.profile.passwordConfirmation;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

import com.santacarolina.ui.AddView;

import net.miginfocom.swing.MigLayout;

public class FormView {

    private AddView addView;
    private JDialog dialog;
    private JPanel centerPanel;
    private JButton confirmButton;

    private JPasswordField passwordField;

    public FormView() {
        addView = new AddView();
        dialog = addView.getDialog();
        centerPanel = addView.getCenterPanel();
        confirmButton = addView.getAddButton();
        init();
    }

    private void init() {
        confirmButton.setText("Confirmar Senha");
        dialog.setTitle("Alterar Informações de Usuário");

        JLabel passwordLabel = new JLabel("Inserir senha:");
        passwordField = new JPasswordField();
        passwordLabel.setLabelFor(passwordField);

        centerPanel.setLayout(new MigLayout("insets 15", "[][grow, fill]"));

        centerPanel.add(passwordLabel);
        centerPanel.add(passwordField);
    }

    public JDialog getDialog() {
        return dialog;
    }

    public JButton getConfirmButton() {
        return confirmButton;
    }

    public JPasswordField getPasswordField() {
        return passwordField;
    }

}
