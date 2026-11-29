package com.example.core

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.example.core.ui.CoreTheme
import com.example.core.ui.DhikrTrackerToolScreen
import com.example.core.ui.EsmaToolScreen
import com.example.core.ui.KazaToolScreen
import com.example.core.ui.KhatamTrackerScreen
import com.example.core.ui.SupportStrip
import com.example.data.local.KazaEntity
import com.example.ui.WorshipViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Opens the screens changed in versions 18–19 and presses their main buttons, so a crash or a
 * broken button shows up before release. A tall screen keeps every list row composed.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-w411dp-h2400dp")
class ScreensSmokeTest {

    @get:Rule val compose = createComposeRule()

    @Before
    fun clean() {
        val c = ApplicationProvider.getApplicationContext<Application>()
        c.getSharedPreferences("core_kaza_log", 0).edit().clear().commit()
        c.getSharedPreferences("core_dhikr", 0).edit().clear().commit()
    }

    @Test
    fun `qada screen makes up prayers and switches to fasts`() {
        var record by mutableStateOf(KazaEntity(fajrCount = 3, dhuhrCount = 2, fastingCount = 5))
        compose.setContent { CoreTheme { KazaToolScreen(record = record, onUpdate = { record = it }, onBack = {}) } }

        compose.onAllNodesWithText("Prayed")[0].performClick()
        compose.waitForIdle()
        assertEquals(2, record.fajrCount)

        compose.onNodeWithText("I made up a full day").performClick()
        compose.waitForIdle()
        assertEquals(1, record.fajrCount)
        assertEquals(1, record.dhuhrCount)
        compose.onNodeWithText("3 made up so far").assertExists()

        compose.onNodeWithText("Fasts").performClick()
        compose.onNodeWithText("I fasted a make-up fast today").performClick()
        compose.waitForIdle()
        assertEquals(4, record.fastingCount)
        compose.onNodeWithText("Fasting tracker").assertDoesNotExist()
    }

    @Test
    fun `a name of allah opens its dhikr counter with the abjad target`() {
        compose.setContent { CoreTheme { EsmaToolScreen(emptySet(), { _, _, _, _, _, _ -> }, onBack = {}) } }
        compose.onAllNodesWithContentDescription("Dhikr")[0].performClick()
        compose.onNodeWithText("of 66").assertExists()
        compose.onRoot().performTouchInput { click(center) }
        compose.onRoot().performTouchInput { click(center) }
        compose.onNodeWithText("2").assertExists()
        compose.onNodeWithText("Reset").performClick()
        compose.onNodeWithText("0").assertExists()
    }

    @Test
    fun `dhikr tracker opens`() {
        compose.setContent { CoreTheme { DhikrTrackerToolScreen(onBack = {}, onOpenDhikr = {}) } }
        compose.waitForIdle()
    }

    @Test
    fun `support card calls the support page`() {
        var opened = false
        compose.setContent { CoreTheme { SupportStrip(dark = true, onSupport = { opened = true }) } }
        compose.onNodeWithText("Keep this app free and ad-free").performClick()
        assertTrue(opened)
    }

    @Test
    fun `khatm tracker shows progress and opens the go to sheet`() {
        val vm = WorshipViewModel(ApplicationProvider.getApplicationContext())
        var opened = -1
        compose.setContent { CoreTheme { KhatamTrackerScreen(viewModel = vm, onNavigateBack = {}, onOpenPageReader = { opened = it }, language = "en") } }
        compose.onNodeWithText("Continue from page 1").performClick()
        assertEquals(1, opened)
        compose.onAllNodesWithText("Page")[0].performClick()
        compose.onNodeWithText("Open page").assertExists()
    }
}
