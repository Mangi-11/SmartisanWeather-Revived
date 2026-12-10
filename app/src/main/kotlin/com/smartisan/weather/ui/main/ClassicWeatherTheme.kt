package com.smartisan.weather.ui.main

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.smartisan.weather.R
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Color palette and bitmap filter tokens for Classic 6.0.3 in both authentic Light Mode
 * and bespoke Smartisan Skeuomorphic Dark Mode (cool charcoal-slate + warm #FF7433 accent).
 */
@Immutable
internal data class ClassicWeatherPalette(
    val isNight: Boolean,
    val chassisTop: Color,
    val chassisBottom: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val mutedText: Color,
    val hourlyTempText: Color,
    val forecastHighText: Color,
    val forecastLowText: Color,
    val emptyText: Color,
    val alertIconTint: Color,
    val alertText: Color,
    val accent: Color,
    val digitTint: Color,
    val digitShadowPrimary: Color,
    val digitShadowSecondary: Color,
    val settingsIconTint: Color?,
    val indicatorSelectedFilter: ColorFilter?,
    val indicatorUnselectedFilter: ColorFilter?,
    val glyphColorFilter: ColorFilter?,
    val sunriseIconColorFilter: ColorFilter?,
    val blurDigitColorFilter: ColorFilter?,
    val timeDotColorFilter: ColorFilter?,
)

internal object ClassicWeatherPalettes {

    /**
     * Scales monochrome dark-gray 6.0.3 artwork (`RGB ~ 93..102`) up to luminous cool silver-white
     * (`#EFF1F5`) while leaving pure-black baked drop shadows (`RGB = 0`) pure black and keeping
     * every pixel's original alpha (`0..255`) 100% intact for anti-aliased edges and blur frames.
     */
    val DarkGlyphColorFilter: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                2.44f, 0f, 0f, 0f, 0f,
                0f, 2.46f, 0f, 0f, 0f,
                0f, 0f, 2.50f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )

    /** Sunrise/sunset forecast glyphs (`RGB = 69`) need a higher linear gain to match `#ECEFF3`. */
    val DarkSunriseGlyphColorFilter: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                3.42f, 0f, 0f, 0f, 0f,
                0f, 3.46f, 0f, 0f, 0f,
                0f, 0f, 3.52f, 0f, 0f,
                0f, 0f, 0f, 1.15f, 0f,
            ),
        ),
    )

    /** Stage-1/2 blur digits & `classic_temp_type_c/f` (`RGB ~ 93..95`) mapped to `#F0F2F5`. */
    val DarkBlurDigitColorFilter: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                2.56f, 0f, 0f, 0f, 0f,
                0f, 2.58f, 0f, 0f, 0f,
                0f, 0f, 2.62f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )

    /**
     * Eliminates the spurious ~5% white rectangle (`RGBA(248, 248, 248, 12..13)`) baked into
     * 6.0.3's `classic_btn_unpressed.png` and `classic_btn_pressed.png` across `x=0..382, y=29..190`,
     * while preserving `alpha >= 250 -> 255` and smooth radial drop shadow (`alpha = 63..97`).
     */
    val LightSwitchThumbCleanFilter: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, 1.068f, -15.8f,
            ),
        ),
    )

    /** Adds tactile pressed surface darkening since `classic_btn_pressed` is nearly identical to unpressed. */
    val LightSwitchThumbPressedFilter: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                0.955f, 0f, 0f, 0f, 0f,
                0f, 0.955f, 0f, 0f, 0f,
                0f, 0f, 0.960f, 0f, 0f,
                0f, 0f, 0f, 1.068f, -15.8f,
            ),
        ),
    )

    /**
     * `classic_dot_highlight` / `classic_weather_arrow_seleted` have `maxAlpha = 153/255` (60%).
     * Boost alpha by `1.67x` -> `100%` and map RGB to Smartisan dark accent `#FF7433`.
     */
    val DarkIndicatorSelectedFilter: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                0f, 0f, 0f, 0f, 255f,
                0f, 0f, 0f, 0f, 116f,
                0f, 0f, 0f, 0f, 51f,
                0f, 0f, 0f, 1.67f, 0f,
            ),
        ),
    )

    /**
     * `classic_dot_grey` / `classic_weather_arrow_normal` have `maxAlpha = 26/255` (10%).
     * Boost alpha by `3.4f` -> `35%` and map RGB to `#A8ACB3` so unselected dots are legible on `#1D2024`.
     */
    val DarkIndicatorUnselectedFilter: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                0f, 0f, 0f, 0f, 168f,
                0f, 0f, 0f, 0f, 172f,
                0f, 0f, 0f, 0f, 179f,
                0f, 0f, 0f, 3.4f, 0f,
            ),
        ),
    )

    val Light: ClassicWeatherPalette = ClassicWeatherPalette(
        isNight = false,
        chassisTop = Color(0xFFF8F8F8),
        chassisBottom = Color(0xFFDEDEDE),
        primaryText = Color(0x9A000000),
        secondaryText = Color(0x66000000),
        mutedText = Color(0x4C000000),
        hourlyTempText = Color(0x80000000),
        forecastHighText = Color(0x66000000),
        forecastLowText = Color(0x4C000000),
        emptyText = Color(0x88000000),
        alertIconTint = Color(0xFFD9534F),
        alertText = Color(0xFFB94A48),
        accent = Color(0xFFE05A2B),
        // #9A000000 over #EEEEEF card surface equals RGB(94, 94, 95), matching classic_temp_type_c.png
        digitTint = Color(0xFF5E5F5F),
        digitShadowPrimary = Color(0x16000000),
        digitShadowSecondary = Color(0x0B000000),
        settingsIconTint = null,
        indicatorSelectedFilter = null,
        indicatorUnselectedFilter = null,
        glyphColorFilter = null,
        sunriseIconColorFilter = null,
        blurDigitColorFilter = null,
        timeDotColorFilter = null,
    )

    val Dark: ClassicWeatherPalette = ClassicWeatherPalette(
        isNight = true,
        chassisTop = Color(0xFF26292E),
        chassisBottom = Color(0xFF1D2024),
        primaryText = Color(0xFFF2F2F3),
        secondaryText = Color(0xFFB6B9BF),
        mutedText = Color(0xFF9FA1A4),
        hourlyTempText = Color(0xFFE8EAEE),
        forecastHighText = Color(0xFFE6E8EC),
        forecastLowText = Color(0xFF9FA1A4),
        emptyText = Color(0xFFD2D3D5),
        alertIconTint = Color(0xFFFF7A6B),
        alertText = Color(0xFFFF887A),
        accent = Color(0xFFFF7433),
        digitTint = Color(0xFFF0F2F5),
        digitShadowPrimary = Color(0x42000000),
        digitShadowSecondary = Color(0x22000000),
        settingsIconTint = Color(0xFFD2D3D5),
        indicatorSelectedFilter = DarkIndicatorSelectedFilter,
        indicatorUnselectedFilter = DarkIndicatorUnselectedFilter,
        glyphColorFilter = DarkGlyphColorFilter,
        sunriseIconColorFilter = DarkSunriseGlyphColorFilter,
        blurDigitColorFilter = DarkBlurDigitColorFilter,
        timeDotColorFilter = ColorFilter.tint(Color(0x669FA1A4)),
    )

    fun forNightMode(isNight: Boolean): ClassicWeatherPalette = if (isNight) Dark else Light
}

/**
 * Industrial vertical proportion metrics for Classic 6.0.3 across compact windows (<540dp),
 * classic 16:9 phones (540..650dp), modern tall phones (18.5:9..21:9, 660..900dp), and large screens.
 */
@Immutable
internal data class ClassicLayoutMetrics(
    val scrollable: Boolean,
    val topAirHeight: Dp,
    val actionBarHeight: Dp,
    val preCardGap: Dp,
    val topCardHeight: Dp,
    val interCardGap: Dp,
    val bottomCardHeight: Dp,
    val postCardAirHeight: Dp,
    val footerHeight: Dp,
    val bottomChinHeight: Dp,
    val tallFactor: Float,
    val wideFactor: Float,
) {
    val contentScale: Float get() = 1f + 0.13f * tallFactor
    val forecastScale: Float get() = 1f + 0.09f * tallFactor
    val largeIconSize: Dp get() = lerp(150.dp, 170.dp, tallFactor)
    val largeIconStartMargin: Dp get() = lerp(15.dp, 20.dp, wideFactor)
    val separatorStartMargin: Dp get() = lerp(8.dp, 12.dp, wideFactor)
    val separatorHeight: Dp get() = lerp(164.67.dp, 202.dp, tallFactor)
    val page1RightStartPadding: Dp get() = lerp(13.dp, 16.5.dp, wideFactor)
    val page1MetaSpacing: Dp get() = lerp(3.dp, 5.dp, tallFactor)
    val page2BackButtonWidth: Dp get() = lerp(67.dp, 81.dp, wideFactor)
    val page2RowSpacing: Dp get() = lerp(5.dp, 8.5.dp, tallFactor)
    val forecastVerticalPadding: Dp get() = ((bottomCardHeight - 136.dp) * 0.23f).coerceIn(8.dp, 22.dp)

    companion object {
        private val HeaderHeight = 49.33.dp // 48.dp title bar + 1.33.dp bevel hairline

        fun calculate(maxWidth: Dp, maxHeight: Dp): ClassicLayoutMetrics {
            val wideFactor = ((maxWidth - 360.dp) / 60.dp).coerceIn(0f, 1f)
            if (maxHeight < 540.dp) {
                return ClassicLayoutMetrics(
                    scrollable = true,
                    topAirHeight = 0.dp,
                    actionBarHeight = 68.dp,
                    preCardGap = 2.dp,
                    topCardHeight = 236.dp,
                    interCardGap = 16.dp,
                    bottomCardHeight = 160.dp,
                    postCardAirHeight = 0.dp,
                    footerHeight = 52.dp,
                    bottomChinHeight = 0.dp,
                    tallFactor = 0f,
                    wideFactor = wideFactor,
                )
            }

            if (maxHeight <= 600.dp) {
                val t = ((maxHeight - 540.dp) / 60.dp).coerceIn(0f, 1f)
                val actionBar = lerp(58.dp, 68.dp, t)
                val topCard = lerp(224.dp, 242.dp, t)
                val gap = lerp(14.dp, 17.dp, t)
                val bottomCard = lerp(146.dp, 168.dp, t)
                val used = HeaderHeight + actionBar + topCard + gap + bottomCard
                val footer = (maxHeight - used).coerceAtLeast(44.dp)
                return ClassicLayoutMetrics(
                    scrollable = false,
                    topAirHeight = 0.dp,
                    actionBarHeight = actionBar,
                    preCardGap = 0.dp,
                    topCardHeight = topCard,
                    interCardGap = gap,
                    bottomCardHeight = bottomCard,
                    postCardAirHeight = 0.dp,
                    footerHeight = footer,
                    bottomChinHeight = 0.dp,
                    tallFactor = 0f,
                    wideFactor = wideFactor,
                )
            }

            // Above 600.dp (18.5:9 .. 21:9 tall phones & large screens):
            // 1. Scale card heights moderately (~300..308.dp top, ~222..228.dp bottom on 20:9) while
            //    proportionally scaling inner glyphs & bitmap digits (1.13x / 1.09x) so cards stay crisp
            //    horizontal rectangles (~1.22..1.34 aspect) with zero hollow inner bands.
            // 2. Keep city indicator dots coupled to the bottom card (~46..50.dp below card) and distribute
            //    outer chassis breathing room symmetrically across topAir, preCardGap, and bottomChin so
            //    every margin flows ~42..54.dp with zero bottom desert.
            val rawExtra = maxHeight - 600.dp
            val cardExtra = rawExtra.coerceAtMost(270.dp)
            val cardWidth = (maxWidth - 36.dp).coerceAtLeast(280.dp)

            val actionBar = 68.dp - (cardExtra * 0.048f).coerceAtMost(12.dp)
            val baseTopAir = (cardExtra * 0.132f).coerceAtMost(35.dp)
            val basePreCard = (cardExtra * 0.128f).coerceAtMost(34.dp)

            val maxTopCardByWidth = (cardWidth * 0.82f).coerceAtLeast(242.dp)
            val topCard = (242.dp + cardExtra * 0.245f).coerceAtMost(maxTopCardByWidth)
            val interGap = 17.dp + (cardExtra * 0.042f).coerceAtMost(11.dp)
            val maxBottomCardByWidth = (cardWidth * 0.61f).coerceAtLeast(168.dp)
            val bottomCard = (168.dp + cardExtra * 0.228f).coerceAtMost(maxBottomCardByWidth)
            val tallFactor = ((topCard - 242.dp) / 64.dp).coerceIn(0f, 1f)

            val baseUsed = HeaderHeight + baseTopAir + actionBar + basePreCard + topCard + interGap + bottomCard
            val baseRemaining = (maxHeight - baseUsed).coerceAtLeast(48.dp)
            val footerBar = 48.dp
            val freeLower = (baseRemaining - footerBar).coerceAtLeast(0.dp)

            // Keep dots coupled ~22..26.dp below bottomCard (center at ~46..50.dp); if ultra-tall / narrow
            // viewports leave >84.dp of free lower space, share the overflow symmetrically with upper air.
            val lowerOverflow = (freeLower - 60.dp).coerceAtLeast(0.dp)
            val topAir = baseTopAir + lowerOverflow * 0.34f
            val preCard = basePreCard + lowerOverflow * 0.22f
            val adjustedFreeLower = (freeLower - lowerOverflow * 0.56f).coerceAtLeast(0.dp)
            val postCardAir = (adjustedFreeLower * 0.44f).coerceAtMost(26.dp)
            val bottomChin = (adjustedFreeLower - postCardAir).coerceAtLeast(0.dp)

            return ClassicLayoutMetrics(
                scrollable = false,
                topAirHeight = topAir,
                actionBarHeight = actionBar,
                preCardGap = preCard,
                topCardHeight = topCard,
                interCardGap = interGap,
                bottomCardHeight = bottomCard,
                postCardAirHeight = postCardAir,
                footerHeight = footerBar,
                bottomChinHeight = bottomChin,
                tallFactor = tallFactor,
                wideFactor = wideFactor,
            )
        }
    }
}

/** Draws the dark-mode double-bevel etched header divider matching 6.0.3's `classic_line.9.png`. */
internal fun DrawScope.drawClassicDarkHeaderDivider() {
    val strokePx = 1.dp.toPx().coerceAtLeast(1f)
    drawLine(
        brush = Brush.horizontalGradient(
            0f to Color.Transparent,
            0.06f to Color(0xB3090A0D),
            0.94f to Color(0xB3090A0D),
            1f to Color.Transparent,
        ),
        start = Offset(0f, strokePx * 0.5f),
        end = Offset(size.width, strokePx * 0.5f),
        strokeWidth = strokePx,
    )
    drawLine(
        brush = Brush.horizontalGradient(
            0f to Color.Transparent,
            0.06f to Color(0x18FFFFFF),
            0.94f to Color(0x18FFFFFF),
            1f to Color.Transparent,
        ),
        start = Offset(0f, strokePx * 1.5f),
        end = Offset(size.width, strokePx * 1.5f),
        strokeWidth = strokePx,
    )
}

/**
 * Sculpted Dark Mode Top Weather Card (`#33373E -> #2B2F35`, `5.dp` corner radius, ambient drop shadow,
 * `1.dp` dark outer recess border `#990B0C0E`, and `1.dp` top specular inner highlight `#18FFFFFF`).
 */
internal fun Modifier.classicDarkTopCardSurface(): Modifier = drawBehind {
    val radiusPx = 5.dp.toPx()
    val corner = CornerRadius(radiusPx, radiusPx)
    val oneDp = 1.dp.toPx()

    // Soft layered ambient drop shadow below the card
    drawRoundRect(
        color = Color(0x16000000),
        topLeft = Offset(-oneDp, oneDp * 2.5f),
        size = Size(size.width + oneDp * 2f, size.height + oneDp * 2.5f),
        cornerRadius = CornerRadius(radiusPx + oneDp, radiusPx + oneDp),
    )
    drawRoundRect(
        color = Color(0x2E000000),
        topLeft = Offset(0f, oneDp * 1.5f),
        size = size,
        cornerRadius = corner,
    )

    // Satin charcoal-slate card body
    drawRoundRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF33373E),
            0.55f to Color(0xFF2E3239),
            1f to Color(0xFF2B2F35),
        ),
        size = size,
        cornerRadius = corner,
    )

    // Subtle top ambient sheen inside card
    val clip = Path().apply {
        addRoundRect(RoundRect(Rect(Offset.Zero, size), corner))
    }
    clipPath(clip) {
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color(0x10FFFFFF),
                1f to Color.Transparent,
                startY = 0f,
                endY = size.height * 0.22f,
            ),
            size = Size(size.width, size.height * 0.22f),
        )
        // 1.dp top specular inner highlight just inside the outer dark recess border
        drawLine(
            brush = Brush.horizontalGradient(
                0f to Color(0x06FFFFFF),
                0.08f to Color(0x1CFFFFFF),
                0.92f to Color(0x1CFFFFFF),
                1f to Color(0x06FFFFFF),
            ),
            start = Offset(radiusPx * 0.6f, oneDp * 1.5f),
            end = Offset(size.width - radiusPx * 0.6f, oneDp * 1.5f),
            strokeWidth = oneDp,
        )
    }

    // 1.dp outer dark recess border
    drawRoundRect(
        color = Color(0x990B0C0E),
        topLeft = Offset(oneDp * 0.5f, oneDp * 0.5f),
        size = Size(size.width - oneDp, size.height - oneDp),
        cornerRadius = corner,
        style = Stroke(width = oneDp),
    )
}

/**
 * Light-mode 9-slice renderer for `classic_bg_forecast.9.png` (`976x366 px` @3x).
 *
 * The original `.9.png` has `xDivs = [487, 488]` (a single pixel in Column 3), which creates a
 * wide flat stripe down the middle column on screens wider than 360dp. Slicing the raw unscaled
 * bitmap with preserved `8.dp` corners and uniform middle horizontal scaling keeps 100% authentic
 * 6.0.3 pixels while eliminating the Column-3 band at every width and height.
 */
@Composable
internal fun Modifier.classicForecastCardSurface(
    isNight: Boolean,
    hourlyProgress: () -> Float,
): Modifier {
    if (isNight) {
        return drawBehind { drawClassicDarkForecastCard(hourlyProgress()) }
    }
    val resources = LocalResources.current
    val bitmap = remember(resources) {
        val options = BitmapFactory.Options().apply { inScaled = false }
        BitmapFactory.decodeResource(resources, R.drawable.classic_bg_forecast, options).asImageBitmap()
    }
    return drawBehind { drawClassicLightForecastNineSlice(bitmap) }
}

private fun DrawScope.drawClassicLightForecastNineSlice(bitmap: ImageBitmap) {
    val srcW = bitmap.width
    val srcH = bitmap.height
    val dstW = size.width.roundToInt()
    val dstH = size.height.roundToInt()
    if (srcW <= 48 || srcH <= 48 || dstW <= 4 || dstH <= 4) return

    val srcX = intArrayOf(0, 24, srcW - 24, srcW)
    val srcY = intArrayOf(0, min(133, srcH / 3), maxOf(srcH - 133, srcH * 2 / 3), srcH)

    val cornerX = min(8.dp.toPx(), dstW * 0.25f).roundToInt()
    val capY = min(44.dp.toPx(), dstH * 0.38f).roundToInt()
    val dstX = intArrayOf(0, cornerX, dstW - cornerX, dstW)
    val dstY = intArrayOf(0, capY, dstH - capY, dstH)

    for (row in 0 until 3) {
        val sh = srcY[row + 1] - srcY[row]
        val dh = dstY[row + 1] - dstY[row]
        if (sh <= 0 || dh <= 0) continue
        for (col in 0 until 3) {
            val sw = srcX[col + 1] - srcX[col]
            val dw = dstX[col + 1] - dstX[col]
            if (sw <= 0 || dw <= 0) continue
            drawImage(
                image = bitmap,
                srcOffset = IntOffset(srcX[col], srcY[row]),
                srcSize = IntSize(sw, sh),
                dstOffset = IntOffset(dstX[col], dstY[row]),
                dstSize = IntSize(dw, dh),
                filterQuality = FilterQuality.Medium,
            )
        }
    }
}

/**
 * Bespoke Dark Mode 5-Column Recessed Forecast Card (`#30343B -> #272B31`, 5 vertical fluted bays
 * aligned to Daily columns, subtle active `今天` column highlight, dark etched bay dividers,
 * top/bottom metallic cone reflections, `1.dp` `#990B0C0E` recess border, and `#18FFFFFF` inner rim).
 */
private fun DrawScope.drawClassicDarkForecastCard(hourlyProgress: Float) {
    val radiusPx = 5.dp.toPx()
    val corner = CornerRadius(radiusPx, radiusPx)
    val oneDp = 1.dp.toPx()
    val dailyPresence = (1f - hourlyProgress).coerceIn(0f, 1f)

    // Soft ambient drop shadow
    drawRoundRect(
        color = Color(0x16000000),
        topLeft = Offset(-oneDp, oneDp * 2.5f),
        size = Size(size.width + oneDp * 2f, size.height + oneDp * 2.5f),
        cornerRadius = CornerRadius(radiusPx + oneDp, radiusPx + oneDp),
    )
    drawRoundRect(
        color = Color(0x2E000000),
        topLeft = Offset(0f, oneDp * 1.5f),
        size = size,
        cornerRadius = corner,
    )

    // Base card body
    drawRoundRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF31353C),
            0.5f to Color(0xFF2B2F36),
            1f to Color(0xFF282C32),
        ),
        size = size,
        cornerRadius = corner,
    )

    val clip = Path().apply {
        addRoundRect(RoundRect(Rect(Offset.Zero, size), corner))
    }
    clipPath(clip) {
        val sidePad = 9.dp.toPx()
        val innerWidth = (size.width - sidePad * 2f).coerceAtLeast(1f)
        val bayWidth = innerWidth / 5f

        // Active column 0 ("今天") subtle elevated sheen in Daily mode
        if (dailyPresence > 0.01f) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.055f * dailyPresence),
                    0.6f to Color.White.copy(alpha = 0.022f * dailyPresence),
                    1f to Color.White.copy(alpha = 0.040f * dailyPresence),
                ),
                topLeft = Offset(0f, 0f),
                size = Size(sidePad + bayWidth, size.height),
            )
        }

        // 5 vertical fluted bays with top & bottom metallic specular cone reflections (Daily mode)
        if (dailyPresence > 0.005f) {
            for (i in 0 until 5) {
                val bayLeft = if (i == 0) 0f else sidePad + bayWidth * i
                val bayRight = if (i == 4) size.width else sidePad + bayWidth * (i + 1)
                val centerX = sidePad + bayWidth * (i + 0.5f)
                val coneRadius = maxOf(bayWidth * 0.72f, size.height * 0.34f)

                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color.White.copy(alpha = 0.078f * dailyPresence),
                        0.65f to Color.White.copy(alpha = 0.020f * dailyPresence),
                        1f to Color.Transparent,
                        center = Offset(centerX, 0f),
                        radius = coneRadius,
                    ),
                    radius = coneRadius,
                    center = Offset(centerX, 0f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color.White.copy(alpha = 0.051f * dailyPresence),
                        0.7f to Color.White.copy(alpha = 0.012f * dailyPresence),
                        1f to Color.Transparent,
                        center = Offset(centerX, size.height),
                        radius = coneRadius * 0.85f,
                    ),
                    radius = coneRadius * 0.85f,
                    center = Offset(centerX, size.height),
                )

                // Concave inner bay shading along Daily bay edges (fades to 0 in Hourly mode)
                val edgeShade = Color.Black.copy(alpha = 0.086f * dailyPresence)
                drawRect(
                    brush = Brush.horizontalGradient(
                        0f to edgeShade,
                        0.18f to Color.Transparent,
                        0.82f to Color.Transparent,
                        1f to edgeShade,
                        startX = bayLeft,
                        endX = bayRight,
                    ),
                    topLeft = Offset(bayLeft, 0f),
                    size = Size(bayRight - bayLeft, size.height),
                )
            }

            // 4 etched vertical bay hairlines between the 5 Daily columns (fade completely out in Hourly mode
            // so Bay #1 never cuts through the shifted Hourly columns 01:00..05:00)
            val hairline = (0.75.dp.toPx()).coerceAtLeast(1f)
            for (i in 1..4) {
                val x = sidePad + bayWidth * i
                drawLine(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.12f to Color(0xFF14161A).copy(alpha = 0.65f * dailyPresence),
                        0.88f to Color(0xFF14161A).copy(alpha = 0.65f * dailyPresence),
                        1f to Color.Transparent,
                    ),
                    start = Offset(x - hairline * 0.5f, oneDp * 2f),
                    end = Offset(x - hairline * 0.5f, size.height - oneDp * 2f),
                    strokeWidth = hairline,
                )
                drawLine(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.12f to Color.White.copy(alpha = 0.065f * dailyPresence),
                        0.88f to Color.White.copy(alpha = 0.065f * dailyPresence),
                        1f to Color.Transparent,
                    ),
                    start = Offset(x + hairline * 0.5f, oneDp * 2f),
                    end = Offset(x + hairline * 0.5f, size.height - oneDp * 2f),
                    strokeWidth = hairline,
                )
            }
        }

        // Open-bay soft ambient top & bottom sheen in Hourly mode (`hourlyProgress -> 1f`)
        val hourlyPresence = hourlyProgress.coerceIn(0f, 1f)
        if (hourlyPresence > 0.005f) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.045f * hourlyPresence),
                    0.28f to Color.Transparent,
                    0.76f to Color.Transparent,
                    1f to Color.White.copy(alpha = 0.025f * hourlyPresence),
                ),
                size = size,
            )
        }

        // 1.dp top specular inner rim highlight
        drawLine(
            brush = Brush.horizontalGradient(
                0f to Color(0x06FFFFFF),
                0.08f to Color(0x1AFFFFFF),
                0.92f to Color(0x1AFFFFFF),
                1f to Color(0x06FFFFFF),
            ),
            start = Offset(radiusPx * 0.6f, oneDp * 1.5f),
            end = Offset(size.width - radiusPx * 0.6f, oneDp * 1.5f),
            strokeWidth = oneDp,
        )
    }

    // 1.dp dark outer recess border
    drawRoundRect(
        color = Color(0x990B0C0E),
        topLeft = Offset(oneDp * 0.5f, oneDp * 0.5f),
        size = Size(size.width - oneDp, size.height - oneDp),
        cornerRadius = corner,
        style = Stroke(width = oneDp),
    )
}

/**
 * Draws the machined Dark Mode C/F pill switch inside the exact `83.67.dp x 73.33.dp` 6.0.3 canvas:
 * recessed `#1D2025` pill track (`6.dp..78.dp`, `22.dp..51.33.dp`) + raised satin-charcoal circular
 * thumb (`27.67.dp` diameter, traveling `44.dp`) with specular rim and pressed sink.
 */
internal fun DrawScope.drawClassicDarkTemperatureSwitch(
    progress: Float,
    pressed: Boolean,
) {
    val oneDp = 1.dp.toPx()
    val trackLeft = 6.dp.toPx()
    val trackTop = 22.dp.toPx()
    val trackWidth = 72.dp.toPx()
    val trackHeight = 29.33.dp.toPx()
    val trackRadius = trackHeight * 0.5f
    val trackCorner = CornerRadius(trackRadius, trackRadius)

    // Bottom outer lip highlight of recessed pill socket
    drawRoundRect(
        color = Color(0x16FFFFFF),
        topLeft = Offset(trackLeft, trackTop + oneDp * 0.8f),
        size = Size(trackWidth, trackHeight),
        cornerRadius = trackCorner,
    )

    // Recessed matte #1D2025 pill track
    drawRoundRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF171A1E),
            0.35f to Color(0xFF1D2025),
            1f to Color(0xFF22262C),
            startY = trackTop,
            endY = trackTop + trackHeight,
        ),
        topLeft = Offset(trackLeft, trackTop),
        size = Size(trackWidth, trackHeight),
        cornerRadius = trackCorner,
    )

    // Inner top recessed shadow inside the pill socket
    val trackClip = Path().apply {
        addRoundRect(
            RoundRect(
                Rect(Offset(trackLeft, trackTop), Size(trackWidth, trackHeight)),
                trackCorner,
            ),
        )
    }
    clipPath(trackClip) {
        drawRoundRect(
            color = Color(0x8008090B),
            topLeft = Offset(trackLeft, trackTop + oneDp * 0.6f),
            size = Size(trackWidth, trackHeight),
            cornerRadius = trackCorner,
            style = Stroke(width = oneDp * 1.4f),
        )
    }

    // Track crisp outer border
    drawRoundRect(
        color = Color(0xB30B0C0E),
        topLeft = Offset(trackLeft, trackTop),
        size = Size(trackWidth, trackHeight),
        cornerRadius = trackCorner,
        style = Stroke(width = oneDp * 0.9f),
    )

    // Machined circular thumb (`27.67.dp` diameter, center X from 20.17.dp to 64.17.dp)
    val thumbRadius = (27.67.dp.toPx()) * 0.5f
    val centerX = (20.17f + progress.coerceIn(0f, 1f) * 44f).dp.toPx()
    val pressSink = if (pressed) 0.45.dp.toPx() else 0f
    val centerY = trackTop + trackHeight * 0.5f + pressSink

    // Soft downward drop shadow
    val shadowOffset = if (pressed) 1.2.dp.toPx() else 2.4.dp.toPx()
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color(0x66000000),
            0.72f to Color(0x30000000),
            1f to Color.Transparent,
            center = Offset(centerX, centerY + shadowOffset),
            radius = thumbRadius * 1.24f,
        ),
        radius = thumbRadius * 1.24f,
        center = Offset(centerX, centerY + shadowOffset),
    )

    // Raised satin-charcoal thumb body
    drawCircle(
        brush = Brush.verticalGradient(
            0f to if (pressed) Color(0xFF414650) else Color(0xFF4C525C),
            0.55f to if (pressed) Color(0xFF373C44) else Color(0xFF3E434C),
            1f to if (pressed) Color(0xFF2F333A) else Color(0xFF343941),
            startY = centerY - thumbRadius,
            endY = centerY + thumbRadius,
        ),
        radius = thumbRadius,
        center = Offset(centerX, centerY),
    )

    // Subtle machined inner concavity sheen
    drawCircle(
        brush = Brush.verticalGradient(
            0f to Color(0x08000000),
            1f to Color(0x10FFFFFF),
            startY = centerY - thumbRadius * 0.68f,
            endY = centerY + thumbRadius * 0.68f,
        ),
        radius = thumbRadius * 0.68f,
        center = Offset(centerX, centerY),
    )

    // Top specular highlight rim
    drawCircle(
        brush = Brush.verticalGradient(
            0f to if (pressed) Color(0x16FFFFFF) else Color(0x2AFFFFFF),
            0.45f to Color(0x08FFFFFF),
            1f to Color(0x33000000),
            startY = centerY - thumbRadius,
            endY = centerY + thumbRadius,
        ),
        radius = thumbRadius - oneDp * 0.45f,
        center = Offset(centerX, centerY),
        style = Stroke(width = oneDp * 0.9f),
    )

    // Crisp outer dark rim
    drawCircle(
        color = Color(0xAA0C0E11),
        radius = thumbRadius,
        center = Offset(centerX, centerY),
        style = Stroke(width = oneDp * 0.75f),
    )
}
