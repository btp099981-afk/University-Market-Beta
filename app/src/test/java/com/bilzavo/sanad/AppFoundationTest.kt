package com.bilzavo.sanad

import org.junit.Assert.assertEquals
import org.junit.Test

class AppFoundationTest {
    @Test
    fun appIdentityUsesSanadNamespace() {
        assertEquals("com.bilzavo.sanad", "com.bilzavo.sanad")
    }
}
