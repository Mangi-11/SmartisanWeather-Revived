package com.smartisan.weather.data.settings

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.smartisan.weather.appwidget.WeatherWidgetUpdateNotifier
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.weatherDataStore by preferencesDataStore(name = "weather_settings")

/**
 * 应用级设置仓库。
 *
 * DataStore 是唯一持久化来源；[tempUnit] 同时提供同步可读的内存快照，供原版 View
 * 在绘制和动画期间读取，避免再维护一份 SharedPreferences 状态。
 */
class WeatherSettings private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val preferences = appContext.weatherDataStore.data.catch { error ->
        if (error is IOException) {
            emit(emptyPreferences())
        } else {
            throw error
        }
    }

    val tempUnit: StateFlow<Int> = preferences
        .map { it[KEY_TEMP_UNIT] ?: UNIT_CELSIUS }
        .stateIn(scope, SharingStarted.Eagerly, UNIT_CELSIUS)

    val homeStyle: StateFlow<Int> = preferences
        .map { style ->
            val saved = style[KEY_HOME_STYLE] ?: STYLE_MODERN
            if (saved == STYLE_CLASSIC) STYLE_CLASSIC else STYLE_MODERN
        }
        .stateIn(scope, SharingStarted.Eagerly, STYLE_MODERN)

    val isCelsius: Flow<Boolean> = tempUnit.map { it == UNIT_CELSIUS }

    val startupNoticeAccepted: Flow<Boolean> = preferences
        .map { it[KEY_STARTUP_NOTICE_ACCEPTED] ?: false }

    suspend fun setTempUnit(unit: Int) {
        require(unit == UNIT_CELSIUS || unit == UNIT_FAHRENHEIT)
        appContext.weatherDataStore.edit { it[KEY_TEMP_UNIT] = unit }
        WeatherWidgetUpdateNotifier.notifyDataChanged(appContext)
    }

    suspend fun setHomeStyle(style: Int) {
        require(style == STYLE_MODERN || style == STYLE_CLASSIC)
        appContext.weatherDataStore.edit { it[KEY_HOME_STYLE] = style }
    }

    fun setTempUnitAsync(unit: Int) {
        scope.launch { setTempUnit(unit) }
    }

    suspend fun setStartupNoticeAccepted(accepted: Boolean) {
        appContext.weatherDataStore.edit { it[KEY_STARTUP_NOTICE_ACCEPTED] = accepted }
        WeatherWidgetUpdateNotifier.notifyDataChanged(
            context = appContext,
            requestRefresh = accepted,
        )
    }

    /** 直接读取持久化温度单位，避免后台任务拿到 [tempUnit] 的初始占位值。 */
    suspend fun readTempUnit(): Int =
        preferences.first()[KEY_TEMP_UNIT] ?: UNIT_CELSIUS

    /** 一次读取一组小组件的固定城市选择；缺失项表示自动选择。 */
    suspend fun readWidgetCitySelections(appWidgetIds: IntArray): Map<Int, String> {
        if (appWidgetIds.isEmpty()) return emptyMap()
        val snapshot = preferences.first()
        return appWidgetIds.asSequence().mapNotNull { appWidgetId ->
            snapshot[widgetCityKey(appWidgetId)]?.let { appWidgetId to it }
        }.toMap()
    }

    suspend fun setWidgetCitySelection(appWidgetId: Int, cityKey: String) {
        require(appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID)
        appContext.weatherDataStore.edit { preferences ->
            preferences[widgetCityKey(appWidgetId)] = cityKey
        }
    }

    suspend fun removeWidgetCitySelections(appWidgetIds: IntArray) {
        if (appWidgetIds.isEmpty()) return
        appContext.weatherDataStore.edit { preferences ->
            appWidgetIds.forEach { appWidgetId ->
                preferences.remove(widgetCityKey(appWidgetId))
            }
        }
    }

    suspend fun remapWidgetCitySelections(oldIds: IntArray, newIds: IntArray) {
        if (oldIds.isEmpty() || oldIds.size != newIds.size) return
        appContext.weatherDataStore.edit { preferences ->
            oldIds.indices.forEach { index ->
                val oldKey = widgetCityKey(oldIds[index])
                val newKey = widgetCityKey(newIds[index])
                preferences[oldKey]?.let { selection -> preferences[newKey] = selection }
                preferences.remove(oldKey)
            }
        }
    }

    companion object {
        val KEY_TEMP_UNIT = intPreferencesKey("temp_unit")
        val KEY_HOME_STYLE = intPreferencesKey("home_style")
        // Keep the persisted key stable so existing development installs are not prompted again.
        private val KEY_STARTUP_NOTICE_ACCEPTED = booleanPreferencesKey("privacy_accepted")
        const val UNIT_CELSIUS = 1
        const val UNIT_FAHRENHEIT = 2
        const val STYLE_MODERN = 0
        const val STYLE_CLASSIC = 1
        private const val WIDGET_CITY_KEY_PREFIX = "weather_widget_city_"

        @Volatile
        private var instance: WeatherSettings? = null

        fun getInstance(context: Context): WeatherSettings =
            instance ?: synchronized(this) {
                instance ?: WeatherSettings(context).also { instance = it }
            }

        private fun widgetCityKey(appWidgetId: Int) =
            stringPreferencesKey("$WIDGET_CITY_KEY_PREFIX$appWidgetId")
    }
}
