package com.santacarolina.areas.duplicatas.pgDuplicatasNaoPagas;

import java.awt.EventQueue;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.RowSorter;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;

import com.santacarolina.areas.documentos.frmDoc.DocForm;
import com.santacarolina.areas.duplicatas.common.DupTableModel;
import com.santacarolina.areas.duplicatas.common.DupView;
import com.santacarolina.areas.duplicatas.common.FilterController;
import com.santacarolina.areas.mainFrame.common.MainPaneController;
import com.santacarolina.areas.mainFrame.common.MainPaneControllerImpl;
import com.santacarolina.dao.DuplicataDAO;
import com.santacarolina.enums.TipoPagamento;
import com.santacarolina.exceptions.DeleteFailException;
import com.santacarolina.interfaces.DoubleClickListener;
import com.santacarolina.model.Duplicata;
import com.santacarolina.util.CustomErrorThrower;
import com.santacarolina.util.FileManager;

public class FormController implements MainPaneController<Duplicata> {

    private MainPaneControllerImpl<Duplicata> controller;
    private DupView view;
    private DupTableModel model;
    private RowSorter<TableModel> sorter;

    public FormController(DupView view, DupTableModel model) {
        controller = new MainPaneControllerImpl<>(view, model, this);
        this.view = view;
        this.model = model;
        this.sorter = controller.getSorter();
        new FilterController(view.getFilterView(), model.getFilterModel());
        initComponents();
    }

    private void initComponents() {
        DupNaoPagaRenderer renderer = new DupNaoPagaRenderer(model);
        TableColumnModel columnModel = view.getTable().getColumnModel();
        columnModel.getColumn(0).setCellRenderer(renderer);
        columnModel.getColumn(1).setCellRenderer(renderer);
        columnModel.getColumn(2).setCellRenderer(renderer);
        columnModel.getColumn(3).setCellRenderer(renderer);
        columnModel.getColumn(4).setCellRenderer(renderer);
        columnModel.getColumn(5).setCellRenderer(renderer);
        view.getTable().addMouseListener((DoubleClickListener) this::table_doubleClick);
    }

    private void table_doubleClick(MouseEvent e) {
        EventQueue.invokeLater(() -> {
            Point point = e.getPoint();
            int row = view.getTable().rowAtPoint(point);
            int rowModel = view.getTable().convertRowIndexToModel(row);
            int column = view.getTable().columnAtPoint(point);
            int columnModel = view.getTable().convertColumnIndexToModel(column);
            Duplicata dup = model.getObject(rowModel);
            
            if (columnModel == 2 && dup.getTipoPagamento() == TipoPagamento.BOLETO) FileManager.openFile(dup.getBoletoCaminho());
            else DocForm.open(dup.getDocumento());

        });
    }

    @Override
    public void deleteBatch(List<Duplicata> list) {
        try {
            new DuplicataDAO().deleteAll(list);
        } catch (DeleteFailException e) {
            CustomErrorThrower.throwError(e);
        }
    }

}
