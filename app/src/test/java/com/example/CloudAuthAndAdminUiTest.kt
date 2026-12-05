package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.cloud.AppConfig
import com.example.cloud.DeviceGift
import com.example.cloud.FeedbackCategory
import com.example.cloud.FeedbackStatus
import com.example.cloud.RemoteConfigViewModel
import com.example.cloud.UiState
import com.example.cloud.UserCloudProfile
import com.example.cloud.UserFeedback
import com.example.cloud.safeCurrentFirebaseUser
import com.example.data.CpuMode
import com.example.data.HardwareTelemetry
import com.example.ui.components.AdminGiftReceivedDialog
import com.example.ui.components.CloudAccountAndFeedbackSection
import com.example.ui.components.CloudSupportAndGiftsSection
import com.example.ui.components.MaintenanceBlockingOverlay
import com.example.ui.components.RemoteAdminBannerCard
import com.example.ui.components.TurboAuthScreen
import com.example.ui.theme.TurboGameXTheme
import com.example.viewmodel.AdminGiftNotice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CloudAuthAndAdminUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `auth screen shows Google sign in button`() {
        composeTestRule.setContent {
            TurboGameXTheme {
                TurboAuthScreen(onAuthSuccess = {})
            }
        }
        composeTestRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Sign in with Google").assertIsDisplayed()
    }

    @Test
    fun `remote admin banner renders announcement and invokes recommended cpu mode`() {
        var appliedMode: CpuMode? = null
        val cfg = AppConfig(
            bannerEnabled = true,
            bannerTitle = "Season 5 Boost",
            bannerMessage = "Use Acceleration mode for 120Hz",
            recommendedCpuMode = "ACCELERATION"
        )
        composeTestRule.setContent {
            TurboGameXTheme {
                RemoteAdminBannerCard(
                    appConfig = cfg,
                    onApplyRecommendedCpuMode = { appliedMode = it },
                    onOpenSupportInbox = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("remote_admin_banner_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Season 5 Boost").assertIsDisplayed()
        composeTestRule.onNodeWithText("ACCELERATION MODE").performClick()
        assertEquals(CpuMode.ACCELERATION, appliedMode)
    }

    @Test
    fun `maintenance overlay shows device suspension notice without sign out when signed out`() {
        val cfg = AppConfig(maintenanceMode = false)
        val deviceGift = DeviceGift(
            deviceId = "TX-9F2A-4B1C",
            giftId = "GIFT_1",
            bonusMinutes = 60,
            giftTitle = "Notice",
            deviceSuspended = true,
            adminNote = "Device paused for review"
        )
        composeTestRule.setContent {
            TurboGameXTheme {
                MaintenanceBlockingOverlay(
                    appConfig = cfg,
                    userProfile = null,
                    deviceGift = deviceGift,
                    deviceId = "TX-9F2A-4B1C",
                    isSignedIn = false,
                    isBootstrappedAdminUser = false,
                    onAdminBypass = {},
                    onSignOut = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("maintenance_blocking_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithText("Device Access Paused").assertIsDisplayed()
        composeTestRule.onNodeWithText("Device paused for review").assertIsDisplayed()
        composeTestRule.onNodeWithText("Device ID: TX-9F2A-4B1C").assertIsDisplayed()
        composeTestRule.onNodeWithTag("maintenance_sign_out_btn").assertDoesNotExist()
    }

    @Test
    fun `maintenance overlay shows bypass only for verified admin and handles sign out`() {
        var bypassed = false
        var signedOut = false
        val cfg = AppConfig(
            maintenanceMode = true,
            maintenanceMessage = "Upgrading X-Space servers"
        )
        composeTestRule.setContent {
            TurboGameXTheme {
                MaintenanceBlockingOverlay(
                    appConfig = cfg,
                    userProfile = UserCloudProfile(accountStatus = "ACTIVE"),
                    isSignedIn = true,
                    isBootstrappedAdminUser = true,
                    onAdminBypass = { bypassed = true },
                    onSignOut = { signedOut = true }
                )
            }
        }
        composeTestRule.onNodeWithTag("maintenance_blocking_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithText("Upgrading X-Space servers").assertIsDisplayed()
        composeTestRule.onNodeWithTag("maintenance_admin_bypass_btn").performClick()
        composeTestRule.onNodeWithTag("maintenance_sign_out_btn").performClick()
        assertTrue(bypassed)
        assertTrue(signedOut)
    }

    @Test
    fun `cloud support section shows Device ID, Gift Code redemption, and optional Google Sign-In`() {
        var redeemedCode = ""
        composeTestRule.setContent {
            TurboGameXTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    CloudSupportAndGiftsSection(
                        deviceId = "TX-9F2A-4B1C",
                        appConfigState = UiState.Success(AppConfig(turboRewardMinutes = 90)),
                        deviceGiftState = UiState.Success(
                            DeviceGift(
                                deviceId = "TX-9F2A-4B1C",
                                giftId = "GIFT_VIP",
                                bonusMinutes = 120,
                                giftTitle = "VIP Boost"
                            )
                        ),
                        claimedGiftIds = setOf("DEV_GIFT_VIP"),
                        isRedeemingCode = false,
                        giftCodeFeedback = null,
                        onRedeemGiftCode = { redeemedCode = it },
                        onApplyRecommendedCpuMode = {},
                        isSignedIn = false
                    )
                }
            }
        }
        composeTestRule.onNodeWithTag("turbo_device_id_text").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("TX-9F2A-4B1C").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gift_code_input").performScrollTo().performTextInput("turbo60")
        composeTestRule.onNodeWithTag("btn_redeem_gift_code").performScrollTo().performClick()
        assertEquals("TURBO60", redeemedCode)
        composeTestRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `admin gift dialog shows bonus minutes and dismisses`() {
        var dismissed = false
        val notice = AdminGiftNotice(
            giftId = "DEV_G1",
            title = "Weekend Turbo Gift",
            message = "Enjoy 2 hours of boost!",
            bonusMinutes = 120,
            sourceLabel = "Device Gift"
        )
        composeTestRule.setContent {
            TurboGameXTheme {
                AdminGiftReceivedDialog(
                    notice = notice,
                    onDismiss = { dismissed = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Weekend Turbo Gift").assertIsDisplayed()
        composeTestRule.onNodeWithText("+120 MIN TURBO TIME").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_dismiss_admin_gift").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun `cloud feedback form validates minimum length and renders admin reply`() {
        var submittedMsg = ""
        val existingTicket = UserFeedback(
            id = "fb_1",
            userId = "u1",
            category = "ADS",
            message = "Reward cooldown is too long",
            status = "RESOLVED",
            adminReply = "Fixed in v1.1!"
        )
        composeTestRule.setContent {
            TurboGameXTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    CloudAccountAndFeedbackSection(
                        userEmail = "player@example.com",
                        userDisplayName = "Player One",
                        telemetry = HardwareTelemetry(deviceModel = "Pixel 9"),
                        userProfileState = UiState.Success(UserCloudProfile(totalBoostCount = 5, adsWatchedCount = 2)),
                        feedbackState = UiState.Success(listOf(existingTicket)),
                        isSyncing = false,
                        cloudActionMessage = null,
                        onSyncNow = {},
                        onSubmitFeedback = { _, msg, done ->
                            submittedMsg = msg
                            done()
                        },
                        onDeleteFeedback = {},
                        onBeforeSignOut = {},
                        onSignOutComplete = {}
                    )
                }
            }
        }

        // Empty submit shows inline validation error and does not invoke callback
        composeTestRule.onNodeWithTag("btn_submit_feedback").performScrollTo().performClick()
        assertEquals("", submittedMsg)
        composeTestRule.onNodeWithText("Please enter at least 3 characters.").performScrollTo().assertIsDisplayed()

        // Valid input submits cleanly
        composeTestRule.onNodeWithTag("feedback_message_input").performScrollTo().performTextInput("FPS is super smooth")
        composeTestRule.onNodeWithTag("btn_submit_feedback").performScrollTo().performClick()
        assertEquals("FPS is super smooth", submittedMsg)

        // Existing ticket and admin reply render
        composeTestRule.onNodeWithText("Admin Reply: Fixed in v1.1!").performScrollTo().assertIsDisplayed()
        assertEquals(FeedbackCategory.ADS, existingTicket.resolvedCategory())
        assertEquals(FeedbackStatus.RESOLVED, existingTicket.resolvedStatus())
    }

    @Test
    fun `uninitialized firebase config degrades safely without crashing`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        assertNull(safeCurrentFirebaseUser(context))

        val vm = RemoteConfigViewModel(repository = null, deviceId = "TX-1234-ABCD")
        assertTrue(vm.appConfigState.value is UiState.Error)
        assertEquals(UiState.Success(null), vm.deviceGiftState.value)

        var granted = false
        vm.redeemGiftCode("TURBO60", emptySet()) { _, _, _, _ -> granted = true }
        assertTrue(!granted)
        assertEquals("Firebase Cloud is not configured in this build.", vm.giftCodeFeedback.value)
    }
}
