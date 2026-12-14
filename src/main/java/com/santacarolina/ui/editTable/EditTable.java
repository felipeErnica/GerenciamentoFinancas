package com.santacarolina.ui.editTable;

import javax.swing.JTable;
import javax.swing.JTextField;

public class EditTable extends JTable {

    @Override
    public void changeSelection(int rowIndex, int columnIndex, boolean toggle, boolean extend) {
        super.changeSelection(rowIndex, columnIndex, toggle, extend);
        if (this.editCellAt(rowIndex, columnIndex)) {
            this.getEditorComponent().requestFocusInWindow();
            if (this.getEditorComponent() instanceof JTextField) {
                JTextField textField = (JTextField) this.getEditorComponent();
                textField.selectAll();
            }
        }
    }

}
