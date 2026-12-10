package com.smartisan.weather.ui.main

import androidx.annotation.DrawableRes
import com.smartisan.weather.R
import com.smartisan.weather.custom.TemperatureDrawableResources
import com.smartisan.weather.util.WeatherCodeMapping

/** Maps weather codes, AQI levels, crisp digits, and motion-blur digits to the classic 6.0.3 artwork. */
internal object ClassicWeatherResources {

    private data class ClassicIcons(
        @param:DrawableRes val dayLarge: Int,
        @param:DrawableRes val nightLarge: Int,
        @param:DrawableRes val dayLittle: Int,
        @param:DrawableRes val nightLittle: Int,
    )

    private val iconMap: Map<String, ClassicIcons> = mapOf(
        "00" to ClassicIcons(R.drawable.classic_icon_sunny, R.drawable.classic_icon_sunny_night, R.drawable.classic_little_icon_sunny_shadow, R.drawable.classic_little_icon_sunny_night_shadow),
        "01" to ClassicIcons(R.drawable.classic_icon_cloudy, R.drawable.classic_icon_cloudy_night, R.drawable.classic_little_icon_cloudy_shadow, R.drawable.classic_little_icon_cloudy_night_shadow),
        "02" to ClassicIcons(R.drawable.classic_icon_overcast, -1, R.drawable.classic_little_icon_overcast_shadow, -1),
        "03" to ClassicIcons(R.drawable.classic_icon_shower, R.drawable.classic_icon_shower_night, R.drawable.classic_little_icon_shower_shadow, -1),
        "04" to ClassicIcons(R.drawable.classic_icon_thundershower, R.drawable.classic_icon_thundershower_night, R.drawable.classic_little_icon_thundershower_shadow, R.drawable.classic_little_icon_thundershower_night_shadow),
        "05" to ClassicIcons(R.drawable.classic_icon_thundershowerhail, R.drawable.classic_icon_thundershowerhail_night, R.drawable.classic_little_icon_thundershowerhail_shadow, R.drawable.classic_little_icon_thundershowerhail_night_shadow),
        "06" to ClassicIcons(R.drawable.classic_icon_icerain, -1, R.drawable.classic_little_icon_icerain_shadow, -1),
        "07" to ClassicIcons(R.drawable.classic_icon_lightrain, -1, R.drawable.classic_little_icon_lightrain_shadow, -1),
        "08" to ClassicIcons(R.drawable.classic_icon_moderaterain, -1, R.drawable.classic_little_icon_moderaterain_shadow, -1),
        "09" to ClassicIcons(R.drawable.classic_icon_heavyrain, -1, R.drawable.classic_little_icon_heavyrain_shadow, -1),
        "10" to ClassicIcons(R.drawable.classic_icon_storm, -1, R.drawable.classic_little_icon_storm_shadow, -1),
        "11" to ClassicIcons(R.drawable.classic_icon_storm, -1, R.drawable.classic_little_icon_storm_shadow, -1),
        "12" to ClassicIcons(R.drawable.classic_icon_storm, -1, R.drawable.classic_little_icon_storm_shadow, -1),
        "13" to ClassicIcons(R.drawable.classic_icon_snow, R.drawable.classic_icon_snow_night, R.drawable.classic_little_icon_snow_shadow, R.drawable.classic_little_icon_snow_night_shadow),
        "14" to ClassicIcons(R.drawable.classic_icon_lightsnow, -1, R.drawable.classic_little_icon_lightsnow_shadow, -1),
        "15" to ClassicIcons(R.drawable.classic_icon_moderatesnow, -1, R.drawable.classic_little_icon_moderatesnow_shadow, -1),
        "16" to ClassicIcons(R.drawable.classic_icon_heavysnow, -1, R.drawable.classic_little_icon_heavysnow_shadow, -1),
        "17" to ClassicIcons(R.drawable.classic_icon_heavysnow, -1, R.drawable.classic_little_icon_heavysnow_shadow, -1),
        "18" to ClassicIcons(R.drawable.classic_icon_foggy, -1, R.drawable.classic_little_icon_foggy_shadow, -1),
        "19" to ClassicIcons(R.drawable.classic_icon_icerain, -1, R.drawable.classic_little_icon_icerain_shadow, -1),
        "20" to ClassicIcons(R.drawable.classic_icon_sandstorm, -1, R.drawable.classic_little_icon_sandstorm_shadow, -1),
        "21" to ClassicIcons(R.drawable.classic_icon_moderaterain, -1, R.drawable.classic_little_icon_moderaterain_shadow, -1),
        "22" to ClassicIcons(R.drawable.classic_icon_heavyrain, -1, R.drawable.classic_little_icon_heavyrain_shadow, -1),
        "23" to ClassicIcons(R.drawable.classic_icon_storm, -1, R.drawable.classic_little_icon_storm_shadow, -1),
        "24" to ClassicIcons(R.drawable.classic_icon_storm, -1, R.drawable.classic_little_icon_storm_shadow, -1),
        "25" to ClassicIcons(R.drawable.classic_icon_storm, -1, R.drawable.classic_little_icon_storm_shadow, -1),
        "26" to ClassicIcons(R.drawable.classic_icon_moderatesnow, -1, R.drawable.classic_little_icon_moderatesnow_shadow, -1),
        "27" to ClassicIcons(R.drawable.classic_icon_heavysnow, -1, R.drawable.classic_little_icon_heavysnow_shadow, -1),
        "28" to ClassicIcons(R.drawable.classic_icon_heavysnow, -1, R.drawable.classic_little_icon_heavysnow_shadow, -1),
        "29" to ClassicIcons(R.drawable.classic_icon_haze, -1, R.drawable.classic_little_icon_haze_shadow, -1),
        "30" to ClassicIcons(R.drawable.classic_icon_haze, -1, R.drawable.classic_little_icon_haze_shadow, -1),
        "31" to ClassicIcons(R.drawable.classic_icon_sandstorm, -1, R.drawable.classic_little_icon_sandstorm_shadow, -1),
        "32" to ClassicIcons(R.drawable.classic_icon_foggy, -1, R.drawable.classic_little_icon_foggy_shadow, -1),
        "49" to ClassicIcons(R.drawable.classic_icon_foggy, -1, R.drawable.classic_little_icon_foggy_shadow, -1),
        "53" to ClassicIcons(R.drawable.classic_icon_haze, -1, R.drawable.classic_little_icon_haze_shadow, -1),
        "54" to ClassicIcons(R.drawable.classic_icon_haze, -1, R.drawable.classic_little_icon_haze_shadow, -1),
        "55" to ClassicIcons(R.drawable.classic_icon_haze, -1, R.drawable.classic_little_icon_haze_shadow, -1),
        "56" to ClassicIcons(R.drawable.classic_icon_haze, -1, R.drawable.classic_little_icon_haze_shadow, -1),
        "57" to ClassicIcons(R.drawable.classic_icon_foggy, -1, R.drawable.classic_little_icon_foggy_shadow, -1),
        "58" to ClassicIcons(R.drawable.classic_icon_foggy, -1, R.drawable.classic_little_icon_foggy_shadow, -1),
        "99" to ClassicIcons(R.drawable.classic_icon_unknown, -1, R.drawable.classic_little_icon_unknown_shadow, -1),
    )

    private val blur1Digits = intArrayOf(
        R.drawable.classic_num_0_1,
        R.drawable.classic_num_1_1,
        R.drawable.classic_num_2_1,
        R.drawable.classic_num_3_1,
        R.drawable.classic_num_4_1,
        R.drawable.classic_num_5_1,
        R.drawable.classic_num_6_1,
        R.drawable.classic_num_7_1,
        R.drawable.classic_num_8_1,
        R.drawable.classic_num_9_1,
    )

    private val blur2Digits = intArrayOf(
        R.drawable.classic_num_0_2,
        R.drawable.classic_num_1_2,
        R.drawable.classic_num_2_2,
        R.drawable.classic_num_3_2,
        R.drawable.classic_num_4_2,
        R.drawable.classic_num_5_2,
        R.drawable.classic_num_6_2,
        R.drawable.classic_num_7_2,
        R.drawable.classic_num_8_2,
        R.drawable.classic_num_9_2,
    )

    private val smallBlur1Digits = intArrayOf(
        R.drawable.classic_small_num_0_1,
        R.drawable.classic_small_num_1_1,
        R.drawable.classic_small_num_2_1,
        R.drawable.classic_small_num_3_1,
        R.drawable.classic_small_num_4_1,
        R.drawable.classic_small_num_5_1,
        R.drawable.classic_small_num_6_1,
        R.drawable.classic_small_num_7_1,
        R.drawable.classic_small_num_8_1,
        R.drawable.classic_small_num_9_1,
    )

    private val smallBlur2Digits = intArrayOf(
        R.drawable.classic_small_num_0_2,
        R.drawable.classic_small_num_1_2,
        R.drawable.classic_small_num_2_2,
        R.drawable.classic_small_num_3_2,
        R.drawable.classic_small_num_4_2,
        R.drawable.classic_small_num_5_2,
        R.drawable.classic_small_num_6_2,
        R.drawable.classic_small_num_7_2,
        R.drawable.classic_small_num_8_2,
        R.drawable.classic_small_num_9_2,
    )

    @DrawableRes
    fun getLargeIcon(code: String?, isNight: Boolean): Int {
        val entry = iconMap[code?.takeIf { it.isNotBlank() }] ?: iconMap.getValue("99")
        return if (isNight && entry.nightLarge != -1) entry.nightLarge else entry.dayLarge
    }

    @DrawableRes
    fun getLittleShadowIcon(code: String?, isNight: Boolean): Int = when (code) {
        "1000" -> R.drawable.little_icon_sunrise_shadow
        "1001" -> R.drawable.little_icon_sunset_shadow
        else -> {
            val entry = iconMap[code?.takeIf { it.isNotBlank() }] ?: iconMap.getValue("99")
            if (isNight && entry.nightLittle != -1) entry.nightLittle else entry.dayLittle
        }
    }

    @DrawableRes
    fun getPollutionBg(aqi: Int): Int = when (WeatherCodeMapping.AqiLevel.getLevel(aqi)) {
        0, 1 -> R.drawable.classic_pollution_good
        2 -> R.drawable.classic_pollution_mild
        3 -> R.drawable.classic_pollution_moderate
        4 -> R.drawable.classic_pollution_severe
        else -> R.drawable.classic_pollution_serious
    }

    @DrawableRes
    fun crispDigit(digit: Int): Int =
        TemperatureDrawableResources.digit(digit.coerceIn(0, 9), 0)

    @DrawableRes
    fun crispMinus(): Int =
        TemperatureDrawableResources.minus(0)

    @DrawableRes
    fun blurDigit(digit: Int, stage: Int): Int {
        val index = digit.coerceIn(0, 9)
        return when {
            stage <= 0 -> crispDigit(index)
            stage == 1 -> blur1Digits[index]
            else -> blur2Digits[index]
        }
    }

    @DrawableRes
    fun blurMinus(stage: Int): Int = when {
        stage <= 0 -> crispMinus()
        stage == 1 -> R.drawable.classic_minus_1
        else -> R.drawable.classic_minus_2
    }

    @DrawableRes
    fun blurStrip(digitCount: Int): Int =
        if (digitCount <= 1) R.drawable.classic_one_blur else R.drawable.classic_mohuzhong

    @DrawableRes
    fun smallBlurDigit(digit: Int, stage: Int): Int {
        val index = digit.coerceIn(0, 9)
        return if (stage <= 1) smallBlur1Digits[index] else smallBlur2Digits[index]
    }

    @DrawableRes
    fun smallBlurMinus(stage: Int): Int =
        if (stage <= 1) R.drawable.classic_small_minus_1 else R.drawable.classic_small_minus_2

    @DrawableRes
    fun smallBlurDegree(stage: Int): Int =
        if (stage <= 1) R.drawable.classic_small_o_icon_1 else R.drawable.classic_small_o_icon_2

    @DrawableRes
    fun smallBlurStrip(): Int = R.drawable.classic_small_mohu
}
