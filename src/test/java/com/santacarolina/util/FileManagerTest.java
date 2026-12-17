package com.santacarolina.util;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;

import javax.swing.JFileChooser;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.formdev.flatlaf.FlatLightLaf;

class FileManagerTest {

    @Test
    void createsChooserInDetailsViewWithLargerDimensions(@TempDir Path tempDir) throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "Requer ambiente gráfico para instanciar JFileChooser");

        SwingUtilities.invokeAndWait(() -> {
            FlatLightLaf.setup();
            JFileChooser chooser = FileManager.createBaseChooser(tempDir.toString(), "Selecionar Arquivo");

            assertEquals("Selecionar Arquivo", chooser.getDialogTitle());
            assertEquals(new Dimension(900, 600), chooser.getPreferredSize());
            assertNotNull(findTable(chooser), "Esperava JTable interna do modo detalhado");
        });
    }

    private static JTable findTable(Container container) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JTable table) {
                return table;
            }
            if (comp instanceof Container child) {
                JTable found = findTable(child);
                if (found != null) return found;
            }
        }
        return null;
    }

}
