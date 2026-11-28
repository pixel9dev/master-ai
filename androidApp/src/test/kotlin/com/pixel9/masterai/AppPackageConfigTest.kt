package com.pixel9.masterai

import org.junit.Assert.assertEquals
import org.junit.Test

class AppPackageConfigTest {

    @Test
    fun androidEntryPointsUseExpectedPublicPackage() {
        assertEquals("com.pixel9.masterai", MainActivity::class.java.`package`?.name)
        assertEquals("com.pixel9.masterai.MainActivity", MainActivity::class.java.name)
        assertEquals("com.pixel9.masterai.MasterAiApplication", MasterAiApplication::class.java.name)
    }
}
