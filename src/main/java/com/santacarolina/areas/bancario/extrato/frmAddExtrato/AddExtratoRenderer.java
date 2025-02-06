package com.santacarolina.areas.bancario.extrato.frmAddExtrato;

import java.awt.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

import com.santacarolina.model.Extrato;
import com.santacarolina.util.StringConversor;

public class AddExtratoRenderer implements TableCellRenderer {

    private AddExtratoTableModel model;
    private DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
    private AddExtratoEditor editor;

    public AddExtratoRenderer(AddExtratoTableModel model, AddExtratoEditor editor) {
        this.model = model;
        this.editor = editor;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        if (isSelected) editCell(table, value, isSelected, row, column);
        JLabel label = (JLabel) renderer.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        Extrato extrato = model.getObject(row);
        switch (column) {
            case 0, 2 -> label.setHorizontalAlignment(SwingConstants.CENTER);
            case 1 -> {
                LocalDate date = (LocalDate) extrato.getDataTransacao();
                if (date == null) label.setText(null);
                else label.setText(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                label.setHorizontalAlignment(SwingConstants.CENTER);
            }
            case 3, 4 -> label.setHorizontalAlignment(SwingConstants.LEFT); 
            case 5 -> {
                label.setText(StringConversor.getCurrency(extrato.getValor()));
                label.setHorizontalAlignment(SwingConstants.LEFT);
            }
        }
        return label;
    }

    private void editCell(JTable table, Object value, boolean isSelected, int row, int column) {
        JTextField textField = (JTextField) editor.getTableCellEditorComponent(table, value, isSelected, row, column);
        textField.requestFocusInWindow();
    }

}
