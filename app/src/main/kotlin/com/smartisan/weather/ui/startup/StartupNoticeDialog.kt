package com.smartisan.weather.ui.startup

import android.content.res.Configuration
import android.graphics.Paint
import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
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
import com.smartisan.weather.ui.components.WeatherText
import com.smartisan.weather.ui.components.collectWeatherPressedAsState
import com.smartisan.weather.util.enableWeatherEdgeToEdge
import com.smartisan.weather.util.setWeatherLightSystemBars
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

private val NoticeDialogCornerRadius = 12.dp
private val NoticeDialogShape = RoundedCornerShape(NoticeDialogCornerRadius)
private val NoticeDecelerate = Easing { 1f - (1f - it) * (1f - it) }

/** 首次使用说明；是否已同意和天气网络的启动时机均由主页面持有。 */
@Composable
fun StartupNoticeDialog(onContinue: () -> Unit, onExit: () -> Unit) {
    WeatherNoticeDialog(
        title = stringResource(R.string.weather_startup_notice_title),
        message = weatherNoticeText(R.string.weather_startup_notice_message),
        positiveText = stringResource(R.string.weather_startup_notice_continue),
        negativeText = stringResource(R.string.weather_startup_notice_exit),
        onPositive = onContinue,
        onNegative = onExit,
        tagPrefix = "startup_notice",
    )
}

@Composable
internal fun WeatherNoticeDialog(
    title: String,
    message: AnnotatedString,
    positiveText: String,
    negativeText: String,
    onPositive: () -> Unit,
    onNegative: () -> Unit,
    tagPrefix: String,
    titleMaxLines: Int = 1,
) {
    var decisionSubmitted by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(300, easing = NoticeDecelerate))
    }

    fun submitDecision(action: () -> Unit) {
        if (decisionSubmitted) return
        decisionSubmitted = true
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            progress.animateTo(0f, tween(220, easing = NoticeDecelerate))
            action()
        }
    }

    val hostContext = LocalContext.current
    val hostConfiguration = LocalConfiguration.current
    val hostResources = LocalResources.current
    val nightMode = (hostConfiguration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES

    Dialog(
        onDismissRequest = { submitDecision(onNegative) },
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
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
                    setDimAmount(0f)
                    setWindowAnimations(0)
                }
            }
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f * progress.value)),
                )
                WeatherNoticeContent(
                    title = title,
                    message = message,
                    positiveText = positiveText,
                    negativeText = negativeText,
                    onPositive = { submitDecision(onPositive) },
                    onNegative = { submitDecision(onNegative) },
                    tagPrefix = tagPrefix,
                    titleMaxLines = titleMaxLines,
                    enabled = !decisionSubmitted,
                    modalProgress = progress.value,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 26.dp, vertical = 28.dp)
                        .widthIn(max = 336.dp)
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun WeatherNoticeContent(
    title: String,
    message: AnnotatedString,
    positiveText: String,
    negativeText: String,
    onPositive: () -> Unit,
    onNegative: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier,
    titleMaxLines: Int = 1,
    enabled: Boolean = true,
    modalProgress: Float = 1f,
) {
    val nightMode = (LocalConfiguration.current.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val surfaceColor = colorResource(R.color.app_surface_color)
    val raisedColor = if (nightMode) {
        colorResource(R.color.app_surface_raised_color)
    } else {
        Color(0xFFF6F6F6)
    }
    val pressedColor = colorResource(R.color.app_surface_pressed_color)
    val seamDividerColor = if (nightMode) {
        Color(0xFF26292E)
    } else {
        colorResource(R.color.app_divider_color)
    }
    val outlineColor = colorResource(R.color.app_card_outline_color)
    val titleColor = if (nightMode) {
        colorResource(R.color.app_primary_text_color)
    } else {
        colorResource(R.color.app_secondary_text_color)
    }
    val bodyTextColor = colorResource(R.color.app_secondary_text_color)

    val negativeNormalColor = colorResource(R.color.app_secondary_text_color)
    val negativePressedColor = colorResource(R.color.app_primary_text_color)
    val negativeDisabledColor = if (nightMode) {
        colorResource(R.color.bright_foreground_disabled_smartisanos_light)
    } else {
        colorResource(R.color.app_tertiary_text_color)
    }

    val positiveNormalColor = colorResource(R.color.app_link_color)
    val positivePressedColor = if (nightMode) {
        colorResource(R.color.app_link_pressed_color)
    } else {
        Color(0xFF3D70EF)
    }
    val positiveDisabledColor = colorResource(R.color.app_link_disabled_color)

    Column(
        modifier
            .graphicsLayer {
                val scale = 0.92f + 0.08f * modalProgress
                scaleX = scale
                scaleY = scale
                alpha = modalProgress
                shadowElevation = (if (nightMode) 22.dp else 14.dp).toPx()
                shape = NoticeDialogShape
                clip = false
                ambientShadowColor = Color.Black.copy(alpha = if (nightMode) 0.55f else 0.20f)
                spotShadowColor = Color.Black.copy(alpha = if (nightMode) 0.68f else 0.25f)
            }
            .clip(NoticeDialogShape)
            .background(surfaceColor)
            .drawNoticeDialogRim(nightMode = nightMode, outlineColor = outlineColor)
            .semantics { paneTitle = title }
            .testTag(tagPrefix),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(raisedColor)
                .heightIn(min = 48.dp)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            WeatherText(
                text = title,
                modifier = Modifier.semantics { heading() },
                color = titleColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = titleMaxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(seamDividerColor))
        val density = LocalDensity.current
        val lineHeight = remember(density) {
            with(density) {
                (Paint().apply { textSize = 13.sp.toPx() }.fontSpacing * 1.1f).toSp()
            }
        }
        Box(
            Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .background(surfaceColor)
                .verticalScroll(rememberScrollState())
                .heightIn(min = 96.dp)
                .padding(start = 20.dp, end = 18.dp, top = 18.dp, bottom = 18.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicText(
                text = message,
                style = TextStyle(
                    color = bodyTextColor,
                    fontSize = 13.sp,
                    lineHeight = lineHeight,
                    platformStyle = PlatformTextStyle(includeFontPadding = true),
                ),
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(seamDividerColor))
        Row(Modifier.fillMaxWidth().height(48.dp).background(raisedColor)) {
            StartupNoticeButton(
                text = negativeText,
                onClick = onNegative,
                enabled = enabled,
                pressedBackground = pressedColor,
                normalTextColor = negativeNormalColor,
                pressedTextColor = negativePressedColor,
                disabledTextColor = negativeDisabledColor,
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("${tagPrefix}_negative"),
            )
            Box(Modifier.width(1.dp).fillMaxHeight().background(seamDividerColor))
            StartupNoticeButton(
                text = positiveText,
                onClick = onPositive,
                enabled = enabled,
                pressedBackground = pressedColor,
                normalTextColor = positiveNormalColor,
                pressedTextColor = positivePressedColor,
                disabledTextColor = positiveDisabledColor,
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("${tagPrefix}_positive"),
            )
        }
    }
}

private fun Modifier.drawNoticeDialogRim(
    nightMode: Boolean,
    outlineColor: Color,
): Modifier = drawWithContent {
    drawContent()
    val strokePx = 1.dp.toPx()
    val outerHalf = strokePx * 0.5f
    val outerRadius = (NoticeDialogCornerRadius.toPx() - outerHalf).coerceAtLeast(0f)

    // Machined top inner rim highlight just inside the 1.dp outer border.
    val innerInset = strokePx * 1.5f
    val innerRadius = (NoticeDialogCornerRadius.toPx() - innerInset).coerceAtLeast(0f)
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
private fun StartupNoticeButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    pressedBackground: Color,
    normalTextColor: Color,
    pressedTextColor: Color,
    disabledTextColor: Color,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectWeatherPressedAsState()
    val textColor = when {
        !enabled -> disabledTextColor
        pressed -> pressedTextColor
        else -> normalTextColor
    }
    Box(
        modifier
            .background(if (enabled && pressed) pressedBackground else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        WeatherText(
            text = text,
            color = textColor,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(name = "首次使用 / 日间", widthDp = 360)
@Preview(name = "首次使用 / 夜间", widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StartupNoticePreview() {
    Box(
        Modifier
            .background(colorResource(R.color.app_page_background))
            .padding(24.dp),
    ) {
        WeatherNoticeContent(
            title = stringResource(R.string.weather_startup_notice_title),
            message = weatherNoticeText(R.string.weather_startup_notice_message),
            positiveText = stringResource(R.string.weather_startup_notice_continue),
            negativeText = stringResource(R.string.weather_startup_notice_exit),
            onPositive = {},
            onNegative = {},
            tagPrefix = "startup_notice",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

