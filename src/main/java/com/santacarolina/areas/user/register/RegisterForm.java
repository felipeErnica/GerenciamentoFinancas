package com.santacarolina.areas.user.register;

public class RegisterForm {

    public static void open() {
        RegisterView view = new RegisterView();
        RegisterModel model = new RegisterModel();
        RegisterController controller = new RegisterController(view, model);
        controller.showView();
    }
    
}
