package com.santacarolina.areas.user.login;

public class LoginForm {

   public static void open() {
        LoginView view = new LoginView();
        FormModel model = new FormModel();
        FormController controller = new FormController(view, model);
        controller.showView();
   } 
}
