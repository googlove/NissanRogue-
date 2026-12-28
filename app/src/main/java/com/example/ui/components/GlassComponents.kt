package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyanDeep
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalLiquidGlassEnabled
import com.example.ui.theme.NissanCrimson
import com.example.ui.theme.StatusHealthy

/**
 * Full-bleed atmospheric mesh backdrop for Liquid Glass mode, or crisp flat M3 surface when OFF.
 */
@Composable
fun AtmosphericBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val isGlass = LocalLiquidGlassEnabled.current
    val isDark = LocalIsDarkTheme.current
    val baseBg = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
    ) {
        if (isGlass) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Top-left cyan/sapphire luminous orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isDark) {
                            listOf(CyanGlow.copy(alpha = 0.24f), Color.Transparent)
                        } else {
                            listOf(CyanGlow.copy(alpha = 0.28f), Color.Transparent)
                        },
                        center = Offset(w * 0.12f, h * 0.10f),
                        radius = w * 0.85f
                    ),
                    center = Offset(w * 0.12f, h * 0.10f),
                    radius = w * 0.85f
                )

                // Mid-right subtle Nissan Crimson telemetry glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isDark) {
                            listOf(NissanCrimson.copy(alpha = 0.17f), Color.Transparent)
                        } else {
                            listOf(NissanCrimson.copy(alpha = 0.14f), Color.Transparent)
                        },
                        center = Offset(w * 0.92f, h * 0.42f),
                        radius = w * 0.72f
                    ),
                    center = Offset(w * 0.92f, h * 0.42f),
                    radius = w * 0.72f
                )

                // Bottom-left deep sapphire/emerald mist
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isDark) {
                            listOf(Color(0xFF1D4ED8).copy(alpha = 0.22f), Color.Transparent)
                        } else {
                            listOf(CyanDeep.copy(alpha = 0.16f), Color.Transparent)
                        },
                        center = Offset(w * 0.20f, h * 0.88f),
                        radius = w * 0.80f
                    ),
                    center = Offset(w * 0.20f, h * 0.88f),
                    radius = w * 0.80f
                )

                // Bottom-right subtle emerald glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isDark) {
                            listOf(StatusHealthy.copy(alpha = 0.10f), Color.Transparent)
                        } else {
                            listOf(StatusHealthy.copy(alpha = 0.10f), Color.Transparent)
                        },
                        center = Offset(w * 0.85f, h * 0.92f),
                        radius = w * 0.55f
                    ),
                    center = Offset(w * 0.85f, h * 0.92f),
                    radius = w * 0.55f
                )
            }
        }
        content()
    }
}

/**
 * Adaptive surface card that renders as specular Liquid Glass when enabled,
 * or crisp solid high-contrast Material 3 card when disabled.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    cornerRadius: Dp = 24.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isGlass = LocalLiquidGlassEnabled.current
    val isDark = LocalIsDarkTheme.current
    val radius by animateDpAsState(
        targetValue = if (isGlass) cornerRadius else (cornerRadius - 4.dp).coerceAtLeast(14.dp),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_radius"
    )
    val shape: Shape = RoundedCornerShape(radius)

    val containerColor by animateColorAsState(
        targetValue = when {
            isGlass && isDark -> Color(0xFF132038).copy(alpha = 0.56f)
            isGlass && !isDark -> Color.White.copy(alpha = 0.64f)
            else -> MaterialTheme.colorScheme.surface
        },
        label = "glass_fill"
    )

    val glassBorderBrush = if (isGlass) {
        val rimHighlight = if (isDark) Color.White.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.92f)
        val rimMid = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFF94A3B8).copy(alpha = 0.24f)
        val rimAccent = (accentColor ?: MaterialTheme.colorScheme.primary).copy(
            alpha = if (isDark) 0.32f else 0.28f
        )
        Brush.linearGradient(
            colors = listOf(rimHighlight, rimMid, rimAccent),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    } else {
        null
    }

    val solidBorderColor = accentColor?.copy(alpha = 0.38f) ?: MaterialTheme.colorScheme.outlineVariant

    val baseModifier = modifier
        .clip(shape)
        .then(
            if (isGlass && glassBorderBrush != null) {
                Modifier
                    .background(containerColor, shape)
                    .drawBehind {
                        // Subtle top liquid specular sheen
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isDark) 0.11f else 0.45f),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = size.height * 0.42f
                            )
                        )
                    }
                    .border(width = 1.2.dp, brush = glassBorderBrush, shape = shape)
            } else {
                Modifier
                    .background(containerColor, shape)
                    .border(BorderStroke(1.dp, solidBorderColor), shape)
            }
        )
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content
    )
}

/**
 * Compact pill badge styled cleanly in both Liquid Glass and Solid modes.
 */
@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val isGlass = LocalLiquidGlassEnabled.current
    val isDark = LocalIsDarkTheme.current
    val bgAlpha = when {
        isGlass && isDark -> 0.20f
        isGlass && !isDark -> 0.16f
        isDark -> 0.18f
        else -> 0.12f
    }

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = bgAlpha))
            .border(1.dp, color.copy(alpha = if (isGlass) 0.45f else 0.28f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val badgeCount: Int = 0
)

/**
 * Floating translucent Liquid Glass capsule bar when Liquid Glass is ON,
 * or standard Material 3 NavigationBar when OFF. Always respects WindowInsets.navigationBars.
 */
@Composable
fun RogueBottomNavBar(
    items: List<NavTabItem>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlass = LocalLiquidGlassEnabled.current
    val isDark = LocalIsDarkTheme.current

    if (!isGlass) {
        NavigationBar(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            items.forEach { item ->
                val selected = item.route == selectedRoute
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(item.route) },
                    modifier = Modifier.testTag(item.testTag),
                    icon = {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }
    } else {
        val capsuleShape = RoundedCornerShape(28.dp)
        val glassBg = if (isDark) {
            Color(0xFF0E1A30).copy(alpha = 0.78f)
        } else {
            Color.White.copy(alpha = 0.76f)
        }
        val borderBrush = Brush.linearGradient(
            colors = if (isDark) {
                listOf(
                    Color.White.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.08f),
                    CyanGlow.copy(alpha = 0.34f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.95f),
                    Color(0xFF94A3B8).copy(alpha = 0.25f),
                    CyanDeep.copy(alpha = 0.28f)
                )
            }
        )

        Box(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(capsuleShape)
                    .background(glassBg, capsuleShape)
                    .border(1.2.dp, borderBrush, capsuleShape)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = item.route == selectedRoute
                    val activePillBg = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.16f)
                    } else {
                        Color.Transparent
                    }
                    val contentColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Surface(
                        color = activePillBg,
                        shape = RoundedCornerShape(20.dp),
                        border = if (selected) {
                            BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            )
                        } else null,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag(item.testTag)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelect(item.route) }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = contentColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
