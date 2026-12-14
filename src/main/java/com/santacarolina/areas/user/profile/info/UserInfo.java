package com.santacarolina.areas.user.profile.info;

import com.santacarolina.areas.user.register.RegisterController;
import com.santacarolina.model.User;

public class UserInfo {

    public static void open(User user) {
        FormView view = new FormView();
        FormModel model = new FormModel(user);
        RegisterController controller = new RegisterController(view.getBaseView(), model.getBaseModel());
        controller.showView();
    } 

}
