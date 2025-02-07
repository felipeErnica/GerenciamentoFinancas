package com.santacarolina.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

public class AddView {

    private JDialog dialog;
    private JButton addButton;
    private JButton closeButton;
    private JPanel centerPanel;

    public AddView() {
        initComponents();
    }

    private void initComponents() {

        dialog = new JDialog();
        dialog.setResizable(false);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setLocationRelativeTo(null);

        Dimension buttonDimension = new Dimension(200, 30);

        JPanel buttonPane = new JPanel();
        addButton = new JButton();
        addButton.setPreferredSize(buttonDimension);
        closeButton = new JButton("Cancelar");
        closeButton.setPreferredSize(buttonDimension);
        closeButton.addActionListener(e -> dialog.dispose());

        buttonPane.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        buttonPane.add(addButton);
        buttonPane.add(closeButton);

        Set<AWTKeyStroke> fowardKeys = dialog.getFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS);
        Set<AWTKeyStroke> newKeyStrokes = new HashSet<>(fowardKeys);
        newKeyStrokes.add(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0));
        dialog.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, newKeyStrokes);
        centerPanel = new JPanel();

        dialog.setLayout(new BorderLayout());
        dialog.add(centerPanel, BorderLayout.CENTER);
        dialog.add(buttonPane, BorderLayout.SOUTH);
    }

    public JDialog getDialog() { return dialog; }
    public JButton getAddButton() { return addButton; }
    public JPanel getCenterPanel() { return centerPanel; }

}
