package com.smartisan.weather.ui.main

import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.smartisan.weather.R
import com.smartisan.weather.custom.NightWeatherActionDrawable
import com.smartisan.weather.data.model.DailyForecast
import com.smartisan.weather.data.model.Observe
import com.smartisan.weather.data.model.SavedCity
import com.smartisan.weather.data.model.Weather
import com.smartisan.weather.ui.components.WeatherDrawable
import com.smartisan.weather.ui.components.WeatherText
import com.smartisan.weather.ui.components.collectWeatherPressedAsState
import com.smartisan.weather.ui.components.rememberWeatherDrawablePainter
import com.smartisan.weather.ui.components.weatherDrawableBackground
import com.smartisan.weather.util.ResMappingUtil
import com.smartisan.weather.util.ThemeUtils
import com.smartisan.weather.util.Utility
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as DateTextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

/** OvershootInterpolator(0.5f) used by 6.0.3 SmartisanScrollView & bottom_anim_layout. */
internal val ClassicOvershoot = Easing {
    val t = it - 1f
    t * t * (1.5f * t + 0.5f) + 1f
}

/**
 * Classic 6.0.3 skeuomorphic weather home screen.
 *
 * Preserves authentic 6.0.3 bitmap typography & mechanical drum-roll/overshoot animations,
 * scales vertical proportions harmoniously across 16:9 and modern 20:9 tall screens without voids
 * or NinePatch column distortion, and renders a bespoke Smartisan Skeuomorphic Dark Mode at night.
 */
@Composable
internal fun ClassicWeatherContent(
    state: WeatherUiState,
    page: WeatherPage,
    direction: Int,
    drag: () -> Float,
    fadeDistance: Float,
    departure: WeatherDeparture?,
    pagerModifier: Modifier,
    onSelectCity: (Int) -> Unit,
    onRefresh: () -> Unit,
    onToggleUnit: () -> Unit,
    onAddCity: () -> Unit,
    onManageCities: () -> Unit,
    onOpenAlerts: (SavedCity, Weather) -> Unit,
    onLocate: () -> Unit,
    onOpenSource: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isNight = remember(context, configuration.uiMode) { ThemeUtils.isNightMode(context) }
    val palette = ClassicWeatherPalettes.forNightMode(isNight)
    var activeHourlyProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(page.key, page.weather?.isComplete) {
        if (page.weather?.isComplete != true) activeHourlyProgress = 0f
    }

    val chassisModifier = if (palette.isNight) {
        modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(palette.chassisTop, palette.chassisBottom)),
        )
    } else {
        modifier.fillMaxSize().weatherDrawableBackground(R.drawable.classic_vp_background)
    }

    Box(chassisModifier) {
        Box(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            BoxWithConstraints(pagerModifier.widthIn(max = 480.dp).fillMaxSize().clipToBounds()) {
                val metrics = ClassicLayoutMetrics.calculate(maxWidth = maxWidth, maxHeight = maxHeight)
                val rootScroll = rememberScrollState()
                Column(
                    if (metrics.scrollable) Modifier.fillMaxSize().verticalScroll(rootScroll) else Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Title bar (48.dp) + settings button
                    Box(Modifier.fillMaxWidth().height(48.dp)) {
                        PageLayer(page, direction, drag, fadeDistance, departure, Modifier.fillMaxSize()) { snapshot ->
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                WeatherText(
                                    cityTitle(snapshot.city),
                                    Modifier.padding(horizontal = 52.dp),
                                    color = palette.primaryText,
                                    fontSize = weatherDpTextSize(18f),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        WeatherSettingsButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp),
                            nightTint = palette.settingsIconTint,
                        )
                    }

                    // Etched header bevel hairline
                    if (palette.isNight) {
                        Canvas(Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(1.5.dp)) {
                            drawClassicDarkHeaderDivider()
                        }
                    } else {
                        WeatherDrawable(
                            R.drawable.classic_line,
                            null,
                            Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(1.33.dp),
                        )
                    }

                    if (metrics.topAirHeight > 0.dp) {
                        Spacer(Modifier.height(metrics.topAirHeight))
                    }

                    // Bounded action bar (never stretched into a tall void)
                    ClassicActions(
                        isCelsius = page.isCelsius,
                        loading = page.loading,
                        hasCity = page.city != null,
                        palette = palette,
                        onToggleUnit = onToggleUnit,
                        onRefresh = onRefresh,
                        onAddCity = onAddCity,
                        onManageCities = onManageCities,
                        modifier = Modifier.fillMaxWidth().height(metrics.actionBarHeight),
                    )

                    if (metrics.preCardGap > 0.dp) {
                        Spacer(Modifier.height(metrics.preCardGap))
                    }

                    // Top Weather Card (Front observation <-> Back detail parallax transition)
                    val topCardSurface = if (palette.isNight) {
                        Modifier.classicDarkTopCardSurface()
                    } else {
                        Modifier.weatherDrawableBackground(R.drawable.classic_bg_weather_info)
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .height(metrics.topCardHeight)
                            .testTag("classic_top_card")
                            .then(topCardSurface),
                    ) {
                        PageLayer(page, direction, drag, fadeDistance, departure, Modifier.fillMaxSize()) { snapshot ->
                            if (snapshot.weather?.isComplete == true) {
                                key(snapshot.key) {
                                    ClassicTopCardContent(
                                        page = snapshot,
                                        metrics = metrics,
                                        palette = palette,
                                        onOpenAlerts = onOpenAlerts,
                                        onOpenSource = onOpenSource,
                                    )
                                }
                            } else {
                                ClassicEmptyCard(snapshot, palette, onAddCity, onLocate, onRefresh)
                            }
                        }
                    }

                    // Cohesive diptych inter-card gap (14..24.5.dp)
                    Spacer(Modifier.height(metrics.interCardGap))

                    // Bottom 5-Column Forecast Card (Daily <-> Hourly staggered ClassicOvershoot)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .height(metrics.bottomCardHeight)
                            .testTag("classic_forecast_card")
                            .classicForecastCardSurface(
                                isNight = palette.isNight,
                                hourlyProgress = { activeHourlyProgress },
                            ),
                    ) {
                        PageLayer(page, direction, drag, fadeDistance, departure, Modifier.fillMaxSize()) { snapshot ->
                            snapshot.weather?.takeIf { it.isComplete }?.let { weather ->
                                key(snapshot.key) {
                                    ClassicForecastCard(
                                        cityKey = snapshot.key,
                                        weather = weather,
                                        isCelsius = snapshot.isCelsius,
                                        refreshVersion = snapshot.version,
                                        metrics = metrics,
                                        palette = palette,
                                        isActivePage = snapshot.key == page.key,
                                        onHourlyProgress = { activeHourlyProgress = it },
                                    )
                                }
                            }
                        }
                    }

                    if (metrics.postCardAirHeight > 0.dp) {
                        Spacer(Modifier.height(metrics.postCardAirHeight))
                    }

                    // Grounded bottom city-indicator dock coupled to the bottom forecast card
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(metrics.footerHeight)
                            .testTag("classic_footer_dock"),
                        contentAlignment = Alignment.Center,
                    ) {
                        ClassicCityIndicators(
                            cities = state.cities,
                            current = state.currentIndex,
                            palette = palette,
                            onSelect = onSelectCity,
                        )
                    }

                    if (metrics.bottomChinHeight > 0.dp) {
                        Spacer(Modifier.height(metrics.bottomChinHeight))
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassicActions(
    isCelsius: Boolean,
    loading: Boolean,
    hasCity: Boolean,
    palette: ClassicWeatherPalette,
    onToggleUnit: () -> Unit,
    onRefresh: () -> Unit,
    onAddCity: () -> Unit,
    onManageCities: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    // 5.dp start aligns the °C disc's left edge (5 + 12.67 = 17.67.dp) with the 18.dp card edge;
    // 8.33.dp end aligns the list disc's right edge (8.33 + 9.67 = 18.0.dp) with the 18.dp card edge.
    Row(
        modifier.padding(start = 5.dp, end = 8.33.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ClassicUnitBadge(
            isCelsiusBadge = true,
            selected = isCelsius,
            palette = palette,
            description = stringResource(R.string.celsius),
            onClick = {
                if (!isCelsius) {
                    haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
                    onToggleUnit()
                }
            },
        )
        ClassicTemperatureSwitch(
            isCelsius = isCelsius,
            palette = palette,
            onToggle = {
                haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
                onToggleUnit()
            },
        )
        ClassicUnitBadge(
            isCelsiusBadge = false,
            selected = !isCelsius,
            palette = palette,
            description = stringResource(R.string.fahrenheit),
            onClick = {
                if (isCelsius) {
                    haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
                    onToggleUnit()
                }
            },
        )
        Spacer(Modifier.weight(1f))

        val rotation = remember { Animatable(0f) }
        val lifecycle = LocalLifecycleOwner.current.lifecycle
        var rotating by remember { mutableStateOf(false) }
        val currentlyLoading by rememberUpdatedState(loading)
        LaunchedEffect(loading, lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                if (loading) {
                    rotating = true
                    try {
                        do {
                            rotation.snapTo(0f)
                            rotation.animateTo(360f, tween(1_000, easing = LinearEasing))
                        } while (currentlyLoading)
                    } finally {
                        if (!currentlyLoading && rotation.value % 360f == 0f) {
                            rotating = false
                        }
                    }
                } else if (rotation.value % 360f != 0f) {
                    rotating = true
                    try {
                        val remaining = (360f - (rotation.value % 360f)).coerceIn(0f, 360f)
                        rotation.animateTo(
                            360f,
                            tween(((remaining / 360f) * 1_000f).roundToInt().coerceAtLeast(16), easing = LinearEasing),
                        )
                        rotation.snapTo(0f)
                    } finally {
                        rotating = false
                    }
                } else {
                    rotating = false
                }
            }
        }

        // Authentic 6.0.3 edge-to-edge placement (`Arrangement.spacedBy(0.dp)`)
        Row(
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClassicActionButton(
                resource = R.drawable.classic_selector_refresh,
                description = stringResource(R.string.refresh),
                enabled = hasCity,
                clickableEnabled = hasCity && !loading && !rotating,
                latchedPressed = rotating,
                isRefresh = true,
                palette = palette,
                onClick = onRefresh,
            ) { effectivePressed ->
                Image(
                    painter = rememberWeatherDrawablePainter(R.drawable.classic_refresh_icon),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // Optical ring center in 137x151 bitmap is (69.0, 75.0)
                            transformOrigin = TransformOrigin(69f / 137f, 75f / 151f)
                            rotationZ = if (rotating) rotation.value else 0f
                            translationY = if (effectivePressed) 0.35.dp.toPx() else 0f
                            alpha = if (hasCity) 1f else 0.45f
                        },
                    colorFilter = if (palette.isNight) ColorFilter.tint(Color(0xFFE5E6E8)) else null,
                )
            }
            ClassicActionButton(
                resource = R.drawable.classic_selector_add_city,
                description = stringResource(R.string.add_city),
                enabled = true,
                isRefresh = false,
                palette = palette,
                onClick = onAddCity,
            )
            ClassicActionButton(
                resource = R.drawable.classic_selector_button_list,
                description = stringResource(R.string.display_as_list),
                enabled = hasCity,
                isRefresh = false,
                palette = palette,
                onClick = onManageCities,
            )
        }
    }
}

@Composable
private fun ClassicUnitBadge(
    isCelsiusBadge: Boolean,
    selected: Boolean,
    palette: ClassicWeatherPalette,
    description: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectWeatherPressedAsState()

    if (!palette.isNight) {
        val resource = if (isCelsiusBadge) {
            R.drawable.classic_selector_celsius
        } else {
            R.drawable.classic_selector_fahrenheit
        }
        WeatherDrawable(
            resId = resource,
            contentDescription = description,
            modifier = Modifier
                .size(40.dp)
                .graphicsLayer {
                    if (pressed && !selected) {
                        alpha = 0.82f
                        translationY = 0.35.dp.toPx()
                    }
                }
                .clickable(interaction, indication = null, role = Role.Button, onClick = onClick),
            selected = selected,
        )
        return
    }

    // Bespoke Dark Mode machined °C / °F badge aligned to 6.0.3's asymmetric 40x40dp disc centers:
    // °C disc is x = 12.67..37.67.dp (center 25.17.dp), °F disc is x = 2.67..27.67.dp (center 15.17.dp).
    val centerXDp = if (isCelsiusBadge) 25.17.dp else 15.17.dp
    val label = if (isCelsiusBadge) "°C" else "°F"
    Box(
        Modifier
            .size(40.dp)
            .semantics { contentDescription = description }
            .clickable(interaction, indication = null, role = Role.Button, onClick = onClick)
            .drawBehind {
                val radius = 12.5.dp.toPx()
                val oneDp = 1.dp.toPx()
                val cx = centerXDp.toPx()
                val cy = size.height * 0.5f + if (pressed) 0.35.dp.toPx() else 0f
                val center = Offset(cx, cy)

                if (selected) {
                    // Lit Smartisan warm-amber accent jewel disc
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to Color(0x58000000),
                            1f to Color.Transparent,
                            center = Offset(cx, cy + 1.6.dp.toPx()),
                            radius = radius * 1.25f,
                        ),
                        radius = radius * 1.25f,
                        center = Offset(cx, cy + 1.6.dp.toPx()),
                    )
                    drawCircle(
                        brush = Brush.verticalGradient(
                            0f to Color(0xFFFF7E42),
                            0.6f to Color(0xFFEC6629),
                            1f to Color(0xFFD35219),
                            startY = cy - radius,
                            endY = cy + radius,
                        ),
                        radius = radius,
                        center = center,
                    )
                    drawCircle(
                        brush = Brush.verticalGradient(
                            0f to Color(0x3DFFFFFF),
                            0.5f to Color.Transparent,
                            1f to Color(0x33000000),
                            startY = cy - radius,
                            endY = cy + radius,
                        ),
                        radius = radius - oneDp * 0.45f,
                        center = center,
                        style = Stroke(width = oneDp * 0.85f),
                    )
                    drawCircle(
                        color = Color(0x99120B08),
                        radius = radius,
                        center = center,
                        style = Stroke(width = oneDp * 0.7f),
                    )
                } else {
                    // Recessed dark charcoal socket
                    drawCircle(
                        color = Color(0x14FFFFFF),
                        radius = radius,
                        center = Offset(cx, cy + oneDp * 0.65f),
                    )
                    drawCircle(
                        brush = Brush.verticalGradient(
                            0f to if (pressed) Color(0xFF252930) else Color(0xFF1D2025),
                            1f to if (pressed) Color(0xFF2C3038) else Color(0xFF24282E),
                            startY = cy - radius,
                            endY = cy + radius,
                        ),
                        radius = radius,
                        center = center,
                    )
                    drawCircle(
                        color = Color(0x990A0B0E),
                        radius = radius,
                        center = center,
                        style = Stroke(width = oneDp * 0.8f),
                    )
                }
            },
    ) {
        Box(
            Modifier
                .offset(x = centerXDp - 12.5.dp, y = 7.5.dp)
                .size(25.dp)
                .graphicsLayer { translationY = if (pressed) 0.35.dp.toPx() else 0f },
            contentAlignment = Alignment.Center,
        ) {
            WeatherText(
                text = label,
                color = if (selected) Color.White else if (pressed) Color(0xFFD2D3D5) else Color(0xFF9699A0),
                fontSize = weatherDpTextSize(11f),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ClassicActionButton(
    resource: Int,
    description: String,
    enabled: Boolean,
    isRefresh: Boolean,
    palette: ClassicWeatherPalette,
    onClick: () -> Unit,
    clickableEnabled: Boolean = enabled,
    latchedPressed: Boolean = false,
    content: @Composable (effectivePressed: Boolean) -> Unit = {},
) {
    val interaction = remember { MutableInteractionSource() }
    val interactionPressed by interaction.collectWeatherPressedAsState()
    val effectivePressed = interactionPressed || latchedPressed
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val resources = LocalResources.current

    val painter = if (palette.isNight) {
        val drawable = remember(resources, context.theme, configuration, resource) {
            NightWeatherActionDrawable(
                requireNotNull(resources.getDrawable(resource, context.theme)).mutate(),
                resources.getColor(R.color.weather_action_button_normal, context.theme),
                resources.getColor(R.color.weather_action_button_pressed, context.theme),
                resources.getColor(R.color.weather_action_button_disabled, context.theme),
                if (isRefresh) null else resources.getColor(R.color.weather_action_icon_color, context.theme),
            )
        }
        rememberWeatherDrawablePainter(drawable, enabled = enabled, pressed = effectivePressed)
    } else {
        rememberWeatherDrawablePainter(resource, enabled = enabled, pressed = effectivePressed)
    }

    Box(
        Modifier
            .size(45.67.dp, 50.33.dp)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = clickableEnabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { contentDescription = description }
            .drawWithContent {
                drawContent()
                if (palette.isNight && enabled) {
                    // Delicate top specular rim highlight over the 27.dp circular disc (x=9..36dp, y=11.67..38.67dp)
                    val oneDp = 1.dp.toPx()
                    val discRadius = 13.5.dp.toPx()
                    val discCenter = Offset(22.5.dp.toPx(), 25.17.dp.toPx())
                    drawCircle(
                        brush = Brush.verticalGradient(
                            0f to if (effectivePressed) Color(0x12FFFFFF) else Color(0x22FFFFFF),
                            0.45f to Color.Transparent,
                            1f to Color(0x20000000),
                            startY = discCenter.y - discRadius,
                            endY = discCenter.y + discRadius,
                        ),
                        radius = discRadius - oneDp * 0.4f,
                        center = discCenter,
                        style = Stroke(width = oneDp * 0.8f),
                    )
                }
            },
    ) {
        Image(
            painter = painter,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            alpha = if (palette.isNight || enabled) 1f else 0.5f,
        )
        content(effectivePressed)
    }
}

@Composable
private fun ClassicTemperatureSwitch(
    isCelsius: Boolean,
    palette: ClassicWeatherPalette,
    onToggle: () -> Unit,
) {
    val frame = rememberWeatherDrawablePainter(R.drawable.classic_frame)
    val unpressedThumb = rememberWeatherDrawablePainter(R.drawable.classic_btn_unpressed)
    val pressedThumb = rememberWeatherDrawablePainter(R.drawable.classic_btn_pressed)
    val interactions = remember { MutableInteractionSource() }
    val interactionPressed by interactions.collectWeatherPressedAsState()
    val position = remember { Animatable(if (isCelsius) 0f else 1f) }
    val scope = rememberCoroutineScope()
    var manual by remember { mutableFloatStateOf(Float.NaN) }
    var dragging by remember { mutableStateOf(false) }
    val latestCelsius by rememberUpdatedState(isCelsius)
    val latestToggle by rememberUpdatedState(onToggle)
    // SmartisanSwitchEx velocity = 350 dp/s across 44.dp travel = 126ms linear
    LaunchedEffect(isCelsius) { position.animateTo(if (isCelsius) 0f else 1f, tween(125, easing = LinearEasing)) }
    val description = stringResource(if (isCelsius) R.string.celsius_selected else R.string.fahrenheit_selected)
    val activePressed = interactionPressed || dragging
    val thumb = if (activePressed) pressedThumb else unpressedThumb

    // Use 56.dp layout height so tight 58..68.dp action bars never squash the 73.33.dp artwork into an oval;
    // the full 83.67 x 73.33.dp switch geometry is centered vertically inside the Canvas.
    Canvas(
        Modifier
            .size(83.67.dp, 56.dp)
            .testTag("weather_temperature_unit")
            .toggleable(!isCelsius, indication = null, interactionSource = interactions, role = Role.Switch) { onToggle() }
            .semantics {
                contentDescription = "温度单位"
                stateDescription = description
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        dragging = true
                        scope.launch { position.stop() }
                        manual = position.value
                    },
                    onHorizontalDrag = { change, delta ->
                        manual = (manual + delta / 44.dp.toPx()).coerceIn(0f, 1f)
                        change.consume()
                    },
                    onDragCancel = {
                        dragging = false
                        manual = Float.NaN
                        scope.launch { position.animateTo(if (latestCelsius) 0f else 1f, tween(125, easing = LinearEasing)) }
                    },
                    onDragEnd = {
                        dragging = false
                        val targetCelsius = manual < 0.5f
                        manual = Float.NaN
                        if (targetCelsius != latestCelsius) latestToggle()
                        else scope.launch { position.animateTo(if (latestCelsius) 0f else 1f, tween(125, easing = LinearEasing)) }
                    },
                )
            },
    ) {
        val progress = if (manual.isNaN()) position.value else manual
        val fullHeightPx = 73.33.dp.toPx()
        val topOffset = (size.height - fullHeightPx) * 0.5f

        translate(top = topOffset) {
            if (palette.isNight) {
                drawClassicDarkTemperatureSwitch(
                    progress = progress,
                    pressed = activePressed,
                )
            } else {
                val fullSize = Size(size.width, fullHeightPx)
                with(frame) { draw(fullSize) }
                val pressOffsetY = if (activePressed) 0.4.dp.toPx() else 0f
                val filter = if (activePressed) {
                    ClassicWeatherPalettes.LightSwitchThumbPressedFilter
                } else {
                    ClassicWeatherPalettes.LightSwitchThumbCleanFilter
                }
                translate(left = (-44f + progress * 44f).dp.toPx(), top = pressOffsetY) {
                    with(thumb) {
                        draw(
                            size = Size(127.67.dp.toPx(), fullHeightPx),
                            colorFilter = filter,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Classic 6.0.3 Top Card with authentic in-card horizontal parallax slide between
 * Page 1 (live weather observation) and Page 2 (metrics & source attribution).
 */
@Composable
private fun ClassicTopCardContent(
    page: WeatherPage,
    metrics: ClassicLayoutMetrics,
    palette: ClassicWeatherPalette,
    onOpenAlerts: (SavedCity, Weather) -> Unit,
    onOpenSource: (String) -> Unit,
) {
    val weather = requireNotNull(page.weather)
    var showDetails by rememberSaveable(page.key) { mutableStateOf(false) }
    var cardWidthPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val parallaxLagPx = with(density) { 30.dp.toPx() }

    val transition = updateTransition(targetState = showDetails, label = "classic top card page")
    val detailProgress by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 340, easing = WeatherCubicDecelerate) },
        label = "classic top card detail progress",
    ) { if (it) 1f else 0f }

    val slideSpan = if (cardWidthPx > 0) cardWidthPx * 0.42f else with(density) { 140.dp.toPx() }

    Box(
        Modifier
            .fillMaxSize()
            .padding(1.dp)
            .clipToBounds()
            .onSizeChanged { cardWidthPx = it.width },
    ) {
        if (detailProgress < 0.999f || transition.isRunning) {
            ClassicObservationPage1(
                page = page,
                weather = weather,
                metrics = metrics,
                palette = palette,
                transitionProgress = detailProgress,
                slideSpanPx = slideSpan,
                onOpenDetails = { showDetails = true },
                onOpenAlerts = onOpenAlerts,
            )
        }
        if (detailProgress > 0.001f || transition.isRunning) {
            ClassicObservationPage2(
                weather = weather,
                isGlobal = page.key.startsWith("accu:"),
                isCelsius = page.isCelsius,
                metrics = metrics,
                palette = palette,
                transitionProgress = detailProgress,
                slideSpanPx = slideSpan,
                parallaxLagPx = parallaxLagPx,
                onBack = { showDetails = false },
                onOpenSource = onOpenSource,
            )
        }
    }
}

@Composable
private fun ClassicObservationPage1(
    page: WeatherPage,
    weather: Weather,
    metrics: ClassicLayoutMetrics,
    palette: ClassicWeatherPalette,
    transitionProgress: Float,
    slideSpanPx: Float,
    onOpenDetails: () -> Unit,
    onOpenAlerts: (SavedCity, Weather) -> Unit,
) {
    val context = LocalContext.current
    val night = isWeatherNight(weather)
    val iconRes = ClassicWeatherResources.getLargeIcon(weather.themeCode, night)
    val arrowInteraction = remember { MutableInteractionSource() }
    val arrowPressed by arrowInteraction.collectWeatherPressedAsState()
    val arrowDesc = stringResource(R.string.weather_more_data)

    // Synchronized 6.0.3 unchanged-temperature refresh bounce on large weather icon (23px = 7.67.dp)
    val tempC = weather.observe.tempC.toIntOrNull()
    val tempF = weather.observe.tempF.toIntOrNull()
    val targetTemp = if (page.isCelsius) tempC else tempF
    var prevTemp by remember { mutableStateOf(targetTemp) }
    var prevUnit by remember { mutableStateOf(page.isCelsius) }
    var prevVersion by remember { mutableLongStateOf(page.version) }
    val iconShake = remember { Animatable(0f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(targetTemp, page.isCelsius, page.version, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val sameTemp = prevTemp != null && prevTemp == targetTemp
            val sameUnit = prevUnit == page.isCelsius
            val refreshed = prevVersion != page.version
            prevTemp = targetTemp
            prevUnit = page.isCelsius
            prevVersion = page.version
            iconShake.snapTo(0f)
            if (sameTemp && sameUnit && refreshed) {
                delay(70)
                iconShake.animateTo(-7.67f, tween(125, easing = WeatherAccelerateDecelerate))
                iconShake.animateTo(7.67f, tween(250, easing = WeatherAccelerateDecelerate))
                iconShake.animateTo(0f, tween(250, easing = WeatherDecelerate))
            }
        }
    }

    // Compensate light-mode NinePatch's 9.dp top inner shadow vs 2.dp bottom bevel (+3.5.dp downward optical shift)
    val topOpticalPad = if (palette.isNight) 13.dp else 15.dp
    val bottomOpticalPad = if (palette.isNight) 13.dp else 11.dp
    val pageAlpha = (1f - transitionProgress * 1.18f).coerceIn(0f, 1f)

    Row(
        Modifier
            .fillMaxSize()
            .padding(
                start = metrics.largeIconStartMargin,
                end = 2.dp,
                top = topOpticalPad,
                bottom = bottomOpticalPad,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Crossfade(
            targetState = iconRes,
            modifier = Modifier
                .size(metrics.largeIconSize)
                .graphicsLayer {
                    alpha = pageAlpha
                    translationX = -slideSpanPx * 1.14f * transitionProgress
                    translationY = iconShake.value.dp.toPx()
                },
            animationSpec = tween(250),
            label = "classic weather icon",
        ) { res ->
            Image(
                painter = rememberWeatherDrawablePainter(res),
                contentDescription = Utility.getWeatherDescByCode(context, weather.themeCode),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                colorFilter = palette.glyphColorFilter,
            )
        }

        // Etched vertical separator line (`classic_seperator` in light mode, dual-bevel hairline in dark mode)
        if (palette.isNight) {
            Canvas(
                Modifier
                    .padding(start = metrics.separatorStartMargin)
                    .width(10.33.dp)
                    .height(metrics.separatorHeight)
                    .graphicsLayer {
                        alpha = pageAlpha
                        translationX = -slideSpanPx * 1.02f * transitionProgress
                    },
            ) {
                val x = size.width * 0.5f
                val stroke = 1.dp.toPx().coerceAtLeast(1f)
                drawLine(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.12f to Color(0x88090A0D),
                        0.88f to Color(0x88090A0D),
                        1f to Color.Transparent,
                    ),
                    start = Offset(x - stroke * 0.5f, 0f),
                    end = Offset(x - stroke * 0.5f, size.height),
                    strokeWidth = stroke,
                )
                drawLine(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.12f to Color(0x18FFFFFF),
                        0.88f to Color(0x18FFFFFF),
                        1f to Color.Transparent,
                    ),
                    start = Offset(x + stroke * 0.5f, 0f),
                    end = Offset(x + stroke * 0.5f, size.height),
                    strokeWidth = stroke,
                )
            }
        } else {
            // classic_seperator.png (31x494) has symmetric 35px top and 35px bottom visible margins (y=35..458)
            WeatherDrawable(
                R.drawable.classic_seperator,
                null,
                Modifier
                    .padding(start = metrics.separatorStartMargin)
                    .width(10.33.dp)
                    .height(metrics.separatorHeight)
                    .graphicsLayer {
                        alpha = pageAlpha
                        translationX = -slideSpanPx * 1.02f * transitionProgress
                    },
                contentScale = ContentScale.FillBounds,
            )
        }

        val alerts = remember(weather.alert.infos) { weather.alert.infos.filter { it.content.isNotBlank() } }
        val showAlerts = alerts.isNotEmpty() && page.city != null
        val cScale = metrics.contentScale
        // Counter-balance ClassicMainTemperature's built-in top roll margin so the visible
        // digit-to-timestamp stack sits optically centered alongside the weather glyph & separator.
        val rightStackBottomOpticalPad = (if (showAlerts) 4f * cScale else 10f * cScale).dp

        Column(
            Modifier
                .weight(1f)
                .padding(start = metrics.page1RightStartPadding, bottom = rightStackBottomOpticalPad)
                .graphicsLayer {
                    alpha = pageAlpha
                    translationX = -slideSpanPx * 0.88f * transitionProgress
                },
            verticalArrangement = Arrangement.Center,
        ) {
            if (tempC != null && tempF != null) {
                ClassicMainTemperature(
                    tempC = tempC,
                    tempF = tempF,
                    isCelsius = page.isCelsius,
                    refreshVersion = page.version,
                    palette = palette,
                    scale = cScale,
                    modifier = Modifier.padding(start = 2.dp),
                )
            } else {
                WeatherText(
                    "—",
                    Modifier.height((75f * cScale).dp),
                    color = palette.primaryText,
                    fontSize = weatherDpTextSize(48f * cScale),
                    fontWeight = FontWeight.Bold,
                )
            }
            WeatherText(
                Utility.getWeatherDescByCode(context, weather.themeCode),
                Modifier.padding(start = 4.dp, top = 2.dp),
                color = palette.primaryText,
                fontSize = weatherDpTextSize(12f * cScale),
                fontWeight = FontWeight.Medium,
            )
            val aqiText = weather.observe.aqi.ifBlank { weather.airQuality.aqiValue }
            val aqiNumber = aqiText.toIntOrNull()
            if (aqiNumber != null) {
                WeatherText(
                    stringResource(R.string.weather_pager_aqi_text) + aqiText,
                    Modifier.padding(start = 4.dp, top = metrics.page1MetaSpacing),
                    color = palette.primaryText,
                    fontSize = weatherDpTextSize(12f * cScale),
                    fontWeight = FontWeight.Medium,
                )
                Box(
                    Modifier
                        .padding(start = 4.dp, top = metrics.page1MetaSpacing + 1.dp)
                        .weatherDrawableBackground(ClassicWeatherResources.getPollutionBg(aqiNumber))
                        .widthIn(min = (20f * cScale).dp)
                        .height((14.5f * cScale).dp)
                        .padding(horizontal = (4.5f * cScale).dp),
                    contentAlignment = Alignment.Center,
                ) {
                    WeatherText(
                        stringResource(Utility.getAQIResId(context, aqiText)),
                        color = Color.White,
                        fontSize = weatherDpTextSize(9f * cScale),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
            val update = parseWeatherLocalTime(weather.observe.pubdate.ifBlank { weather.pubdate }, weather)
                ?.format(DateTimeFormatter.ofPattern("MM/dd HH:mm")) ?: "—"
            WeatherText(
                stringResource(R.string.weather_pager_update_text, update),
                Modifier.padding(start = 4.dp, top = metrics.page1MetaSpacing + 2.dp),
                color = palette.secondaryText,
                fontSize = weatherDpTextSize(10f * cScale),
                maxLines = 1,
            )
            if (showAlerts) {
                val city = requireNotNull(page.city)
                var alertIndex by remember(alerts) { mutableIntStateOf(0) }
                LaunchedEffect(alerts, lifecycle) {
                    lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        while (isActive && alerts.size > 1) {
                            delay(3_500)
                            alertIndex = (alertIndex + 1) % alerts.size
                        }
                    }
                }
                Row(
                    Modifier
                        .padding(start = 4.dp, top = metrics.page1MetaSpacing + 1.dp)
                        .clickable { onOpenAlerts(city, weather) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        rememberWeatherDrawablePainter(R.drawable.alert_left_icon),
                        null,
                        Modifier.size(11.dp),
                        colorFilter = ColorFilter.tint(palette.alertIconTint),
                    )
                    AnimatedContent(
                        alertIndex,
                        Modifier.weight(1f).height(15.dp).padding(start = 4.dp).clipToBounds(),
                        transitionSpec = {
                            slideInVertically(tween(1_000)) { it } togetherWith slideOutVertically(tween(1_000)) { -it }
                        },
                        label = "classic weather alerts",
                    ) { idx ->
                        val alert = alerts[idx.coerceIn(alerts.indices)]
                        WeatherText(
                            stringResource(R.string.weather_alert, alert.type, alert.level, alert.content),
                            color = palette.alertText,
                            fontSize = weatherDpTextSize(10.5f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Right more-details chevron (`classic_arrow_down.png` is byte-identical to `classic_arrow.png`,
        // so provide explicit tactile press sink & darken/accent tint)
        Box(
            Modifier
                .width(38.dp)
                .fillMaxHeight()
                .graphicsLayer {
                    alpha = pageAlpha
                    translationX = -slideSpanPx * 0.75f * transitionProgress
                }
                .testTag("classic_top_card_more")
                .semantics { contentDescription = arrowDesc }
                .clickable(arrowInteraction, indication = null, role = Role.Button, onClick = onOpenDetails),
            contentAlignment = Alignment.Center,
        ) {
            ClassicCardChevron(
                resId = R.drawable.classic_selector_arrow,
                pressed = arrowPressed,
                palette = palette,
            )
        }
    }
}

@Composable
private fun ClassicObservationPage2(
    weather: Weather,
    isGlobal: Boolean,
    isCelsius: Boolean,
    metrics: ClassicLayoutMetrics,
    palette: ClassicWeatherPalette,
    transitionProgress: Float,
    slideSpanPx: Float,
    parallaxLagPx: Float,
    onBack: () -> Unit,
    onOpenSource: (String) -> Unit,
) {
    val backInteraction = remember { MutableInteractionSource() }
    val backPressed by backInteraction.collectWeatherPressedAsState()
    val backDesc = stringResource(R.string.weather_go_back)
    val observe = weather.observe
    val logoRes = if (isGlobal) R.drawable.classic_logo_eng else R.drawable.classic_logo_chn
    val topOpticalPad = if (palette.isNight) 13.dp else 15.dp
    val bottomOpticalPad = if (palette.isNight) 13.dp else 11.dp
    val pageAlpha = ((transitionProgress - 0.08f) / 0.92f).coerceIn(0f, 1f)
    val remaining = 1f - transitionProgress

    Row(
        Modifier
            .fillMaxSize()
            .padding(end = 22.dp, top = topOpticalPad, bottom = bottomOpticalPad),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(metrics.page2BackButtonWidth)
                .fillMaxHeight()
                .graphicsLayer {
                    alpha = pageAlpha
                    translationX = slideSpanPx * remaining
                }
                .testTag("classic_top_card_back")
                .semantics { contentDescription = backDesc }
                .clickable(backInteraction, indication = null, role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            ClassicCardChevron(
                resId = R.drawable.classic_selector_back_circle,
                pressed = backPressed,
                palette = palette,
            )
        }
        Column(
            Modifier
                .weight(1f)
                .graphicsLayer {
                    alpha = pageAlpha
                    translationX = (slideSpanPx + parallaxLagPx) * remaining
                },
            verticalArrangement = Arrangement.spacedBy(metrics.page2RowSpacing),
        ) {
            val logoInteraction = remember { MutableInteractionSource() }
            val logoPressed by logoInteraction.collectWeatherPressedAsState()
            Image(
                painter = rememberWeatherDrawablePainter(logoRes),
                contentDescription = weather.source.ifBlank { "天气数据" },
                modifier = Modifier
                    .offset(x = (-3).dp)
                    .size(116.67.dp, 30.dp)
                    .graphicsLayer { alpha = if (logoPressed) 0.7f else 1f }
                    .clickable(logoInteraction, indication = null, role = Role.Button) {
                        onOpenSource(weather.attributionUrl)
                    },
                contentScale = ContentScale.Fit,
                colorFilter = palette.glyphColorFilter,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                WeatherText(
                    stringResource(R.string.real_feel_temp),
                    Modifier.width(113.3.dp).padding(end = 8.dp),
                    color = palette.primaryText,
                    fontSize = weatherDpTextSize(13.5f),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val feelC = observe.bodyFeelC.toFloatOrNull()?.roundToInt()
                val feelF = observe.bodyFeelF.toFloatOrNull()?.roundToInt()
                if (feelC != null && feelF != null) {
                    val rollPainters = rememberClassicSmallRollPainters()
                    ClassicRollingSingleTemp(
                        tempC = feelC,
                        tempF = feelF,
                        isCelsius = isCelsius,
                        color = palette.primaryText,
                        palette = palette,
                        painters = rollPainters,
                        textSizeDp = 13.5f,
                        alignStart = true,
                        modifier = Modifier.width(44.dp).height(28.dp),
                    )
                } else {
                    WeatherText(
                        "—",
                        color = palette.primaryText,
                        fontSize = weatherDpTextSize(13.5f),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            WeatherText(
                stringResource(R.string.weather_real_feel_desc),
                color = palette.secondaryText,
                fontSize = weatherDpTextSize(9f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val humidity = observe.humidity.ifBlank { weather.relativeHumidity }
                .takeIf { it.isNotBlank() }?.let { "$it%" } ?: "—"
            Row(Modifier.padding(top = 1.dp), verticalAlignment = Alignment.CenterVertically) {
                WeatherText(
                    stringResource(R.string.relative_Humidity),
                    Modifier.width(113.3.dp).padding(end = 8.dp),
                    color = palette.primaryText,
                    fontSize = weatherDpTextSize(13.5f),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                WeatherText(
                    humidity,
                    color = palette.primaryText,
                    fontSize = weatherDpTextSize(13.5f),
                    fontWeight = FontWeight.Bold,
                )
            }
            val wind = observe.wind.ifBlank { weather.windDirection }
            val windLabel = if (wind.toIntOrNull() != null) {
                stringResource(ResMappingUtil.getWindDirRedId(wind))
            } else {
                wind.ifBlank { stringResource(R.string.weather_wind_dir) }
            }
            val windLevel = stringResource(R.string.weather_forecast_wind_level)
            val speed = observe.speed.ifBlank { weather.windSpeed }
                .takeIf { it.isNotBlank() }?.let { it + windLevel } ?: "—"
            Row(verticalAlignment = Alignment.CenterVertically) {
                WeatherText(
                    windLabel,
                    Modifier.width(113.3.dp).padding(end = 8.dp),
                    color = palette.primaryText,
                    fontSize = weatherDpTextSize(13.5f),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                WeatherText(
                    speed,
                    color = palette.primaryText,
                    fontSize = weatherDpTextSize(13.5f),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun ClassicCardChevron(
    resId: Int,
    pressed: Boolean,
    palette: ClassicWeatherPalette,
) {
    val colorFilter = remember(palette.isNight, pressed) {
        when {
            palette.isNight && pressed -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.55f, 0f, 0f, 0f, 0f,
                        0f, 0.72f, 0f, 0f, 0f,
                        0f, 0f, 0.32f, 0f, 0f,
                        0f, 0f, 0f, 1.15f, 0f,
                    ),
                ),
            )
            palette.isNight -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.28f, 0f, 0f, 0f, 0f,
                        0f, 1.30f, 0f, 0f, 0f,
                        0f, 0f, 1.34f, 0f, 0f,
                        0f, 0f, 0f, 1.05f, 0f,
                    ),
                ),
            )
            pressed -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.68f, 0f, 0f, 0f, 0f,
                        0f, 0.68f, 0f, 0f, 0f,
                        0f, 0f, 0.70f, 0f, 0f,
                        0f, 0f, 0f, 1.15f, 0f,
                    ),
                ),
            )
            else -> null
        }
    }
    Image(
        painter = rememberWeatherDrawablePainter(resId, pressed = pressed),
        contentDescription = null,
        modifier = Modifier
            .size(30.33.dp, 40.33.dp)
            .graphicsLayer {
                if (pressed) {
                    translationY = 0.75.dp.toPx()
                    scaleX = 0.94f
                    scaleY = 0.94f
                }
            },
        colorFilter = colorFilter,
    )
}

/**
 * Classic 6.0.3 main temperature: razor-sharp Smartisan custom bitmap digits at rest (`num_0..9` / `num_minus`),
 * authentic 6.0.3 motion-blur strip (`classic_num_*_1`/`2` + `classic_mohuzhong` / `classic_one_blur`,
 * `1059.dp` total travel) on C/F toggle with `1400ms` `Overshoot(0.5f)`, step-by-step bitmap roll on
 * changed-temperature refresh, and `70ms + 125/250/250ms` vertical bounce on unchanged refresh.
 */
@Composable
private fun ClassicMainTemperature(
    tempC: Int,
    tempF: Int,
    isCelsius: Boolean,
    refreshVersion: Long,
    palette: ClassicWeatherPalette,
    scale: Float = 1f,
    modifier: Modifier = Modifier,
) {
    val target = if (isCelsius) tempC else tempF
    var previous by remember { mutableIntStateOf(target) }
    var previousUnit by remember { mutableStateOf(isCelsius) }
    var previousVersion by remember { mutableLongStateOf(refreshVersion) }
    var start by remember { mutableIntStateOf(target) }
    var end by remember { mutableIntStateOf(target) }
    var displayedUnitIsCelsius by remember { mutableStateOf(isCelsius) }
    var rolling by remember { mutableStateOf(false) }
    var animating by remember { mutableStateOf(false) }
    var blurryStrip by remember { mutableStateOf(false) }
    var rollingUp by remember { mutableStateOf(true) }
    val progress = remember { Animatable(1f) }
    val shake = remember { Animatable(0f) }
    val unitAlpha = remember { Animatable(1f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(target, isCelsius, refreshVersion, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val oldValue = previous
            val unitChanged = previousUnit != isCelsius
            val completedRefresh = previousVersion != refreshVersion
            previous = target
            previousUnit = isCelsius
            previousVersion = refreshVersion
            shake.snapTo(0f)
            animating = true
            try {
                if (oldValue != target) {
                    start = oldValue
                    end = target
                    blurryStrip = unitChanged && abs(target - oldValue) >= 2
                    rollingUp = !isCelsius
                    rolling = true
                    if (unitChanged) {
                        launch {
                            unitAlpha.animateTo(0f, tween(50, easing = WeatherDecelerate))
                            displayedUnitIsCelsius = isCelsius
                        }
                    } else {
                        unitAlpha.snapTo(0f)
                        displayedUnitIsCelsius = isCelsius
                    }
                    progress.snapTo(0f)
                    progress.animateTo(1f, tween(1_400, easing = ClassicOvershoot))
                    displayedUnitIsCelsius = isCelsius
                    rolling = false
                    unitAlpha.animateTo(1f, tween(if (unitChanged) 300 else 50, easing = WeatherDecelerate))
                } else {
                    displayedUnitIsCelsius = isCelsius
                    rolling = false
                    unitAlpha.snapTo(1f)
                    if (completedRefresh && !unitChanged) {
                        delay(70)
                        shake.animateTo(-5f, tween(125, easing = WeatherAccelerateDecelerate))
                        shake.animateTo(5f, tween(250, easing = WeatherAccelerateDecelerate))
                        shake.animateTo(0f, tween(250, easing = WeatherDecelerate))
                    }
                }
            } finally {
                displayedUnitIsCelsius = isCelsius
                rolling = false
                animating = false
            }
        }
    }

    val resources = LocalResources.current
    val crispPainters = (0..9).map { rememberWeatherDrawablePainter(ClassicWeatherResources.crispDigit(it)) }
    val crispMinus = rememberWeatherDrawablePainter(ClassicWeatherResources.crispMinus())
    // Pre-bake 6.0.3 SmartisanShadow (Gaussian blur matching styles.xml shadowRadius=10px, shadowDy=20px)
    // once per resource so the soft drop shadow moves continuously with the digits during the roll.
    val crispShadowBitmaps = remember(resources) {
        (0..9).map { buildSoftDigitShadow(resources, ClassicWeatherResources.crispDigit(it), blurRadiusPx = 10f) }
    }
    val crispMinusShadow = remember(resources) {
        buildSoftDigitShadow(resources, ClassicWeatherResources.crispMinus(), blurRadiusPx = 10f)
    }
    val stage1Painters = (0..9).map { rememberWeatherDrawablePainter(ClassicWeatherResources.blurDigit(it, 1)) }
    val stage2Painters = (0..9).map { rememberWeatherDrawablePainter(ClassicWeatherResources.blurDigit(it, 2)) }
    val stage1Minus = rememberWeatherDrawablePainter(ClassicWeatherResources.blurMinus(1))
    val stage2Minus = rememberWeatherDrawablePainter(ClassicWeatherResources.blurMinus(2))
    val oneBlur = rememberWeatherDrawablePainter(R.drawable.classic_one_blur)
    val multiBlur = rememberWeatherDrawablePainter(R.drawable.classic_mohuzhong)
    val activeUnitCelsius = if (animating) displayedUnitIsCelsius else isCelsius
    val unitPainter = rememberWeatherDrawablePainter(
        if (activeUnitCelsius) R.drawable.classic_temp_type_c else R.drawable.classic_temp_type_f,
    )
    val density = LocalDensity.current

    val crispTintFilter = remember(palette.digitTint) { ColorFilter.tint(palette.digitTint) }
    val shadowPrimaryFilter = remember(palette.digitShadowPrimary) { ColorFilter.tint(palette.digitShadowPrimary) }
    val shadowSecondaryFilter = remember(palette.digitShadowSecondary) { ColorFilter.tint(palette.digitShadowSecondary) }

    // Crisp digit bitmap width = 30.dp with -1.5.dp tracking (28.5.dp advance); minus = 18.33.dp (17.dp advance)
    fun digitWidthDp(value: Int): Float {
        val count = abs(value).toString().length
        val digitsW = if (count <= 0) 0f else (count * 28.5f + 1.5f) * scale
        return digitsW + if (value < 0) 17f * scale else 0f
    }

    val canvasWidth = max(digitWidthDp(start), max(digitWidthDp(end), digitWidthDp(target))) + 30f * scale
    val temperatureDescription = stringResource(
        if (isCelsius) R.string.weather_c_icon_description else R.string.weather_f_icon_description,
        target,
    )

    Canvas(
        modifier
            .width(canvasWidth.dp)
            .height((75f * scale).dp)
            .clipToBounds()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .testTag("weather_main_temperature")
            .semantics { contentDescription = temperatureDescription },
    ) {
        val slotHeight = size.height // 75.dp * scale
        val crispDigitW = (30f * scale).dp.toPx()
        val crispDigitH = (62.5f * scale).dp.toPx()
        val crispAdvance = (28.5f * scale).dp.toPx()
        val crispMinusW = (18.33f * scale).dp.toPx()
        val crispMinusAdvance = (17f * scale).dp.toPx()
        val crispTopInSlot = (slotHeight - crispDigitH) * 0.5f // 6.25.dp * scale -> glyph top at 20.4.dp * scale
        val softShadowDy = (6.0f * scale).dp.toPx()
        val fallbackShadowDy1 = (3.2f * scale).dp.toPx()
        val fallbackShadowDy2 = (5.2f * scale).dp.toPx()

        fun drawCrispBitmapNumber(value: Int, y: Float) {
            if (y >= slotHeight || y <= -slotHeight) return
            val baseY = y + crispTopInSlot
            val digits = abs(value).toString()

            // Always draw the drop shadow (both while rolling and at rest) so it glides seamlessly
            // with the outgoing and incoming digits instead of popping in on the last frame.
            var shadowX = 0f
            if (value < 0) {
                if (crispMinusShadow != null) {
                    val padPx = crispMinusShadow.padPx * (crispDigitH / crispMinusShadow.srcHeight)
                    drawImage(
                        image = crispMinusShadow.bitmap,
                        dstOffset = IntOffset((shadowX - padPx).roundToInt(), (baseY + softShadowDy - padPx).roundToInt()),
                        dstSize = IntSize((crispMinusW + padPx * 2f).roundToInt(), (crispDigitH + padPx * 2f).roundToInt()),
                        colorFilter = shadowPrimaryFilter,
                        filterQuality = FilterQuality.Medium,
                    )
                } else {
                    translate(left = shadowX, top = baseY + fallbackShadowDy2) {
                        with(crispMinus) { draw(Size(crispMinusW, crispDigitH), colorFilter = shadowSecondaryFilter) }
                    }
                    translate(left = shadowX, top = baseY + fallbackShadowDy1) {
                        with(crispMinus) { draw(Size(crispMinusW, crispDigitH), colorFilter = shadowPrimaryFilter) }
                    }
                }
                shadowX += crispMinusAdvance
            }
            digits.forEach { ch ->
                val idx = ch.digitToInt()
                val shadow = crispShadowBitmaps[idx]
                if (shadow != null) {
                    val padPx = shadow.padPx * (crispDigitH / shadow.srcHeight)
                    drawImage(
                        image = shadow.bitmap,
                        dstOffset = IntOffset((shadowX - padPx).roundToInt(), (baseY + softShadowDy - padPx).roundToInt()),
                        dstSize = IntSize((crispDigitW + padPx * 2f).roundToInt(), (crispDigitH + padPx * 2f).roundToInt()),
                        colorFilter = shadowPrimaryFilter,
                        filterQuality = FilterQuality.Medium,
                    )
                } else {
                    val painter = crispPainters[idx]
                    translate(left = shadowX, top = baseY + fallbackShadowDy2) {
                        with(painter) { draw(Size(crispDigitW, crispDigitH), colorFilter = shadowSecondaryFilter) }
                    }
                    translate(left = shadowX, top = baseY + fallbackShadowDy1) {
                        with(painter) { draw(Size(crispDigitW, crispDigitH), colorFilter = shadowPrimaryFilter) }
                    }
                }
                shadowX += crispAdvance
            }

            var x = 0f
            if (value < 0) {
                translate(left = x, top = baseY) {
                    with(crispMinus) { draw(Size(crispMinusW, crispDigitH), colorFilter = crispTintFilter) }
                }
                x += crispMinusAdvance
            }
            digits.forEach { ch ->
                val painter = crispPainters[ch.digitToInt()]
                translate(left = x, top = baseY) {
                    with(painter) { draw(Size(crispDigitW, crispDigitH), colorFilter = crispTintFilter) }
                }
                x += crispAdvance
            }
        }

        val mohuSlotHeight = (65f * scale).dp.toPx()
        val blurStreakHeight = (362f * scale).dp.toPx()
        val totalBlurTravel = slotHeight + mohuSlotHeight * 4f + blurStreakHeight * 2f // 1059.dp * scale

        fun drawBlurredBitmapNumber(value: Int, y: Float, stage: Int) {
            if (y >= slotHeight || y + mohuSlotHeight <= 0f) return
            val painters = if (stage <= 1) stage1Painters else stage2Painters
            val minus = if (stage <= 1) stage1Minus else stage2Minus
            val filter = palette.blurDigitColorFilter
            var x = 0f
            if (value < 0) {
                val mw = (14.5f * scale).dp.toPx()
                val mh = ((if (stage <= 1) 8.5f else 11f) * scale).dp.toPx()
                translate(left = x, top = y + (mohuSlotHeight - mh) * 0.5f) {
                    with(minus) { draw(Size(mw, mh), colorFilter = filter) }
                }
                x += (17f * scale).dp.toPx()
            }
            abs(value).toString().forEach { ch ->
                translate(left = x, top = y) {
                    with(painters[ch.digitToInt()]) {
                        draw(Size((30f * scale).dp.toPx(), mohuSlotHeight), colorFilter = filter)
                    }
                }
                x += (28.5f * scale).dp.toPx()
            }
        }

        if (rolling && blurryStrip) {
            // Authentic 6.0.3 8-slot C <-> F motion-blur strip (75 + 65 + 65 + 362 + 362 + 65 + 65 = 1059.dp)
            val first = if (rollingUp) start else end
            val last = if (rollingUp) end else start
            val step = if (last > first) 1 else -1
            val scroll = (if (rollingUp) progress.value else 1f - progress.value) * totalBlurTravel

            drawCrispBitmapNumber(first, -scroll)
            drawBlurredBitmapNumber(first + step, slotHeight - scroll, 1)
            drawBlurredBitmapNumber(first + step * 2, slotHeight + mohuSlotHeight - scroll, 2)

            val streakStart = slotHeight + mohuSlotHeight * 2f
            listOf(first + step * 2, last - step * 2).forEachIndexed { idx, value ->
                val y = streakStart + idx * blurStreakHeight - scroll
                if (y < slotHeight && y + blurStreakHeight > 0f) {
                    val count = abs(value).toString().length
                    val signOffset = if (value < 0) (17f * scale).dp.toPx() else 0f
                    val painter = if (count <= 1) oneBlur else multiBlur
                    val bw = ((if (count <= 1) 24f else count * 29.5f) * scale).dp.toPx()
                    translate(left = signOffset, top = y) {
                        with(painter) {
                            draw(
                                size = Size(bw, blurStreakHeight),
                                colorFilter = palette.blurDigitColorFilter,
                            )
                        }
                    }
                }
            }

            val tailStart = streakStart + blurStreakHeight * 2f
            drawBlurredBitmapNumber(last - step * 2, tailStart - scroll, 2)
            drawBlurredBitmapNumber(last - step, tailStart + mohuSlotHeight - scroll, 1)
            drawCrispBitmapNumber(last, totalBlurTravel - scroll)
        } else if (rolling) {
            val steps = abs(end - start)
            val dir = if (end >= start) 1 else -1
            val position = progress.value * steps
            val center = floor(position).toInt()
            for (s in (center - 1)..(center + 1)) {
                if (s in 0..steps) drawCrispBitmapNumber(start + dir * s, (s - position) * slotHeight)
            }
        } else {
            val shakePx = with(density) { ((if (animating) shake.value else 0f) * scale).dp.toPx() }
            drawCrispBitmapNumber(target, shakePx)
        }

        // Soft top/bottom fading edges strictly outside the resting digit + shadow band (12..65.dp),
        // so the settled last frame is pixel-identical before and after `rolling` becomes false.
        if (rolling) {
            drawRect(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    (12f / 75f) to Color.Black,
                    (65f / 75f) to Color.Black,
                    1f to Color.Transparent,
                ),
                blendMode = BlendMode.DstIn,
            )
        }

        // classic_temp_type_c/f (32.33 x 31.0 dp): glyph sits at x = 7.0..25.7.dp, y = 0.33..13.7.dp.
        // top = 19.5.dp aligns degree ring flush with digit cap-top (20.4.dp); left = digitsEnd - 4.5.dp
        // cancels the bitmap's 7.0.dp left padding for crisp Smartisan degree kerning.
        val unitLeft = (digitWidthDp(target) - 4.5f * scale).dp.toPx()
        val unitShakePx = if (!rolling && animating) with(density) { (shake.value * scale).dp.toPx() } else 0f
        translate(left = unitLeft, top = (19.5f * scale).dp.toPx() + unitShakePx) {
            with(unitPainter) {
                draw(
                    size = Size((32.33f * scale).dp.toPx(), (31f * scale).dp.toPx()),
                    alpha = if (animating) unitAlpha.value else 1f,
                    colorFilter = palette.blurDigitColorFilter,
                )
            }
        }
    }
}

private class SoftDigitShadow(
    val bitmap: ImageBitmap,
    val srcHeight: Int,
    val padPx: Int,
)

private fun buildSoftDigitShadow(
    resources: Resources,
    @DrawableRes resId: Int,
    blurRadiusPx: Float,
): SoftDigitShadow? {
    val options = BitmapFactory.Options().apply { inScaled = false }
    val source = BitmapFactory.decodeResource(resources, resId, options) ?: return null
    val alpha = source.extractAlpha()
    val srcHeight = source.height.coerceAtLeast(1)
    source.recycle()
    val pad = ceil(blurRadiusPx * 2f).toInt().coerceAtLeast(4)
    val output = Bitmap.createBitmap(
        alpha.width + pad * 2,
        alpha.height + pad * 2,
        Bitmap.Config.ARGB_8888,
    )
    val canvas = android.graphics.Canvas(output)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        maskFilter = BlurMaskFilter(blurRadiusPx.coerceAtLeast(1f), BlurMaskFilter.Blur.NORMAL)
    }
    canvas.drawBitmap(alpha, pad.toFloat(), pad.toFloat(), paint)
    alpha.recycle()
    return SoftDigitShadow(output.asImageBitmap(), srcHeight, pad)
}

/**
 * Classic 6.0.3 bottom 5-column forecast card: 5-day summary <-> 5-hour forecast with
 * full-card-travel (`~133..201.dp`) 350ms staggered `ClassicOvershoot` row transitions
 * (0 / 44 / 70ms matching `integers.xml`), unclipped `34.67x48.dp` icon shadows, and 300ms C/F roll.
 */
@Composable
private fun ClassicForecastCard(
    cityKey: String,
    weather: Weather,
    isCelsius: Boolean,
    refreshVersion: Long,
    metrics: ClassicLayoutMetrics,
    palette: ClassicWeatherPalette,
    isActivePage: Boolean,
    onHourlyProgress: (Float) -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    val days = remember(weather.dailyForecast) {
        weather.dailyForecast.distinctBy { it.date }.sortedBy { it.date }.take(5)
    }
    val hours = remember(weather) {
        val all = weather.hourItems()
        val now = Instant.now().atOffset(weather.zoneOffset).toLocalDateTime()
        val upcoming = all.filter { it.time == null || !it.time.isBefore(now.minusMinutes(30)) }
        (if (upcoming.size >= 5) upcoming else all).take(5)
    }
    var showHourly by rememberSaveable(cityKey) { mutableStateOf(false) }
    var displayedVersion by remember { mutableLongStateOf(refreshVersion) }
    LaunchedEffect(refreshVersion) {
        if (displayedVersion != refreshVersion) {
            displayedVersion = refreshVersion
        }
    }

    val hourlyBackdropProgress by animateFloatAsState(
        targetValue = if (showHourly) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = WeatherCubicDecelerate),
        label = "classic forecast hourly backdrop",
    )

    SideEffect {
        if (isActivePage) onHourlyProgress(hourlyBackdropProgress)
    }

    val toggleDesc = stringResource(if (showHourly) R.string.weather_view_forecast else R.string.weather_today_detail)
    val density = LocalDensity.current
    val fScale = metrics.forecastScale
    val verticalPad = metrics.forecastVerticalPadding
    val exitShiftPx = with(density) { (14f * fScale).dp.roundToPx() }
    val enterShiftPx = with(density) { (16f * fScale).dp.roundToPx() }
    val touchInteraction = remember { MutableInteractionSource() }
    val touchPressed by touchInteraction.collectWeatherPressedAsState()

    // Clip once at the card's rounded interior (1.dp inside border) so 48.dp icon shadows stay intact.
    Box(
        Modifier
            .fillMaxSize()
            .padding(1.dp)
            .clip(RoundedCornerShape(4.dp)),
    ) {
        val enterEasing = remember { CubicBezierEasing(0.16f, 1f, 0.3f, 1f) }
        AnimatedContent(
            targetState = showHourly,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                val openingHourly = targetState
                val enter = fadeIn(tween(durationMillis = 230, delayMillis = 85, easing = enterEasing)) +
                    slideInVertically(tween(durationMillis = 250, delayMillis = 85, easing = enterEasing)) {
                        if (openingHourly) -enterShiftPx else enterShiftPx
                    } +
                    scaleIn(
                        tween(durationMillis = 250, delayMillis = 85, easing = enterEasing),
                        initialScale = 0.97f,
                    )
                val exit = fadeOut(tween(durationMillis = 125, easing = FastOutLinearInEasing)) +
                    slideOutVertically(tween(durationMillis = 140, easing = FastOutLinearInEasing)) {
                        if (openingHourly) exitShiftPx else -exitShiftPx
                    } +
                    scaleOut(
                        tween(durationMillis = 140, easing = FastOutLinearInEasing),
                        targetScale = 0.97f,
                    )
                (enter togetherWith exit).using(SizeTransform(clip = false))
            },
            label = "classic forecast sheet",
        ) { hourly ->
            if (!hourly) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 9.dp, vertical = verticalPad),
                ) {
                    DailyHeaderRow(
                        days = days,
                        locale = locale,
                        palette = palette,
                        scale = fScale,
                        canToggle = hours.isNotEmpty(),
                        chevronPressed = touchPressed,
                        onToggle = { if (hours.isNotEmpty()) showHourly = true },
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    )
                    DailyIconRow(
                        days = days,
                        palette = palette,
                        scale = fScale,
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    )
                    DailyTempRow(
                        days = days,
                        isCelsius = isCelsius,
                        palette = palette,
                        scale = fScale,
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    )
                }
            } else {
                Box(Modifier.fillMaxSize()) {
                    // Left `▴` arrow (`classic_details_arrow_up`: 73x33 px = 24.33x11.00 dp at start = 22.dp)
                    Box(
                        Modifier
                            .padding(start = 22.dp)
                            .width(24.33.dp)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = rememberWeatherDrawablePainter(R.drawable.classic_details_arrow_up),
                            contentDescription = stringResource(R.string.weather_view_forecast),
                            modifier = Modifier
                                .size(24.33.dp, 11.dp)
                                .graphicsLayer {
                                    if (touchPressed) {
                                        scaleX = 0.92f
                                        scaleY = 0.92f
                                        translationY = (-0.5f).dp.toPx()
                                    }
                                },
                            contentScale = ContentScale.Fit,
                            colorFilter = palette.glyphColorFilter,
                        )
                    }

                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(start = 46.33.dp, end = 14.dp, top = verticalPad, bottom = verticalPad),
                    ) {
                        HourlyHeaderRow(
                            hours = hours,
                            palette = palette,
                            scale = fScale,
                            modifier = Modifier.fillMaxWidth().weight(1f),
                        )
                        HourlyIconRow(
                            hours = hours,
                            palette = palette,
                            scale = fScale,
                            modifier = Modifier.fillMaxWidth().weight(1f),
                        )
                        HourlyTempRow(
                            hours = hours,
                            isCelsius = isCelsius,
                            palette = palette,
                            scale = fScale,
                            modifier = Modifier.fillMaxWidth().weight(1f),
                        )
                    }
                }
            }
        }

        // Left touch area matching 6.0.3's hour_forecast_touch_area
        Box(
            Modifier
                .width(68.dp)
                .fillMaxHeight()
                .testTag("classic_forecast_toggle")
                .semantics { contentDescription = toggleDesc }
                .clickable(touchInteraction, indication = null, role = Role.Button) {
                    if (hours.isNotEmpty()) showHourly = !showHourly
                },
        )
    }
}

@Composable
private fun DailyHeaderRow(
    days: List<DailyForecast>,
    locale: Locale,
    palette: ClassicWeatherPalette,
    scale: Float,
    canToggle: Boolean,
    chevronPressed: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        days.forEachIndexed { index, day ->
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                if (index == 0) {
                    Row(
                        Modifier.clickable(
                            remember { MutableInteractionSource() },
                            indication = null,
                            enabled = canToggle,
                            onClick = onToggle,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WeatherText(
                            stringResource(R.string.weather_current_day_text),
                            color = palette.primaryText,
                            fontSize = weatherDpTextSize(12f * scale),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        if (canToggle) {
                            // classic_details_arrow_down.png (55x33 px = 18.33x11.00 dp) already contains
                            // 7.33.dp of built-in left transparent margin; draw at intrinsic size!
                            Image(
                                painter = rememberWeatherDrawablePainter(R.drawable.classic_details_arrow_down),
                                contentDescription = null,
                                modifier = Modifier
                                    .size((18.33f * scale).dp, (11f * scale).dp)
                                    .graphicsLayer {
                                        if (chevronPressed) {
                                            scaleX = 0.92f
                                            scaleY = 0.92f
                                            translationY = 0.5f.dp.toPx()
                                        }
                                    },
                                contentScale = ContentScale.Fit,
                                colorFilter = palette.glyphColorFilter,
                            )
                        }
                    }
                } else {
                    WeatherText(
                        classicWeekday(day, locale),
                        color = palette.mutedText,
                        fontSize = weatherDpTextSize(12f * scale),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyIconRow(
    days: List<DailyForecast>,
    palette: ClassicWeatherPalette,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        days.forEach { day ->
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Image(
                    painter = rememberWeatherDrawablePainter(
                        ClassicWeatherResources.getLittleShadowIcon(day.weatherCodeAm, isNight = false),
                    ),
                    contentDescription = Utility.getWeatherDescByCode(context, day.weatherCodeAm),
                    modifier = Modifier.requiredSize((34.67f * scale).dp, (48f * scale).dp),
                    contentScale = ContentScale.Fit,
                    colorFilter = palette.glyphColorFilter,
                )
            }
        }
    }
}

@Composable
private fun DailyTempRow(
    days: List<DailyForecast>,
    isCelsius: Boolean,
    palette: ClassicWeatherPalette,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    val rollPainters = rememberClassicSmallRollPainters()
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        days.forEach { day ->
            ClassicRollingDailyTempPair(
                lowC = day.lowTempC,
                highC = day.highTempC,
                lowF = day.lowTempF,
                highF = day.highTempF,
                isCelsius = isCelsius,
                palette = palette,
                painters = rollPainters,
                scale = scale,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun HourlyHeaderRow(
    hours: List<WeatherHourItem>,
    palette: ClassicWeatherPalette,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        hours.forEachIndexed { index, item ->
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                WeatherText(
                    item.time?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "—",
                    color = palette.secondaryText,
                    fontSize = weatherDpTextSize(12f * scale),
                    maxLines = 1,
                )
                if (index < hours.lastIndex) {
                    Image(
                        painter = rememberWeatherDrawablePainter(R.drawable.classic_details_time_dot),
                        contentDescription = null,
                        modifier = Modifier.align(Alignment.CenterEnd).size(2.67.dp),
                        colorFilter = palette.timeDotColorFilter,
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlyIconRow(
    hours: List<WeatherHourItem>,
    palette: ClassicWeatherPalette,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        hours.forEach { item ->
            val isSunEvent = item.code == "1000" || item.code == "1001"
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Image(
                    painter = rememberWeatherDrawablePainter(
                        ClassicWeatherResources.getLittleShadowIcon(item.code, item.night),
                    ),
                    contentDescription = Utility.getWeatherDescByCode(context, item.code),
                    modifier = Modifier.requiredSize((34.67f * scale).dp, (48f * scale).dp),
                    contentScale = ContentScale.Fit,
                    colorFilter = if (isSunEvent) palette.sunriseIconColorFilter else palette.glyphColorFilter,
                )
            }
        }
    }
}

@Composable
private fun HourlyTempRow(
    hours: List<WeatherHourItem>,
    isCelsius: Boolean,
    palette: ClassicWeatherPalette,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    val rollPainters = rememberClassicSmallRollPainters()
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        hours.forEach { item ->
            val sunLabel = when (item.code) {
                "1000" -> stringResource(R.string.weather_text_1000)
                "1001" -> stringResource(R.string.weather_text_1001)
                else -> null
            }
            val tempC = item.celsius.removeSuffix("°").toIntOrNull()
            val tempF = item.fahrenheit.removeSuffix("°").toIntOrNull()
            if (sunLabel != null || tempC == null || tempF == null) {
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    WeatherText(
                        sunLabel ?: if (isCelsius) item.celsius else item.fahrenheit,
                        color = palette.hourlyTempText,
                        fontSize = weatherDpTextSize(12f * scale),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            } else {
                ClassicRollingSingleTemp(
                    tempC = tempC,
                    tempF = tempF,
                    isCelsius = isCelsius,
                    color = palette.hourlyTempText,
                    palette = palette,
                    painters = rollPainters,
                    textSizeDp = 12f * scale,
                    alignStart = false,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    }
}

private class ClassicSmallRollPainters(
    val stage1Digits: List<Painter>,
    val stage2Digits: List<Painter>,
    val stage1Minus: Painter,
    val stage2Minus: Painter,
    val stage1Degree: Painter,
    val stage2Degree: Painter,
    val smallMohuBitmap: ImageBitmap?,
)

@Composable
private fun rememberClassicSmallRollPainters(): ClassicSmallRollPainters {
    val resources = LocalResources.current
    val stage1Digits = (0..9).map { rememberWeatherDrawablePainter(ClassicWeatherResources.smallBlurDigit(it, 1)) }
    val stage2Digits = (0..9).map { rememberWeatherDrawablePainter(ClassicWeatherResources.smallBlurDigit(it, 2)) }
    val stage1Minus = rememberWeatherDrawablePainter(ClassicWeatherResources.smallBlurMinus(1))
    val stage2Minus = rememberWeatherDrawablePainter(ClassicWeatherResources.smallBlurMinus(2))
    val stage1Degree = rememberWeatherDrawablePainter(ClassicWeatherResources.smallBlurDegree(1))
    val stage2Degree = rememberWeatherDrawablePainter(ClassicWeatherResources.smallBlurDegree(2))
    val smallMohuBitmap = remember(resources) {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        BitmapFactory.decodeResource(resources, ClassicWeatherResources.smallBlurStrip(), opts)?.asImageBitmap()
    }
    return remember(
        stage1Digits,
        stage2Digits,
        stage1Minus,
        stage2Minus,
        stage1Degree,
        stage2Degree,
        smallMohuBitmap,
    ) {
        ClassicSmallRollPainters(
            stage1Digits = stage1Digits,
            stage2Digits = stage2Digits,
            stage1Minus = stage1Minus,
            stage2Minus = stage2Minus,
            stage1Degree = stage1Degree,
            stage2Degree = stage2Degree,
            smallMohuBitmap = smallMohuBitmap,
        )
    }
}

private fun DrawScope.drawSmallBlurredValue(
    value: Int,
    startX: Float,
    centerY: Float,
    stage: Int,
    scale: Float,
    alpha: Float,
    painters: ClassicSmallRollPainters,
    colorFilter: ColorFilter?,
): Float {
    val digitPainters = if (stage <= 1) painters.stage1Digits else painters.stage2Digits
    val minusPainter = if (stage <= 1) painters.stage1Minus else painters.stage2Minus
    val degreePainter = if (stage <= 1) painters.stage1Degree else painters.stage2Degree
    val digitW = (6.5f * scale).dp.toPx()
    val digitH = (16.5f * scale).dp.toPx()
    val minusW = (6f * scale).dp.toPx()
    val minusH = ((if (stage <= 1) 7.5f else 8.5f) * scale).dp.toPx()
    val degW = (7f * scale).dp.toPx()
    val degH = ((if (stage <= 1) 9f else 10f) * scale).dp.toPx()
    var x = startX
    if (value < 0) {
        translate(left = x, top = centerY - minusH * 0.5f) {
            with(minusPainter) { draw(Size(minusW, minusH), alpha = alpha, colorFilter = colorFilter) }
        }
        x += minusW
    }
    abs(value).toString().forEach { ch ->
        translate(left = x, top = centerY - digitH * 0.5f) {
            with(digitPainters[ch.digitToInt()]) { draw(Size(digitW, digitH), alpha = alpha, colorFilter = colorFilter) }
        }
        x += digitW
    }
    translate(left = x - (1f * scale).dp.toPx(), top = centerY - digitH * 0.44f) {
        with(degreePainter) { draw(Size(degW, degH), alpha = alpha, colorFilter = colorFilter) }
    }
    return x + degW - (1f * scale).dp.toPx()
}

private fun measureSmallBlurredValueWidthPx(value: Int, scale: Float, density: Float): Float {
    val digits = abs(value).toString().length
    val minusDp = if (value < 0) 6f else 0f
    return (minusDp + digits * 6.5f + 6f) * scale * density
}

/**
 * Authentic 6.0.3 bottom 5-day forecast temperature pair (`low° high°`) rolling in exact 1400ms
 * `ClassicOvershoot` lockstep with `ClassicMainTemperature` using `classic_small_num_*_1/2`,
 * `classic_small_o_icon_1/2`, and `classic_small_mohu` motion-blur strips.
 */
@Composable
private fun ClassicRollingDailyTempPair(
    lowC: Int?,
    highC: Int?,
    lowF: Int?,
    highF: Int?,
    isCelsius: Boolean,
    palette: ClassicWeatherPalette,
    painters: ClassicSmallRollPainters,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    val targetLow = (if (isCelsius) lowC else lowF)?.takeIf { it != Int.MAX_VALUE }
    val targetHigh = (if (isCelsius) highC else highF)?.takeIf { it != Int.MAX_VALUE }
    var prevLow by remember { mutableStateOf(targetLow) }
    var prevHigh by remember { mutableStateOf(targetHigh) }
    var prevUnit by remember { mutableStateOf(isCelsius) }
    var startLow by remember { mutableStateOf(targetLow) }
    var startHigh by remember { mutableStateOf(targetHigh) }
    var endLow by remember { mutableStateOf(targetLow) }
    var endHigh by remember { mutableStateOf(targetHigh) }
    var rolling by remember { mutableStateOf(false) }
    var rollingUp by remember { mutableStateOf(true) }
    val progress = remember { Animatable(1f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(targetLow, targetHigh, isCelsius, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val oldLow = prevLow
            val oldHigh = prevHigh
            val unitChanged = prevUnit != isCelsius
            prevLow = targetLow
            prevHigh = targetHigh
            prevUnit = isCelsius
            val changed = oldLow != targetLow || oldHigh != targetHigh
            if (unitChanged && changed && oldLow != null && oldHigh != null && targetLow != null && targetHigh != null) {
                startLow = oldLow
                startHigh = oldHigh
                endLow = targetLow
                endHigh = targetHigh
                rollingUp = !isCelsius
                rolling = true
                try {
                    progress.snapTo(0f)
                    progress.animateTo(1f, tween(1_400, easing = ClassicOvershoot))
                } finally {
                    rolling = false
                }
            } else {
                startLow = targetLow
                startHigh = targetHigh
                endLow = targetLow
                endHigh = targetHigh
                rolling = false
                progress.snapTo(1f)
            }
        }
    }

    val textMeasurer = rememberTextMeasurer()
    val fontSize = weatherDpTextSize(12f * scale)
    val lowStyle = remember(fontSize, palette.forecastLowText) {
        TextStyle(
            color = palette.forecastLowText,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )
    }
    val highStyle = remember(fontSize, palette.forecastHighText) {
        TextStyle(
            color = palette.forecastHighText,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )
    }
    val labelText = "${targetLow.classicDegree()} ${targetHigh.classicDegree()}"

    Canvas(
        modifier
            .clipToBounds()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .semantics { text = AnnotatedString(labelText) },
    ) {
        val slotH = size.height
        val gapPx = (3f * scale).dp.toPx()

        fun drawCrispPair(low: Int?, high: Int?, y: Float) {
            if (y >= slotH || y <= -slotH) return
            val lowLayout = textMeasurer.measure(low.classicDegree(), lowStyle, maxLines = 1)
            val highLayout = textMeasurer.measure(high.classicDegree(), highStyle, maxLines = 1)
            val totalW = lowLayout.size.width + gapPx + highLayout.size.width
            val left = (size.width - totalW) * 0.5f
            val lowTop = y + (slotH - lowLayout.size.height) * 0.5f
            val highTop = y + (slotH - highLayout.size.height) * 0.5f
            drawText(lowLayout, topLeft = Offset(left, lowTop))
            drawText(highLayout, topLeft = Offset(left + lowLayout.size.width + gapPx, highTop))
        }

        if (rolling && startLow != null && startHigh != null && endLow != null && endHigh != null) {
            val blurSlotH = (22f * scale).dp.toPx()
            val mohuH = (157f * scale).dp.toPx()
            val totalTravel = slotH + blurSlotH * 4f + mohuH * 2f

            val firstLow = if (rollingUp) startLow!! else endLow!!
            val firstHigh = if (rollingUp) startHigh!! else endHigh!!
            val lastLow = if (rollingUp) endLow!! else startLow!!
            val lastHigh = if (rollingUp) endHigh!! else startHigh!!
            val stepLow = if (lastLow >= firstLow) 1 else -1
            val stepHigh = if (lastHigh >= firstHigh) 1 else -1
            val scroll = (if (rollingUp) progress.value else 1f - progress.value) * totalTravel

            fun drawBlurredPair(lowVal: Int, highVal: Int, slotTop: Float, stage: Int) {
                if (slotTop >= slotH || slotTop + blurSlotH <= 0f) return
                val cy = slotTop + blurSlotH * 0.5f
                val w1 = measureSmallBlurredValueWidthPx(lowVal, scale, density)
                val w2 = measureSmallBlurredValueWidthPx(highVal, scale, density)
                val totalW = w1 + gapPx + w2
                val left = (size.width - totalW) * 0.5f
                val lowAlpha = if (palette.isNight) 0.72f else 0.78f
                val filter = palette.blurDigitColorFilter
                drawSmallBlurredValue(lowVal, left, cy, stage, scale, lowAlpha, painters, filter)
                drawSmallBlurredValue(highVal, left + w1 + gapPx, cy, stage, scale, 1f, painters, filter)
            }

            drawCrispPair(firstLow, firstHigh, -scroll)
            drawBlurredPair(firstLow + stepLow, firstHigh + stepHigh, slotH - scroll, 1)
            drawBlurredPair(firstLow + stepLow * 2, firstHigh + stepHigh * 2, slotH + blurSlotH - scroll, 2)

            val streakStart = slotH + blurSlotH * 2f
            val mohu = painters.smallMohuBitmap
            if (mohu != null) {
                val mohuW = (47.5f * scale).dp.toPx().coerceAtMost(size.width * 0.94f)
                val mohuLeft = ((size.width - mohuW) * 0.5f).roundToInt()
                for (i in 0..1) {
                    val y = streakStart + i * mohuH - scroll
                    if (y < slotH && y + mohuH > 0f) {
                        drawImage(
                            image = mohu,
                            dstOffset = IntOffset(mohuLeft, y.roundToInt()),
                            dstSize = IntSize(mohuW.roundToInt().coerceAtLeast(1), mohuH.roundToInt().coerceAtLeast(1)),
                            colorFilter = palette.blurDigitColorFilter,
                            filterQuality = FilterQuality.Medium,
                        )
                    }
                }
            }

            val tailStart = streakStart + mohuH * 2f
            drawBlurredPair(lastLow - stepLow * 2, lastHigh - stepHigh * 2, tailStart - scroll, 2)
            drawBlurredPair(lastLow - stepLow, lastHigh - stepHigh, tailStart + blurSlotH - scroll, 1)
            drawCrispPair(lastLow, lastHigh, totalTravel - scroll)

            // 8.dp vertical fading edge matching 6.0.3 weather_fading_edge_length_smalll,
            // strictly outside the centered resting text band so the last frame has zero pop.
            val fadeFrac = ((8f * scale).dp.toPx() / slotH.coerceAtLeast(1f)).coerceIn(0.05f, 0.24f)
            drawRect(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    fadeFrac to Color.Black,
                    (1f - fadeFrac) to Color.Black,
                    1f to Color.Transparent,
                ),
                blendMode = BlendMode.DstIn,
            )
        } else {
            drawCrispPair(targetLow, targetHigh, 0f)
        }
    }
}

/**
 * Single rolling small temperature (used in 6.0.3 Hourly forecast row and Page 2 Real-Feel)
 * synchronized to the exact same 1400ms `ClassicOvershoot` timeline as the main temperature.
 */
@Composable
private fun ClassicRollingSingleTemp(
    tempC: Int,
    tempF: Int,
    isCelsius: Boolean,
    color: Color,
    palette: ClassicWeatherPalette,
    painters: ClassicSmallRollPainters,
    textSizeDp: Float,
    alignStart: Boolean,
    modifier: Modifier = Modifier,
) {
    val target = if (isCelsius) tempC else tempF
    var prev by remember { mutableIntStateOf(target) }
    var prevUnit by remember { mutableStateOf(isCelsius) }
    var start by remember { mutableIntStateOf(target) }
    var end by remember { mutableIntStateOf(target) }
    var rolling by remember { mutableStateOf(false) }
    var rollingUp by remember { mutableStateOf(true) }
    val progress = remember { Animatable(1f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val scale = textSizeDp / 12f

    LaunchedEffect(target, isCelsius, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val oldVal = prev
            val unitChanged = prevUnit != isCelsius
            prev = target
            prevUnit = isCelsius
            if (unitChanged && oldVal != target) {
                start = oldVal
                end = target
                rollingUp = !isCelsius
                rolling = true
                try {
                    progress.snapTo(0f)
                    progress.animateTo(1f, tween(1_400, easing = ClassicOvershoot))
                } finally {
                    rolling = false
                }
            } else {
                start = target
                end = target
                rolling = false
                progress.snapTo(1f)
            }
        }
    }

    val textMeasurer = rememberTextMeasurer()
    val fontSize = weatherDpTextSize(textSizeDp)
    val style = remember(fontSize, color) {
        TextStyle(
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )
    }

    Canvas(
        modifier
            .clipToBounds()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .semantics { text = AnnotatedString("$target°") },
    ) {
        val slotH = size.height

        fun drawCrispSingle(value: Int, y: Float) {
            if (y >= slotH || y <= -slotH) return
            val layout = textMeasurer.measure("$value°", style, maxLines = 1)
            val left = if (alignStart) 0f else (size.width - layout.size.width) * 0.5f
            val top = y + (slotH - layout.size.height) * 0.5f
            drawText(layout, topLeft = Offset(left, top))
        }

        if (rolling) {
            val blurSlotH = (22f * scale).dp.toPx()
            val mohuH = (157f * scale).dp.toPx()
            val totalTravel = slotH + blurSlotH * 4f + mohuH * 2f

            val first = if (rollingUp) start else end
            val last = if (rollingUp) end else start
            val step = if (last >= first) 1 else -1
            val scroll = (if (rollingUp) progress.value else 1f - progress.value) * totalTravel

            fun drawBlurredSingle(value: Int, slotTop: Float, stage: Int) {
                if (slotTop >= slotH || slotTop + blurSlotH <= 0f) return
                val cy = slotTop + blurSlotH * 0.5f
                val w = measureSmallBlurredValueWidthPx(value, scale, density)
                val left = if (alignStart) 0f else (size.width - w) * 0.5f
                drawSmallBlurredValue(value, left, cy, stage, scale, 1f, painters, palette.blurDigitColorFilter)
            }

            drawCrispSingle(first, -scroll)
            drawBlurredSingle(first + step, slotH - scroll, 1)
            drawBlurredSingle(first + step * 2, slotH + blurSlotH - scroll, 2)

            val streakStart = slotH + blurSlotH * 2f
            val mohu = painters.smallMohuBitmap
            if (mohu != null) {
                // Crop the right single-temperature column (x=49..95) from classic_small_mohu (95x308)
                val srcX = (mohu.width * 49 / 95).coerceIn(0, mohu.width - 1)
                val srcW = (mohu.width - srcX).coerceAtLeast(1)
                val mohuW = (23f * scale).dp.toPx().coerceAtMost(size.width)
                val mohuLeft = if (alignStart) 0 else ((size.width - mohuW) * 0.5f).roundToInt()
                for (i in 0..1) {
                    val y = streakStart + i * mohuH - scroll
                    if (y < slotH && y + mohuH > 0f) {
                        drawImage(
                            image = mohu,
                            srcOffset = IntOffset(srcX, 0),
                            srcSize = IntSize(srcW, mohu.height),
                            dstOffset = IntOffset(mohuLeft, y.roundToInt()),
                            dstSize = IntSize(mohuW.roundToInt().coerceAtLeast(1), mohuH.roundToInt().coerceAtLeast(1)),
                            colorFilter = palette.blurDigitColorFilter,
                            filterQuality = FilterQuality.Medium,
                        )
                    }
                }
            }

            val tailStart = streakStart + mohuH * 2f
            drawBlurredSingle(last - step * 2, tailStart - scroll, 2)
            drawBlurredSingle(last - step, tailStart + blurSlotH - scroll, 1)
            drawCrispSingle(last, totalTravel - scroll)

            val fadeFrac = ((7f * scale).dp.toPx() / slotH.coerceAtLeast(1f)).coerceIn(0.05f, 0.22f)
            drawRect(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    fadeFrac to Color.Black,
                    (1f - fadeFrac) to Color.Black,
                    1f to Color.Transparent,
                ),
                blendMode = BlendMode.DstIn,
            )
        } else {
            drawCrispSingle(target, 0f)
        }
    }
}

@Composable
private fun ClassicEmptyCard(
    page: WeatherPage,
    palette: ClassicWeatherPalette,
    onAddCity: () -> Unit,
    onLocate: () -> Unit,
    onRefresh: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (page.loading) {
            val rotation = remember { Animatable(0f) }
            val lifecycle = LocalLifecycleOwner.current.lifecycle
            LaunchedEffect(lifecycle) {
                lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    while (isActive) {
                        rotation.snapTo(0f)
                        rotation.animateTo(360f, tween(1_000, easing = LinearEasing))
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = rememberWeatherDrawablePainter(R.drawable.classic_loading_cycle),
                    contentDescription = "正在加载天气",
                    modifier = Modifier.size(32.dp).graphicsLayer { rotationZ = rotation.value },
                    colorFilter = if (palette.isNight) ColorFilter.tint(palette.secondaryText) else null,
                )
                WeatherText(
                    "正在获取天气数据",
                    Modifier.padding(start = 10.dp),
                    color = palette.emptyText,
                    fontSize = weatherDpTextSize(14f),
                )
            }
        } else if (page.city == null) {
            WeatherText(
                "添加城市，查看天气",
                color = palette.primaryText,
                fontSize = weatherDpTextSize(14f),
                fontWeight = FontWeight.Bold,
            )
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                WeatherText(
                    "定位当前城市",
                    Modifier.clickable(onClick = onLocate).padding(vertical = 10.dp),
                    color = if (palette.isNight) palette.accent else palette.secondaryText,
                    fontWeight = FontWeight.Medium,
                )
                WeatherText(
                    "添加城市",
                    Modifier.clickable(onClick = onAddCity).padding(vertical = 10.dp),
                    color = if (palette.isNight) palette.accent else palette.secondaryText,
                    fontWeight = FontWeight.Medium,
                )
            }
        } else {
            WeatherText(
                page.error ?: stringResource(R.string.update_failed_network_unavailable1),
                color = palette.primaryText,
                fontSize = weatherDpTextSize(14f),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            WeatherText(
                stringResource(R.string.update_failed_network_unavailable2),
                Modifier.clickable(onClick = onRefresh).padding(top = 8.dp),
                color = palette.secondaryText,
                fontSize = weatherDpTextSize(12f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ClassicCityIndicators(
    cities: List<SavedCity>,
    current: Int,
    palette: ClassicWeatherPalette,
    onSelect: (Int) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        cities.forEachIndexed { index, city ->
            val isSelected = index == current
            val resource = if (city.isLocationCity) {
                if (isSelected) R.drawable.classic_weather_arrow_seleted else R.drawable.classic_weather_arrow_normal
            } else {
                if (isSelected) R.drawable.classic_dot_highlight else R.drawable.classic_dot_grey
            }
            val filter = if (isSelected) palette.indicatorSelectedFilter else palette.indicatorUnselectedFilter
            Image(
                painter = rememberWeatherDrawablePainter(resource),
                contentDescription = city.displayName,
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (city.isLocationCity) 9.33.dp else 7.dp)
                    .clickable(remember { MutableInteractionSource() }, indication = null) { onSelect(index) },
                colorFilter = filter,
            )
        }
    }
}

private fun isWeatherNight(weather: Weather): Boolean {
    fun minutes(text: String): Int? {
        val match = Regex("(?:[01]?\\d|2[0-3]):[0-5]\\d").find(text)?.value ?: return null
        val split = match.split(':')
        return split[0].toInt() * 60 + split[1].toInt()
    }
    val explicit = listOfNotNull(minutes(weather.observe.curSunRise), minutes(weather.observe.curSunSet))
    val times = if (explicit.size == 2) explicit else {
        weather.dailyForecast.firstOrNull()?.sunriseAndSunset.orEmpty().split('|').mapNotNull(::minutes).take(2)
    }
    if (times.size != 2) return false
    val now = weather.localTimeAt(Instant.now())
    val nowMinutes = now.hour * 60 + now.minute
    return nowMinutes < times[0] || nowMinutes >= times[1]
}

private fun Int?.classicDegree(): String = if (this == null || this == Int.MAX_VALUE) "—" else "$this°"

private fun classicWeekday(day: DailyForecast, locale: Locale): String =
    parseForecastDate(day.date)?.dayOfWeek?.getDisplayName(DateTextStyle.SHORT, locale) ?: day.weekDay

@Preview(name = "Classic 16:9 Light", widthDp = 360, heightDp = 640, showBackground = true)
@Preview(name = "Classic 20:9 Light", widthDp = 411, heightDp = 914, showBackground = true)
@Preview(
    name = "Classic 20:9 Dark",
    widthDp = 411,
    heightDp = 914,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
@Composable
private fun ClassicWeatherContentPreview() {
    val city = SavedCity(locationKey = "101281601", locationName = "东莞", sortOrder = 1)
    val city2 = SavedCity(locationKey = "101020100", locationName = "上海", sortOrder = 2)
    val weather = Weather(
        observe = Observe(
            tempC = "23",
            tempF = "73",
            code = "01",
            aqi = "82",
            bodyFeelC = "22",
            bodyFeelF = "72",
            humidity = "60",
            wind = "1",
            speed = "2",
        ),
        dailyForecast = listOf(
            DailyForecast(date = "2026-12-01", weekDay = "周二", weatherCodeAm = "01", lowTempC = 18, highTempC = 26, lowTempF = 64, highTempF = 79),
            DailyForecast(date = "2026-12-02", weekDay = "周三", weatherCodeAm = "01", lowTempC = 19, highTempC = 27, lowTempF = 66, highTempF = 81),
            DailyForecast(date = "2026-12-03", weekDay = "周四", weatherCodeAm = "01", lowTempC = 20, highTempC = 28, lowTempF = 68, highTempF = 82),
            DailyForecast(date = "2026-12-04", weekDay = "周五", weatherCodeAm = "01", lowTempC = 22, highTempC = 28, lowTempF = 72, highTempF = 82),
            DailyForecast(date = "2026-12-05", weekDay = "周六", weatherCodeAm = "01", lowTempC = 23, highTempC = 27, lowTempF = 73, highTempF = 81),
        ),
    )
    val state = WeatherUiState(
        citiesLoaded = true,
        cities = listOf(city, city2),
        weathers = mapOf(city.locationKey to weather, city2.locationKey to weather),
    )
    ClassicWeatherContent(
        state = state,
        page = WeatherPage(city, weather, true, false, null, 0L),
        direction = 1,
        drag = { 0f },
        fadeDistance = 300f,
        departure = null,
        pagerModifier = Modifier,
        onSelectCity = {},
        onRefresh = {},
        onToggleUnit = {},
        onAddCity = {},
        onManageCities = {},
        onOpenAlerts = { _, _ -> },
        onLocate = {},
        onOpenSource = {},
        onOpenSettings = {},
    )
}
