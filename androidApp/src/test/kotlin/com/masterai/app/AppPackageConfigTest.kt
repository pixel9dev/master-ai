package com.masterai.app

import org.junit.Assert.assertEquals
import org.junit.Test

class AppPackageConfigTest {

    @Test
    fun androidEntryPointsUseExpectedPublicPackage() {
        assertEquals("com.masterai.app", MainActivity::class.java.`package`?.name)
        assertEquals("com.masterai.app.MainActivity", MainActivity::class.java.name)
        assertEquals("com.masterai.app.MasterAiApplication", MasterAiApplication::class.java.name)
    }
}
