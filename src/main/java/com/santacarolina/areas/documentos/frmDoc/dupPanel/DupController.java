package com.santacarolina.areas.documentos.frmDoc.dupPanel;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.*;
import javax.swing.event.CellEditorListener;
import javax.swing.event.ChangeEvent;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumnModel;

import com.santacarolina.areas.documentos.frmDoc.frmAddPix.AddPixDup;
import com.santacarolina.areas.documentos.frmDoc.frmAddTed.AddTedDup;
import com.santacarolina.dto.DuplicataDTO;
import com.santacarolina.enums.TipoPagamento;
import com.santacarolina.interfaces.DoubleClickListener;
import com.santacarolina.interfaces.EditTableController;
import com.santacarolina.interfaces.OnResize;
import com.santacarolina.ui.editTable.EditTableControllerImpl;
import com.santacarolina.util.FileManager;

public class DupController implements EditTableController {

    private DupView view;
    private DupModel model;

    public DupController(DupView view, DupModel model) {
        this.view = view;
        this.model = model;
        new EditTableControllerImpl(view.getEditTablePanel(), model.getTableModel());
        model.addPropertyChangeListener(view);
        init();
    }

    private void init() {
        view.getTable().setModel(model.getTableModel().getBaseModel());
        view.getMainPanel().addComponentListener((OnResize) e -> view.formatColumns());

        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer();
        defaultRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        JTextField boletoField = new JTextField();
        boletoField.addMouseListener((DoubleClickListener) this::caminhoBoleto_doubleClick);
        DefaultCellEditor boletoCellEditor = new DefaultCellEditor(boletoField);

        TableColumnModel columnModel = view.getTable().getColumnModel();
        columnModel.getColumn(0).setCellRenderer(defaultRenderer);
        columnModel.getColumn(1).setCellRenderer(defaultRenderer);
        columnModel.getColumn(2).setCellRenderer(defaultRenderer);
        columnModel.getColumn(3).setCellRenderer(defaultRenderer);
        columnModel.getColumn(5).setCellEditor(boletoCellEditor);

        view.getPagtoComboBox().addActionListener(e -> pagtoComboBox_afterUpdate());
        view.getAddButton().addActionListener(e -> addButton_onClick());
        view.getAddDadoBancario().addActionListener(e -> addDadoBancario_onClick());
        if (view.getTable().getModel().getRowCount() == 0) model.addNewRow();
    }

    private void addDadoBancario_onClick() {
        EventQueue.invokeLater(() -> {
            if (model.getTipoPagamento() == TipoPagamento.PIX){
                AddPixDup.open(model.getTableModel().getDuplicataList(), model.getDocumentoFiscal());
            } 
            else if (model.getTipoPagamento() == TipoPagamento.TED) { 
                AddTedDup.open(model.getTableModel().getDuplicataList(), model.getDocumentoFiscal());
            }
        });
    }

    private void pagtoComboBox_afterUpdate() {
        TipoPagamento tipoPagamento = (TipoPagamento) view.getPagtoComboBox().getSelectedItem();
        model.setTipoPagamento(tipoPagamento);
    }

    private void addButton_onClick() { EventQueue.invokeLater(() -> model.addNewRow()); }

    private void caminhoBoleto_doubleClick(MouseEvent e){
        Point point = e.getPoint();
        int row = view.getTable().getEditingRow();
        if (model.getTipoPagamento() == TipoPagamento.BOLETO) {
            DuplicataDTO dup = model.getObject(row);
            if (dup.getBoletoCaminho() == null || dup.getBoletoCaminho().isEmpty()) {
                String caminhoPastaBoleto = model.getCaminhoPastaBoleto();
                String path = FileManager.getFile(caminhoPastaBoleto).orElse("");
                view.getTable().getCellEditor().stopCellEditing();
                dup.setBoletoCaminho(path);
            }
            else FileManager.openFile(dup.getBoletoCaminho());
        }
    }

    @Override
    public void addNewRow() { model.addNewRow(); }

}
