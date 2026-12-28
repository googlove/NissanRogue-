package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DecodedDtc
import com.example.obd.BluetoothDeviceItem
import com.example.obd.ConnectionState
import com.example.obd.ConnectionType
import com.example.obd.LiveTelemetry
import com.example.ui.RogueDiagUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.components.severityColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusHealthy
import com.example.ui.theme.StatusWarning
import java.util.Locale

@Composable
fun ScannerScreen(
    state: RogueDiagUiState,
    onSelectConnectionType: (ConnectionType) -> Unit,
    onConnectWifi: (String, String) -> Unit,
    onConnectBluetooth: (BluetoothDeviceItem) -> Unit,
    onRefreshBluetooth: () -> Unit,
    onDisconnect: () -> Unit,
    onScanVehicle: () -> Unit,
    onClearDtcs: () -> Unit,
    onOpenDtcDetail: (DecodedDtc) -> Unit,
    onRemoveDtc: (String) -> Unit,
    onSaveReport: () -> Unit,
    onExportPdfShare: () -> Unit,
    onNavigateToDecoder: () -> Unit,
    onOpenGarage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var wifiHost by rememberSaveable(state.preferences.wifiHost) {
        mutableStateOf(state.preferences.wifiHost)
    }
    var wifiPort by rememberSaveable(state.preferences.wifiPort) {
        mutableStateOf(state.preferences.wifiPort.toString())
    }
    var showClearDialog by remember { mutableStateOf(false) }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onRefreshBluetooth()
    }

    val isConnected = state.connectionState is ConnectionState.Connected
    val isConnecting = state.connectionState is ConnectionState.Connecting
    val isScanning = state.connectionState is ConnectionState.Scanning

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Nissan Rogue Visual Diagnostic Hero Card
        item(key = "hero_banner") {
            RogueHeroCard(state = state, onOpenGarage = onOpenGarage)
        }

        // 2. Wi-Fi / Bluetooth Connection Card
        item(key = "connection_panel") {
            GlassCard(
                accentColor = when (state.connectionState) {
                    is ConnectionState.Connected -> StatusHealthy
                    is ConnectionState.Error -> StatusCritical
                    is ConnectionState.Scanning, is ConnectionState.Connecting -> MaterialTheme.colorScheme.primary
                    else -> null
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Підключення OBD-II (ELM327)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ConnectionStatusChip(state.connectionState)
                }

                Spacer(Modifier.height(12.dp))

                // Wi-Fi vs Bluetooth segmented toggle
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = state.preferences.preferredConnection == ConnectionType.WIFI,
                        onClick = { onSelectConnectionType(ConnectionType.WIFI) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("tab_connection_wifi"),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Wifi,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    ) {
                        Text(stringResource(R.string.connection_wifi), maxLines = 1)
                    }
                    SegmentedButton(
                        selected = state.preferences.preferredConnection == ConnectionType.BLUETOOTH,
                        onClick = { onSelectConnectionType(ConnectionType.BLUETOOTH) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("tab_connection_bluetooth"),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Bluetooth,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    ) {
                        Text(stringResource(R.string.connection_bluetooth), maxLines = 1)
                    }
                }

                Spacer(Modifier.height(14.dp))

                val activeConn = state.connectionState
                if (activeConn is ConnectionState.Connected || activeConn is ConnectionState.Scanning) {
                    val label = if (activeConn is ConnectionState.Connected) {
                        "${activeConn.adapterInfo} • ${activeConn.targetLabel}"
                    } else {
                        (activeConn as ConnectionState.Scanning).progressMessageUk
                    }
                    val proto = (activeConn as? ConnectionState.Connected)?.protocolName

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(StatusHealthy.copy(alpha = 0.12f))
                            .border(1.dp, StatusHealthy.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (!proto.isNullOrBlank()) {
                                Text(
                                    text = "Протокол: $proto",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = onDisconnect,
                            modifier = Modifier.testTag("disconnect_adapter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LinkOff,
                                contentDescription = stringResource(R.string.action_disconnect),
                                tint = StatusCritical
                            )
                        }
                    }
                } else if (state.preferences.preferredConnection == ConnectionType.WIFI) {
                    // Wi-Fi Adapter Panel
                    Text(
                        text = stringResource(R.string.wifi_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = wifiHost,
                            onValueChange = { wifiHost = it },
                            label = { Text(stringResource(R.string.label_wifi_ip)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            modifier = Modifier
                                .weight(1.6f)
                                .testTag("wifi_ip_input"),
                            shape = RoundedCornerShape(16.dp)
                        )
                        OutlinedTextField(
                            value = wifiPort,
                            onValueChange = { wifiPort = it.filter(Char::isDigit).take(5) },
                            label = { Text(stringResource(R.string.label_wifi_port)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wifi_port_input"),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onConnectWifi(wifiHost, wifiPort) },
                        enabled = !isConnecting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("connect_wifi_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isConnecting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(stringResource(R.string.status_connecting))
                        } else {
                            Icon(Icons.Rounded.Wifi, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Підключитися по Wi-Fi")
                        }
                    }
                } else {
                    // Bluetooth Adapter Panel
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.bt_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onRefreshBluetooth,
                            modifier = Modifier.testTag("refresh_bt_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.action_refresh_bt)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    if (!state.hasBluetoothPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Button(
                            onClick = {
                                btPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.BLUETOOTH_CONNECT,
                                        Manifest.permission.BLUETOOTH_SCAN
                                    )
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("grant_bt_permission_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.action_grant_bt_permission))
                        }
                    } else if (!state.isBluetoothEnabled) {
                        Text(
                            text = stringResource(R.string.bt_unavailable),
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusWarning
                        )
                    } else if (state.pairedBluetoothDevices.isEmpty()) {
                        Text(
                            text = stringResource(R.string.bt_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.pairedBluetoothDevices.take(6).forEach { device ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 54.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        )
                                        .border(
                                            1.dp,
                                            if (device.isLikelyObd) {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            },
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable(enabled = !isConnecting) {
                                            onConnectBluetooth(device)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BluetoothConnected,
                                        contentDescription = null,
                                        tint = if (device.isLikelyObd) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = device.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = device.address,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (device.isLikelyObd) {
                                        StatusPill(text = "OBD-II", color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }

                // Error feedback banner inside connection card
                val errState = state.connectionState as? ConnectionState.Error
                AnimatedVisibility(visible = errState != null) {
                    if (errState != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = errState.messageUk,
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusCritical,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                    }
                }
            }
        }

        // 3. Diagnostic Action Bar (Scan, Clear, Save, PDF)
        item(key = "actions_bar") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onScanVehicle,
                        enabled = isConnected && !isScanning,
                        modifier = Modifier
                            .weight(1.35f)
                            .heightIn(min = 52.dp)
                            .testTag("scan_ecu_button"),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Сканування…")
                        } else {
                            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.action_scan_dtc))
                        }
                    }

                    OutlinedButton(
                        onClick = { showClearDialog = true },
                        enabled = isConnected && !isScanning,
                        modifier = Modifier
                            .weight(0.95f)
                            .heightIn(min = 52.dp)
                            .testTag("clear_dtc_button"),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Скинути", maxLines = 1)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = onSaveReport,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("save_report_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_save_report), maxLines = 1)
                    }

                    FilledTonalButton(
                        onClick = onExportPdfShare,
                        enabled = !state.isExportingPdf,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("export_pdf_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_export_pdf), maxLines = 1)
                    }
                }
            }
        }

        // 4. Live ECU Telemetry Strip (shown when real metrics are captured)
        if (state.liveTelemetry.hasAnyReading) {
            item(key = "live_telemetry") {
                LiveTelemetryStrip(telemetry = state.liveTelemetry)
            }
        }

        // 5. Active / Decoded Fault Codes Section Header
        item(key = "faults_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.section_active_faults),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                StatusPill(
                    text = "${state.activeDtcs.size} кодів",
                    color = if (state.activeDtcs.isEmpty()) StatusHealthy else StatusWarning
                )
            }
        }

        if (state.activeDtcs.isEmpty()) {
            item(key = "empty_faults") {
                GlassCard(
                    accentColor = StatusHealthy,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(StatusHealthy.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = StatusHealthy,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.empty_faults_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.empty_faults_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onNavigateToDecoder,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .testTag("open_decoder_from_empty_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Відкрити довідник кодів Nissan Rogue")
                        }
                    }
                }
            }
        } else {
            items(state.activeDtcs, key = { it.code }) { dtc ->
                ActiveDtcCard(
                    dtc = dtc,
                    onClick = { onOpenDtcDetail(dtc) },
                    onRemove = { onRemoveDtc(dtc.code) }
                )
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(R.string.clear_confirm_title)) },
            text = { Text(stringResource(R.string.clear_confirm_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearDtcs()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusCritical)
                ) {
                    Text(stringResource(R.string.action_confirm_clear))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun RogueHeroCard(
    state: RogueDiagUiState,
    onOpenGarage: () -> Unit
) {
    val profile = state.preferences.vehicleProfile
    val activeGarageCar = state.savedVehicles.firstOrNull { it.isActive }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_rogue_hero_1798468222610)
    } else {
        null
    }

    GlassCard(
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(0.dp),
        onClick = onOpenGarage,
        modifier = Modifier.testTag("hero_open_garage_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            AsyncImage(
                model = R.drawable.img_rogue_hero_1798468222610,
                contentDescription = stringResource(R.string.cd_rogue_hero),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Atmospheric bottom gradient scrim for crystal-clear typography
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.15f),
                                Color.Black.copy(alpha = 0.40f),
                                Color(0xFF070C16).copy(alpha = 0.90f)
                            )
                        )
                    )
            )

            // Top badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = "${profile.generation.code} • ${profile.year.ifBlank { profile.generation.years }}",
                    color = Color(0xFF38BDF8)
                )
                StatusPill(
                    text = if (state.savedVehicles.isEmpty()) "+ Додати авто" else "Гараж (${state.savedVehicles.size})",
                    color = if (state.savedVehicles.isEmpty()) Color(0xFF38BDF8) else StatusHealthy
                )
            }

            // Bottom vehicle title & engine info
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = activeGarageCar?.nickname ?: profile.generation.titleUk,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(
                    text = "${profile.generation.enginesUk}  •  ${profile.generation.transmissionUk}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (profile.vin.isNotBlank()) {
                    Text(
                        text = "VIN: ${profile.vin}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = Color(0xFF7DD3FC)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectionStatusChip(state: ConnectionState) {
    val (label, color) = when (state) {
        is ConnectionState.Disconnected -> "Офлайн" to MaterialTheme.colorScheme.onSurfaceVariant
        is ConnectionState.Connecting -> "З'єднання…" to MaterialTheme.colorScheme.primary
        is ConnectionState.Connected -> "Підключено" to StatusHealthy
        is ConnectionState.Scanning -> "Сканування…" to MaterialTheme.colorScheme.primary
        is ConnectionState.Error -> "Помилка" to StatusCritical
    }
    StatusPill(text = label, color = color)
}

@Composable
private fun LiveTelemetryStrip(telemetry: LiveTelemetry) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.section_live_telemetry),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            telemetry.batteryVoltage?.let { v ->
                item {
                    TelemetryMiniCard(
                        icon = Icons.Rounded.BatteryChargingFull,
                        label = "Напруга АКБ",
                        value = "${"%.1f".format(Locale.US, v)} В",
                        accent = if (v < 11.8) StatusCritical else StatusHealthy
                    )
                }
            }
            telemetry.engineRpm?.let { rpm ->
                item {
                    TelemetryMiniCard(
                        icon = Icons.Rounded.Speed,
                        label = "Оберти",
                        value = "$rpm об/хв",
                        accent = MaterialTheme.colorScheme.primary
                    )
                }
            }
            telemetry.coolantTempC?.let { temp ->
                item {
                    TelemetryMiniCard(
                        icon = Icons.Rounded.Thermostat,
                        label = "Темп. ОЖ",
                        value = "$temp °C",
                        accent = if (temp > 105) StatusCritical else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryMiniCard(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color
) {
    GlassCard(
        accentColor = accent,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ActiveDtcCard(
    dtc: DecodedDtc,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val def = dtc.definition
    val sevColor = severityColor(def.severity)

    GlassCard(
        accentColor = sevColor,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_dtc_card_${def.code}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(sevColor)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = def.code,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = def.titleUk,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${def.ecuModuleUk} • ${dtc.status.labelUk}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = def.plainExplanationUk,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Видалити код ${def.code}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Детальна розшифровка",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
