package com.santacarolina.areas.user.profile.passwordConfirmation;

import org.apache.commons.lang3.StringUtils;

import com.santacarolina.areas.user.profile.info.UserInfo;
import com.santacarolina.dao.UserDAO;
import com.santacarolina.exceptions.AuthenticationException;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.interfaces.Controller;
import com.santacarolina.util.CustomErrorThrower;
import com.santacarolina.util.ValidatorViolations;
import com.santacarolina.util.ViewInvoker;

public class FormController implements Controller {

    private FormView view;
    private FormModel model;

    public FormController(FormView view, FormModel model) {
        this.view = view;
        this.model = model;
        init();
    }

    private void init() {
        view.getConfirmButton().addActionListener(e -> confirmButton_onClick());
    }

    private void confirmButton_onClick() {
        String password = new String(view.getPasswordField().getPassword());

        if (StringUtils.isBlank(password)) {
            ValidatorViolations.violateEmptyFields("Senha");
            return;
        }

        model.setPassword(password);

        try {
            new UserDAO().login(model.getUser());
            view.getDialog().dispose();
            UserInfo.open(model.getUser());
        } catch (FetchFailException | AuthenticationException e) {
            CustomErrorThrower.throwError(e);
        }
    }

    @Override
    public void showView() { ViewInvoker.showView(view.getDialog()); }

}
