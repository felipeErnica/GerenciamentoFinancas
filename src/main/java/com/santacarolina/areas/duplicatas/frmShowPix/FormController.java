package com.santacarolina.areas.duplicatas.frmShowPix;

import com.santacarolina.interfaces.Controller;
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
        view.getBancoField().setText(model.getBanco());
        view.getChaveField().setText(model.getChave());
        view.getAgenciaField().setText(model.getAgencia());
        view.getNumContaField().setText(model.getNumConta());
    }

    @Override
    public void showView() {
        ViewInvoker.showView(view.getDialog());
    }
    
}
