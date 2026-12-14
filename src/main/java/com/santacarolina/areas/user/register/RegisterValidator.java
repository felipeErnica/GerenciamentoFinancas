package com.santacarolina.areas.user.register;

import java.util.Optional;

import javax.swing.JOptionPane;

import org.apache.commons.lang3.StringUtils;

import com.santacarolina.dao.UserDAO;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.model.User;
import com.santacarolina.util.ValidatorViolations;

public class RegisterValidator {

    public static boolean validate(RegisterModel model) throws FetchFailException {
        if (StringUtils.isBlank(model.getPassword())) {
            ValidatorViolations.violateEmptyFields("senha");
            return false;
        } else if (StringUtils.isBlank(model.getUsername())) {
            ValidatorViolations.violateEmptyFields("nome de usuário");
            return false;
        } else if (!model.getPassword().equals(model.getConfirmPassword())) {
            JOptionPane.showMessageDialog(null, 
                "As senhas registradas não são iguais!", 
                "ERRO - Senhas diferentes!", 
                JOptionPane.ERROR_MESSAGE
            );
            return false;
        }

        if (userExists(model)) return false;

        return true;
    }

    private static boolean userExists(RegisterModel model) throws FetchFailException {
        Optional<User> optional = new UserDAO().findByUsername(model.getUsername());
        if (optional.isPresent()) {
            User user = optional.get();
            if (user.getId() == model.getUser().getId()) return false;
            ValidatorViolations.violateRecordExists("Já existe um usuário com este nome!");
            return true;
        }
        return false;
    }

}
