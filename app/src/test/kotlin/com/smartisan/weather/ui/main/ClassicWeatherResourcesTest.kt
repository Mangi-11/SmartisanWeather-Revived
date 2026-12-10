package com.smartisan.weather.ui.main

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.smartisan.weather.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
    fun crispAndMotionBlurDigitsResolveAcrossAllStages() {
        val expectedCrisp = intArrayOf(
            R.drawable.num_0, R.drawable.num_1, R.drawable.num_2, R.drawable.num_3, R.drawable.num_4,
            R.drawable.num_5, R.drawable.num_6, R.drawable.num_7, R.drawable.num_8, R.drawable.num_9,
        )
        val expectedStage1 = intArrayOf(
            R.drawable.classic_num_0_1, R.drawable.classic_num_1_1, R.drawable.classic_num_2_1,
            R.drawable.classic_num_3_1, R.drawable.classic_num_4_1, R.drawable.classic_num_5_1,
            R.drawable.classic_num_6_1, R.drawable.classic_num_7_1, R.drawable.classic_num_8_1,
            R.drawable.classic_num_9_1,
        )
        val expectedStage2 = intArrayOf(
            R.drawable.classic_num_0_2, R.drawable.classic_num_1_2, R.drawable.classic_num_2_2,
            R.drawable.classic_num_3_2, R.drawable.classic_num_4_2, R.drawable.classic_num_5_2,
            R.drawable.classic_num_6_2, R.drawable.classic_num_7_2, R.drawable.classic_num_8_2,
            R.drawable.classic_num_9_2,
        )

        for (digit in 0..9) {
            assertEquals(expectedCrisp[digit], ClassicWeatherResources.crispDigit(digit))
            assertEquals(expectedCrisp[digit], ClassicWeatherResources.blurDigit(digit, 0))
            assertEquals(expectedStage1[digit], ClassicWeatherResources.blurDigit(digit, 1))
            assertEquals(expectedStage2[digit], ClassicWeatherResources.blurDigit(digit, 2))
        }
        assertEquals(R.drawable.num_minus, ClassicWeatherResources.crispMinus())
        assertEquals(R.drawable.num_minus, ClassicWeatherResources.blurMinus(0))
        assertEquals(R.drawable.classic_minus_1, ClassicWeatherResources.blurMinus(1))
        assertEquals(R.drawable.classic_minus_2, ClassicWeatherResources.blurMinus(2))
    }

    @Test
    fun blurStripHandlesSingleAndMultiDigitCounts() {
        assertEquals(R.drawable.classic_one_blur, ClassicWeatherResources.blurStrip(1))
        assertEquals(R.drawable.classic_mohuzhong, ClassicWeatherResources.blurStrip(2))
        assertEquals(R.drawable.classic_mohuzhong, ClassicWeatherResources.blurStrip(3))
    }

    @Test
    fun layoutMetricsPreserveClassic16x9AndScaleTall20x9WithoutEmptyVoids() {
        val compact = ClassicLayoutMetrics.calculate(maxWidth = 360.dp, maxHeight = 480.dp)
        assertTrue(compact.scrollable)
        assertTrue(compact.actionBarHeight in 60.dp..72.dp)
        assertTrue(compact.interCardGap in 14.dp..20.dp)

        val classic16x9 = ClassicLayoutMetrics.calculate(maxWidth = 360.dp, maxHeight = 600.dp)
        assertFalse(classic16x9.scrollable)
        assertEquals(242f, classic16x9.topCardHeight.value, 0.5f)
        assertEquals(168f, classic16x9.bottomCardHeight.value, 0.5f)
        assertEquals(68f, classic16x9.actionBarHeight.value, 0.5f)
        assertEquals(17f, classic16x9.interCardGap.value, 0.5f)

        // Medium_Phone 1080x2400 @ 420dpi (~411.4 x 862 dp safe area)
        val tall20x9 = ClassicLayoutMetrics.calculate(maxWidth = 411.4.dp, maxHeight = 862.dp)
        assertFalse(tall20x9.scrollable)
        // Action bar & inter-card gap must stay tightly bounded (never stretched into huge voids!)
        assertTrue(tall20x9.actionBarHeight in 68.dp..72.dp)
        assertTrue(tall20x9.interCardGap in 17.dp..20.dp)
        // Diptych cards expand harmoniously while preserving ~1.3..1.45 top-to-bottom proportion
        assertTrue(tall20x9.topCardHeight > 330.dp && tall20x9.topCardHeight < 380.dp)
        assertTrue(tall20x9.bottomCardHeight > 240.dp && tall20x9.bottomCardHeight < 285.dp)
        val ratio = tall20x9.topCardHeight.value / tall20x9.bottomCardHeight.value
        assertTrue("Expected harmonious diptych ratio, got $ratio", ratio in 1.30f..1.46f)
        // Grounded bottom dock without a giant empty desert
        assertTrue(tall20x9.footerHeight in 48.dp..86.dp)
        assertTrue(tall20x9.largeIconSize > 165.dp)

        // Ultra-tall / tablet viewport caps card heights cleanly
        val tablet = ClassicLayoutMetrics.calculate(maxWidth = 480.dp, maxHeight = 1040.dp)
        assertTrue(tablet.topCardHeight <= 380.dp)
        assertTrue(tablet.bottomCardHeight <= 280.dp)
        assertTrue(tablet.actionBarHeight <= 72.dp)
        assertTrue(tablet.interCardGap <= 20.dp)
    }

    @Test
    fun palettesAndClassicOvershootFollowSmartisanLightAndDarkSpecification() {
        val light = ClassicWeatherPalettes.forNightMode(isNight = false)
        assertFalse(light.isNight)
        assertEquals(Color(0xFFF8F8F8), light.chassisTop)
        assertNull(light.glyphColorFilter)
        assertNull(light.blurDigitColorFilter)

        val dark = ClassicWeatherPalettes.forNightMode(isNight = true)
        assertTrue(dark.isNight)
        assertEquals(Color(0xFF26292E), dark.chassisTop)
        assertEquals(Color(0xFF1D2024), dark.chassisBottom)
        assertEquals(Color(0xFFFF7433), dark.accent)
        assertNotNull(dark.glyphColorFilter)
        assertNotNull(dark.sunriseIconColorFilter)
        assertNotNull(dark.blurDigitColorFilter)
        assertNotNull(dark.indicatorSelectedFilter)
        assertNotNull(dark.indicatorUnselectedFilter)

        assertEquals(0f, ClassicOvershoot.transform(0f), 0.0001f)
        assertEquals(1f, ClassicOvershoot.transform(1f), 0.0001f)
        assertTrue(ClassicOvershoot.transform(0.85f) > 1f)
    }
}
