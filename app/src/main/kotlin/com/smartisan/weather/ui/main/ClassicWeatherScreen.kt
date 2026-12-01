package com.smartisan.weather.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
import com.smartisan.weather.data.model.DailyForecast
import com.smartisan.weather.data.model.Observe
import com.smartisan.weather.data.model.SavedCity
import com.smartisan.weather.data.model.Weather
import com.smartisan.weather.util.Utility
import com.smartisan.weather.util.WeatherCodeMapping
import com.smartisan.weather.ui.components.WeatherDrawable
import com.smartisan.weather.ui.components.WeatherText
import com.smartisan.weather.ui.components.collectWeatherPressedAsState
import com.smartisan.weather.ui.components.rememberWeatherDrawablePainter
import com.smartisan.weather.ui.components.weatherDrawableBackground
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as DateTextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

private val ClassicPrimaryText = Color(0x9A000000)
private val ClassicSecondaryText = Color(0x66000000)
private val ClassicMutedText = Color(0x4C000000)
private val ClassicHourlyTempText = Color(0x80000000)
private val ClassicForecastHighText = Color(0x66000000)
private val ClassicForecastLowText = Color(0x4C000000)
private val ClassicEmptyText = Color(0x88000000)

/** OvershootInterpolator(0.5f) used by 6.0.3 SmartisanScrollView. */
private val ClassicOvershoot = Easing {
    val t = it - 1f
    t * t * (1.5f * t + 0.5f) + 1f
}

/**
 * Classic 6.0.3 skeuomorphic weather home screen.
 *
 * Reuses the host paging state/physics and data pipeline while faithfully preserving
 * 6.0.3 artwork, top-card detail flip, bottom daily/hourly staggered switch, and C/F roll.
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
    Box(modifier.fillMaxSize().weatherDrawableBackground(R.drawable.classic_vp_background)) {
        Box(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            BoxWithConstraints(pagerModifier.widthIn(max = 480.dp).fillMaxSize().clipToBounds()) {
                val compact = maxHeight < 540.dp
                val rootScroll = rememberScrollState()
                Column(
                    if (compact) Modifier.fillMaxSize().verticalScroll(rootScroll) else Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.fillMaxWidth().height(48.dp)) {
                        PageLayer(page, direction, drag, fadeDistance, departure, Modifier.fillMaxSize()) { snapshot ->
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                WeatherText(
                                    cityTitle(snapshot.city),
                                    Modifier.padding(horizontal = 52.dp),
                                    color = ClassicPrimaryText,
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
                        )
                    }
                    WeatherDrawable(
                        R.drawable.classic_line,
                        null,
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                    )
                    ClassicActions(
                        isCelsius = page.isCelsius,
                        loading = page.loading,
                        hasCity = page.city != null,
                        onToggleUnit = onToggleUnit,
                        onRefresh = onRefresh,
                        onAddCity = onAddCity,
                        onManageCities = onManageCities,
                        modifier = if (compact) Modifier.fillMaxWidth().height(76.dp) else Modifier.fillMaxWidth().weight(81.17f),
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .height(242.dp)
                            .weatherDrawableBackground(R.drawable.classic_bg_weather_info),
                    ) {
                        PageLayer(page, direction, drag, fadeDistance, departure, Modifier.fillMaxSize()) { snapshot ->
                            if (snapshot.weather?.isComplete == true) {
                                key(snapshot.key) {
                                    ClassicTopCardContent(snapshot, onOpenAlerts, onOpenSource)
                                }
                            } else {
                                ClassicEmptyCard(snapshot, onAddCity, onLocate, onRefresh)
                            }
                        }
                    }
                    if (compact) Spacer(Modifier.height(24.dp))
                    else Spacer(Modifier.weight(36f))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .height(168.dp)
                            .weatherDrawableBackground(R.drawable.classic_bg_forecast),
                    ) {
                        PageLayer(page, direction, drag, fadeDistance, departure, Modifier.fillMaxSize()) { snapshot ->
                            snapshot.weather?.takeIf { it.isComplete }?.let { weather ->
                                key(snapshot.key) {
                                    ClassicForecastCard(weather, snapshot.isCelsius, snapshot.version)
                                }
                            }
                        }
                    }
                    Box(
                        if (compact) Modifier.fillMaxWidth().height(56.dp)
                        else Modifier.fillMaxWidth().weight(61.67f).heightIn(min = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ClassicCityIndicators(state.cities, state.currentIndex, onSelectCity)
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
    onToggleUnit: () -> Unit,
    onRefresh: () -> Unit,
    onAddCity: () -> Unit,
    onManageCities: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier.padding(start = 15.dp, end = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WeatherDrawable(
            R.drawable.classic_selector_celsius,
            stringResource(R.string.celsius),
            Modifier
                .size(40.dp)
                .clickable(remember { MutableInteractionSource() }, indication = null) {
                    if (!isCelsius) {
                        haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
                        onToggleUnit()
                    }
                },
            selected = isCelsius,
        )
        ClassicTemperatureSwitch(isCelsius) {
            haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
            onToggleUnit()
        }
        WeatherDrawable(
            R.drawable.classic_selector_fahrenheit,
            stringResource(R.string.fahrenheit),
            Modifier
                .size(40.dp)
                .clickable(remember { MutableInteractionSource() }, indication = null) {
                    if (isCelsius) {
                        haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
                        onToggleUnit()
                    }
                },
            selected = !isCelsius,
        )
        Spacer(Modifier.weight(1f))
        val rotation = remember { Animatable(0f) }
        val lifecycle = LocalLifecycleOwner.current.lifecycle
        var rotating by remember { mutableStateOf(false) }
        val currentlyLoading by rememberUpdatedState(loading)
        LaunchedEffect(loading, lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                rotating = true
                try {
                    if (loading) {
                        do {
                            rotation.snapTo(0f)
                            rotation.animateTo(360f, tween(1_000, easing = LinearEasing))
                        } while (currentlyLoading)
                    } else if (rotation.value % 360f != 0f) {
                        rotation.animateTo(
                            360f,
                            tween(((360f - rotation.value) / 360f * 1_000).roundToInt(), easing = LinearEasing),
                        )
                    }
                } finally {
                    rotating = false
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy((-4).dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClassicActionButton(
                R.drawable.classic_selector_refresh,
                stringResource(R.string.refresh),
                hasCity && !loading,
                onRefresh,
            ) {
                Image(
                    rememberWeatherDrawablePainter(R.drawable.classic_refresh_icon),
                    null,
                    Modifier.fillMaxSize().graphicsLayer { rotationZ = if (rotating) rotation.value else 0f },
                )
            }
            ClassicActionButton(
                R.drawable.classic_selector_add_city,
                stringResource(R.string.add_city),
                true,
                onAddCity,
            )
            ClassicActionButton(
                R.drawable.classic_selector_button_list,
                stringResource(R.string.display_as_list),
                hasCity,
                onManageCities,
            )
        }
    }
}

@Composable
private fun ClassicActionButton(
    resource: Int,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit = {},
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectWeatherPressedAsState()
    val painter = rememberWeatherDrawablePainter(resource, enabled = enabled, pressed = pressed)
    Box(
        Modifier
            .size(45.67.dp, 50.33.dp)
            .clickable(interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        Image(painter, null, Modifier.fillMaxSize(), alpha = if (enabled) 1f else 0.5f)
        content()
    }
}

@Composable
private fun ClassicTemperatureSwitch(isCelsius: Boolean, onToggle: () -> Unit) {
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
    LaunchedEffect(isCelsius) { position.animateTo(if (isCelsius) 0f else 1f, tween(115, easing = LinearEasing)) }
    val description = stringResource(if (isCelsius) R.string.celsius_selected else R.string.fahrenheit_selected)
    val thumb = if (interactionPressed || dragging) pressedThumb else unpressedThumb

    Canvas(
        Modifier
            .size(83.67.dp, 73.33.dp)
            .testTag("weather_temperature_unit")
            .toggleable(!isCelsius, indication = null, interactionSource = interactions, role = Role.Switch) { onToggle() }
            .semantics { contentDescription = "温度单位"; stateDescription = description }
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
                        scope.launch { position.animateTo(if (latestCelsius) 0f else 1f, tween(115, easing = LinearEasing)) }
                    },
                    onDragEnd = {
                        dragging = false
                        val targetCelsius = manual < 0.5f
                        manual = Float.NaN
                        if (targetCelsius != latestCelsius) latestToggle()
                        else scope.launch { position.animateTo(if (latestCelsius) 0f else 1f, tween(115, easing = LinearEasing)) }
                    },
                )
            },
    ) {
        val progress = if (manual.isNaN()) position.value else manual
        clipRect {
            with(frame) { draw(Size(size.width, size.height)) }
            translate(left = (-44f + progress * 44f).dp.toPx()) {
                with(thumb) { draw(Size(127.67.dp.toPx(), size.height)) }
            }
        }
    }
}

@Composable
private fun ClassicTopCardContent(
    page: WeatherPage,
    onOpenAlerts: (SavedCity, Weather) -> Unit,
    onOpenSource: (String) -> Unit,
) {
    val weather = requireNotNull(page.weather)
    var showDetails by remember { mutableStateOf(false) }

    AnimatedContent(
        targetState = showDetails,
        modifier = Modifier.fillMaxSize().clipToBounds(),
        transitionSpec = {
            val dir = if (targetState) 1 else -1
            (fadeIn(tween(300, easing = WeatherCubicDecelerate)) +
                slideInHorizontally(tween(300, easing = WeatherCubicDecelerate)) { (it * 0.45f * dir).roundToInt() }) togetherWith
                (fadeOut(tween(240, easing = WeatherCubicDecelerate)) +
                    slideOutHorizontally(tween(300, easing = WeatherCubicDecelerate)) { (-it * 0.45f * dir).roundToInt() })
        },
        label = "classic top card page",
    ) { detailsPage ->
        if (!detailsPage) {
            ClassicObservationPage1(
                page = page,
                weather = weather,
                onOpenDetails = { showDetails = true },
                onOpenAlerts = onOpenAlerts,
            )
        } else {
            ClassicObservationPage2(
                weather = weather,
                isGlobal = page.key.startsWith("accu:"),
                isCelsius = page.isCelsius,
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
    onOpenDetails: () -> Unit,
    onOpenAlerts: (SavedCity, Weather) -> Unit,
) {
    val context = LocalContext.current
    val night = isWeatherNight(weather)
    val iconRes = ClassicWeatherResources.getLargeIcon(weather.themeCode, night)
    val arrowInteraction = remember { MutableInteractionSource() }
    val arrowPressed by arrowInteraction.collectWeatherPressedAsState()
    val arrowDesc = stringResource(R.string.weather_more_data)

    Row(
        Modifier.fillMaxSize().padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Crossfade(iconRes, Modifier.size(148.dp), tween(250), label = "classic weather icon") { res ->
            WeatherDrawable(res, Utility.getWeatherDescByCode(context, weather.themeCode), Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        }
        WeatherDrawable(
            R.drawable.classic_seperator,
            null,
            Modifier.padding(horizontal = 4.dp).width(10.33.dp).height(160.dp),
            contentScale = ContentScale.FillBounds,
        )
        Column(
            Modifier.weight(1f).padding(start = 10.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            val tempC = weather.observe.tempC.toIntOrNull()
            val tempF = weather.observe.tempF.toIntOrNull()
            if (tempC != null && tempF != null) {
                ClassicMainTemperature(tempC, tempF, page.isCelsius, page.version)
            } else {
                WeatherText("—", Modifier.height(70.dp), color = ClassicPrimaryText, fontSize = weatherDpTextSize(48f), fontWeight = FontWeight.Bold)
            }
            WeatherText(
                Utility.getWeatherDescByCode(context, weather.themeCode),
                Modifier.padding(top = 2.dp),
                color = ClassicPrimaryText,
                fontSize = weatherDpTextSize(12f),
                fontWeight = FontWeight.Medium,
            )
            val aqiText = weather.observe.aqi.ifBlank { weather.airQuality.aqiValue }
            val aqiNumber = aqiText.toIntOrNull()
            if (aqiNumber != null) {
                WeatherText(
                    stringResource(R.string.weather_pager_aqi_text) + aqiText,
                    Modifier.padding(top = 3.dp),
                    color = ClassicPrimaryText,
                    fontSize = weatherDpTextSize(12f),
                    fontWeight = FontWeight.Medium,
                )
                Box(
                    Modifier
                        .padding(top = 4.dp)
                        .weatherDrawableBackground(ClassicWeatherResources.getPollutionBg(aqiNumber))
                        .heightIn(min = 15.dp)
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    WeatherText(
                        stringResource(Utility.getAQIResId(context, aqiText)),
                        color = Color.White,
                        fontSize = weatherDpTextSize(9f),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            val update = parseWeatherLocalTime(weather.observe.pubdate.ifBlank { weather.pubdate }, weather)
                ?.format(DateTimeFormatter.ofPattern("MM/dd HH:mm")) ?: "—"
            WeatherText(
                stringResource(R.string.weather_pager_update_text, update),
                Modifier.padding(top = 5.dp),
                color = ClassicSecondaryText,
                fontSize = weatherDpTextSize(10f),
            )
            val alerts = weather.alert.infos.filter { it.content.isNotBlank() }
            if (alerts.isNotEmpty() && page.city != null) {
                var alertIndex by remember(alerts) { mutableIntStateOf(0) }
                val lifecycle = LocalLifecycleOwner.current.lifecycle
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
                        .padding(top = 4.dp)
                        .clickable { onOpenAlerts(page.city, weather) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        rememberWeatherDrawablePainter(R.drawable.alert_left_icon),
                        null,
                        Modifier.size(11.dp),
                        colorFilter = ColorFilter.tint(Color(0xFFD9534F)),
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
                            color = Color(0xFFB94A48),
                            fontSize = weatherDpTextSize(10.5f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        Box(
            Modifier
                .width(34.dp)
                .fillMaxHeight()
                .testTag("classic_top_card_more")
                .semantics { contentDescription = arrowDesc }
                .clickable(arrowInteraction, indication = null, role = Role.Button, onClick = onOpenDetails),
            contentAlignment = Alignment.Center,
        ) {
            WeatherDrawable(
                R.drawable.classic_selector_arrow,
                null,
                Modifier.size(30.33.dp, 40.33.dp),
                pressed = arrowPressed,
            )
        }
    }
}

@Composable
private fun ClassicObservationPage2(
    weather: Weather,
    isGlobal: Boolean,
    isCelsius: Boolean,
    onBack: () -> Unit,
    onOpenSource: (String) -> Unit,
) {
    val backInteraction = remember { MutableInteractionSource() }
    val backPressed by backInteraction.collectWeatherPressedAsState()
    val backDesc = stringResource(R.string.weather_go_back)
    val observe = weather.observe
    val logoRes = if (isGlobal) R.drawable.classic_logo_eng else R.drawable.classic_logo_chn

    Row(
        Modifier.fillMaxSize().padding(end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(64.dp)
                .fillMaxHeight()
                .testTag("classic_top_card_back")
                .semantics { contentDescription = backDesc }
                .clickable(backInteraction, indication = null, role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            WeatherDrawable(
                R.drawable.classic_selector_back_circle,
                null,
                Modifier.size(30.33.dp, 40.33.dp),
                pressed = backPressed,
            )
        }
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            WeatherDrawable(
                logoRes,
                weather.source.ifBlank { "天气数据" },
                Modifier
                    .size(116.dp, 30.dp)
                    .clickable(remember { MutableInteractionSource() }, indication = null) {
                        onOpenSource(weather.attributionUrl)
                    },
                contentScale = ContentScale.Fit,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                WeatherText(
                    stringResource(R.string.real_feel_temp),
                    Modifier.widthIn(min = 96.dp, max = 148.dp).padding(end = 12.dp),
                    color = ClassicPrimaryText,
                    fontSize = weatherDpTextSize(13.5f),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                SmallTemperature(
                    celsius = observe.bodyFeelC.toFloatOrNull()?.let { "${observe.bodyFeelC}°" } ?: "—",
                    fahrenheit = observe.bodyFeelF.toFloatOrNull()?.let { "${observe.bodyFeelF}°" } ?: "—",
                    isCelsius = isCelsius,
                    color = ClassicPrimaryText,
                    size = 13.5f,
                )
            }
            WeatherText(
                stringResource(R.string.weather_real_feel_desc),
                color = ClassicSecondaryText,
                fontSize = weatherDpTextSize(9f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val humidity = observe.humidity.ifBlank { weather.relativeHumidity }.takeIf { it.isNotBlank() }?.let { "$it%" } ?: "—"
            Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                WeatherText(
                    stringResource(R.string.relative_Humidity),
                    Modifier.widthIn(min = 96.dp, max = 148.dp).padding(end = 12.dp),
                    color = ClassicPrimaryText,
                    fontSize = weatherDpTextSize(13.5f),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                WeatherText(humidity, color = ClassicPrimaryText, fontSize = weatherDpTextSize(13.5f), fontWeight = FontWeight.Medium)
            }
            val wind = observe.wind.ifBlank { weather.windDirection }
            val windLabel = if (wind.toIntOrNull() != null) {
                stringResource(com.smartisan.weather.util.ResMappingUtil.getWindDirRedId(wind))
            } else {
                wind.ifBlank { stringResource(R.string.weather_wind_dir) }
            }
            val windLevel = stringResource(R.string.weather_forecast_wind_level)
            val speed = observe.speed.ifBlank { weather.windSpeed }.takeIf { it.isNotBlank() }?.let { it + windLevel } ?: "—"
            Row(verticalAlignment = Alignment.CenterVertically) {
                WeatherText(
                    windLabel,
                    Modifier.widthIn(min = 96.dp, max = 148.dp).padding(end = 12.dp),
                    color = ClassicPrimaryText,
                    fontSize = weatherDpTextSize(13.5f),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                WeatherText(speed, color = ClassicPrimaryText, fontSize = weatherDpTextSize(13.5f), fontWeight = FontWeight.Medium)
            }
        }
    }
}

/**
 * Classic 6.0.3 main temperature: crisp dark-gray bold digits at rest, authentic 6.0.3
 * motion-blur strip (`classic_num_*_1`/`2` + `classic_mohuzhong` / `classic_one_blur`) on C/F
 * toggle with 1400ms Overshoot(0.5f), and 70ms+125/250/250ms vertical bounce on unchanged refresh.
 */
@Composable
private fun ClassicMainTemperature(
    tempC: Int,
    tempF: Int,
    isCelsius: Boolean,
    refreshVersion: Long,
    modifier: Modifier = Modifier,
) {
    val target = if (isCelsius) tempC else tempF
    var previous by remember { mutableIntStateOf(target) }
    var previousUnit by remember { mutableStateOf(isCelsius) }
    var previousVersion by remember { mutableLongStateOf(refreshVersion) }
    var start by remember { mutableIntStateOf(target) }
    var end by remember { mutableIntStateOf(target) }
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
                    unitAlpha.animateTo(0f, tween(if (unitChanged) 50 else 0, easing = WeatherDecelerate))
                    progress.snapTo(0f)
                    progress.animateTo(1f, tween(1_400, easing = ClassicOvershoot))
                    rolling = false
                    unitAlpha.animateTo(1f, tween(if (unitChanged) 300 else 50, easing = WeatherDecelerate))
                } else {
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
                rolling = false
                animating = false
            }
        }
    }

    val stage1Painters = (0..9).map { rememberWeatherDrawablePainter(ClassicWeatherResources.blurDigit(it, 1)) }
    val stage2Painters = (0..9).map { rememberWeatherDrawablePainter(ClassicWeatherResources.blurDigit(it, 2)) }
    val stage1Minus = rememberWeatherDrawablePainter(ClassicWeatherResources.blurMinus(1))
    val stage2Minus = rememberWeatherDrawablePainter(ClassicWeatherResources.blurMinus(2))
    val oneBlur = rememberWeatherDrawablePainter(R.drawable.classic_one_blur)
    val multiBlur = rememberWeatherDrawablePainter(R.drawable.classic_mohuzhong)
    val unitPainter = rememberWeatherDrawablePainter(if (isCelsius) R.drawable.classic_temp_type_c else R.drawable.classic_temp_type_f)
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val numberStyle = TextStyle(
        color = ClassicPrimaryText,
        fontSize = weatherDpTextSize(50f),
        fontWeight = FontWeight.Bold,
        shadow = Shadow(color = Color(0x19000000), offset = Offset(0f, 3f), blurRadius = 4f),
        platformStyle = PlatformTextStyle(includeFontPadding = false),
    )

    fun digitWidthDp(value: Int): Float = abs(value).toString().length * 30f + if (value < 0) 16f else 0f
    val canvasWidth = max(digitWidthDp(start), max(digitWidthDp(end), digitWidthDp(target))) + 38f
    val temperatureDescription = stringResource(
        if (isCelsius) R.string.weather_c_icon_description else R.string.weather_f_icon_description,
        target,
    )

    Canvas(
        modifier
            .width(canvasWidth.dp)
            .height(68.dp)
            .clipToBounds()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .testTag("weather_main_temperature")
            .semantics { contentDescription = temperatureDescription },
    ) {
        val height = size.height

        fun drawCrispNumber(value: Int, y: Float) {
            if (y >= height || y <= -height) return
            val layout = textMeasurer.measure(value.toString(), numberStyle)
            val topY = y + (height - layout.size.height) / 2f
            drawText(layout, topLeft = Offset(0f, topY))
        }

        fun drawBlurredNumber(value: Int, y: Float, stage: Int) {
            if (y >= height || y <= -height) return
            val painters = if (stage <= 1) stage1Painters else stage2Painters
            val minus = if (stage <= 1) stage1Minus else stage2Minus
            var x = 0f
            val digitHeight = 65.dp.toPx()
            val digitY = y + (height - digitHeight) / 2f
            if (value < 0) {
                val mw = 14.dp.toPx()
                val mh = 10.dp.toPx()
                translate(left = x, top = y + (height - mh) / 2f) { with(minus) { draw(Size(mw, mh)) } }
                x += mw
            }
            abs(value).toString().forEach { ch ->
                translate(left = x, top = digitY) { with(painters[ch.digitToInt()]) { draw(Size(30.dp.toPx(), digitHeight)) } }
                x += 29.dp.toPx()
            }
        }

        if (rolling && blurryStrip) {
            val first = if (rollingUp) start else end
            val last = if (rollingUp) end else start
            val step = if (last > first) 1 else -1
            val scroll = (if (rollingUp) progress.value else 1f - progress.value) * 1020.dp.toPx()
            drawCrispNumber(first, -scroll)
            drawBlurredNumber(first + step, height - scroll, 1)
            drawBlurredNumber(first + step * 2, height * 2f - scroll, 2)
            val blurHeight = 310.dp.toPx()
            listOf(first + step * 2, last - step * 2).forEachIndexed { idx, value ->
                val y = height * 3f + idx * blurHeight - scroll
                if (y < height && y + blurHeight > 0f) {
                    val count = abs(value).toString().length
                    val painter = if (count <= 1) oneBlur else multiBlur
                    val bw = if (count <= 1) 24.dp.toPx() else (count * 29f).dp.toPx()
                    translate(top = y) { with(painter) { draw(Size(bw, blurHeight)) } }
                }
            }
            drawBlurredNumber(last - step * 2, 1020.dp.toPx() - height * 2f - scroll, 2)
            drawBlurredNumber(last - step, 1020.dp.toPx() - height - scroll, 1)
            drawCrispNumber(last, 1020.dp.toPx() - scroll)
        } else if (rolling) {
            val steps = abs(end - start)
            val dir = if (end >= start) 1 else -1
            val position = progress.value * steps
            val center = floor(position).toInt()
            for (s in (center - 1)..(center + 1)) {
                if (s in 0..steps) drawCrispNumber(start + dir * s, (s - position) * height)
            }
        } else {
            drawCrispNumber(target, with(density) { (if (animating) shake.value else 0f).dp.toPx() })
        }

        if (rolling) {
            drawRect(
                Brush.verticalGradient(0f to Color.Transparent, 0.25f to Color.Black, 0.75f to Color.Black, 1f to Color.Transparent),
                blendMode = BlendMode.DstIn,
            )
        }

        val targetLayout = textMeasurer.measure(target.toString(), numberStyle)
        translate(left = targetLayout.size.width.toFloat(), top = 6.dp.toPx()) {
            with(unitPainter) {
                draw(Size(31.dp.toPx(), 29.7.dp.toPx()), alpha = if (animating) unitAlpha.value else 1f)
            }
        }
    }
}

/**
 * Classic 6.0.3 bottom forecast card: 5-day summary <-> 5-hour forecast with 350ms
 * staggered row transitions (0 / 44 / 70ms) matching integers.xml, plus 300ms C/F roll.
 */
@Composable
private fun ClassicForecastCard(
    weather: Weather,
    isCelsius: Boolean,
    refreshVersion: Long,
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
    var showHourly by remember { mutableStateOf(false) }
    var displayedVersion by remember { mutableLongStateOf(refreshVersion) }
    LaunchedEffect(refreshVersion) {
        if (displayedVersion != refreshVersion) {
            displayedVersion = refreshVersion
        }
    }

    val transition = updateTransition(targetState = showHourly, label = "classic forecast toggle")
    val row0Progress by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 350, delayMillis = 0, easing = WeatherCubicDecelerate) },
        label = "forecast row0",
    ) { if (it) 1f else 0f }
    val row1Progress by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 350, delayMillis = 44, easing = WeatherCubicDecelerate) },
        label = "forecast row1",
    ) { if (it) 1f else 0f }
    val row2Progress by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 350, delayMillis = 70, easing = WeatherCubicDecelerate) },
        label = "forecast row2",
    ) { if (it) 1f else 0f }

    val toggleDesc = stringResource(if (showHourly) R.string.weather_view_forecast else R.string.weather_today_detail)
    val density = LocalDensity.current
    val slideDistance = with(density) { 20.dp.toPx() }

    Box(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 14.dp)) {
        if (row0Progress > 0.01f) {
            Box(
                Modifier
                    .width(34.dp)
                    .fillMaxHeight()
                    .graphicsLayer { alpha = row0Progress },
                contentAlignment = Alignment.Center,
            ) {
                WeatherDrawable(
                    R.drawable.classic_details_arrow_up,
                    stringResource(R.string.weather_view_forecast),
                    Modifier.size(16.dp, 9.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }
        Column(Modifier.fillMaxSize()) {
            // Row 1: Today/Weekdays <-> Hourly HH:mm
            Box(Modifier.fillMaxWidth().weight(1f).clipToBounds()) {
                if (row0Progress < 0.99f) {
                    DailyHeaderRow(
                        days = days,
                        locale = locale,
                        canToggle = hours.isNotEmpty(),
                        onToggle = { if (hours.isNotEmpty()) showHourly = true },
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            alpha = 1f - row0Progress
                            translationY = -slideDistance * row0Progress
                        },
                    )
                }
                if (row0Progress > 0.01f) {
                    HourlyHeaderRow(
                        hours = hours,
                        modifier = Modifier.fillMaxSize().padding(start = 34.dp).graphicsLayer {
                            alpha = row0Progress
                            translationY = slideDistance * (1f - row0Progress)
                        },
                    )
                }
            }
            // Row 2: Weather icons
            Box(Modifier.fillMaxWidth().weight(1f).clipToBounds()) {
                if (row1Progress < 0.99f) {
                    DailyIconRow(
                        days = days,
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            alpha = 1f - row1Progress
                            translationY = -slideDistance * row1Progress
                        },
                    )
                }
                if (row1Progress > 0.01f) {
                    HourlyIconRow(
                        hours = hours,
                        modifier = Modifier.fillMaxSize().padding(start = 34.dp).graphicsLayer {
                            alpha = row1Progress
                            translationY = slideDistance * (1f - row1Progress)
                        },
                    )
                }
            }
            // Row 3: Temperatures
            Box(Modifier.fillMaxWidth().weight(1f).clipToBounds()) {
                if (row2Progress < 0.99f) {
                    DailyTempRow(
                        days = days,
                        isCelsius = isCelsius,
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            alpha = 1f - row2Progress
                            translationY = -slideDistance * row2Progress
                        },
                    )
                }
                if (row2Progress > 0.01f) {
                    HourlyTempRow(
                        hours = hours,
                        isCelsius = isCelsius,
                        modifier = Modifier.fillMaxSize().padding(start = 34.dp).graphicsLayer {
                            alpha = row2Progress
                            translationY = slideDistance * (1f - row2Progress)
                        },
                    )
                }
            }
        }
        // Left touch area matching 6.0.3's hour_forecast_touch_area (placed on top for reliable hit target)
        Box(
            Modifier
                .width(64.dp)
                .fillMaxHeight()
                .testTag("classic_forecast_toggle")
                .semantics { contentDescription = toggleDesc }
                .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button) {
                    if (hours.isNotEmpty()) showHourly = !showHourly
                },
        )
    }
}

@Composable
private fun DailyHeaderRow(
    days: List<DailyForecast>,
    locale: Locale,
    canToggle: Boolean,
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
                            color = ClassicPrimaryText,
                            fontSize = weatherDpTextSize(12f),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        if (canToggle) {
                            WeatherDrawable(
                                R.drawable.classic_details_arrow_down,
                                null,
                                Modifier.padding(start = 3.dp).size(11.dp, 7.dp),
                                contentScale = ContentScale.Fit,
                            )
                        }
                    }
                } else {
                    WeatherText(
                        classicWeekday(day, locale),
                        color = ClassicMutedText,
                        fontSize = weatherDpTextSize(12f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyIconRow(days: List<DailyForecast>, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        days.forEach { day ->
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                WeatherDrawable(
                    ClassicWeatherResources.getLittleShadowIcon(day.weatherCodeAm, isNight = false),
                    Utility.getWeatherDescByCode(context, day.weatherCodeAm),
                    Modifier.size(32.dp, 42.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

@Composable
private fun DailyTempRow(
    days: List<DailyForecast>,
    isCelsius: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        days.forEach { day ->
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SmallTemperature(
                        celsius = day.lowTempC.classicDegree(),
                        fahrenheit = day.lowTempF.classicDegree(),
                        isCelsius = isCelsius,
                        color = ClassicForecastLowText,
                        size = 12f,
                    )
                    SmallTemperature(
                        celsius = day.highTempC.classicDegree(),
                        fahrenheit = day.highTempF.classicDegree(),
                        isCelsius = isCelsius,
                        color = ClassicForecastHighText,
                        size = 12f,
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlyHeaderRow(
    hours: List<WeatherHourItem>,
    modifier: Modifier = Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        hours.forEachIndexed { index, item ->
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                WeatherText(
                    item.time?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "—",
                    color = ClassicSecondaryText,
                    fontSize = weatherDpTextSize(12f),
                    maxLines = 1,
                )
                if (index < hours.lastIndex) {
                    WeatherDrawable(
                        R.drawable.classic_details_time_dot,
                        null,
                        Modifier.align(Alignment.CenterEnd).size(2.67.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlyIconRow(
    hours: List<WeatherHourItem>,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        hours.forEach { item ->
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                WeatherDrawable(
                    ClassicWeatherResources.getLittleShadowIcon(item.code, item.night),
                    Utility.getWeatherDescByCode(context, item.code),
                    Modifier.size(30.dp, 40.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

@Composable
private fun HourlyTempRow(
    hours: List<WeatherHourItem>,
    isCelsius: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        hours.forEach { item ->
            val sunLabel = when (item.code) {
                "1000" -> stringResource(R.string.weather_text_1000)
                "1001" -> stringResource(R.string.weather_text_1001)
                else -> null
            }
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                SmallTemperature(
                    celsius = sunLabel ?: item.celsius,
                    fahrenheit = sunLabel ?: item.fahrenheit,
                    isCelsius = isCelsius,
                    color = ClassicHourlyTempText,
                    size = 12f,
                )
            }
        }
    }
}

@Composable
private fun ClassicEmptyCard(
    page: WeatherPage,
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
                WeatherDrawable(
                    R.drawable.classic_loading_cycle,
                    "正在加载天气",
                    Modifier.size(32.dp).graphicsLayer { rotationZ = rotation.value },
                )
                WeatherText(
                    "正在获取天气数据",
                    Modifier.padding(start = 10.dp),
                    color = ClassicEmptyText,
                    fontSize = weatherDpTextSize(14f),
                )
            }
        } else if (page.city == null) {
            WeatherText(
                "添加城市，查看天气",
                color = ClassicPrimaryText,
                fontSize = weatherDpTextSize(14f),
                fontWeight = FontWeight.Bold,
            )
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                WeatherText(
                    "定位当前城市",
                    Modifier.clickable(onClick = onLocate).padding(vertical = 10.dp),
                    color = ClassicSecondaryText,
                )
                WeatherText(
                    "添加城市",
                    Modifier.clickable(onClick = onAddCity).padding(vertical = 10.dp),
                    color = ClassicSecondaryText,
                )
            }
        } else {
            WeatherText(
                page.error ?: stringResource(R.string.update_failed_network_unavailable1),
                color = ClassicPrimaryText,
                fontSize = weatherDpTextSize(14f),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            WeatherText(
                stringResource(R.string.update_failed_network_unavailable2),
                Modifier.clickable(onClick = onRefresh).padding(top = 8.dp),
                color = ClassicSecondaryText,
                fontSize = weatherDpTextSize(12f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ClassicCityIndicators(cities: List<SavedCity>, current: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        cities.forEachIndexed { index, city ->
            val resource = if (city.isLocationCity) {
                if (index == current) R.drawable.classic_weather_arrow_seleted else R.drawable.classic_weather_arrow_normal
            } else if (index == current) R.drawable.classic_dot_highlight else R.drawable.classic_dot_grey
            WeatherDrawable(
                resource,
                city.displayName,
                Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (city.isLocationCity) 10.dp else 7.5.dp)
                    .clickable(remember { MutableInteractionSource() }, indication = null) { onSelect(index) },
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

@Preview(widthDp = 360, heightDp = 720, showBackground = true)
@Composable
private fun ClassicWeatherContentPreview() {
    val city = SavedCity(locationKey = "101281601", locationName = "东莞", sortOrder = 0)
    val weather = Weather(
        observe = Observe(tempC = "23", tempF = "73", code = "01", aqi = "82", bodyFeelC = "22", bodyFeelF = "72", humidity = "60", wind = "1", speed = "2"),
        dailyForecast = listOf(
            DailyForecast(date = "2026-12-01", weekDay = "周二", weatherCodeAm = "01", lowTempC = 18, highTempC = 26, lowTempF = 64, highTempF = 79),
            DailyForecast(date = "2026-12-02", weekDay = "周三", weatherCodeAm = "01", lowTempC = 19, highTempC = 27, lowTempF = 66, highTempF = 81),
            DailyForecast(date = "2026-12-03", weekDay = "周四", weatherCodeAm = "01", lowTempC = 20, highTempC = 28, lowTempF = 68, highTempF = 82),
            DailyForecast(date = "2026-12-04", weekDay = "周五", weatherCodeAm = "01", lowTempC = 22, highTempC = 28, lowTempF = 72, highTempF = 82),
            DailyForecast(date = "2026-12-05", weekDay = "周六", weatherCodeAm = "01", lowTempC = 23, highTempC = 27, lowTempF = 73, highTempF = 81),
        ),
    )
    val state = WeatherUiState(citiesLoaded = true, cities = listOf(city), weathers = mapOf(city.locationKey to weather))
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
