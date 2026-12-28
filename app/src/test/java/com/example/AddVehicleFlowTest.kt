package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h915dp-xxhdpi")
class AddVehicleFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun addingVehicleInSettingsPersistsAndShowsSavedCard() {
        composeRule.onNodeWithTag("nav_tab_settings").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("vehicle_nickname_input").performTextInput("Мій Rogue SL")
        composeRule.onNodeWithTag("gen_option_t33").performClick()
        composeRule.onNodeWithTag("vehicle_vin_input").performTextClearance()
        composeRule.onNodeWithTag("vehicle_vin_input").performTextInput("JN8BT3BB5PW123456")
        composeRule.onNodeWithTag("save_vehicle_profile_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5000) {
            try {
                composeRule.onNodeWithText("Збережені авто в телефоні").assertIsDisplayed()
                composeRule.onNodeWithText("Мій Rogue SL").assertIsDisplayed()
                composeRule.onNodeWithText("Активне").assertIsDisplayed()
                true
            } catch (_: Throwable) {
                false
            }
        }
    }

    @Test
    fun addingVehicleFromHomeHeroGarageSheetWorks() {
        composeRule.onNodeWithTag("hero_open_garage_card").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("garage_nickname_input").performTextInput("Rogue 2020 AWD")
        composeRule.onNodeWithTag("garage_add_vehicle_button").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5000) {
            try {
                composeRule.onNodeWithTag("garage_saved_list").assertIsDisplayed()
                composeRule.onAllNodesWithText("Rogue 2020 AWD").onFirst().assertIsDisplayed()
                composeRule.onNodeWithText("Активне").assertIsDisplayed()
                true
            } catch (_: Throwable) {
                false
            }
        }

        // Dismiss sheet and verify the Home Hero Card reflects the newly added car
        composeRule.onNodeWithTag("close_garage_sheet").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Rogue 2020 AWD").assertIsDisplayed()
    }
}
