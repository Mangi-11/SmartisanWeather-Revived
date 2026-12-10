package com.smartisan.weather.ui.main

import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.smartisan.weather.R
import com.smartisan.weather.data.model.DailyForecast
import com.smartisan.weather.data.model.HourForecast
import com.smartisan.weather.data.model.Observe
import com.smartisan.weather.data.model.SavedCity
import com.smartisan.weather.data.model.Weather
import com.smartisan.weather.data.settings.WeatherSettings
import com.smartisan.weather.ui.saveVerificationScreenshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun citySwipeCommitsOnceAndCannotPassTheLastCity() {
        var state by mutableStateOf(sampleState())
        val selections = mutableListOf<Int>()
        compose.setContent {
            WeatherScreen(state, { selections += it; state = state.copy(currentIndex = it) }, {}, {}, {}, {}, { _, _ -> }, {}, {})
        }
        compose.onNodeWithTag("weather_city_pager").performTouchInput { swipeLeft() }
        compose.onNodeWithText("上海").assertIsDisplayed()
        compose.onNodeWithTag("weather_city_pager").performTouchInput { swipeLeft() }
        compose.runOnIdle { assertEquals(listOf(1), selections) }
        compose.onNodeWithTag("weather_city_pager").performTouchInput { swipeRight() }
        compose.onNodeWithText("北京").assertIsDisplayed()
    }

    @Test
    fun cancelledCityDragRestoresTheSelectedCity() {
        var state by mutableStateOf(sampleState())
        compose.setContent { WeatherScreen(state, { state = state.copy(currentIndex = it) }, {}, {}, {}, {}, { _, _ -> }, {}, {}) }
        compose.onNodeWithTag("weather_city_pager").performTouchInput {
            down(Offset(width * 0.8f, height * 0.3f))
            moveBy(Offset(-width * 0.5f, 0f))
            cancel()
        }
        compose.onNodeWithText("北京").assertIsDisplayed()
        compose.runOnIdle { assertEquals(0, state.currentIndex) }
    }

    @Test
    fun hourlyEdgeHandsPagingBackButCancelledDragKeepsCity() {
        var state by mutableStateOf(sampleState().copy(currentIndex = 1))
        compose.setContent { WeatherScreen(state, { state = state.copy(currentIndex = it) }, {}, {}, {}, {}, { _, _ -> }, {}, {}) }
        compose.onNodeWithTag("weather_hourly_forecast").performTouchInput {
            down(center)
            moveBy(Offset(width * 0.4f, 0f))
            cancel()
        }
        compose.onNodeWithText("上海").assertIsDisplayed()
        compose.onNodeWithTag("weather_hourly_forecast").performTouchInput { swipeRight() }
        compose.onNodeWithText("北京").assertIsDisplayed()
        compose.onNodeWithTag("weather_hourly_forecast").performTouchInput { swipeLeft() }
        compose.runOnIdle { assertEquals(0, state.currentIndex) }
        compose.runOnIdle { state = state.copy(loadVersions = mapOf("beijing" to 1L)) }
        compose.onNodeWithText("00:00").assertIsDisplayed()
    }

    @Test
    fun unitChangeAndRefreshInterruptionSettleOnLatestTemperature() {
        var state by mutableStateOf(sampleState())
        compose.setContent {
            WeatherScreen(state, {}, {}, { state = state.copy(isCelsius = !state.isCelsius) }, {}, {}, { _, _ -> }, {}, {})
        }
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("weather_temperature_unit").performClick()
        compose.mainClock.advanceTimeBy(250)
        compose.onNodeWithTag("weather_temperature_unit").performClick()
        compose.runOnIdle { state = state.copy(loadVersions = mapOf("beijing" to 1L)) }
        compose.mainClock.advanceTimeBy(2_000)
        compose.onNodeWithTag("weather_main_temperature").assertIsDisplayed()
            .assertContentDescriptionEquals(compose.activity.getString(R.string.weather_c_icon_description, 18))
        compose.runOnIdle { assertEquals(true, state.isCelsius) }
    }

    @Test
    fun stoppingDuringUnitAnimationResumesWithCompleteLatestValue() {
        var state by mutableStateOf(sampleState())
        compose.setContent {
            WeatherScreen(state, {}, {}, { state = state.copy(isCelsius = !state.isCelsius) }, {}, {}, { _, _ -> }, {}, {})
        }
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("weather_temperature_unit").performClick()
        compose.mainClock.advanceTimeBy(250)
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.mainClock.advanceTimeBy(2_000)
        compose.onNodeWithTag("weather_main_temperature").assertIsDisplayed()
            .assertContentDescriptionEquals(compose.activity.getString(R.string.weather_f_icon_description, 64))
    }

    @Test
    fun settingsDialogSwitchesBetweenModernAndClassicStyles() {
        var state by mutableStateOf(sampleState())
        compose.setContent {
            WeatherScreen(
                state = state,
                onSelectCity = { state = state.copy(currentIndex = it) },
                onRefresh = {},
                onToggleUnit = { state = state.copy(isCelsius = !state.isCelsius) },
                onAddCity = {},
                onManageCities = {},
                onOpenAlerts = { _, _ -> },
                onLocate = {},
                onOpenSource = {},
                onSelectStyle = { state = state.copy(homeStyle = it) },
            )
        }
        compose.onNodeWithTag("weather_settings_button").assertIsDisplayed().performClick()
        compose.mainClock.advanceTimeBy(350)
        compose.waitForIdle()
        compose.onNodeWithTag("weather_style_dialog").assertIsDisplayed()
        compose.onNodeWithTag("weather_style_option_classic").performClick()
        compose.waitForIdle()
        saveVerificationScreenshot("weather_style_dialog")
        compose.onNodeWithTag("weather_style_confirm").performClick()
        compose.mainClock.advanceTimeBy(350)
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(WeatherSettings.STYLE_CLASSIC, state.homeStyle) }
        compose.onNodeWithTag("classic_top_card_more").assertIsDisplayed()
        compose.onNodeWithTag("classic_forecast_toggle").assertIsDisplayed()
    }

    @Test
    fun classicHomeSupportsDetailFlipHourlyToggleUnitRollAndCitySwipe() {
        var state by mutableStateOf(classicSampleState().copy(homeStyle = WeatherSettings.STYLE_CLASSIC))
        compose.setContent {
            WeatherScreen(
                state = state,
                onSelectCity = { state = state.copy(currentIndex = it) },
                onRefresh = {},
                onToggleUnit = { state = state.copy(isCelsius = !state.isCelsius) },
                onAddCity = {},
                onManageCities = {},
                onOpenAlerts = { _, _ -> },
                onLocate = {},
                onOpenSource = {},
                onSelectStyle = { state = state.copy(homeStyle = it) },
            )
        }
        compose.waitForIdle()
        saveVerificationScreenshot("classic_home_page1")

        // Transition top card to Page 2 and back
        compose.onNodeWithTag("classic_top_card_more").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("classic_top_card_back").assertIsDisplayed()
        compose.onNodeWithText("65%").assertIsDisplayed()
        saveVerificationScreenshot("classic_home_page2")
        compose.onNodeWithTag("classic_top_card_back").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("classic_top_card_more").assertIsDisplayed()

        // Toggle forecast daily <-> hourly
        compose.onNodeWithTag("classic_forecast_toggle").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("00:00").assertIsDisplayed()
        saveVerificationScreenshot("classic_home_hourly")
        compose.onNodeWithTag("classic_forecast_toggle").performClick()
        compose.waitForIdle()

        // Toggle C -> F and settle on latest value
        compose.onNodeWithTag("weather_temperature_unit").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("weather_main_temperature")
            .assertContentDescriptionEquals(compose.activity.getString(R.string.weather_f_icon_description, 73))
        saveVerificationScreenshot("classic_home_fahrenheit")

        // Swipe to next city
        compose.onNodeWithTag("weather_city_pager").performTouchInput { swipeLeft() }
        compose.onNodeWithText("上海").assertIsDisplayed()
    }

    @Test
    fun classicProportionsAdaptFrom16x9ToTall20x9WithoutStretchedActionVoids() {
        var viewport by mutableStateOf(360.dp to 600.dp)
        val state = classicSampleState().copy(homeStyle = WeatherSettings.STYLE_CLASSIC)
        compose.setContent {
            // Consume host Activity system-bar safeDrawing insets so the synthetic 600.dp (16:9)
            // and 852..862.dp (20:9) safe viewports are measured directly without subtracting real bars.
            Box(Modifier.size(viewport.first, viewport.second).consumeWindowInsets(WindowInsets.safeDrawing)) {
                WeatherScreen(
                    state = state,
                    onSelectCity = {},
                    onRefresh = {},
                    onToggleUnit = {},
                    onAddCity = {},
                    onManageCities = {},
                    onOpenAlerts = { _, _ -> },
                    onLocate = {},
                    onOpenSource = {},
                )
            }
        }
        compose.waitForIdle()
        val density = compose.density.density
        val card16x9Bounds = compose.onNodeWithTag("classic_top_card").fetchSemanticsNode().boundsInRoot
        val forecast16x9Bounds = compose.onNodeWithTag("classic_forecast_card").fetchSemanticsNode().boundsInRoot
        val aspect16x9 = card16x9Bounds.width / card16x9Bounds.height
        val interGap16x9Dp = (forecast16x9Bounds.top - card16x9Bounds.bottom) / density
        assertTrue("16:9 top card must remain horizontal, got $aspect16x9", aspect16x9 >= 1.30f)
        assertTrue("16:9 inter-card gap should stay cohesive, got $interGap16x9Dp dp", interGap16x9Dp in 14f..21f)

        listOf(393.dp to 852.dp, 411.dp to 862.dp).forEach { target ->
            compose.runOnIdle { viewport = target }
            compose.waitForIdle()
            val switch20x9Bounds = compose.onNodeWithTag("weather_temperature_unit").fetchSemanticsNode().boundsInRoot
            val card20x9Bounds = compose.onNodeWithTag("classic_top_card").fetchSemanticsNode().boundsInRoot
            val forecast20x9Bounds = compose.onNodeWithTag("classic_forecast_card").fetchSemanticsNode().boundsInRoot
            val footer20x9Bounds = compose.onNodeWithTag("classic_footer_dock").fetchSemanticsNode().boundsInRoot

            val topAspect20x9 = card20x9Bounds.width / card20x9Bounds.height
            val topCardHeightDp = card20x9Bounds.height / density
            val forecastCardHeightDp = forecast20x9Bounds.height / density
            val switchToCardGapDp = (card20x9Bounds.top - switch20x9Bounds.bottom) / density
            val interGap20x9Dp = (forecast20x9Bounds.top - card20x9Bounds.bottom) / density
            val dotCenterY = (footer20x9Bounds.top + footer20x9Bounds.bottom) * 0.5f
            val dotBelowForecastDp = (dotCenterY - forecast20x9Bounds.bottom) / density
            val viewportHeightPx = target.second.value * density
            val dotAboveBottomDp = (viewportHeightPx - dotCenterY) / density

            assertTrue("20:9 top card must remain a crisp horizontal rectangle (>=1.20), got $topAspect20x9", topAspect20x9 >= 1.20f)
            assertTrue("20:9 top card height must avoid hollow stretching, got $topCardHeightDp dp", topCardHeightDp in 288f..314f)
            assertTrue("20:9 forecast card height must stay substantial, got $forecastCardHeightDp dp", forecastCardHeightDp in 212f..234f)
            assertTrue("20:9 action-to-card breathing room must stay poised, got $switchToCardGapDp dp", switchToCardGapDp in 26f..48f)
            assertTrue("20:9 inter-card gap must keep calm gallery rhythm, got $interGap20x9Dp dp", interGap20x9Dp in 24f..31f)
            assertTrue("20:9 top card should scale gently over 16:9", card20x9Bounds.height > card16x9Bounds.height)
            assertTrue("20:9 forecast card should scale gently over 16:9", forecast20x9Bounds.height > forecast16x9Bounds.height)
            assertTrue(
                "20:9 city indicators must stay coupled to bottom card without a large void, got $dotBelowForecastDp / $dotAboveBottomDp dp",
                dotBelowForecastDp in 38f..56f && dotAboveBottomDp in 46f..86f,
            )
        }
    }

    @Test
    fun classicDetailAndHourlyTogglesPersistAcrossConfigurationRecreation() {
        val state = classicSampleState().copy(homeStyle = WeatherSettings.STYLE_CLASSIC)
        var savedState = emptyMap<String, List<Any?>>()
        var registry by mutableStateOf(SaveableStateRegistry(savedState) { true })
        var mounted by mutableStateOf(true)

        compose.setContent {
            if (mounted) {
                CompositionLocalProvider(LocalSaveableStateRegistry provides registry) {
                    WeatherScreen(
                        state = state,
                        onSelectCity = {},
                        onRefresh = {},
                        onToggleUnit = {},
                        onAddCity = {},
                        onManageCities = {},
                        onOpenAlerts = { _, _ -> },
                        onLocate = {},
                        onOpenSource = {},
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("classic_top_card_more").performClick()
        compose.onNodeWithTag("classic_forecast_toggle").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("classic_top_card_back").assertIsDisplayed()
        compose.onNodeWithText("00:00").assertIsDisplayed()

        // Unmount and remount at the exact same composition call-site so currentCompositeKeyHash matches
        compose.runOnIdle {
            savedState = registry.performSave()
            mounted = false
        }
        compose.waitForIdle()
        compose.runOnIdle {
            registry = SaveableStateRegistry(savedState) { true }
            mounted = true
        }
        compose.waitForIdle()
        compose.onNodeWithTag("classic_top_card_back").assertIsDisplayed()
        compose.onNodeWithText("65%").assertIsDisplayed()
        compose.onNodeWithText("00:00").assertIsDisplayed()
    }

    @Test
    fun classicDarkModeRendersCharcoalChassisAndHandlesMidFlightInteractionReversals() {
        var state by mutableStateOf(classicSampleState().copy(homeStyle = WeatherSettings.STYLE_CLASSIC))
        val baseContext = compose.activity
        val nightConfig = Configuration(baseContext.resources.configuration).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_YES
        }
        val nightContext = baseContext.createConfigurationContext(nightConfig)

        compose.setContent {
            CompositionLocalProvider(
                LocalContext provides nightContext,
                LocalConfiguration provides nightConfig,
                LocalResources provides nightContext.resources,
            ) {
                Box(Modifier.testTag("classic_dark_host")) {
                    WeatherScreen(
                        state = state,
                        onSelectCity = { state = state.copy(currentIndex = it) },
                        onRefresh = {},
                        onToggleUnit = { state = state.copy(isCelsius = !state.isCelsius) },
                        onAddCity = {},
                        onManageCities = {},
                        onOpenAlerts = { _, _ -> },
                        onLocate = {},
                        onOpenSource = {},
                    )
                }
            }
        }
        compose.waitForIdle()
        saveVerificationScreenshot("classic_home_dark")

        // Verify Classic Dark Mode actually paints a dark charcoal chassis (NOT light #F8F8F8)
        val pixels = compose.onNodeWithTag("classic_dark_host").captureToImage().toPixelMap()
        val samplePixel = pixels[4, pixels.height / 2]
        assertTrue(
            "Expected dark charcoal chassis pixel in Classic night mode, got $samplePixel",
            samplePixel.red < 0.30f && samplePixel.green < 0.30f && samplePixel.blue < 0.34f,
        )

        // Rapid mid-flight reversal on forecast daily <-> hourly toggle and switch drag
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("classic_forecast_toggle").performClick()
        compose.mainClock.advanceTimeBy(120)
        compose.onNodeWithTag("classic_forecast_toggle").performClick()
        compose.mainClock.advanceTimeBy(600)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithText("今天").assertIsDisplayed()

        // Drag mechanical C/F switch right to Fahrenheit in dark mode
        compose.onNodeWithTag("weather_temperature_unit").performTouchInput {
            down(Offset(width * 0.2f, height * 0.5f))
            moveBy(Offset(width * 0.7f, 0f))
            up()
        }
        compose.waitForIdle()
        compose.onNodeWithTag("weather_main_temperature")
            .assertContentDescriptionEquals(compose.activity.getString(R.string.weather_f_icon_description, 73))
    }

    private fun sampleState(): WeatherUiState {
        val cities = listOf(SavedCity(locationKey = "beijing", locationName = "北京"), SavedCity(locationKey = "shanghai", locationName = "上海"))
        return WeatherUiState(citiesLoaded = true, cities = cities, weathers = cities.associate { city ->
            city.locationKey to Weather(observe = Observe(tempC = "18", tempF = "64", code = "07"), hourForecast = List(24) { hour ->
                HourForecast(startTime = "20260908" + "%02d00".format(hour), tempC = 18, tempF = 64, weatherCode = "07")
            })
        })
    }

    private fun classicSampleState(): WeatherUiState {
        val cities = listOf(
            SavedCity(locationKey = "dongguan", locationName = "东莞", sortOrder = 1),
            SavedCity(locationKey = "shanghai", locationName = "上海", sortOrder = 2),
        )
        return WeatherUiState(
            citiesLoaded = true,
            cities = cities,
            weathers = cities.associate { city ->
                city.locationKey to Weather(
                    observe = Observe(
                        tempC = "23",
                        tempF = "73",
                        code = "01",
                        aqi = "82",
                        bodyFeelC = "22",
                        bodyFeelF = "72",
                        humidity = "65",
                        wind = "1",
                        speed = "2",
                        pubdate = "2026-12-01T21:29:00+08:00",
                    ),
                    dailyForecast = listOf(
                        DailyForecast(date = "2026-12-01", weekDay = "周二", weatherCodeAm = "01", lowTempC = 18, highTempC = 26, lowTempF = 64, highTempF = 79),
                        DailyForecast(date = "2026-12-02", weekDay = "周三", weatherCodeAm = "01", lowTempC = 19, highTempC = 27, lowTempF = 66, highTempF = 81),
                        DailyForecast(date = "2026-12-03", weekDay = "周四", weatherCodeAm = "01", lowTempC = 20, highTempC = 28, lowTempF = 68, highTempF = 82),
                        DailyForecast(date = "2026-12-04", weekDay = "周五", weatherCodeAm = "01", lowTempC = 22, highTempC = 28, lowTempF = 72, highTempF = 82),
                        DailyForecast(date = "2026-12-05", weekDay = "周六", weatherCodeAm = "01", lowTempC = 23, highTempC = 27, lowTempF = 73, highTempF = 81),
                    ),
                    hourForecast = List(24) { hour ->
                        HourForecast(startTime = "20261201" + "%02d00".format(hour), tempC = 23, tempF = 73, weatherCode = "01")
                    },
                )
            },
        )
    }
}
