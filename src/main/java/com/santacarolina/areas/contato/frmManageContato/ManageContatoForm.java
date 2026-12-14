package com.santacarolina.areas.contato.frmManageContato;

import com.santacarolina.dao.ContatoDAO;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.util.CustomErrorThrower;

public class ManageContatoForm  {

    public static void open() {
        try {
            ManageContatoView view = new ManageContatoView();
            ContatoTableModel model = new ContatoTableModel(new ContatoDAO().findAll());
            ManageContatoController controller = new ManageContatoController(model, view);
            controller.showView();
        } catch (FetchFailException e) {
            CustomErrorThrower.throwError(e);
        }
    }

}
