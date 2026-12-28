package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.pdf.PdfReportPayload
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.DtcDetailSheet
import com.example.ui.components.GarageSheet
import com.example.ui.components.NavTabItem
import com.example.ui.components.RogueBottomNavBar
import com.example.ui.components.SavedReportDetailSheet
import com.example.ui.screens.DecoderScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalLiquidGlassEnabled
import kotlinx.coroutines.flow.collectLatest

private const val ROUTE_SCANNER = "scanner"
private const val ROUTE_DECODER = "decoder"
private const val ROUTE_REPORTS = "reports"
private const val ROUTE_SETTINGS = "settings"

@Composable
fun RogueDiagApp(
    viewModel: RogueDiagViewModel,
    onSystemBarThemeUpdate: (Boolean) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var currentRoute by rememberSaveable { mutableStateOf(ROUTE_SCANNER) }
    var showGarageSheet by rememberSaveable { mutableStateOf(false) }

    val isDark = LocalIsDarkTheme.current
    val isGlass = LocalLiquidGlassEnabled.current

    LaunchedEffect(isDark) {
        onSystemBarThemeUpdate(isDark)
    }

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            viewModel.writePendingPdfToUri(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is UiEvent.SharePdf -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, event.uri)
                        putExtra(Intent.EXTRA_SUBJECT, "Діагностичний звіт Nissan Rogue — ${event.fileName}")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    runCatching {
                        context.startActivity(
                            Intent.createChooser(shareIntent, "Надіслати PDF-звіт")
                        )
                    }.onFailure {
                        snackbarHostState.showSnackbar("Не знайдено застосунок для відправки PDF")
                    }
                }
                is UiEvent.RequestSavePdfLocation -> {
                    createPdfLauncher.launch(event.suggestedName)
                }
            }
        }
    }

    BackHandler(enabled = currentRoute != ROUTE_SCANNER) {
        currentRoute = ROUTE_SCANNER
    }

    val navItems = listOf(
        NavTabItem(
            route = ROUTE_SCANNER,
            label = stringResource(R.string.nav_scan),
            selectedIcon = Icons.Rounded.Sensors,
            unselectedIcon = Icons.Outlined.Sensors,
            testTag = "nav_tab_scanner"
        ),
        NavTabItem(
            route = ROUTE_DECODER,
            label = stringResource(R.string.nav_decoder),
            selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
            unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
            testTag = "nav_tab_decoder"
        ),
        NavTabItem(
            route = ROUTE_REPORTS,
            label = stringResource(R.string.nav_reports),
            selectedIcon = Icons.Rounded.Description,
            unselectedIcon = Icons.Outlined.Description,
            testTag = "nav_tab_reports"
        ),
        NavTabItem(
            route = ROUTE_SETTINGS,
            label = stringResource(R.string.nav_settings),
            selectedIcon = Icons.Rounded.Tune,
            unselectedIcon = Icons.Outlined.Tune,
            testTag = "nav_tab_settings"
        )
    )

    AtmosphericBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 840.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = if (isGlass) {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        Spacer(Modifier.size(12.dp))
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentRoute = item.route },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        RogueTopBar(
                            generationCode = state.preferences.vehicleProfile.generation.code,
                            liquidGlassEnabled = isGlass,
                            isDarkTheme = isDark,
                            onToggleLiquidGlass = viewModel::toggleLiquidGlass,
                            onToggleTheme = { viewModel.toggleDarkLight(isDark) }
                        )
                    },
                    bottomBar = {
                        if (!useNavRail) {
                            RogueBottomNavBar(
                                items = navItems,
                                selectedRoute = currentRoute,
                                onSelect = { currentRoute = it }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentMod = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)

                        when (currentRoute) {
                            ROUTE_SCANNER -> ScannerScreen(
                                state = state,
                                onSelectConnectionType = viewModel::setPreferredConnection,
                                onConnectWifi = viewModel::connectWifi,
                                onConnectBluetooth = viewModel::connectBluetooth,
                                onRefreshBluetooth = viewModel::refreshBluetoothState,
                                onDisconnect = viewModel::disconnectAdapter,
                                onScanVehicle = viewModel::scanVehicle,
                                onClearDtcs = viewModel::clearVehicleDtcs,
                                onOpenDtcDetail = viewModel::openDtcDetail,
                                onRemoveDtc = viewModel::removeActiveDtc,
                                onSaveReport = { viewModel.saveCurrentReport() },
                                onExportPdfShare = {
                                    viewModel.sharePdfReport(viewModel.buildCurrentPayload())
                                },
                                onNavigateToDecoder = { currentRoute = ROUTE_DECODER },
                                onOpenGarage = { showGarageSheet = true },
                                modifier = contentMod
                            )

                            ROUTE_DECODER -> DecoderScreen(
                                state = state,
                                onQueryChange = viewModel::updateSearchQuery,
                                onSelectCategory = viewModel::selectCategory,
                                onDecodeManualCode = viewModel::decodeManualCode,
                                onOpenDefinition = viewModel::openDtcDefinition,
                                onToggleInReport = viewModel::toggleDtcInCurrentInspection,
                                modifier = contentMod
                            )

                            ROUTE_REPORTS -> ReportsScreen(
                                state = state,
                                onSaveCurrentReport = { notes ->
                                    viewModel.saveCurrentReport(notes)
                                },
                                onShareCurrentPdf = { notes ->
                                    viewModel.sharePdfReport(viewModel.buildCurrentPayload(notes))
                                },
                                onSaveCurrentPdfToDisk = { notes ->
                                    viewModel.requestSavePdfReport(viewModel.buildCurrentPayload(notes))
                                },
                                onOpenSavedReport = viewModel::openSavedReport,
                                onShareSavedPdf = { report ->
                                    viewModel.sharePdfReport(viewModel.buildSavedPayload(report))
                                },
                                onSaveSavedPdfToDisk = { report ->
                                    viewModel.requestSavePdfReport(viewModel.buildSavedPayload(report))
                                },
                                onDeleteReport = viewModel::deleteSavedReport,
                                modifier = contentMod
                            )

                            ROUTE_SETTINGS -> SettingsScreen(
                                state = state,
                                onToggleLiquidGlass = viewModel::setLiquidGlassEnabled,
                                onSelectThemeMode = viewModel::setThemeMode,
                                onSaveVehicleProfile = { profile, nickname ->
                                    viewModel.updateVehicleProfile(profile, nickname)
                                },
                                onSelectSavedVehicle = viewModel::selectSavedVehicle,
                                onDeleteSavedVehicle = viewModel::deleteSavedVehicle,
                                onClearAllLocalHistory = viewModel::clearAllLocalHistory,
                                modifier = contentMod
                            )
                        }
                    }
                }
            }
        }
    }

    // Garage / Add Car Sheet accessible directly from home screen
    if (showGarageSheet) {
        GarageSheet(
            activeProfile = state.preferences.vehicleProfile,
            savedVehicles = state.savedVehicles,
            onAddVehicle = { profile, nickname ->
                viewModel.updateVehicleProfile(profile, nickname)
            },
            onSelectVehicle = { car ->
                viewModel.selectSavedVehicle(car)
            },
            onDeleteVehicle = viewModel::deleteSavedVehicle,
            onDismiss = { showGarageSheet = false }
        )
    }

    // Saved report detail & notes sheet
    val savedReport = state.selectedSavedReport
    if (savedReport != null) {
        SavedReportDetailSheet(
            report = savedReport,
            onDismiss = viewModel::closeSavedReport,
            onSaveNotes = { notes ->
                viewModel.updateSavedReportNotes(savedReport.id, notes)
            },
            onOpenDtc = { dtc ->
                viewModel.openDtcDetail(dtc)
            },
            onLoadIntoScanner = {
                viewModel.loadSavedReportIntoActiveSession(savedReport)
                currentRoute = ROUTE_SCANNER
            },
            onSharePdf = {
                viewModel.sharePdfReport(viewModel.buildSavedPayload(savedReport))
            },
            onSavePdfToDisk = {
                viewModel.requestSavePdfReport(viewModel.buildSavedPayload(savedReport))
            }
        )
    }

    // Detailed DTC explanation & local note sheet
    val detailDtc = state.selectedDtcDetail
    if (detailDtc != null) {
        val isInReport = state.activeDtcs.any { it.code == detailDtc.code }
        val localNote = state.dtcNotes[detailDtc.code]
        DtcDetailSheet(
            dtc = detailDtc,
            isInCurrentReport = isInReport,
            localNote = localNote,
            onSaveNote = { text, resolved ->
                viewModel.saveDtcNote(detailDtc.code, text, resolved)
            },
            onDismiss = viewModel::closeDtcDetail,
            onToggleInReport = { viewModel.toggleDtcInCurrentInspection(detailDtc) },
            onExportSinglePdf = {
                val noteMap = localNote?.noteText
                    ?.takeIf { it.isNotBlank() }
                    ?.let { mapOf(detailDtc.code to it) }
                    ?: emptyMap()
                val singlePayload = PdfReportPayload(
                    vehicleProfile = state.preferences.vehicleProfile,
                    connectionSummaryUk = "Детальна довідка по коду ${detailDtc.code}",
                    dtcs = listOf(detailDtc),
                    telemetry = state.liveTelemetry,
                    dtcNotes = noteMap
                )
                viewModel.sharePdfReport(singlePayload)
            }
        )
    }
}

@Composable
private fun RogueTopBar(
    generationCode: String,
    liquidGlassEnabled: Boolean,
    isDarkTheme: Boolean,
    onToggleLiquidGlass: () -> Unit,
    onToggleTheme: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Nissan Rogue $generationCode",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Instant 1-tap Liquid Glass Toggle Pill (>= 48dp touch height)
            Surface(
                shape = CircleShape,
                color = if (liquidGlassEnabled) {
                    MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkTheme) 0.22f else 0.16f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (liquidGlassEnabled) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleLiquidGlass)
                    .testTag("header_liquid_glass_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = stringResource(R.string.cd_toggle_liquid_glass),
                        tint = if (liquidGlassEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (liquidGlassEnabled) "Glass ON" else "Glass OFF",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (liquidGlassEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            // Instant 1-tap Dark / Light Theme Toggle IconButton (48dp touch target)
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("header_theme_toggle")
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = stringResource(R.string.cd_toggle_theme),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}
