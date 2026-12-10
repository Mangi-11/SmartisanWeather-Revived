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
        assertEquals(R.drawable.classic_small_mohu, ClassicWeatherResources.smallBlurStrip())
        assertEquals(R.drawable.classic_small_minus_1, ClassicWeatherResources.smallBlurMinus(1))
        assertEquals(R.drawable.classic_small_minus_2, ClassicWeatherResources.smallBlurMinus(2))
        assertEquals(R.drawable.classic_small_o_icon_1, ClassicWeatherResources.smallBlurDegree(1))
        assertEquals(R.drawable.classic_small_o_icon_2, ClassicWeatherResources.smallBlurDegree(2))
        for (digit in 0..9) {
            assertNotEquals(0, ClassicWeatherResources.smallBlurDigit(digit, 1))
            assertNotEquals(0, ClassicWeatherResources.smallBlurDigit(digit, 2))
        }
    }

    @Test
    fun layoutMetricsPreserveClassic16x9AndScaleTall20x9WithoutEmptyVoids() {
        val compact = ClassicLayoutMetrics.calculate(maxWidth = 360.dp, maxHeight = 480.dp)
        assertTrue(compact.scrollable)
        assertTrue(compact.actionBarHeight in 60.dp..72.dp)
        assertTrue(compact.interCardGap in 14.dp..20.dp)

        val classic16x9 = ClassicLayoutMetrics.calculate(maxWidth = 360.dp, maxHeight = 600.dp)
        assertFalse(classic16x9.scrollable)
        assertEquals(0f, classic16x9.topAirHeight.value, 0.01f)
        assertEquals(0f, classic16x9.preCardGap.value, 0.01f)
        assertEquals(242f, classic16x9.topCardHeight.value, 0.5f)
        assertEquals(168f, classic16x9.bottomCardHeight.value, 0.5f)
        assertEquals(68f, classic16x9.actionBarHeight.value, 0.5f)
        assertEquals(17f, classic16x9.interCardGap.value, 0.5f)
        assertEquals(150f, classic16x9.largeIconSize.value, 0.1f)
        assertEquals(164.67f, classic16x9.separatorHeight.value, 0.1f)

        // Narrow tall 20:9 phone (360x780dp) stays guarded as a horizontal rectangle (>= 1.20x)
        val narrowTall = ClassicLayoutMetrics.calculate(maxWidth = 360.dp, maxHeight = 780.dp)
        val narrowAspect = (360f - 36f) / narrowTall.topCardHeight.value
        assertTrue("Expected horizontal narrow-tall card aspect >= 1.20, got $narrowAspect", narrowAspect >= 1.20f)

        // Standard 393dp-wide 20:9 phones (393x852dp)
        val tall393 = ClassicLayoutMetrics.calculate(maxWidth = 393.dp, maxHeight = 852.dp)
        assertFalse(tall393.scrollable)
        val aspect393 = (393f - 36f) / tall393.topCardHeight.value
        assertTrue("Expected 393x852 top card aspect in 1.20..1.35, got $aspect393", aspect393 in 1.20f..1.35f)
        assertTrue(tall393.topCardHeight in 288.dp..308.dp)
        assertTrue(tall393.bottomCardHeight in 212.dp..228.dp)
        assertTrue(tall393.topAirHeight in 28.dp..48.dp)
        assertTrue(tall393.actionBarHeight in 55.dp..60.dp)
        assertTrue(tall393.preCardGap in 26.dp..44.dp)
        assertTrue(tall393.interCardGap in 25.dp..30.dp)
        assertTrue(tall393.contentScale in 1.09f..1.14f)
        assertTrue(tall393.forecastScale in 1.06f..1.10f)

        // Flagship 20:9 phone (~411 x 862 dp safe area)
        val tall20x9 = ClassicLayoutMetrics.calculate(maxWidth = 411.dp, maxHeight = 862.dp)
        assertFalse(tall20x9.scrollable)
        val aspect411 = (411f - 36f) / tall20x9.topCardHeight.value
        assertTrue("Expected 411x862 horizontal card aspect in 1.20..1.34, got $aspect411", aspect411 in 1.20f..1.34f)
        assertTrue(tall20x9.topCardHeight in 296.dp..312.dp)
        assertTrue(tall20x9.bottomCardHeight in 218.dp..232.dp)
        val ratio = tall20x9.topCardHeight.value / tall20x9.bottomCardHeight.value
        assertTrue("Expected harmonious diptych ratio, got $ratio", ratio in 1.28f..1.42f)
        assertTrue(tall20x9.topAirHeight in 30.dp..46.dp)
        assertTrue(tall20x9.actionBarHeight in 55.dp..60.dp)
        assertTrue(tall20x9.preCardGap in 28.dp..42.dp)
        assertTrue(tall20x9.interCardGap in 25.dp..30.dp)
        assertTrue(tall20x9.largeIconSize in 164.dp..172.dp)
        assertTrue(tall20x9.separatorHeight in 192.dp..205.dp)

        // Verify balanced optical vertical center below header hairline (49.33.dp)
        val upperZone = tall20x9.topAirHeight.value + tall20x9.actionBarHeight.value + tall20x9.preCardGap.value
        val diptych = tall20x9.topCardHeight.value + tall20x9.interCardGap.value + tall20x9.bottomCardHeight.value
        val opticalCenterRatio = (upperZone + diptych * 0.5f) / (862f - 49.33f)
        assertTrue("Expected balanced ~48:52 diptych center, got $opticalCenterRatio", opticalCenterRatio in 0.46f..0.53f)

        // City indicator dots stay coupled to bottom card (~42..52dp below card, NEVER a 100dp desert!)
        val dotBelowCard = tall20x9.postCardAirHeight.value + tall20x9.footerHeight.value * 0.5f
        val dotAboveBottom = tall20x9.footerHeight.value * 0.5f + tall20x9.bottomChinHeight.value
        assertTrue(
            "Expected coupled dot distance below card & balanced bottom chin, got $dotBelowCard / $dotAboveBottom",
            dotBelowCard in 40f..54f && dotAboveBottom in 48f..78f,
        )

        // Ultra-tall / tablet viewport caps card heights & dot coupling cleanly
        val tablet = ClassicLayoutMetrics.calculate(maxWidth = 480.dp, maxHeight = 1040.dp)
        assertTrue(tablet.topCardHeight <= 365.dp)
        assertTrue(tablet.bottomCardHeight <= 275.dp)
        assertTrue(tablet.postCardAirHeight <= 28.dp)
        assertTrue(tablet.interCardGap <= 30.dp)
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
