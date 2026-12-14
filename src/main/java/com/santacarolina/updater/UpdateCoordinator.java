package com.santacarolina.updater;

import java.util.Optional;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class UpdateCoordinator {

    private static final Logger logger = LogManager.getLogger(UpdateCoordinator.class);

    private UpdateCoordinator() {}

    /**
     * Verifica atualizações em background na inicialização sem travar o login.
     * Se houver atualização disponível (obrigatória ou opcional), abre o diálogo modal.
     */
    public static void checkOnStartupAsync() {
        Thread checker = new Thread(() -> {
            UpdateService service = new UpdateService();
            AppVersion current = AppVersion.current();
            try {
                Optional<ReleaseManifest> update = service.checkForUpdate(current);
                if (update.isPresent()) {
                    ReleaseManifest manifest = update.get();
                    logger.info("Nova versão detectada: {} (atual: {}, obrigatória: {})",
                            manifest.version(), current, manifest.mandatory());
                    SwingUtilities.invokeLater(() -> new UpdateDialog(service, current, manifest).showDialog());
                }
            } catch (UpdateException e) {
                logger.warn("Verificação de atualização ignorada na inicialização: {}", e.getMessage());
            }
        }, "update-checker-startup");
        checker.setDaemon(true);
        checker.start();
    }

    /**
     * Verificação manual disparada pelo usuário na interface principal.
     */
    public static void checkManuallyAsync() {
        Thread checker = new Thread(() -> {
            UpdateService service = new UpdateService();
            AppVersion current = AppVersion.current();
            try {
                Optional<ReleaseManifest> update = service.checkForUpdate(current);
                SwingUtilities.invokeLater(() -> {
                    if (update.isPresent()) {
                        new UpdateDialog(service, current, update.get()).showDialog();
                    } else {
                        JOptionPane.showMessageDialog(
                                null,
                                "Você já está na versão mais recente (" + current + ").",
                                "Atualizações",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                });
            } catch (UpdateException e) {
                logger.warn("Falha na verificação manual de atualizações: {}", e.getMessage());
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                        null,
                        "Não foi possível verificar atualizações no servidor:\n" + e.getMessage(),
                        "Atualizações",
                        JOptionPane.WARNING_MESSAGE
                ));
            }
        }, "update-checker-manual");
        checker.setDaemon(true);
        checker.start();
    }

}
