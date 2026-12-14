package com.santacarolina.areas.bancario.dadoBancario.frmManageDado;

import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.util.CustomErrorThrower;

public class ManageDadoForm {

    public static void open() {
        try {
            TableModel model = new TableModel();
            FormView view = new FormView();
            FormController controller = new FormController(model, view);
            controller.showView();
        } catch (FetchFailException e) {
            CustomErrorThrower.throwError(e);
        }
    }
}
