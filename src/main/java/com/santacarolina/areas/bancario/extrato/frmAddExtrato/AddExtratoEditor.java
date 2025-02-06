package com.santacarolina.areas.bancario.extrato.frmAddExtrato;

import java.awt.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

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
        String valor = new String();
        switch (column) {
            case 0 -> valor = Integer.valueOf((Integer) value).toString();
            case 1 -> {
                LocalDate date = (LocalDate) value;
                valor = date != null ? date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : null;
            }
            case 2, 3, 4 -> valor = (String) value;
            case 5 -> Double.valueOf((Double) value).toString();
        }
        textField.setText(valor);
        return textField;
    }
    
}
