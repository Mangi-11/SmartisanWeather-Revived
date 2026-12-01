package com.smartisan.weather.util

import android.content.Context
import android.os.Build
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.core.graphics.Insets
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

/** Applies the app-wide edge-to-edge policy to an Activity window. */
fun ComponentActivity.enableWeatherEdgeToEdge() {
    window.enableWeatherEdgeToEdge(this)
}

/**
 * Makes any app-owned window draw behind both system bars.
 *
 * Background surfaces are responsible for filling the system-bar areas, while
 * interactive content applies [WindowInsetsCompat] separately.
 */
fun Window.enableWeatherEdgeToEdge(context: Context) {
    WindowCompat.enableEdgeToEdge(this)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        isNavigationBarContrastEnforced = false
    }
    setWeatherLightSystemBars(!ThemeUtils.isNightMode(context))
}

fun Window.setWeatherLightSystemBars(lightBars: Boolean) {
    WindowCompat.getInsetsController(this, decorView).apply {
        isAppearanceLightStatusBars = lightBars
        isAppearanceLightNavigationBars = lightBars
    }
}

/** Insets that keep interactive content clear of system bars and display cutouts. */
fun WindowInsetsCompat.safeDrawingInsets(): Insets = getInsets(
    WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
)
