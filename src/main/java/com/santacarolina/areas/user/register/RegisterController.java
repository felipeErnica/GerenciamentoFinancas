package com.santacarolina.areas.user.register;

import com.santacarolina.dao.UserDAO;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.exceptions.SaveFailException;
import com.santacarolina.interfaces.Controller;
import com.santacarolina.util.CustomErrorThrower;
import com.santacarolina.util.OptionDialog;
import com.santacarolina.util.ViewInvoker;

public class RegisterController implements Controller {

    private RegisterView view;
    private RegisterModel model;

    public RegisterController(RegisterView view, RegisterModel model) {
        this.view = view;
        this.model = model;
        init();
    }

    private void init() {
        view.getRegiserButton().addActionListener(e -> loginButton_onClick());
    }

    private void loginButton_onClick() {
        model.setPassword(new String(view.getPasswordField().getPassword()));
        model.setUsername(view.getUsernameField().getText());
        model.setConfirmPassword(new String(view.getConfirmPasswordField().getPassword()));

        try {
            if (!RegisterValidator.validate(model)) return;
            new UserDAO().registerUser(model.getUser());
            OptionDialog.showSuccessSaveMessage();
            view.getDialog().dispose();
        } catch (FetchFailException | SaveFailException e) {
            CustomErrorThrower.throwError(e);
        }
    }

    @Override
    public void showView() { ViewInvoker.showView(view.getDialog()); }
    
}
