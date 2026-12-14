package com.santacarolina.areas.documentos.pgDocumentos;

import java.awt.EventQueue;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.RowSorter;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;

import com.santacarolina.areas.documentos.frmDoc.DocForm;
import com.santacarolina.areas.mainFrame.common.MainPaneController;
import com.santacarolina.areas.mainFrame.common.MainPaneControllerImpl;
import com.santacarolina.dao.DocumentoDAO;
import com.santacarolina.exceptions.DeleteFailException;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.interfaces.DoubleClickListener;
import com.santacarolina.model.DocumentoFiscal;
import com.santacarolina.ui.CurrencyCellRenderer;
import com.santacarolina.ui.DateCellRenderer;
import com.santacarolina.util.CustomErrorThrower;
import com.santacarolina.util.FileManager;

public class PageController implements MainPaneController<DocumentoFiscal> {

    private MainPaneControllerImpl<DocumentoFiscal> controller;
    private DocTableModel model;
    private PageView view;
    private RowSorter<TableModel> sorter;

    public PageController(DocTableModel model, PageView view) {
        this.controller = new MainPaneControllerImpl<>(view, model, this);
        this.model = model;
        this.view = view;
        this.sorter = controller.getSorter();
        new FilterController(view.getFilterView(), model.getFilterModel());
        init();
    }

    private void init() {
        DateCellRenderer dateRenderer = new DateCellRenderer();
        dateRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        CurrencyCellRenderer currencyRenderer = new CurrencyCellRenderer();
        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer();
        defaultRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        TableColumnModel columnModel = view.getTable().getColumnModel();
        columnModel.getColumn(0).setCellRenderer(defaultRenderer);
        columnModel.getColumn(1).setCellRenderer(dateRenderer);
        columnModel.getColumn(4).setCellRenderer(defaultRenderer);
        columnModel.getColumn(6).setCellRenderer(currencyRenderer);

        view.getTable().addMouseListener((DoubleClickListener) this::table_doubleClick);
    }

    private void requeryTable() {
        EventQueue.invokeLater(() -> {
            try {
                model.setList(new DocumentoDAO().findAll());
            } catch (FetchFailException e) {
                CustomErrorThrower.throwError(e);
            }
        });
    }

    private void openDoc(DocumentoFiscal doc) {
        DocForm.open(doc);
        requeryTable();
    }

    private void table_doubleClick(MouseEvent e) {
        try {
            Point point = e.getPoint();
            int row = view.getTable().rowAtPoint(point);
            int column = view.getTable().columnAtPoint(point);
            int rowModel = sorter.convertRowIndexToModel(row);
            int columnModel = view.getTable().convertColumnIndexToModel(column);
            DocumentoFiscal doc = model.getDocumento(rowModel);
            
            if (columnModel == 3) FileManager.openFile(doc.getCaminhoDocumento());
            else openDoc(doc);

        } catch (FetchFailException ex) {
            CustomErrorThrower.throwError(ex);
        }
    }

    @Override
    public void deleteBatch(List<DocumentoFiscal> list) {
        try {
            new DocumentoDAO().deleteAll(list);
        } catch (DeleteFailException e) {
            CustomErrorThrower.throwError(e);
        }
    }

}
