package com.santacarolina.areas.user.profile.info;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import com.santacarolina.areas.user.register.RegisterView;

public class FormView {

    private RegisterView baseView;

    public FormView() {
        baseView = new RegisterView();
        baseView.getDialog().setTitle("Alterar Informações de Usuário");
        baseView.getRegiserButton().setText("Salvar Usuário");
        baseView.getUsernameLabel().setText("Novo nome de usuário:");
        baseView.getPasswordLabel().setText("Nova senha:");
    }

    public RegisterView getBaseView() { return baseView; }
    public JButton getRegiserButton() { return baseView.getRegiserButton(); }
    public JTextField getUsernameField() { return baseView.getUsernameField(); }
    public JPasswordField getPasswordField() { return baseView.getPasswordField(); }
    public JPasswordField getConfirmPasswordField() { return baseView.getConfirmPasswordField(); }
    public JDialog getDialog() { return baseView.getDialog(); }

}
