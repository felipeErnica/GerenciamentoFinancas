package com.santacarolina.areas.user.profile.passwordConfirmation;

import com.santacarolina.model.User;

public class FormModel {

    private User user;
    
    private String password;

    public FormModel(User user) {
        this.user = user;
    }

    public User getUser() { return user; }
    public String getPassword() { return password; }

    public void setPassword(String password) {
        user.setPassword(password);
        this.password = password; 
    }

}
