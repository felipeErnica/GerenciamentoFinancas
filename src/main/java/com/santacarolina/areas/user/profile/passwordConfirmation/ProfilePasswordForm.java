package com.santacarolina.areas.user.profile.passwordConfirmation;

import com.santacarolina.dao.UserDAO;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.model.User;
import com.santacarolina.util.CustomErrorThrower;

public class ProfilePasswordForm {

    public static void open() {
        try {
            User user = new UserDAO().getInfo().get();
            FormView view = new FormView();
            FormModel model = new FormModel(user);
            FormController controller = new FormController(view, model);
            controller.showView();
        } catch (FetchFailException e) {
            CustomErrorThrower.throwError(e);
        }
    } 
}
