package com.smartisan.weather.ui.startup

import android.content.Context
import android.content.res.Configuration
import android.graphics.Typeface
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.smartisan.weather.R
import com.smartisan.weather.ui.saveVerificationScreenshot
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherNoticeDialogTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun startupWaitsForExplicitConsentAndDispatchesItOnlyOnce() {
        var accepted = 0
        var rejected = 0
        compose.setContent {
            StartupNoticeDialog(onContinue = { accepted++ }, onExit = { rejected++ })
        }
        compose.onNodeWithTag("startup_notice_positive").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(0, accepted)
            assertEquals(0, rejected)
        }
        compose.onNodeWithTag("startup_notice_positive").performClick()
        compose.onNodeWithTag("startup_notice_positive").assertIsNotEnabled()
            .performTouchInput { click() }
        compose.runOnIdle {
            assertEquals(1, accepted)
            assertEquals(0, rejected)
        }
    }

    @Test
    fun exitDoesNotGrantConsent() {
        var accepted = 0
        var rejected = 0
        compose.setContent {
            StartupNoticeDialog(onContinue = { accepted++ }, onExit = { rejected++ })
        }
        compose.onNodeWithTag("startup_notice_negative").performClick()
        compose.runOnIdle {
            assertEquals(0, accepted)
            assertEquals(1, rejected)
        }
    }

    @Test
    fun startupRetainsTheOriginalResourceEmphasis() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val message = context.resources.getText(R.string.weather_startup_notice_message) as Spanned
        compose.setContent { StartupNoticeDialog(onContinue = {}, onExit = {}) }
        compose.waitForIdle()
        saveVerificationScreenshot("startup-light")
        val rendered = compose.onNodeWithText(message.toString()).fetchSemanticsNode()
            .config[SemanticsProperties.Text].single()
        val boldSpans = message.getSpans(0, message.length, StyleSpan::class.java)
            .filter { it.style and Typeface.BOLD != 0 }
        assertTrue("The notice's original bold passages must remain present", boldSpans.isNotEmpty())
        boldSpans.forEach { expected ->
            assertTrue(
                rendered.spanStyles.any {
                    it.start == message.getSpanStart(expected) &&
                        it.end == message.getSpanEnd(expected) &&
                        it.item.fontWeight == FontWeight.Bold
                },
            )
        }
    }

    @Test
    fun systemBackExitsWithoutGrantingConsent() {
        var accepted = 0
        var rejected = 0
        compose.setContent {
            StartupNoticeDialog(onContinue = { accepted++ }, onExit = { rejected++ })
        }
        compose.onNodeWithTag("startup_notice").assertIsDisplayed()
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        compose.runOnIdle {
            assertEquals(0, accepted)
            assertEquals(1, rejected)
        }
    }

    @Test
    fun longNoticeKeepsBothActionsVisible() {
        var accepted = 0
        compose.setContent {
            WeatherNoticeDialog(
                title = "使用说明",
                message = AnnotatedString("请阅读本应用的数据来源与定位说明。\n".repeat(100)),
                positiveText = "继续使用",
                negativeText = "退出",
                onPositive = { accepted++ },
                onNegative = {},
                tagPrefix = "long_notice",
            )
        }
        compose.onNodeWithTag("long_notice_negative").assertIsDisplayed()
        compose.onNodeWithTag("long_notice_positive").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, accepted) }
    }

    @Test
    fun locationSettingsRequiresItsOwnConfirmation() {
        var settingsOpened = 0
        var cancelled = 0
        compose.setContent {
            WeatherLocationDialog(
                onCancel = { cancelled++ },
                onSettings = { settingsOpened++ },
            )
        }
        compose.onNodeWithTag("location_notice_positive").performClick()
        compose.runOnIdle {
            assertEquals(1, settingsOpened)
            assertEquals(0, cancelled)
        }
    }

    @Test
    fun approximateLocationRemainsAnExplicitUsableChoice() {
        var approximate = 0
        var settings = 0
        compose.setContent {
            WeatherLocationDialog(
                notice = LocationNotice.PRECISION,
                onCancel = { approximate++ },
                onSettings = { settings++ },
            )
        }
        compose.onNodeWithTag("location_notice_positive").assertIsDisplayed()
        compose.onNodeWithTag("location_notice_negative").assertIsDisplayed()
        compose.waitForIdle()
        saveVerificationScreenshot("location-precision")
        compose.onNodeWithTag("location_notice_negative").performClick()
        compose.runOnIdle {
            assertEquals(1, approximate)
            assertEquals(0, settings)
        }
    }

    @Test
    fun deniedPermissionCanBeCancelledWithoutOpeningSettings() {
        var cancelled = 0
        var settings = 0
        compose.setContent {
            WeatherLocationDialog(
                notice = LocationNotice.PERMISSION,
                onCancel = { cancelled++ },
                onSettings = { settings++ },
            )
        }
        compose.onNodeWithTag("location_notice_negative").assertIsDisplayed()
        compose.waitForIdle()
        saveVerificationScreenshot("location-permission")
        compose.onNodeWithTag("location_notice_negative").performClick()
        compose.runOnIdle {
            assertEquals(1, cancelled)
            assertEquals(0, settings)
        }
    }

    @Test
    fun darkModeStartupNoticeRendersOpaqueBodyWithoutBackdropBleedThrough() {
        lateinit var nightContext: Context
        var density = 1f
        compose.setContent {
            val currentDensity = LocalDensity.current.density
            SideEffect { density = currentDensity }
            ProvideNightMode { context ->
                SideEffect { nightContext = context }
                Box(Modifier.fillMaxSize().background(Color(0xFF00E676))) {
                    StartupNoticeDialog(onContinue = {}, onExit = {})
                }
            }
        }
        compose.waitForIdle()
        saveVerificationScreenshot("startup-dark")

        val expectedBody = nightContext.getColor(R.color.app_surface_color)
        val expectedRaised = nightContext.getColor(R.color.app_surface_raised_color)
        val expectedAccent = nightContext.getColor(R.color.app_link_color)

        val dialogImage = compose.onNodeWithTag("startup_notice").captureToImage()
        val headerSampleX = (16f * density).toInt().coerceIn(4, dialogImage.width - 5)
        val headerSampleY = (24f * density).toInt().coerceIn(4, dialogImage.height - 5)
        assertColorClose(
            expected = expectedRaised,
            actual = pixelAt(dialogImage, headerSampleX, headerSampleY),
            label = "Dark-mode header surface must match app_surface_raised_color (#41464D)",
        )

        val bodySampleX = (8f * density).toInt().coerceIn(4, dialogImage.width - 5)
        val bodySampleY = dialogImage.height / 2
        assertColorClose(
            expected = expectedBody,
            actual = pixelAt(dialogImage, bodySampleX, bodySampleY),
            label = "Dark-mode middle body must be solid app_surface_color (#34373C) with zero backdrop bleed-through",
        )

        val positivePixels = pixels(compose.onNodeWithTag("startup_notice_positive").captureToImage())
        assertTrue(
            "Dark-mode primary action must render Smartisan orange accent (#FF7839)",
            positivePixels.any { colorsClose(expectedAccent, it, tolerance = 24) },
        )
    }

    @Test
    fun darkModeLocationButtonsRenderTactilePressedSurfaceAndDispatchOnce() {
        var cancelled = 0
        var settings = 0
        lateinit var nightContext: Context
        var density = 1f
        compose.setContent {
            val currentDensity = LocalDensity.current.density
            SideEffect { density = currentDensity }
            ProvideNightMode { context ->
                SideEffect { nightContext = context }
                WeatherLocationDialog(
                    notice = LocationNotice.PERMISSION,
                    onCancel = { cancelled++ },
                    onSettings = { settings++ },
                )
            }
        }
        compose.waitForIdle()
        saveVerificationScreenshot("location-dark")

        val expectedUnpressedBg = nightContext.getColor(R.color.app_surface_raised_color)
        val expectedUnpressedAccent = nightContext.getColor(R.color.app_link_color)
        val expectedPressedBg = nightContext.getColor(R.color.app_surface_pressed_color)
        val expectedPressedAccent = nightContext.getColor(R.color.app_link_pressed_color)

        val positiveNode = compose.onNodeWithTag("location_notice_positive").assertIsDisplayed()
        val unpressedImage = positiveNode.captureToImage()
        val bgSampleX = (12f * density).toInt().coerceIn(4, unpressedImage.width - 5)
        val bgSampleY = unpressedImage.height / 2
        assertColorClose(
            expected = expectedUnpressedBg,
            actual = pixelAt(unpressedImage, bgSampleX, bgSampleY),
            label = "Dark-mode idle button must match app_surface_raised_color (#41464D)",
        )
        val unpressedPixels = pixels(unpressedImage)
        assertTrue(
            "Dark-mode idle primary action must render app_link_color (#FF7839)",
            unpressedPixels.any { colorsClose(expectedUnpressedAccent, it, tolerance = 24) },
        )
        val unpressedWarmPeak = maxWarmGlyphGreenBlue(unpressedPixels)

        positiveNode.performTouchInput { down(center) }
        compose.waitForIdle()

        val pressedImage = positiveNode.captureToImage()
        assertColorClose(
            expected = expectedPressedBg,
            actual = pixelAt(pressedImage, bgSampleX, bgSampleY),
            label = "Dark-mode pressed button must use app_surface_pressed_color (#484D54) without white flash",
        )
        val pressedPixels = pixels(pressedImage)
        assertTrue(
            "Dark-mode pressed primary action must highlight with app_link_pressed_color (#FF9A6D)",
            pressedPixels.any { colorsClose(expectedPressedAccent, it, tolerance = 24) },
        )
        val pressedWarmPeak = maxWarmGlyphGreenBlue(pressedPixels)
        assertTrue(
            "Pressed dark-mode accent must brighten upward from #FF7839 to #FF9A6D (idle=$unpressedWarmPeak, pressed=$pressedWarmPeak)",
            pressedWarmPeak > unpressedWarmPeak + 20,
        )

        positiveNode.performTouchInput { up() }
        compose.runOnIdle {
            assertEquals(1, settings)
            assertEquals(0, cancelled)
        }
    }

    @Composable
    private fun ProvideNightMode(content: @Composable (Context) -> Unit) {
        val baseContext = LocalContext.current
        val baseConfiguration = LocalConfiguration.current
        val nightContext = remember(baseContext, baseConfiguration) {
            baseContext.createConfigurationContext(
                Configuration(baseConfiguration).apply {
                    uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                        Configuration.UI_MODE_NIGHT_YES
                },
            )
        }
        CompositionLocalProvider(
            LocalContext provides nightContext,
            LocalConfiguration provides nightContext.resources.configuration,
            LocalResources provides nightContext.resources,
        ) {
            content(nightContext)
        }
    }

    private fun pixels(image: ImageBitmap): IntArray =
        IntArray(image.width * image.height).also { image.readPixels(it) }

    private fun pixelAt(image: ImageBitmap, x: Int, y: Int): Int =
        pixels(image)[y * image.width + x]

    private fun maxWarmGlyphGreenBlue(pixels: IntArray): Int =
        pixels.maxOfOrNull { argb ->
            val r = (argb ushr 16) and 0xFF
            val g = (argb ushr 8) and 0xFF
            val b = argb and 0xFF
            if (r > 180 && r > b + 40) g + b else 0
        } ?: 0

    private fun colorsClose(expected: Int, actual: Int, tolerance: Int = 3): Boolean {
        val er = (expected ushr 16) and 0xFF
        val eg = (expected ushr 8) and 0xFF
        val eb = expected and 0xFF
        val ar = (actual ushr 16) and 0xFF
        val ag = (actual ushr 8) and 0xFF
        val ab = actual and 0xFF
        return abs(er - ar) <= tolerance && abs(eg - ag) <= tolerance && abs(eb - ab) <= tolerance
    }

    private fun assertColorClose(expected: Int, actual: Int, label: String, tolerance: Int = 3) {
        assertTrue(
            "$label (expected=#%08X, actual=#%08X)".format(expected, actual),
            colorsClose(expected, actual, tolerance),
        )
    }
}

