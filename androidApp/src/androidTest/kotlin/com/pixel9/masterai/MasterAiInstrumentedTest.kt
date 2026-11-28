package com.pixel9.masterai

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MasterAiInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appContextMatchesExpectedPackage() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.pixel9.masterai", ctx.packageName)
    }

    @Test
    fun splashOverlayDismissesAndNavigatesAcrossAllTabs() {
        // Wait for Compose splash overlay (either still visible or already auto-dismissing) to finish
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("master_ai_splash").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("Master enterprise AI").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Master enterprise AI").assertIsDisplayed()

        // Trends tab
        composeRule.onNodeWithText("Trends").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Live AI Trends & Radar").assertIsDisplayed()

        // Labs tab -> DPDP & PII sub-tab
        composeRule.onNodeWithText("Labs").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("AI Architect Interactive Labs").assertIsDisplayed()
        composeRule.onNodeWithText("DPDP & PII").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("India DPDP Act 2023 PII Gateway Tester").assertIsDisplayed()

        // Interview tab
        composeRule.onNodeWithText("Interview").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("AI Engineer Interview & JD Matrix").assertIsDisplayed()

        // Profile tab
        composeRule.onNodeWithText("Profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Portfolio Readiness").assertIsDisplayed()
        composeRule.onNodeWithText("Midnight Navy Mode").assertIsDisplayed()

        // Theme toggle works cleanly
        composeRule.onNodeWithContentDescription("Toggle Light or Dark Theme").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Master enterprise AI").assertIsDisplayed()
    }
}
