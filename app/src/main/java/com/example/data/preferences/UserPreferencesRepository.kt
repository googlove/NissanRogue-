package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.obd.ConnectionType
import com.example.obd.NissanRogueGeneration
import com.example.obd.VehicleProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val liquidGlassEnabled: Boolean = true,
    val preferredConnection: ConnectionType = ConnectionType.WIFI,
    val wifiHost: String = "192.168.0.10",
    val wifiPort: Int = 35000,
    val vehicleProfile: VehicleProfile = VehicleProfile()
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "roguediag_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LIQUID_GLASS = booleanPreferencesKey("liquid_glass_enabled")
        val PREFERRED_CONN = stringPreferencesKey("preferred_connection")
        val WIFI_HOST = stringPreferencesKey("wifi_host")
        val WIFI_PORT = intPreferencesKey("wifi_port")
        val VEHICLE_GEN = stringPreferencesKey("vehicle_generation")
        val VEHICLE_YEAR = stringPreferencesKey("vehicle_year")
        val VEHICLE_VIN = stringPreferencesKey("vehicle_vin")
        val VEHICLE_MILEAGE = stringPreferencesKey("vehicle_mileage")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]
            ?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
            ?: ThemeMode.DARK
        val conn = prefs[Keys.PREFERRED_CONN]
            ?.let { name -> ConnectionType.entries.firstOrNull { it.name == name } }
            ?: ConnectionType.WIFI
        val gen = prefs[Keys.VEHICLE_GEN]
            ?.let { code -> NissanRogueGeneration.entries.firstOrNull { it.code == code } }
            ?: NissanRogueGeneration.T32

        UserPreferences(
            themeMode = theme,
            liquidGlassEnabled = prefs[Keys.LIQUID_GLASS] ?: true,
            preferredConnection = conn,
            wifiHost = prefs[Keys.WIFI_HOST] ?: "192.168.0.10",
            wifiPort = prefs[Keys.WIFI_PORT] ?: 35000,
            vehicleProfile = VehicleProfile(
                generation = gen,
                year = prefs[Keys.VEHICLE_YEAR] ?: "2018",
                vin = prefs[Keys.VEHICLE_VIN] ?: "",
                mileageKm = prefs[Keys.VEHICLE_MILEAGE] ?: ""
            )
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLiquidGlassEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LIQUID_GLASS] = enabled }
    }

    suspend fun setPreferredConnection(type: ConnectionType) {
        context.dataStore.edit { it[Keys.PREFERRED_CONN] = type.name }
    }

    suspend fun setWifiConfig(host: String, port: Int) {
        context.dataStore.edit {
            it[Keys.WIFI_HOST] = host.trim()
            it[Keys.WIFI_PORT] = port
        }
    }

    suspend fun updateVehicleProfile(profile: VehicleProfile) {
        context.dataStore.edit {
            it[Keys.VEHICLE_GEN] = profile.generation.code
            it[Keys.VEHICLE_YEAR] = profile.year.trim()
            it[Keys.VEHICLE_VIN] = profile.vin.trim().uppercase()
            it[Keys.VEHICLE_MILEAGE] = profile.mileageKm.trim()
        }
    }
}
