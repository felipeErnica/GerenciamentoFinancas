package com.santacarolina.util;

import java.awt.AWTKeyStroke;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

import javax.swing.JPanel;
import javax.swing.KeyStroke;

public class FowardKeysUpdater {

    public static void addEnterKey(JPanel panel) {
        Set<AWTKeyStroke> fowardKeys = panel.getFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS);
        Set<AWTKeyStroke> newKeyStrokes = new HashSet<>(fowardKeys);
        newKeyStrokes.add(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0));
        panel.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, newKeyStrokes);
    }

}
