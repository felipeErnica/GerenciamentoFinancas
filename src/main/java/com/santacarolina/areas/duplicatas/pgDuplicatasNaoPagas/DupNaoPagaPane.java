package com.santacarolina.areas.duplicatas.pgDuplicatasNaoPagas;

import com.santacarolina.areas.duplicatas.common.DupTableModel;
import com.santacarolina.areas.duplicatas.common.DupView;
import com.santacarolina.dao.DuplicataDAO;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.interfaces.Opener;
import com.santacarolina.util.CustomErrorThrower;

@SuppressWarnings("unused")
public class DupNaoPagaPane implements Opener {

    private DupNaoPagaView view;
    private DupNaoPagaTableModel model;
    private FormController controller;

    public DupNaoPagaView open() {
        try {
            view = new DupNaoPagaView();
            model = new DupNaoPagaTableModel(new DuplicataDAO().findNaoPagas());
            controller = new FormController(view, model);
            return view;
            
        } catch (FetchFailException e) {
            CustomErrorThrower.throwError(e);
            return null;
        }
    }

}
