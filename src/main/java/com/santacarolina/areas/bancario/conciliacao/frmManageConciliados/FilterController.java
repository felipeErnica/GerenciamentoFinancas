package com.santacarolina.areas.bancario.conciliacao.frmManageConciliados;

import org.jdesktop.swingx.combobox.ListComboBoxModel;

import com.santacarolina.dao.PastaDAO;
import com.santacarolina.enums.TipoMovimento;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.interfaces.AfterUpdateListener;
import com.santacarolina.interfaces.DocumentChangeListener;
import com.santacarolina.model.PastaContabil;
import com.santacarolina.util.CustomErrorThrower;

/**
 * FilterController
 */
public class FilterController {

    private FilterView view;
    private FilterModel model;

    public FilterController(FilterView view, FilterModel model) {
        this.view = view;
        this.model = model;
        init();
    }

    @SuppressWarnings({ "unchecked", "unused" })
    private void init() {

        try {
            view.getPastaContabil().setModel(new ListComboBoxModel<>(new PastaDAO().findAll()));
            view.getPastaContabil().setSelectedItem(null);
        } catch (FetchFailException e) {
            CustomErrorThrower.throwError(e);
        }

        view.getTipoMovimento().addActionListener(e -> tipoMovimento_afterUpdate());
        view.getDataFim().addFocusListener((AfterUpdateListener) e -> dataFim_afterUpdate());
        view.getDataInicio().addFocusListener((AfterUpdateListener) e -> dataInicio_afterUpdate());
        view.getEmissor().getDocument().addDocumentListener((DocumentChangeListener) e -> emissor_afterUpdate());
        view.getPastaContabil().addActionListener(e -> pastaContabil_afterUpdate());
    }

    private void tipoMovimento_afterUpdate() {
        TipoMovimento tipoMovimento = (TipoMovimento) view.getTipoMovimento().getSelectedItem();
        model.setTipoMovimento(tipoMovimento);
    }

    private void dataInicio_afterUpdate() { model.setDataInicio(view.getDataInicio().getText()); }
    private void dataFim_afterUpdate() { model.setDataFim(view.getDataFim().getText()); }

    private void emissor_afterUpdate() {
        model.setEmissor(view.getEmissor().getText());
    }

    private void pastaContabil_afterUpdate() {
        PastaContabil pastaContabil = (PastaContabil) view.getPastaContabil().getSelectedItem();
        model.setPastaContabil(pastaContabil);
    }

}
