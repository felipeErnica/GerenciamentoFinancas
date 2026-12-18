package com.santacarolina.util;

import java.awt.Component;
import java.awt.Desktop;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.formdev.flatlaf.util.SystemFileChooser;

public class FileManager {

    private static final Logger logger = LogManager.getLogger(FileManager.class);

    public static Optional<String> getFile(String path) {
        SystemFileChooser chooser = createDocumentChooser(path);

        int result = chooser.showOpenDialog(getActiveWindow());
        if (result == SystemFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            String selectedPath = chooser.getSelectedFile().getAbsolutePath();
            return Optional.of(PathResolver.toStoredPath(selectedPath));
        }
        return Optional.empty();
    }

    public static Optional<File> getLocalFile(String path, String title, String filterDescription, String... extensions) {
        SystemFileChooser chooser = createFilteredChooser(path, title, false, filterDescription, extensions);

        int result = chooser.showOpenDialog(getActiveWindow());
        if (result == SystemFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            return Optional.of(chooser.getSelectedFile());
        }
        return Optional.empty();
    }

    public static List<File> getMultipleFiles(String path, String title, String filterDescription, String... extensions) {
        SystemFileChooser chooser = createFilteredChooser(path, title, true, filterDescription, extensions);

        int result = chooser.showOpenDialog(getActiveWindow());
        if (result == SystemFileChooser.APPROVE_OPTION) {
            File[] selectedFiles = chooser.getSelectedFiles();
            if (selectedFiles != null && selectedFiles.length > 0) {
                return Arrays.asList(selectedFiles);
            }
            if (chooser.getSelectedFile() != null) {
                return List.of(chooser.getSelectedFile());
            }
        }
        return Collections.emptyList();
    }

    public static Optional<String> getDirectory(String path, String title) {
        SystemFileChooser chooser = createDirectoryChooser(path, title);

        int result = chooser.showOpenDialog(getActiveWindow());
        if (result == SystemFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            String selectedPath = chooser.getSelectedFile().getAbsolutePath();
            return Optional.of(PathResolver.toStoredPath(selectedPath));
        }
        return Optional.empty();
    }

    public static Optional<String> getDirectory(String title) {
        return getDirectory(null, title);
    }

    public static void openFile(String path) {
        if (StringUtils.isBlank(path)) {
            showFileNotFoundDialog();
            return;
        }

        String localPath = PathResolver.toLocalPath(path);
        Path filePath;
        try {
            filePath = Paths.get(localPath);
        } catch (InvalidPathException e) {
            logger.error("Caminho inválido ao tentar abrir arquivo '{}': {}", path, e.getMessage());
            showFileNotFoundDialog();
            return;
        }

        if (!Files.exists(filePath)) {
            logger.warn("Arquivo não encontrado: '{}' (resolvido para '{}')", path, localPath);
            showFileNotFoundDialog();
            return;
        }

        File file = filePath.toFile();
        Thread openThread = new Thread(() -> openFileInSystem(file), "file-opener");
        openThread.setDaemon(true);
        openThread.start();
    }

    private static void openFileInSystem(File file) {
        try {
            if (PathResolver.isLinux()) {
                if (openWithXdgOpen(file)) return;
            }

            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(file);
                return;
            }

            logger.error("Abertura de arquivos não suportada pelo ambiente desktop para: {}", file.getAbsolutePath());
            showOpenErrorDialog();
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
            logger.error("Falha ao abrir arquivo '{}': {}", file.getAbsolutePath(), e.getMessage(), e);
            showOpenErrorDialog();
        }
    }

    private static boolean openWithXdgOpen(File file) {
        try {
            Process process = new ProcessBuilder("xdg-open", file.getAbsolutePath())
                    .redirectInput(ProcessBuilder.Redirect.from(new File("/dev/null")))
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            // Aguarda brevemente para detectar falha imediata do xdg-open sem travar o app
            if (process.waitFor(2, java.util.concurrent.TimeUnit.SECONDS) && process.exitValue() != 0) {
                logger.warn("xdg-open retornou código {} para '{}'", process.exitValue(), file.getAbsolutePath());
                return false;
            }
            return true;
        } catch (IOException e) {
            logger.warn("xdg-open indisponível ({}), tentando Desktop.open.", e.getMessage());
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return true;
        }
    }

    static SystemFileChooser createBaseChooser(String initialPath, String title) {
        SystemFileChooser chooser = new SystemFileChooser(PathResolver.resolveInitialDirectory(initialPath));
        chooser.setDialogTitle(title);
        chooser.setApproveButtonText("Abrir");
        return chooser;
    }

    static SystemFileChooser createDocumentChooser(String initialPath) {
        SystemFileChooser chooser = createBaseChooser(initialPath, "Selecionar Arquivo");
        chooser.setFileSelectionMode(SystemFileChooser.FILES_ONLY);
        chooser.setAcceptAllFileFilterUsed(true);
        chooser.addChoosableFileFilter(new SystemFileChooser.FileNameExtensionFilter("Arquivo PDF", "pdf"));
        chooser.addChoosableFileFilter(new SystemFileChooser.FileNameExtensionFilter("Arquivos JPEG/PNG", "jpg", "jpeg", "png"));
        chooser.setFileFilter(chooser.getAcceptAllFileFilter());
        return chooser;
    }

    static SystemFileChooser createFilteredChooser(
            String initialPath,
            String title,
            boolean multiSelection,
            String filterDescription,
            String... extensions
    ) {
        SystemFileChooser chooser = createBaseChooser(initialPath, title);
        chooser.setFileSelectionMode(SystemFileChooser.FILES_ONLY);
        chooser.setMultiSelectionEnabled(multiSelection);
        chooser.setAcceptAllFileFilterUsed(true);
        if (extensions != null && extensions.length > 0) {
            SystemFileChooser.FileNameExtensionFilter filter =
                    new SystemFileChooser.FileNameExtensionFilter(filterDescription, extensions);
            chooser.addChoosableFileFilter(filter);
            chooser.setFileFilter(filter);
        }
        return chooser;
    }

    static SystemFileChooser createDirectoryChooser(String initialPath, String title) {
        SystemFileChooser chooser = createBaseChooser(initialPath, title);
        chooser.setFileSelectionMode(SystemFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        return chooser;
    }

    private static Component getActiveWindow() {
        Window window = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        return window;
    }

    private static void showFileNotFoundDialog() {
        runOnEdt(() -> JOptionPane.showMessageDialog(
                getActiveWindow(),
                "Arquivo não encontrado!",
                "Erro!",
                JOptionPane.ERROR_MESSAGE
        ));
    }

    private static void showOpenErrorDialog() {
        runOnEdt(() -> JOptionPane.showMessageDialog(
                getActiveWindow(),
                "Não foi possível abrir o arquivo!",
                "Erro!",
                JOptionPane.ERROR_MESSAGE
        ));
    }

    private static void runOnEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }

}
