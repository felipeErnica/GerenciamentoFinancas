package com.santacarolina.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LinuxCompatibilityTest {

    @Test
    void requiredResourcesExistOnClasspath() {
        ClassLoader cl = getClass().getClassLoader();
        assertNotNull(cl.getResource("icon/main_icon.svg"));
        assertNotNull(cl.getResource("icon/delete_icon.svg"));
        assertNotNull(cl.getResource("icon/paste_icon.svg"));
        assertNotNull(cl.getResource("themes/FlatLaf.properties"));
        assertNotNull(cl.getResource("log4j2.xml"));
    }

    @Test
    void swtIsNotPresentOnClasspath() {
        assertThrows(ClassNotFoundException.class, () -> Class.forName("org.eclipse.swt.widgets.Display"));
    }

}
