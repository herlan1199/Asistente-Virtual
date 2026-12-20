package com.tuapp.asistenteinfantil.safety

import org.junit.Assert.*
import org.junit.Test

class SafetyFilterTest {
    @Test fun blocksPersonalDataBeforeNetworkUse() {
        assertTrue(SafetyFilter.shouldBlockInput("mi correo es nina@example.com"))
        assertTrue(SafetyFilter.shouldBlockInput("mi teléfono es 555 123 4567"))
    }

    @Test fun flagsChildSafetyDisclosure() {
        assertTrue(SafetyFilter.shouldBlockInput("me pegan en casa"))
        assertTrue(SafetyFilter.shouldBlockInput("no quiero vivir"))
    }

    @Test fun allowsOrdinaryLearningQuestion() {
        assertFalse(SafetyFilter.shouldBlockInput("¿Cuántos planetas hay en el sistema solar?"))
    }

    @Test fun sanitizesUnsafeProviderOutput() {
        assertEquals(SafetyFilter.SAFE_REPLY, SafetyFilter.sanitize("contenido porno"))
    }
}
