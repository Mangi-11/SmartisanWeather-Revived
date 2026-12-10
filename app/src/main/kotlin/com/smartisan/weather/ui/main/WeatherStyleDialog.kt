package com.smartisan.weather.ui.main

import android.content.res.Configuration
import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.smartisan.weather.R
import com.smartisan.weather.data.settings.WeatherSettings
import com.smartisan.weather.ui.components.WeatherDrawable
import com.smartisan.weather.ui.components.WeatherText
import com.smartisan.weather.ui.components.collectWeatherPressedAsState
import com.smartisan.weather.ui.components.rememberWeatherDrawablePainter
import com.smartisan.weather.util.enableWeatherEdgeToEdge
import com.smartisan.weather.util.setWeatherLightSystemBars
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

private val StyleDialogCornerRadius = 12.dp
private val StyleDialogShape = RoundedCornerShape(StyleDialogCornerRadius)

/** Settings gear icon from SmartisanClock-Revived placed on the right side of the home title bar. */
@Composable
internal fun WeatherSettingsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    nightTint: Color? = null,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectWeatherPressedAsState()
    val description = stringResource(R.string.weather_settings)
    val painter = rememberWeatherDrawablePainter(
        resId = R.drawable.standard_icon_settings_selector,
        enabled = true,
        pressed = pressed,
    )
    Box(
        modifier
            .size(36.dp)
            .testTag("weather_settings_button")
            .semantics { contentDescription = description }
            .clickable(interactions, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painter,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Inside,
            colorFilter = nightTint?.let { ColorFilter.tint(it) },
        )
    }
}

/**
 * Smartisan modal dialog for switching between Classic (6.0.3) and Modern (8.1.3) home UI.
 *
 * Uses a transparent edge-to-edge dialog window with pure Compose enter/exit animations
 * (300ms Decelerate scale 0.92..1.0 + alpha, 220ms exit, synchronized full-screen 50% dim scrim)
 * so there is never a NinePatch resize flash or window-animation jitter.
 */
@Composable
internal fun WeatherStyleDialog(
    currentStyle: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var pendingStyle by remember(currentStyle) { mutableIntStateOf(currentStyle) }
    var closing by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(300, easing = WeatherDecelerate))
    }

    fun closeWithAnimation(after: () -> Unit) {
        if (closing) return
        closing = true
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            progress.animateTo(0f, tween(220, easing = WeatherDecelerate))
            after()
        }
    }

    val hostContext = LocalContext.current
    val hostConfiguration = LocalConfiguration.current
    val hostResources = LocalResources.current
    val nightMode = (hostConfiguration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES

    Dialog(
        onDismissRequest = { closeWithAnimation(onDismiss) },
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        CompositionLocalProvider(
            LocalContext provides hostContext,
            LocalConfiguration provides hostConfiguration,
            LocalResources provides hostResources,
        ) {
            SideEffect {
                window?.apply {
                    setBackgroundDrawableResource(android.R.color.transparent)
                    clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                    addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
                    setLayout(
                        WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT,
                    )
                    enableWeatherEdgeToEdge(hostContext)
                    setWeatherLightSystemBars(!nightMode)
                    setWindowAnimations(0)
                    setDimAmount(0f)
                }
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f * progress.value))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = !closing,
                        ) {
                            closeWithAnimation(onDismiss)
                        },
                )
                WeatherStyleDialogContent(
                    selectedStyle = pendingStyle,
                    onSelectStyle = { if (!closing) pendingStyle = it },
                    onCancel = { closeWithAnimation(onDismiss) },
                    onConfirm = { closeWithAnimation { onConfirm(pendingStyle) } },
                    enabled = !closing,
                    modalProgress = progress.value,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 26.dp, vertical = 24.dp)
                        .widthIn(max = 312.dp)
                        .fillMaxWidth()
                        .clickable(remember { MutableInteractionSource() }, indication = null) {},
                )
            }
        }
    }
}

@Composable
private fun WeatherStyleDialogContent(
    selectedStyle: Int,
    onSelectStyle: (Int) -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    modalProgress: Float = 1f,
) {
    val title = stringResource(R.string.weather_style_dialog_title)
    val nightMode = (LocalConfiguration.current.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val raisedColor = if (nightMode) {
        colorResource(R.color.app_surface_raised_color)
    } else {
        Color(0xFFF6F6F6)
    }
    val surfaceColor = colorResource(R.color.app_surface_color)
    val pressedColor = colorResource(R.color.app_surface_pressed_color)
    val seamDividerColor = if (nightMode) {
        Color(0xFF26292E)
    } else {
        colorResource(R.color.app_divider_color)
    }
    val rowDividerColor = colorResource(R.color.app_divider_color)
    val outlineColor = colorResource(R.color.app_card_outline_color)
    val titleColor = if (nightMode) {
        colorResource(R.color.app_primary_text_color)
    } else {
        colorResource(R.color.app_secondary_text_color)
    }
    val rowTextColor = if (nightMode) {
        colorResource(R.color.app_primary_text_color)
    } else {
        Color(0xFF5C5C5C)
    }
    val cancelNormal = colorResource(R.color.app_secondary_text_color)
    val cancelPressed = colorResource(R.color.app_primary_text_color)
    val confirmNormal = colorResource(R.color.app_link_color)
    val confirmPressed = if (nightMode) {
        colorResource(R.color.app_link_pressed_color)
    } else {
        Color(0xFF3D70EF)
    }

    Column(
        modifier
            .graphicsLayer {
                val scale = 0.92f + 0.08f * modalProgress
                scaleX = scale
                scaleY = scale
                alpha = modalProgress
                shadowElevation = (if (nightMode) 22.dp else 14.dp).toPx()
                shape = StyleDialogShape
                clip = false
                ambientShadowColor = Color.Black.copy(alpha = if (nightMode) 0.55f else 0.20f)
                spotShadowColor = Color.Black.copy(alpha = if (nightMode) 0.68f else 0.25f)
            }
            .clip(StyleDialogShape)
            .background(surfaceColor)
            .drawStyleDialogRim(nightMode = nightMode, outlineColor = outlineColor)
            .semantics { paneTitle = title }
            .testTag("weather_style_dialog"),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(raisedColor)
                .height(48.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            WeatherText(
                text = title,
                modifier = Modifier.semantics { heading() },
                color = titleColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(seamDividerColor))
        Column(
            Modifier
                .fillMaxWidth()
                .background(surfaceColor),
        ) {
            StyleOptionRow(
                label = stringResource(R.string.weather_style_classic),
                selected = selectedStyle == WeatherSettings.STYLE_CLASSIC,
                enabled = enabled,
                textColor = rowTextColor,
                pressedBg = pressedColor,
                nightMode = nightMode,
                onClick = { onSelectStyle(WeatherSettings.STYLE_CLASSIC) },
                modifier = Modifier.testTag("weather_style_option_classic"),
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(0.67.dp)
                    .background(rowDividerColor),
            )
            StyleOptionRow(
                label = stringResource(R.string.weather_style_modern),
                selected = selectedStyle == WeatherSettings.STYLE_MODERN,
                enabled = enabled,
                textColor = rowTextColor,
                pressedBg = pressedColor,
                nightMode = nightMode,
                onClick = { onSelectStyle(WeatherSettings.STYLE_MODERN) },
                modifier = Modifier.testTag("weather_style_option_modern"),
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(seamDividerColor))
        Row(Modifier.fillMaxWidth().height(48.dp).background(raisedColor)) {
            StyleDialogFooterButton(
                text = stringResource(R.string.cancel),
                onClick = onCancel,
                enabled = enabled,
                pressedBg = pressedColor,
                normalTextColor = cancelNormal,
                pressedTextColor = cancelPressed,
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("weather_style_cancel"),
            )
            Box(Modifier.width(1.dp).fillMaxHeight().background(seamDividerColor))
            StyleDialogFooterButton(
                text = stringResource(R.string.weather_style_confirm),
                onClick = onConfirm,
                enabled = enabled,
                pressedBg = pressedColor,
                normalTextColor = confirmNormal,
                pressedTextColor = confirmPressed,
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("weather_style_confirm"),
            )
        }
    }
}

private fun Modifier.drawStyleDialogRim(
    nightMode: Boolean,
    outlineColor: Color,
): Modifier = drawWithContent {
    drawContent()
    val strokePx = 1.dp.toPx()
    val outerHalf = strokePx * 0.5f
    val outerRadius = (StyleDialogCornerRadius.toPx() - outerHalf).coerceAtLeast(0f)

    // Machined top inner rim highlight just inside the 1.dp outer border.
    val innerInset = strokePx * 1.5f
    val innerRadius = (StyleDialogCornerRadius.toPx() - innerInset).coerceAtLeast(0f)
    val rimFadeEnd = 16.dp.toPx().coerceAtMost(size.height)
    val topRimColor = if (nightMode) Color(0x14FFFFFF) else Color(0x80FFFFFF)
    if (size.width > innerInset * 2f && size.height > innerInset * 2f) {
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(topRimColor, Color.Transparent),
                startY = strokePx,
                endY = rimFadeEnd,
            ),
            topLeft = Offset(innerInset, innerInset),
            size = Size(size.width - innerInset * 2f, size.height - innerInset * 2f),
            cornerRadius = CornerRadius(innerRadius, innerRadius),
            style = Stroke(width = strokePx),
        )
    }

    if (size.width > strokePx && size.height > strokePx) {
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(outerHalf, outerHalf),
            size = Size(size.width - strokePx, size.height - strokePx),
            cornerRadius = CornerRadius(outerRadius, outerRadius),
            style = Stroke(width = strokePx),
        )
    }
}

@Composable
private fun StyleOptionRow(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    textColor: Color,
    pressedBg: Color,
    nightMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectWeatherPressedAsState()
    Row(
        modifier
            .fillMaxWidth()
            .height(54.dp)
            .background(if (enabled && pressed) pressedBg else Color.Transparent)
            .semantics { this.selected = selected }
            .clickable(interactions, indication = null, enabled = enabled, role = Role.RadioButton) {
                if (!selected) haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
                onClick()
            }
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WeatherText(
            text = label,
            modifier = Modifier.weight(1f),
            color = textColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (nightMode) {
            DarkSmartisanStyleRadio(
                selected = selected,
                pressed = pressed,
                modifier = Modifier.size(32.dp),
            )
        } else {
            WeatherDrawable(
                resId = R.drawable.weather_style_selector,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                enabled = enabled,
                pressed = pressed,
                checked = selected,
                contentScale = ContentScale.Fit,
            )
        }
    }
}

/**
 * Precision dark-mode counterpart of [R.drawable.weather_style_selector] (96x96 @ xxhdpi -> 32dp).
 *
 * The light-mode PNG uses an 8%-alpha dark outer socket that disappears on `#34373C` and a 210-alpha
 * white center dome that makes unselected rows look lit. This Canvas matches the exact 21.33dp outer
 * recessed socket + 8.67dp/10dp center stud geometry with dark-charcoal depth and Smartisan `#FF7839`
 * lit indicator jewel.
 */
@Composable
private fun DarkSmartisanStyleRadio(
    selected: Boolean,
    pressed: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val scale = size.minDimension / 32.dp.toPx()
        val socketRadius = 10.67.dp.toPx() * scale
        val strokePx = 1.dp.toPx() * scale

        // Subtle lower outer rim catchlight from top-down lighting on the recessed well.
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0x22FFFFFF)),
                startY = center.y,
                endY = center.y + socketRadius + strokePx,
            ),
            radius = socketRadius,
            center = Offset(center.x, center.y + 0.65.dp.toPx() * scale),
            style = Stroke(width = strokePx),
        )

        // Sunken circular socket well (empty dark pit when unselected, glowing orange jewel when selected).
        val wellTop = if (pressed) Color(0xFF1F2226) else Color(0xFF23262B)
        val wellBottom = if (pressed) Color(0xFF262A2F) else Color(0xFF2B2F35)
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(wellTop, wellBottom),
                startY = center.y - socketRadius,
                endY = center.y + socketRadius,
            ),
            radius = socketRadius,
            center = center,
        )

        // Crisp machined metallic ring around the recessed socket for high legibility on #34373C.
        val ringTop = if (selected) Color(0xFF4F555F) else Color(0xFF565C67)
        val ringBottom = if (selected) Color(0xFF666D79) else Color(0xFF6C7380)
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(ringTop, ringBottom),
                startY = center.y - socketRadius,
                endY = center.y + socketRadius,
            ),
            radius = (socketRadius - strokePx * 0.6f).coerceAtLeast(1f),
            center = center,
            style = Stroke(width = 1.25.dp.toPx() * scale),
        )

        if (selected) {
            val jewelRadius = 5.2.dp.toPx() * scale
            // Soft key drop shadow under the lit indicator jewel.
            drawCircle(
                color = Color(0x7A000000),
                radius = jewelRadius + 0.35.dp.toPx() * scale,
                center = Offset(center.x, center.y + 0.9.dp.toPx() * scale),
            )
            val topColor = if (pressed) Color(0xFFFFAE85) else Color(0xFFFF9B6A)
            val midColor = if (pressed) Color(0xFFFF884F) else Color(0xFFFF7839)
            val bottomColor = if (pressed) Color(0xFFED6526) else Color(0xFFE05719)
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(topColor, midColor, bottomColor),
                    startY = center.y - jewelRadius,
                    endY = center.y + jewelRadius,
                ),
                radius = jewelRadius,
                center = center,
            )
            // Upper specular sheen and crisp jewel rim.
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x42FFFFFF), Color.Transparent),
                    startY = center.y - jewelRadius + 0.6.dp.toPx() * scale,
                    endY = center.y,
                ),
                radius = jewelRadius * 0.62f,
                center = Offset(center.x, center.y - jewelRadius * 0.24f),
            )
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x59FFFFFF), Color(0x4D7A2400)),
                    startY = center.y - jewelRadius,
                    endY = center.y + jewelRadius,
                ),
                radius = (jewelRadius - 0.35.dp.toPx() * scale).coerceAtLeast(1f),
                center = center,
                style = Stroke(width = 0.75.dp.toPx() * scale),
            )
        }
    }
}

@Composable
private fun StyleDialogFooterButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    pressedBg: Color,
    normalTextColor: Color,
    pressedTextColor: Color,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectWeatherPressedAsState()
    Box(
        modifier
            .background(if (enabled && pressed) pressedBg else Color.Transparent)
            .clickable(interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        WeatherText(
            text = text,
            color = if (enabled && pressed) pressedTextColor else normalTextColor,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Preview(name = "界面样式 / 日间", widthDp = 360)
@Preview(name = "界面样式 / 夜间", widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WeatherStyleDialogPreview() {
    Box(
        Modifier
            .background(colorResource(R.color.app_page_background))
            .padding(26.dp),
    ) {
        WeatherStyleDialogContent(
            selectedStyle = WeatherSettings.STYLE_CLASSIC,
            onSelectStyle = {},
            onCancel = {},
            onConfirm = {},
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

