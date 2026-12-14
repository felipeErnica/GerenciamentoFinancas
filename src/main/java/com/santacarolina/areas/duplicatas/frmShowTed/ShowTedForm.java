package com.santacarolina.areas.duplicatas.frmShowTed;

import com.santacarolina.model.DadoBancario;

public class ShowTedForm {

    public static void open(DadoBancario dadoBancario) {
        FormView view = new FormView();
        FormModel model = new FormModel(dadoBancario);
        FormController controller = new FormController(view, model);
        controller.showView();
    }
    
}
