package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavedVehicleRecord
import com.example.data.preferences.ThemeMode
import com.example.obd.NissanRogueGeneration
import com.example.obd.VehicleProfile
import com.example.ui.RogueDiagUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusHealthy

@Composable
fun SettingsScreen(
    state: RogueDiagUiState,
    onToggleLiquidGlass: (Boolean) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSaveVehicleProfile: (VehicleProfile, String) -> Unit,
    onSelectSavedVehicle: (SavedVehicleRecord) -> Unit,
    onDeleteSavedVehicle: (Long) -> Unit,
    onClearAllLocalHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.preferences.vehicleProfile
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var nickname by rememberSaveable { mutableStateOf("") }
    var selectedGen by rememberSaveable { mutableStateOf(profile.generation) }
    var year by rememberSaveable { mutableStateOf(profile.year) }
    var vin by rememberSaveable { mutableStateOf(profile.vin) }
    var mileage by rememberSaveable { mutableStateOf(profile.mileageKm) }
    var initializedFromActive by rememberSaveable { mutableStateOf(false) }
    var showClearDbDialog by remember { mutableStateOf(false) }

    LaunchedEffect(profile) {
        if (!initializedFromActive) {
            selectedGen = profile.generation
            year = profile.year
            vin = profile.vin
            mileage = profile.mileageKm
            initializedFromActive = true
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .testTag("settings_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Nissan Rogue Garage & Add Vehicle Card (top priority & easy to reach)
        item(key = "vehicle_profile_card") {
            GlassCard(
                accentColor = MaterialTheme.colorScheme.primary,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Мій гараж Nissan Rogue",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    StatusPill(
                        text = "Авто: ${state.savedVehicles.size}",
                        color = if (state.savedVehicles.isNotEmpty()) StatusHealthy else MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Додайте свій автомобіль — він запишеться в локальну базу телефону та автоматично підставлятиметься у звіти PDF.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Saved Garage List shown right above the form so newly added cars appear immediately!
                if (state.savedVehicles.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Збережені авто в телефоні",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.savedVehicles.forEach { car ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                    .border(
                                        1.2.dp,
                                        if (car.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        onSelectSavedVehicle(car)
                                        selectedGen = car.profile.generation
                                        year = car.profile.year
                                        vin = car.profile.vin
                                        mileage = car.profile.mileageKm
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("saved_vehicle_card_${car.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = car.nickname,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = buildString {
                                            append(car.profile.generation.code)
                                            if (car.profile.year.isNotBlank()) append(" • ${car.profile.year}")
                                            if (car.profile.mileageKm.isNotBlank()) append(" • ${car.profile.mileageKm} км")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (car.profile.vin.isNotBlank()) {
                                        Text(
                                            text = "VIN: ${car.profile.vin}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                if (car.isActive) {
                                    StatusPill(text = "Активне", color = StatusHealthy)
                                }
                                IconButton(onClick = { onDeleteSavedVehicle(car.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Видалити авто",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it.take(40) },
                    label = { Text("Назва авто (напр. Мій Rogue SV)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vehicle_nickname_input")
                )

                Spacer(Modifier.height(10.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val gens = NissanRogueGeneration.entries
                    gens.forEachIndexed { idx, gen ->
                        SegmentedButton(
                            selected = selectedGen == gen,
                            onClick = { selectedGen = gen },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = gens.size),
                            modifier = Modifier.testTag("gen_option_${gen.code.lowercase()}")
                        ) {
                            Text(gen.code, maxLines = 1)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${selectedGen.titleUk} (${selectedGen.years}) • ${selectedGen.enginesUk}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it.filter(Char::isDigit).take(4) },
                        label = { Text(stringResource(R.string.label_year)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vehicle_year_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = mileage,
                        onValueChange = { mileage = it.filter(Char::isDigit).take(7) },
                        label = { Text(stringResource(R.string.label_mileage)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("vehicle_mileage_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = vin,
                    onValueChange = { vin = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(17) },
                    label = { Text(stringResource(R.string.label_vin)) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vehicle_vin_input"),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        onSaveVehicleProfile(
                            VehicleProfile(
                                generation = selectedGen,
                                year = year,
                                vin = vin,
                                mileageKm = mileage
                            ),
                            nickname
                        )
                        nickname = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("save_vehicle_profile_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Додати авто в локальну базу")
                }
            }
        }

        // 2. Liquid Glass & Theme Appearance Card
        item(key = "appearance_card") {
            GlassCard(
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_appearance),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.settings_liquid_glass_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_liquid_glass_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = state.preferences.liquidGlassEnabled,
                        onCheckedChange = onToggleLiquidGlass,
                        modifier = Modifier.testTag("settings_liquid_glass_switch")
                    )
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.settings_theme_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(10.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val modes = listOf(
                        Triple(ThemeMode.DARK, stringResource(R.string.theme_dark), Icons.Rounded.DarkMode),
                        Triple(ThemeMode.LIGHT, stringResource(R.string.theme_light), Icons.Rounded.LightMode),
                        Triple(ThemeMode.SYSTEM, stringResource(R.string.theme_system), Icons.Rounded.PhoneAndroid)
                    )
                    modes.forEachIndexed { idx, (mode, label, icon) ->
                        SegmentedButton(
                            selected = state.preferences.themeMode == mode,
                            onClick = { onSelectThemeMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                            modifier = Modifier.testTag("theme_option_${mode.name.lowercase()}"),
                            icon = {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }
        }

        // 3. Local SQLite Database Card
        item(key = "local_storage_card") {
            GlassCard(
                accentColor = StatusHealthy,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storage,
                        contentDescription = null,
                        tint = StatusHealthy
                    )
                    Text(
                        text = "Локальна база даних (телефон)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Усі сканування, профілі авто та нотатки по помилках зберігаються виключно у внутрішній базі SQLite (Room) вашого смартфона — повністю офлайн, без Firebase та хмарних серверів.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(text = "Звітів: ${state.savedReports.size}", color = MaterialTheme.colorScheme.primary)
                    StatusPill(text = "Нотаток: ${state.dtcNotes.size}", color = StatusHealthy)
                    StatusPill(text = "Авто: ${state.savedVehicles.size}", color = MaterialTheme.colorScheme.secondary)
                }
                if (state.savedReports.isNotEmpty() || state.dtcNotes.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { showClearDbDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("clear_local_db_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = StatusCritical, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Очистити історію звітів і нотаток", color = StatusCritical)
                    }
                }
            }
        }

        // 4. Friendly OBD-II Connection Guide for Nissan Rogue
        item(key = "obd_guide_card") {
            GlassCard(
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SettingsInputComponent,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Де знаходиться роз'єм OBD-II у Nissan Rogue?",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "1. 16-контактний роз'єм OBD-II розташований під кермовою колонкою зліва, трохи вище педалі стоянкового гальма / під кришкою запобіжників.\n" +
                        "2. Вставте адаптер ELM327 v1.5 (Wi-Fi або Bluetooth) та увімкніть запалювання (натисніть Start/Stop двічі без гальма або заведіть двигун).\n" +
                        "3. Для Wi-Fi підключіть телефон до мережі адаптера (напр. WiFi_OBDII) та натисніть «Підключитися» (IP 192.168.0.10, порт 35000).\n" +
                        "4. Для Bluetooth попередньо спаруйте адаптер у налаштуваннях Android (PIN зазвичай 1234 або 0000).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showClearDbDialog) {
        AlertDialog(
            onDismissRequest = { showClearDbDialog = false },
            title = { Text("Очистити локальну базу?") },
            text = { Text("Усі збережені діагностичні звіти та особисті нотатки по помилках буде видалено з пам'яті телефону.") },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDbDialog = false
                        onClearAllLocalHistory()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusCritical)
                ) {
                    Text("Очистити")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDbDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
