package com.smartisan.weather.ui.main

import com.smartisan.weather.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ClassicWeatherResourcesTest {

    @Test
    fun allSupportedCodesResolveToClassicDayAndNightIcons() {
        val codes = listOf(
            "00", "01", "02", "03", "04", "05", "06", "07", "08", "09",
            "10", "11", "12", "13", "14", "15", "16", "17", "18", "19",
            "20", "21", "22", "23", "24", "25", "26", "27", "28", "29",
            "30", "31", "32", "49", "53", "54", "55", "56", "57", "58", "99",
        )
        codes.forEach { code ->
            assertNotEquals(0, ClassicWeatherResources.getLargeIcon(code, isNight = false))
            assertNotEquals(0, ClassicWeatherResources.getLargeIcon(code, isNight = true))
            assertNotEquals(0, ClassicWeatherResources.getLittleShadowIcon(code, isNight = false))
            assertNotEquals(0, ClassicWeatherResources.getLittleShadowIcon(code, isNight = true))
        }
        assertEquals(R.drawable.classic_icon_cloudy_night, ClassicWeatherResources.getLargeIcon("01", isNight = true))
        assertEquals(R.drawable.classic_icon_sunny_night, ClassicWeatherResources.getLargeIcon("00", isNight = true))
        assertEquals(R.drawable.little_icon_sunrise_shadow, ClassicWeatherResources.getLittleShadowIcon("1000", isNight = false))
        assertEquals(R.drawable.little_icon_sunset_shadow, ClassicWeatherResources.getLittleShadowIcon("1001", isNight = false))
    }

    @Test
    fun aqiLevelsMapToExpectedClassicPollutionBadges() {
        assertEquals(R.drawable.classic_pollution_good, ClassicWeatherResources.getPollutionBg(35))
        assertEquals(R.drawable.classic_pollution_good, ClassicWeatherResources.getPollutionBg(82))
        assertEquals(R.drawable.classic_pollution_mild, ClassicWeatherResources.getPollutionBg(120))
        assertEquals(R.drawable.classic_pollution_moderate, ClassicWeatherResources.getPollutionBg(175))
        assertEquals(R.drawable.classic_pollution_severe, ClassicWeatherResources.getPollutionBg(250))
        assertEquals(R.drawable.classic_pollution_serious, ClassicWeatherResources.getPollutionBg(350))
    }

    @Test
    fun blurStripHandlesSingleAndMultiDigitCounts() {
        assertEquals(R.drawable.classic_one_blur, ClassicWeatherResources.blurStrip(1))
        assertEquals(R.drawable.classic_mohuzhong, ClassicWeatherResources.blurStrip(2))
        assertEquals(R.drawable.classic_mohuzhong, ClassicWeatherResources.blurStrip(3))
    }
}
