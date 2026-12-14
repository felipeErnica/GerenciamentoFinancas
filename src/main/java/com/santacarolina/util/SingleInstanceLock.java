package com.santacarolina.util;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class SingleInstanceLock {

    private static final Logger logger = LogManager.getLogger(SingleInstanceLock.class);
    private static final String LOCK_FILE_NAME = "gerenciamento-financas.lock";

    private static FileChannel lockChannel;
    private static FileLock fileLock;

    private SingleInstanceLock() {}

    public static synchronized boolean tryAcquire() {
        return tryAcquire(resolveLockFilePath());
    }

    static synchronized boolean tryAcquire(Path lockFile) {
        if (fileLock != null && fileLock.isValid()) {
            return true;
        }
        try {
            if (lockFile.getParent() != null) {
                Files.createDirectories(lockFile.getParent());
            }
            FileChannel channel = FileChannel.open(
                    lockFile,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE
            );
            FileLock lock = channel.tryLock();
            if (lock == null) {
                channel.close();
                return false;
            }
            lockChannel = channel;
            fileLock = lock;
            Runtime.getRuntime().addShutdownHook(new Thread(SingleInstanceLock::release, "lock-release"));
            return true;
        } catch (OverlappingFileLockException e) {
            return false;
        } catch (IOException e) {
            logger.warn("Não foi possível criar trava de instância única em {}: {}", lockFile, e.getMessage());
            return true;
        }
    }

    public static synchronized void release() {
        try {
            if (fileLock != null && fileLock.isValid()) {
                fileLock.release();
            }
        } catch (IOException e) {
            logger.debug("Erro ao liberar trava de instância: {}", e.getMessage());
        } finally {
            fileLock = null;
            if (lockChannel != null) {
                try {
                    lockChannel.close();
                } catch (IOException e) {
                    logger.debug("Erro ao fechar canal de trava: {}", e.getMessage());
                } finally {
                    lockChannel = null;
                }
            }
        }
    }

    static Path resolveLockFilePath() {
        if (PathResolver.isLinux()) {
            String xdgRuntimeDir = System.getenv("XDG_RUNTIME_DIR");
            if (!StringUtils.isBlank(xdgRuntimeDir)) {
                return Paths.get(xdgRuntimeDir, LOCK_FILE_NAME);
            }
        }
        return Paths.get(System.getProperty("java.io.tmpdir"), LOCK_FILE_NAME);
    }

}
