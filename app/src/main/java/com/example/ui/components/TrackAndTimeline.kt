package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.JourneyCalculations
import com.example.data.JourneyProfile
import com.example.data.ProductCatalog
import com.example.data.RefillComparisonRow
import com.example.data.SupplySummary
import com.example.ui.theme.LocalTrackColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NinetyDayTrackCard(
    profile: JourneyProfile,
    todayDayNumber: Int,
    currentPhase: ProductCatalog.PhaseInfo,
    supplySummary: SupplySummary,
    modifier: Modifier = Modifier,
) {
    val trackColors = LocalTrackColors.current
    var showAllPhases by remember { mutableStateOf(false) }

    val dayStatusBadge = when {
        todayDayNumber < 1 -> {
            val daysUntil = 1 - todayDayNumber
            if (daysUntil == 1) "Starts tomorrow" else "Starts in $daysUntil days"
        }
        todayDayNumber <= 90 -> "Day $todayDayNumber of 90"
        else -> "Day $todayDayNumber · Keep going"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ninety_day_track_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Timeline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "90-Day Track",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = dayStatusBadge,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            // Signature 90-day visual track: 3 phase colors + Today marker + Amber supply bar below
            val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
            val onSurfaceColor = MaterialTheme.colorScheme.onSurface
            val surfaceColor = MaterialTheme.colorScheme.surface
            val outlineColor = MaterialTheme.colorScheme.outline

            val trackAccessibilityDesc = buildString {
                append("90-day timeline. ")
                append(dayStatusBadge)
                append(". Current phase: ${currentPhase.title}. ")
                append("Current supply covers until day ${supplySummary.primaryEndDay}.")
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = trackAccessibilityDesc },
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Day 1",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Day 31",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Day 61",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Day 90",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                ) {
                    val w = size.width
                    val gap = 3.dp.toPx()
                    val segW = (w - gap * 2f) / 3f
                    val phaseTop = 10.dp.toPx()
                    val phaseHeight = 16.dp.toPx()
                    val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                    // 3 phase color bands
                    drawRoundRect(
                        color = trackColors.phase1,
                        topLeft = Offset(0f, phaseTop),
                        size = Size(segW, phaseHeight),
                        cornerRadius = radius,
                    )
                    drawRoundRect(
                        color = trackColors.phase2,
                        topLeft = Offset(segW + gap, phaseTop),
                        size = Size(segW, phaseHeight),
                        cornerRadius = radius,
                    )
                    drawRoundRect(
                        color = trackColors.phase3,
                        topLeft = Offset((segW + gap) * 2f, phaseTop),
                        size = Size(segW, phaseHeight),
                        cornerRadius = radius,
                    )

                    // Amber supply bar underneath (shows product coverage vs 90-day results window)
                    val supplyTop = phaseTop + phaseHeight + 10.dp.toPx()
                    val supplyHeight = 10.dp.toPx()
                    val supplyRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())

                    // Full 90-day faint track underneath
                    drawRoundRect(
                        color = surfaceVariantColor,
                        topLeft = Offset(0f, supplyTop),
                        size = Size(w, supplyHeight),
                        cornerRadius = supplyRadius,
                    )

                    val supplyFraction = (supplySummary.primaryEndDay.coerceIn(0, 90) / 90f)
                    val supplyWidth = (w * supplyFraction).coerceAtLeast(8.dp.toPx())
                    drawRoundRect(
                        color = trackColors.supplyAmber,
                        topLeft = Offset(0f, supplyTop),
                        size = Size(supplyWidth, supplyHeight),
                        cornerRadius = supplyRadius,
                    )

                    // Subtle dashed line showing the gap if pack ends before day 90
                    if (supplySummary.endsBeforeNinety) {
                        val gapStart = supplyWidth + 4.dp.toPx()
                        if (gapStart < w - 4.dp.toPx()) {
                            drawLine(
                                color = outlineColor,
                                start = Offset(gapStart, supplyTop + supplyHeight / 2f),
                                end = Offset(w - 2.dp.toPx(), supplyTop + supplyHeight / 2f),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                            )
                        }
                    }

                    // Today marker
                    val clampedDay = todayDayNumber.coerceIn(1, 90)
                    val markerX = if (todayDayNumber < 1) {
                        4.dp.toPx()
                    } else {
                        ((clampedDay - 0.5f) / 90f) * w
                    }.coerceIn(6.dp.toPx(), w - 6.dp.toPx())

                    drawLine(
                        color = onSurfaceColor,
                        start = Offset(markerX, 2.dp.toPx()),
                        end = Offset(markerX, supplyTop + supplyHeight + 4.dp.toPx()),
                        strokeWidth = 2.5.dp.toPx(),
                    )
                    drawCircle(
                        color = surfaceColor,
                        radius = 6.dp.toPx(),
                        center = Offset(markerX, phaseTop + phaseHeight / 2f),
                    )
                    drawCircle(
                        color = onSurfaceColor,
                        radius = 3.8.dp.toPx(),
                        center = Offset(markerX, phaseTop + phaseHeight / 2f),
                    )
                }

                // Clear callout right below the supply bar
                val supplyCaption = if (supplySummary.endsBeforeNinety) {
                    "Amber bar: current pack ends around Day ${supplySummary.primaryEndDay} — before the Days 61–90 results window."
                } else {
                    "Amber bar: current pack covers the full 90-day routine (Day ${supplySummary.primaryEndDay})."
                }
                Text(
                    text = supplyCaption,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (supplySummary.endsBeforeNinety) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.secondary
                    },
                    fontWeight = FontWeight.Medium,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    TrackLegendItem(color = trackColors.phase1, label = "1–30 Habit")
                    TrackLegendItem(color = trackColors.phase2, label = "31–60 Early signs")
                    TrackLegendItem(color = trackColors.phase3, label = "61–90 Results")
                    TrackLegendItem(color = trackColors.supplyAmber, label = "Supply")
                }
            }

            // Current phase honest callout
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (todayDayNumber < 1) {
                                "Upcoming · ${currentPhase.dayRangeLabel}: ${currentPhase.title}"
                            } else {
                                "Now · ${currentPhase.dayRangeLabel}: ${currentPhase.title}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = currentPhase.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Started ${DateUtils.formatDisplay(profile.startDateIso)} · ${profile.product.shortLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            TextButton(
                onClick = { showAllPhases = !showAllPhases },
                modifier = Modifier
                    .align(Alignment.Start)
                    .minimumInteractiveComponentSize()
                    .testTag("toggle_all_phases_button"),
            ) {
                Text(if (showAllPhases) "Hide full 90-day roadmap" else "See all 4 phases")
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = if (showAllPhases) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }

            AnimatedVisibility(visible = showAllPhases) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProductCatalog.phases.forEach { phase ->
                        val isCurrent = phase.id == currentPhase.id && todayDayNumber >= 1
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.background
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "${phase.dayRangeLabel} — ${phase.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = phase.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun SupplyAndRefillCard(
    profile: JourneyProfile,
    supplySummary: SupplySummary,
    gummyRefillOptions: List<RefillComparisonRow>,
    serumBottlesFor90Days: Pair<Int, Int>,
    onAdjustSerumDays: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showRefillPlanner by remember { mutableStateOf(supplySummary.endsBeforeNinety) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("supply_and_refill_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Inventory2,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Supply Meter & Refill Plan",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            // Supply status pill / warning box
            if (supplySummary.endsBeforeNinety && supplySummary.warningMessage != null) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = supplySummary.warningMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            Text(
                                text = supplySummary.statusLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Pack covers the 90-day window (ends Day ${supplySummary.primaryEndDay})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = supplySummary.statusLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            // Detailed breakdown per selected product
            if (profile.product.usesSerum) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Serum Roll-On (${profile.serumSize.ml} mL) — Editable estimate",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Bottle duration is not stated on the product page. Default estimate: 25 mL ≈ 28 days (based on customer reports), 50 mL ≈ 56 days (assumption).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "My bottle lasts about",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                IconButton(
                                    onClick = { onAdjustSerumDays(profile.serumEstimatedDays - 1) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("decrease_serum_days_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Remove,
                                        contentDescription = "Decrease estimated serum days",
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                ) {
                                    Text(
                                        text = "${profile.serumEstimatedDays} days",
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                                IconButton(
                                    onClick = { onAdjustSerumDays(profile.serumEstimatedDays + 1) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("increase_serum_days_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "Increase estimated serum days",
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (profile.product.usesGummies) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Biotin Gummies (${profile.gummyPack.count}-pack)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Exact: ${profile.gummyPack.count} days (1/day)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            TextButton(
                onClick = { showRefillPlanner = !showRefillPlanner },
                modifier = Modifier
                    .align(Alignment.Start)
                    .minimumInteractiveComponentSize()
                    .testTag("toggle_refill_planner_button"),
            ) {
                Text(if (showRefillPlanner) "Hide \"Plan my refill\"" else "Plan my refill (90-day comparison)")
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = if (showRefillPlanner) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }

            AnimatedVisibility(visible = showRefillPlanner) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (profile.product.usesSerum) {
                        val (totalBottles, extraBottles) = serumBottlesFor90Days
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Serum refill estimate (90 days)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "At ~${profile.serumEstimatedDays} days per bottle, about $totalBottles bottles cover 90 days ($extraBottles more after your first bottle). Price is not listed here as it isn't shown on the product page.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    if (profile.product.usesGummies) {
                        Text(
                            text = "Gummies 90-day cost comparison (planning idea)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        gummyRefillOptions.forEach { option ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (option.isBestValue) {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.background
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (option.isBestValue) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = option.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = option.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (option.highlight != null) {
                                        Text(
                                            text = option.highlight,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Planning idea only, not a purchase link. ${ProductCatalog.PRICE_CHANGE_NOTE}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
