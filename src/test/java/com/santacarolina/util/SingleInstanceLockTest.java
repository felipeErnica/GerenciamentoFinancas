package com.santacarolina.util;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SingleInstanceLockTest {

    @Test
    void acquiresAndReleasesLockCleanly(@TempDir Path tempDir) {
        Path lockFile = tempDir.resolve("test.lock");
        try {
            assertTrue(SingleInstanceLock.tryAcquire(lockFile));
            // Reaquisição no mesmo processo mantém trava ativa
            assertTrue(SingleInstanceLock.tryAcquire(lockFile));
        } finally {
            SingleInstanceLock.release();
        }
        // Após liberar, pode adquirir novamente
        try {
            assertTrue(SingleInstanceLock.tryAcquire(lockFile));
        } finally {
            SingleInstanceLock.release();
        }
    }

}
