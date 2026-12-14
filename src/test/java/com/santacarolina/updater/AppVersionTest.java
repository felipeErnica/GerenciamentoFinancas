package com.santacarolina.updater;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AppVersionTest {

    @Test
    void parsesAndComparesSemVerCorrectly() {
        AppVersion v100 = AppVersion.parse("1.0.0");
        AppVersion v101 = AppVersion.parse("1.0.1");
        AppVersion v120 = AppVersion.parse("1.2.0");
        AppVersion v1100 = AppVersion.parse("1.10.0");
        AppVersion v200 = AppVersion.parse("v2.0");

        assertTrue(v101.isNewerThan(v100));
        assertTrue(v120.isNewerThan(v101));
        assertTrue(v1100.isNewerThan(v120));
        assertTrue(v200.isNewerThan(v1100));
        assertFalse(v100.isNewerThan(v100));
        assertEquals(AppVersion.parse("1.2.0"), AppVersion.parse("1.2-SNAPSHOT"));
    }

    @Test
    void rejectsInvalidVersionStrings() {
        assertThrows(IllegalArgumentException.class, () -> AppVersion.parse(""));
        assertThrows(IllegalArgumentException.class, () -> AppVersion.parse("abc"));
        assertThrows(IllegalArgumentException.class, () -> AppVersion.parse("1.2.3.4"));
        assertThrows(IllegalArgumentException.class, () -> AppVersion.parse("-1.0.0"));
    }

    @Test
    void readsCurrentVersionFromGeneratedAppInfo() {
        AppVersion current = AppVersion.current();
        assertTrue(current.getMajor() >= 1, "Esperava versão >= 1.0.0, obteve " + current);
    }

}
