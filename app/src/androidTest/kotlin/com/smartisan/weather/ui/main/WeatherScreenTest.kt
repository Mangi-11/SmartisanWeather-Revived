package com.smartisan.weather.ui.main

import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.smartisan.weather.R
import com.smartisan.weather.data.model.DailyForecast
import com.smartisan.weather.data.model.Observe
import com.smartisan.weather.data.model.HourForecast
import com.smartisan.weather.data.model.SavedCity
import com.smartisan.weather.data.model.Weather
import com.smartisan.weather.data.settings.WeatherSettings
import com.smartisan.weather.ui.saveVerificationScreenshot
import org.junit.Assert.assertEquals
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
        compose.mainClock.advanceTimeBy(300)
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

        // Flip top card to Page 2 and back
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
            SavedCity(locationKey = "dongguan", locationName = "东莞", sortOrder = 0),
            SavedCity(locationKey = "shanghai", locationName = "上海", sortOrder = 1),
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
