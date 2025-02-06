package com.santacarolina.areas.bancario.extrato.frmAddExtrato;

import java.awt.EventQueue;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.DefaultCellEditor;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.table.TableColumnModel;

import com.santacarolina.dao.ExtratoDAO;
import com.santacarolina.exceptions.SaveFailException;
import com.santacarolina.interfaces.Controller;
import com.santacarolina.interfaces.EditTableController;
import com.santacarolina.model.Extrato;
import com.santacarolina.util.CustomErrorThrower;
import com.santacarolina.util.EditTableControllerImpl;
import com.santacarolina.util.OptionDialog;
import com.santacarolina.util.ViewInvoker;

public class FormController implements EditTableController, Controller {

    private FormView view;
    private FormModel model;
    private JTextField textField = new JTextField();

    public FormController(FormView view, FormModel model) {
        this.view = view;
        this.model = model;
        new EditTableControllerImpl(view.getTablePanel(), model.getTableModel());
        initComponents();
    }

    private void initComponents() {
        view.getTable().setModel(model.getTableModel().getBaseModel());
        TableColumnModel columnModel = view.getTable().getColumnModel();
        
        textField.putClientProperty("JTextField.selectAllOnFocusPolicy", "always");
        view.getTable().registerKeyboardAction( e -> view.getTable().getEditorComponent().requestFocus(), 
            KeyStroke.getKeyStroke(KeyEvent.VK_TAB, 0), 0);

        DefaultCellEditor editor = new DefaultCellEditor(new JTextField());
        AddExtratoRenderer renderer = new AddExtratoRenderer(model.getTableModel());

        columnModel.getColumn(1).setCellRenderer(renderer);
        columnModel.getColumn(1).setCellEditor(editor);
        columnModel.getColumn(2).setCellRenderer(renderer);
        columnModel.getColumn(5).setCellRenderer(renderer);
        columnModel.getColumn(5).setCellEditor(editor);

        view.formatColumns();
        view.getAddButton().addActionListener(e -> addButton_onClick());
        view.getAddExtratos().addActionListener(e -> addExtratos_onClick());
        if (model.getList().isEmpty()) addButton_onClick();
    }

    private void addExtratos_onClick() {
        EventQueue.invokeLater(() -> {
            try {
                List<Extrato> list = model.getList();
                if (!ExtratoValidator.validate(model)) return;
                new ExtratoDAO().saveAll(list);
                OptionDialog.showSuccessSaveMessage();
                view.getDialog().dispose();
            } catch (SaveFailException e) {
                CustomErrorThrower.throwError(e);
            }
        });
    }

    private void addButton_onClick() {
        Extrato e = new Extrato();
        e.setConta(model.getContaBancaria());
        model.addRow(e);
    }

    @Override
    public void showView() { ViewInvoker.showMaximizedView(view.getDialog()); }

    @Override
    public void addNewRow() { model.addRow(new Extrato()); }

}
