package com.example

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.ui.screens.LegalDisclosureDialog
import com.example.ui.screens.SOUNDSGOOD_FULL_PLAY_URL
import com.example.ui.theme.SoundsGoodTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PersonalDisclosuresTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun aboutAndLegalShowsOfflineDisclosuresAndOpensGooglePlayFullLink() {
        val opened = mutableListOf<String>()
        var dismissed = false
        val browser = object : UriHandler {
            override fun openUri(uri: String) {
                opened.add(uri)
            }
        }

        rule.setContent {
            SoundsGoodTheme {
                CompositionLocalProvider(LocalUriHandler provides browser) {
                    LegalDisclosureDialog(onDismiss = { dismissed = true })
                }
            }
        }

        rule.onNodeWithText("SoundsGood Personal Edition").assertIsDisplayed()
        rule.onNodeWithText("Source-available · Personal Use Only").assertIsDisplayed()
        rule.onNodeWithTag("personal_get_full_button").assertIsDisplayed()
        rule.onNodeWithText("Get SoundsGood Full on Google Play").assertIsDisplayed()
        rule.onNodeWithTag("personal_legal_disclosures").assertIsDisplayed()
        rule.onNodeWithText("SoundsGood Personal Use Only License", substring = true).assertExists()

        rule.onNodeWithTag("personal_get_full_button").performClick()
        assertEquals(listOf(SOUNDSGOOD_FULL_PLAY_URL), opened)
        assertEquals(
            "https://play.google.com/store/apps/details?id=com.sulaimonao.soundsgood.full",
            opened.single()
        )

        rule.onNodeWithText("Close").performClick()
        assertTrue(dismissed)
    }
}
