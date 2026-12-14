package com.santacarolina.updater;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.santacarolina.util.AppIcon;

import net.miginfocom.swing.MigLayout;

public class UpdateDialog {

    private static final Logger logger = LogManager.getLogger(UpdateDialog.class);

    private final UpdateService updateService;
    private final AppVersion currentVersion;
    private final ReleaseManifest manifest;

    private JDialog dialog;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private JButton updateButton;
    private JButton cancelButton;
    private boolean updating;

    public UpdateDialog(UpdateService updateService, AppVersion currentVersion, ReleaseManifest manifest) {
        this.updateService = updateService;
        this.currentVersion = currentVersion;
        this.manifest = manifest;
        initComponents();
    }

    private void initComponents() {
        Window owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        dialog = new JDialog(owner, "Atualização Disponível", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setIconImage(AppIcon.paintIcon(new FlatSVGIcon("icon/download_icon.svg")).getImage());
        dialog.setResizable(false);
        dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (updating) return;
                handleCancelOrExit();
            }
        });

        String headerText = manifest.mandatory()
                ? "Uma atualização obrigatória está disponível!"
                : "Uma nova versão está disponível!";
        JLabel titleLabel = new JLabel(headerText);
        titleLabel.setFont(titleLabel.getFont().deriveFont(java.awt.Font.BOLD, 15f));

        String versionInfo = String.format(
                "Versão atual: %s   →   Nova versão: %s%s",
                currentVersion,
                manifest.version(),
                StringUtils.isBlank(manifest.releaseDate()) ? "" : "  (" + manifest.releaseDate() + ")"
        );
        JLabel versionLabel = new JLabel(versionInfo);

        JTextArea changelogArea = new JTextArea(
                StringUtils.isBlank(manifest.changelog())
                        ? "Melhorias gerais e correções de estabilidade."
                        : manifest.changelog()
        );
        changelogArea.setEditable(false);
        changelogArea.setLineWrap(true);
        changelogArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(changelogArea);
        scrollPane.setPreferredSize(new Dimension(440, 130));

        statusLabel = new JLabel(manifest.mandatory()
                ? "Atualize para continuar utilizando o sistema."
                : "Deseja baixar e instalar a atualização agora?");

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setVisible(false);

        JPanel content = new JPanel(new MigLayout("insets 16, wrap 1, fillx", "[grow, fill]", "[]6[]12[]10[]6[]"));
        content.add(titleLabel);
        content.add(versionLabel);
        content.add(new JLabel("Novidades desta versão:"));
        content.add(scrollPane, "grow");
        content.add(statusLabel);
        content.add(progressBar);

        updateButton = new JButton("Atualizar agora", AppIcon.paintIcon(new FlatSVGIcon("icon/download_icon.svg")));
        updateButton.setPreferredSize(new Dimension(180, 32));
        updateButton.addActionListener(e -> startUpdate());

        cancelButton = new JButton(manifest.mandatory() ? "Sair" : "Mais tarde");
        cancelButton.setPreferredSize(new Dimension(140, 32));
        cancelButton.addActionListener(e -> handleCancelOrExit());

        JPanel buttonPane = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        buttonPane.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        buttonPane.add(updateButton);
        buttonPane.add(cancelButton);

        dialog.setLayout(new BorderLayout());
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(buttonPane, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
    }

    public void showDialog() {
        dialog.setVisible(true);
    }

    private void handleCancelOrExit() {
        if (manifest.mandatory()) {
            dialog.dispose();
            System.exit(0);
        } else {
            dialog.dispose();
        }
    }

    private void startUpdate() {
        Optional<Path> baseInstallDirOpt = UpdateApplier.detectInstallBaseDir();
        if (baseInstallDirOpt.isEmpty()) {
            JOptionPane.showMessageDialog(
                    dialog,
                    "O aplicativo está sendo executado em modo de desenvolvimento.\n"
                            + "Instale a aplicação com './gradlew installApp' ou pelo script de instalação para usar o auto-updater.",
                    "Atualização indisponível neste modo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Path baseInstallDir = baseInstallDirOpt.get();
        updating = true;
        updateButton.setEnabled(false);
        cancelButton.setEnabled(false);
        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        progressBar.setString("Preparando...");
        dialog.pack();

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                updateService.downloadAndStage(manifest, baseInstallDir, (status, downloaded, total) ->
                        SwingUtilities.invokeLater(() -> {
                            statusLabel.setText(status);
                            if (total > 0) {
                                int percent = (int) Math.min(100, (downloaded * 100L) / total);
                                progressBar.setIndeterminate(false);
                                progressBar.setValue(percent);
                                progressBar.setString(percent + "%");
                            } else {
                                progressBar.setIndeterminate(true);
                                progressBar.setString(status);
                            }
                        })
                );

                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("Aplicando atualização e reiniciando...");
                    progressBar.setIndeterminate(true);
                    progressBar.setString("Reiniciando...");
                });

                UpdateApplier.applyAndRestart(baseInstallDir);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    logger.error("Falha ao aplicar atualização: {}", cause.getMessage(), cause);
                    updating = false;
                    updateButton.setEnabled(true);
                    cancelButton.setEnabled(true);
                    progressBar.setVisible(false);
                    statusLabel.setText("Falha na atualização. Tente novamente.");
                    dialog.pack();
                    JOptionPane.showMessageDialog(
                            dialog,
                            "Não foi possível concluir a atualização:\n" + cause.getMessage(),
                            "Erro na Atualização",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        worker.execute();
    }

}
