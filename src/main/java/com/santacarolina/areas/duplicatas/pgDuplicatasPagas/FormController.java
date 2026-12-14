package com.santacarolina.areas.duplicatas.pgDuplicatasPagas;

import java.awt.EventQueue;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.table.TableColumnModel;

import com.santacarolina.areas.documentos.frmDoc.DocForm;
import com.santacarolina.areas.duplicatas.common.DupTableModel;
import com.santacarolina.areas.duplicatas.common.DupView;
import com.santacarolina.areas.duplicatas.common.FilterController;
import com.santacarolina.areas.duplicatas.frmShowPix.ShowPixForm;
import com.santacarolina.areas.duplicatas.frmShowTed.ShowTedForm;
import com.santacarolina.areas.mainFrame.common.MainPaneController;
import com.santacarolina.areas.mainFrame.common.MainPaneControllerImpl;
import com.santacarolina.dao.ConciliacaoDAO;
import com.santacarolina.dao.DuplicataDAO;
import com.santacarolina.dao.ExtratoDAO;
import com.santacarolina.exceptions.DeleteFailException;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.exceptions.SaveFailException;
import com.santacarolina.interfaces.DoubleClickListener;
import com.santacarolina.model.Conciliacao;
import com.santacarolina.model.Duplicata;
import com.santacarolina.model.Extrato;
import com.santacarolina.util.CustomErrorThrower;
import com.santacarolina.util.FileManager;
import com.santacarolina.util.OptionDialog;

public class FormController implements MainPaneController<Duplicata> {

    private DupView view;
    private DupTableModel model;

    public FormController(DupView view, DupTableModel model) {
        new MainPaneControllerImpl<Duplicata>(view, model, this);
        this.view = view;
        this.model = model;
        new FilterController(view.getFilterView(), model.getFilterModel());
        initComponents();
    }

    private void initComponents() {
        DupPagaRenderer renderer = new DupPagaRenderer(model);
        TableColumnModel columnModel = view.getTable().getColumnModel();
        columnModel.getColumn(0).setCellRenderer(renderer);
        columnModel.getColumn(1).setCellRenderer(renderer);
        columnModel.getColumn(2).setCellRenderer(renderer);
        columnModel.getColumn(3).setCellRenderer(renderer);
        columnModel.getColumn(4).setCellRenderer(renderer);
        columnModel.getColumn(5).setCellRenderer(renderer);
        view.getTable().addMouseListener((DoubleClickListener) this::table_doubleClick);
    }

    private void openDocForm(Duplicata dup) {
        DocForm.open(dup.getDocumento());
        EventQueue.invokeLater(() -> {
            try {
                model.setList(new DuplicataDAO().findPagas());
            } catch (FetchFailException e) {
                CustomErrorThrower.throwError(e);
            }
        });
    }

    private void showTipoPagamento(Duplicata dup) {
        switch (dup.getTipoPagamento()) {
            case BOLETO -> FileManager.openFile(dup.getBoletoCaminho());
            case PIX -> {
                if (dup.getPix() == null) OptionDialog.showInformationMessage("Não há dados de PIX!");
                else ShowPixForm.open(dup.getPix());
            } 
            case TED -> {
                if (dup.getDado() == null) OptionDialog.showInformationMessage("Não há dados de TED!");
                else ShowTedForm.open(dup.getDado());
            }
            default -> openDocForm(dup);
        }
    }

    private void table_doubleClick(MouseEvent event) {
        Point point = event.getPoint();
        int row = view.getTable().rowAtPoint(point);
        int rowModel = view.getTable().convertRowIndexToModel(row);
        int column = view.getTable().columnAtPoint(point);
        int columnModel = view.getTable().convertColumnIndexToModel(column);
        Duplicata dup = model.getObject(rowModel);

        if (columnModel == 2) showTipoPagamento(dup); 
        else openDocForm(dup);
    }

    @Override
    public void deleteBatch(List<Duplicata> list) {
        try {
            for (Duplicata duplicata : list) {
                if (duplicata.isPaga()) mudaExtratos(duplicata.getId());
            }
            new DuplicataDAO().deleteAll(list);
        } catch (DeleteFailException | SaveFailException | FetchFailException e) {
            CustomErrorThrower.throwError(e);
        }
    }

    private void mudaExtratos(long id) throws SaveFailException, FetchFailException {
        List<Conciliacao> listConciliacao = new ConciliacaoDAO().findByDuplicata(id);
        for (Conciliacao conciliacao : listConciliacao) {
            Extrato extrato = conciliacao.getExtrato();
            extrato.setConciliado(false);
            new ExtratoDAO().save(extrato);
        }
    }

}
