package com.smartisan.weather.ui.startup

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.smartisan.weather.R

@Composable
fun WeatherLocationDialog(
    onCancel: () -> Unit,
    onSettings: () -> Unit,
    notice: LocationNotice = LocationNotice.SERVICES,
) {
    key(notice) {
        WeatherNoticeDialog(
            title = stringResource(notice.titleRes()),
            message = weatherNoticeText(notice.messageRes()),
            positiveText = stringResource(notice.positiveTextRes()),
            negativeText = stringResource(notice.negativeTextRes()),
            onPositive = onSettings,
            onNegative = onCancel,
            tagPrefix = "location_notice",
            titleMaxLines = 2,
        )
    }
}

enum class LocationNotice { SERVICES, PERMISSION, PRECISION, RATIONALE }

private fun LocationNotice.titleRes(): Int = when (this) {
    LocationNotice.SERVICES -> R.string.location_server_unavailable
    LocationNotice.PERMISSION, LocationNotice.RATIONALE -> R.string.weather_location_permission_title
    LocationNotice.PRECISION -> R.string.weather_location_precision_title
}

private fun LocationNotice.messageRes(): Int = when (this) {
    LocationNotice.SERVICES -> R.string.whether_open_location_server
    LocationNotice.PERMISSION, LocationNotice.RATIONALE -> R.string.weather_location_permission_message
    LocationNotice.PRECISION -> R.string.weather_location_precision_message
}

private fun LocationNotice.positiveTextRes(): Int =
    if (this == LocationNotice.RATIONALE) R.string.weather_location_allow
    else R.string.weather_request_location_permission_tips_setting

private fun LocationNotice.negativeTextRes(): Int =
    if (this == LocationNotice.PRECISION) R.string.weather_location_use_approximate
    else R.string.weather_request_location_permission_tips_cancel

@Preview(name = "定位提示 / 日间", widthDp = 360)
@Preview(name = "定位提示 / 夜间", widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WeatherLocationDialogPreview() {
    val notice = LocationNotice.PRECISION
    Box(
        Modifier
            .background(colorResource(R.color.app_page_background))
            .padding(24.dp),
    ) {
        WeatherNoticeContent(
            title = stringResource(notice.titleRes()),
            message = weatherNoticeText(notice.messageRes()),
            positiveText = stringResource(notice.positiveTextRes()),
            negativeText = stringResource(notice.negativeTextRes()),
            onPositive = {},
            onNegative = {},
            tagPrefix = "location_notice",
            titleMaxLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

