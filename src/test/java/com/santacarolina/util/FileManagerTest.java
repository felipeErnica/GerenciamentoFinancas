package com.santacarolina.util;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.formdev.flatlaf.util.SystemFileChooser;

class FileManagerTest {

    @Test
    void configuresDocumentChooserWithSystemFileChooser(@TempDir Path tempDir) {
        SystemFileChooser chooser = FileManager.createDocumentChooser(tempDir.toString());

        assertEquals("Selecionar Arquivo", chooser.getDialogTitle());
        assertEquals("Abrir", chooser.getApproveButtonText());
        assertEquals(tempDir.toFile(), chooser.getCurrentDirectory());
        assertEquals(SystemFileChooser.FILES_ONLY, chooser.getFileSelectionMode());
        assertTrue(chooser.isAcceptAllFileFilterUsed());
        assertEquals(chooser.getAcceptAllFileFilter(), chooser.getFileFilter());
        assertEquals(3, chooser.getChoosableFileFilters().length);
    }

    @Test
    void configuresMultiFileAndDirectoryChoosers(@TempDir Path tempDir) {
        SystemFileChooser xmlChooser = FileManager.createFilteredChooser(
                tempDir.toString(), "Importar NFe", true, "Arquivo XML", "xml"
        );
        assertTrue(xmlChooser.isMultiSelectionEnabled());
        assertEquals("Importar NFe", xmlChooser.getDialogTitle());
        assertInstanceOf(SystemFileChooser.FileNameExtensionFilter.class, xmlChooser.getFileFilter());

        SystemFileChooser dirChooser = FileManager.createDirectoryChooser(tempDir.toString(), "Selecionar Pasta");
        assertEquals(SystemFileChooser.DIRECTORIES_ONLY, dirChooser.getFileSelectionMode());
        assertFalse(dirChooser.isAcceptAllFileFilterUsed());
    }

}
