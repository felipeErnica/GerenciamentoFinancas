package com.santacarolina.areas.user.profile.info;

import com.santacarolina.areas.user.register.RegisterModel;
import com.santacarolina.model.User;

public class FormModel {

    private RegisterModel baseModel;

    public FormModel(User user) {
        this.baseModel = new RegisterModel();
        this.baseModel.setUser(user);
    }

    public RegisterModel getBaseModel() { return baseModel; } 
    public User getUser() { return baseModel.getUser(); }
    public String getUsername() { return baseModel.getUsername(); }
    public String getPassword() { return baseModel.getPassword(); }
    public String getConfirmPassword() { return baseModel.getConfirmPassword(); }

    public void setUsername(String username) { baseModel.setUsername(username); }
    public void setPassword(String password) { baseModel.setPassword(password); }
    public void setConfirmPassword(String confirmPassword) { baseModel.setConfirmPassword(confirmPassword); }

}
