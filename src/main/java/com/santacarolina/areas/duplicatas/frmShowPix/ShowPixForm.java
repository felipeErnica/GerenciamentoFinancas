package com.santacarolina.areas.duplicatas.frmShowPix;

import com.santacarolina.model.ChavePix;

public class ShowPixForm {

    public static void open(ChavePix pix) {
        ChavePix clone = pix.clone();
        FormView view = new FormView();
        FormModel model = new FormModel(clone);
        FormController controller = new FormController(view, model);
        controller.showView();
    }
    
}
