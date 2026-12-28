package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DecodedDtc
import com.example.data.DtcCategory
import com.example.data.DtcDefinition
import com.example.data.NissanRogueDtcCatalog
import com.example.obd.DtcStatus
import com.example.obd.Elm327Protocol
import com.example.ui.RogueDiagUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.components.severityColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusHealthy

@Composable
fun DecoderScreen(
    state: RogueDiagUiState,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (DtcCategory?) -> Unit,
    onDecodeManualCode: (String) -> Unit,
    onOpenDefinition: (DtcDefinition) -> Unit,
    onToggleInReport: (DecodedDtc) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCodes = remember(state.activeDtcs) { state.activeDtcs.map { it.code }.toSet() }
    val filtered = remember(state.searchQuery, state.selectedCategory) {
        NissanRogueDtcCatalog.search(state.searchQuery, state.selectedCategory)
    }
    val normalizedQuery = remember(state.searchQuery) {
        Elm327Protocol.normalizeDtcCode(state.searchQuery)
    }
    val canDirectDecode = remember(normalizedQuery) {
        Elm327Protocol.isValidDtcCode(normalizedQuery)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search & Manual Decode Header
        item(key = "decoder_search") {
            GlassCard(cornerRadius = 24.dp, contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = "Довідник та розшифрування кодів",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "База типових кодів Nissan Rogue (T31/T32/T33, Xtronic CVT, QR25DE, AWD) + розшифровка будь-якого 5-значного коду OBD-II.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onQueryChange,
                    placeholder = { Text(stringResource(R.string.search_dtc_placeholder)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Очистити пошук")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (canDirectDecode) onDecodeManualCode(normalizedQuery)
                        }
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dtc_search_input")
                )

                if (canDirectDecode) {
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onDecodeManualCode(normalizedQuery) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("decode_manual_code_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Розшифрувати код $normalizedQuery детально")
                    }
                }
            }
        }

        // Category Filter Chips
        item(key = "category_chips") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                item(key = "cat_all") {
                    FilterChip(
                        selected = state.selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("Усі (${NissanRogueDtcCatalog.allDefinitions.size})") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                items(DtcCategory.entries, key = { it.name }) { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = {
                            onSelectCategory(if (state.selectedCategory == cat) null else cat)
                        },
                        label = { Text(cat.labelUk) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "no_matches") {
                GlassCard(contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = "У швидкому каталозі збігів не знайдено",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Якщо у вас є точний 5-значний код OBD-II (наприклад, P2135 або U0140), введіть його у рядок пошуку вище — застосунок автоматично розшифрує його структуру SAE J2012.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filtered, key = { it.code }) { def ->
                val isInReport = activeCodes.contains(def.code)
                val note = state.dtcNotes[def.code]
                CatalogDtcCard(
                    def = def,
                    isInReport = isInReport,
                    hasLocalNote = note != null && (note.noteText.isNotBlank() || note.isResolved),
                    isResolved = note?.isResolved == true,
                    onClick = { onOpenDefinition(def) },
                    onToggleInReport = {
                        onToggleInReport(DecodedDtc(def, DtcStatus.MANUAL))
                    }
                )
            }
        }
    }
}

@Composable
private fun CatalogDtcCard(
    def: DtcDefinition,
    isInReport: Boolean,
    hasLocalNote: Boolean,
    isResolved: Boolean,
    onClick: () -> Unit,
    onToggleInReport: () -> Unit
) {
    val sevColor = severityColor(def.severity)

    GlassCard(
        accentColor = if (isInReport) StatusHealthy else sevColor,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("catalog_dtc_${def.code}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(sevColor)
                    .padding(horizontal = 10.dp, vertical = 7.dp)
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
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = def.titleUk,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = def.ecuModuleUk,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (def.isManufacturerSpecific) {
                        StatusPill(text = "Nissan", color = MaterialTheme.colorScheme.primary)
                    }
                    if (hasLocalNote) {
                        StatusPill(
                            text = if (isResolved) "Усунуто" else "Нотатка",
                            color = StatusHealthy
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleInReport,
                modifier = Modifier.testTag("toggle_catalog_${def.code}")
            ) {
                Icon(
                    imageVector = if (isInReport) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = if (isInReport) {
                        stringResource(R.string.in_inspection)
                    } else {
                        stringResource(R.string.add_to_inspection)
                    },
                    tint = if (isInReport) StatusHealthy else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
