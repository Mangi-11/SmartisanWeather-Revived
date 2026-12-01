package com.smartisan.weather.ui.main

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.smartisan.weather.util.ThemeUtils
import com.smartisan.weather.util.enableWeatherEdgeToEdge
import kotlinx.coroutines.launch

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
 * Smartisan Clock modal dialog for switching between Classic (6.0.3) and Modern (8.1.3) home UI.
 *
 * Uses a transparent edge-to-edge dialog window with pure Compose enter/exit animations
 * (matching smartisan_modal_enter/exit: 300ms Decelerate scale 0.9..1.0 + alpha) so there
 * is never a NinePatch resize or window-animation jitter on open.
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
        scope.launch {
            progress.animateTo(0f, tween(220, easing = WeatherDecelerate))
            after()
        }
    }

    Dialog(
        onDismissRequest = { closeWithAnimation(onDismiss) },
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val context = LocalContext.current
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            window?.apply {
                enableWeatherEdgeToEdge(context)
                setWindowAnimations(0)
                setDimAmount(0f)
            }
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f * progress.value))
                    .clickable(remember { MutableInteractionSource() }, indication = null) {
                        closeWithAnimation(onDismiss)
                    },
            )
            WeatherStyleDialogContent(
                selectedStyle = pendingStyle,
                onSelectStyle = { if (!closing) pendingStyle = it },
                onCancel = { closeWithAnimation(onDismiss) },
                onConfirm = { closeWithAnimation { onConfirm(pendingStyle) } },
                modifier = Modifier
                    .width(308.dp)
                    .clickable(remember { MutableInteractionSource() }, indication = null) {}
                    .graphicsLayer {
                        val scale = 0.9f + 0.1f * progress.value
                        scaleX = scale
                        scaleY = scale
                        alpha = progress.value
                    },
            )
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
) {
    val title = stringResource(R.string.weather_style_dialog_title)
    val nightMode = ThemeUtils.isNightMode(LocalContext.current)
    val shellColor = if (nightMode) colorResource(R.color.app_surface_raised_color) else Color(0xFFF6F6F6)
    val contentColor = if (nightMode) colorResource(R.color.app_surface_color) else Color(0xFFFFFFFF)
    val borderColor = if (nightMode) colorResource(R.color.app_divider_color) else Color(0xFFE8E8E8)
    val titleColor = if (nightMode) colorResource(R.color.app_secondary_text_color) else Color(0x99000000)
    val rowTextColor = if (nightMode) colorResource(R.color.app_primary_text_color) else Color(0xFF5C5C5C)
    val rowDividerColor = if (nightMode) colorResource(R.color.app_row_divider_color) else Color(0x10000000)
    val cancelColor = if (nightMode) colorResource(R.color.app_tertiary_text_color) else Color(0xFF898989)
    val confirmNormal = if (nightMode) colorResource(R.color.app_link_color) else Color(0xFF5C89F2)
    val confirmPressed = if (nightMode) colorResource(R.color.app_link_pressed_color) else Color(0xFF3D70EF)
    val shape = RoundedCornerShape(10.dp)

    Column(
        modifier
            .clip(shape)
            .background(shellColor, shape)
            .border(0.5.dp, borderColor, shape)
            .semantics { paneTitle = title }
            .testTag("weather_style_dialog"),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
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
        Column(
            Modifier
                .fillMaxWidth()
                .background(contentColor),
        ) {
            Box(Modifier.fillMaxWidth().height(0.67.dp).background(borderColor))
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                StyleOptionRow(
                    label = stringResource(R.string.weather_style_classic),
                    selected = selectedStyle == WeatherSettings.STYLE_CLASSIC,
                    textColor = rowTextColor,
                    nightMode = nightMode,
                    onClick = { onSelectStyle(WeatherSettings.STYLE_CLASSIC) },
                    modifier = Modifier.testTag("weather_style_option_classic"),
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .height(0.5.dp)
                        .background(rowDividerColor),
                )
                StyleOptionRow(
                    label = stringResource(R.string.weather_style_modern),
                    selected = selectedStyle == WeatherSettings.STYLE_MODERN,
                    textColor = rowTextColor,
                    nightMode = nightMode,
                    onClick = { onSelectStyle(WeatherSettings.STYLE_MODERN) },
                    modifier = Modifier.testTag("weather_style_option_modern"),
                )
            }
            Box(Modifier.fillMaxWidth().height(0.67.dp).background(borderColor))
        }
        Row(Modifier.fillMaxWidth().height(48.dp)) {
            StyleDialogFooterButton(
                text = stringResource(R.string.cancel),
                onClick = onCancel,
                normalTextColor = cancelColor,
                pressedTextColor = cancelColor,
                nightMode = nightMode,
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("weather_style_cancel"),
            )
            Box(Modifier.width(0.5.dp).fillMaxHeight().background(borderColor))
            StyleDialogFooterButton(
                text = stringResource(R.string.weather_style_confirm),
                onClick = onConfirm,
                normalTextColor = confirmNormal,
                pressedTextColor = confirmPressed,
                nightMode = nightMode,
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("weather_style_confirm"),
            )
        }
    }
}

@Composable
private fun StyleOptionRow(
    label: String,
    selected: Boolean,
    textColor: Color,
    nightMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectWeatherPressedAsState()
    val pressedBg = if (nightMode) Color(0x14FFFFFF) else Color(0x0A000000)
    Row(
        modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(if (pressed) pressedBg else Color.Transparent)
            .semantics { this.selected = selected }
            .clickable(interactions, indication = null, role = Role.RadioButton) {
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
        WeatherDrawable(
            resId = R.drawable.weather_style_selector,
            contentDescription = null,
            modifier = Modifier.size(32.dp),
            enabled = true,
            pressed = pressed,
            checked = selected,
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
private fun StyleDialogFooterButton(
    text: String,
    onClick: () -> Unit,
    normalTextColor: Color,
    pressedTextColor: Color,
    nightMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectWeatherPressedAsState()
    val pressedBg = if (nightMode) Color(0x14FFFFFF) else Color(0x0A000000)
    Box(
        modifier
            .background(if (pressed) pressedBg else Color.Transparent)
            .clickable(interactions, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        WeatherText(
            text = text,
            color = if (pressed) pressedTextColor else normalTextColor,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Preview(name = "界面样式 / 日间", widthDp = 340)
@Preview(name = "界面样式 / 夜间", widthDp = 340, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WeatherStyleDialogPreview() {
    Box(Modifier.padding(16.dp)) {
        WeatherStyleDialogContent(
            selectedStyle = WeatherSettings.STYLE_CLASSIC,
            onSelectStyle = {},
            onCancel = {},
            onConfirm = {},
            modifier = Modifier.width(308.dp),
        )
    }
}
