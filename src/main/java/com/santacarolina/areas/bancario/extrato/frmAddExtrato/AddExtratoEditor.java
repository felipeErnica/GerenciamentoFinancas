package com.santacarolina.areas.bancario.extrato.frmAddExtrato;

import java.awt.Component;

import javax.swing.AbstractCellEditor;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.TableCellEditor;

public class AddExtratoEditor extends AbstractCellEditor implements TableCellEditor {

    private JTextField textField;

    public AddExtratoEditor() {
        textField = new JTextField();
        textField.putClientProperty("JTextField.selectAllOnFocusPolicy", "always");
    }

    @Override
    public Object getCellEditorValue() {
        return textField.getText();
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        textField.setText(null);
        return textField;
    }
    
}
