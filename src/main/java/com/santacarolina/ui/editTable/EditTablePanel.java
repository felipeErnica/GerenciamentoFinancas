package com.santacarolina.ui.editTable;

import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.santacarolina.ui.TablePanel;

public class EditTablePanel {

    private TablePanel panel;
    private EditTable table;
    private EditPopupMenu editPopupMenu;
    private JPopupMenu popupMenu;
    private final KeyStroke backspaceKs = KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0, false);
    private final KeyStroke pasteKs = KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK, false);
    private final KeyStroke cutKs = KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK, false);

    public EditTablePanel() { initComponents(); }

    private void initComponents() {
        table = new EditTable();
        panel = new TablePanel(table);
        editPopupMenu = new EditPopupMenu();
        popupMenu = editPopupMenu.getPopupMenu();
        panel.setPopupMenu(popupMenu);
        table.setColumnSelectionAllowed(true);
    }

    public void setCutAction(ActionListener cutAction) {
        table.registerKeyboardAction(cutAction, cutKs, JComponent.WHEN_FOCUSED);
        editPopupMenu.getCutItem().addActionListener(cutAction);
    }

    public void setBackspaceAction(ActionListener backspaceAction) {
        table.registerKeyboardAction(backspaceAction,backspaceKs,JComponent.WHEN_FOCUSED);
    }

    public void setPasteAction(ActionListener pasteAction) {
        table.registerKeyboardAction(pasteAction, pasteKs, JComponent.WHEN_FOCUSED);
        editPopupMenu.getPasteItem().addActionListener(pasteAction);
    }

    public void setDelAction(ActionListener delAction) { panel.setDelAction(delAction); }
    public JTable getTable() { return table; }
    public JScrollPane getTableScrollPane() { return panel.getTableScrollPane(); }

    private class EditPopupMenu {

        private JPopupMenu popupMenu;
        private JMenuItem pasteItem;
        private JMenuItem cutItem;

        public EditPopupMenu() {
            this.popupMenu = panel.getPopupMenu();
            initComponents();
        }

        private void initComponents() {
            pasteItem = new JMenuItem("Colar", new FlatSVGIcon("icon/paste_icon.svg", 0.7f));
            cutItem = new JMenuItem("Cortar", new FlatSVGIcon("icon/cut_icon.svg", 0.7f));
            popupMenu.add(pasteItem);
            popupMenu.add(cutItem);
            popupMenu.pack();
        }

        public JPopupMenu getPopupMenu() { return popupMenu; }
        public JMenuItem getPasteItem() { return pasteItem; }
        public JMenuItem getCutItem() { return cutItem; }

    }

}
