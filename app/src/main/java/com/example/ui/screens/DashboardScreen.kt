package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DailyLogEntry
import com.example.data.HairFallLevel
import com.example.data.ProductCatalog
import com.example.data.ReactionType
import com.example.ui.JourneyUiState
import com.example.ui.components.CheckInAndProgressCard
import com.example.ui.components.DailyRoutineCard
import com.example.ui.components.NinetyDayTrackCard
import com.example.ui.components.ReactionLogCard
import com.example.ui.components.SupplyAndRefillCard
import android.net.Uri

@Composable
fun DashboardScreen(
    uiState: JourneyUiState,
    onToggleSerumMorning: () -> Unit,
    onToggleSerumNight: () -> Unit,
    onToggleGummy: () -> Unit,
    onAdjustSerumDays: (Int) -> Unit,
    onAddCheckIn: (HairFallLevel, String, Uri?) -> Unit,
    onAddReaction: (ReactionType, String) -> Unit,
    onEditSetup: () -> Unit,
    onLoadDemoData: () -> Unit,
    onResetData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = uiState.data.profile ?: return
    val supplySummary = uiState.supplySummary ?: return
    val todayLog = uiState.data.dailyLogs[uiState.todayIso] ?: DailyLogEntry(dateIso = uiState.todayIso)

    var showResetConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Quiet top header
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Hair Journey",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            if (uiState.data.isDemo) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Text(
                                        text = "Demo",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = "90-Day Companion",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    TextButton(
                        onClick = onEditSetup,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("edit_setup_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Edit")
                    }
                }
            }

            if (uiState.storageFallbackActive) {
                item(key = "storage_fallback_notice") {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "Device storage is currently unavailable — your journey is kept in memory for this session.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            // 1. Memorable Hero Element: 90-Day Track + Amber Supply Bar
            item(key = "ninety_day_track") {
                NinetyDayTrackCard(
                    profile = profile,
                    todayDayNumber = uiState.todayDayNumber,
                    currentPhase = uiState.currentPhase,
                    supplySummary = supplySummary,
                )
            }

            // 2. Daily Routine Card
            item(key = "daily_routine") {
                DailyRoutineCard(
                    profile = profile,
                    todayDayNumber = uiState.todayDayNumber,
                    todayLog = todayLog,
                    streakDays = uiState.streakDays,
                    completedDaysCount = uiState.completedDaysCount,
                    onToggleSerumMorning = onToggleSerumMorning,
                    onToggleSerumNight = onToggleSerumNight,
                    onToggleGummy = onToggleGummy,
                )
            }

            // 3. Supply Meter & Plan My Refill
            item(key = "supply_and_refill") {
                SupplyAndRefillCard(
                    profile = profile,
                    supplySummary = supplySummary,
                    gummyRefillOptions = uiState.gummyRefillOptions,
                    serumBottlesFor90Days = uiState.serumBottlesFor90Days,
                    onAdjustSerumDays = onAdjustSerumDays,
                )
            }

            // 4. 2-Week Check-ins, Side-by-Side Photos & Honest Progress
            item(key = "checkins_progress") {
                CheckInAndProgressCard(
                    profile = profile,
                    checkIns = uiState.data.checkIns,
                    progressStatus = uiState.progressStatus,
                    nextCheckInDueInDays = uiState.nextCheckInDueInDays,
                    firstPhotoCheckIn = uiState.firstPhotoCheckIn,
                    latestPhotoCheckIn = uiState.latestPhotoCheckIn,
                    firstPhotoBitmap = uiState.firstPhotoBitmap,
                    latestPhotoBitmap = uiState.latestPhotoBitmap,
                    onAddCheckIn = onAddCheckIn,
                )
            }

            // 5. Reaction Log
            item(key = "reaction_log") {
                ReactionLogCard(
                    profile = profile,
                    reactions = uiState.data.reactions,
                    onAddReaction = onAddReaction,
                )
            }

            // Privacy, Demo, Reset & Product Page Note Footer
            item(key = "footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Your photos and logs stay on your device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Text(
                        text = ProductCatalog.PRODUCT_PAGE_NOTE,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onLoadDemoData,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("try_demo_button_footer"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Try demo data")
                        }
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("reset_data_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Reset my data",
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset my data?") },
            text = {
                Text("This clears your routine setup, daily streaks, check-ins, photos, and reaction logs from this device.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetData()
                    },
                    modifier = Modifier.testTag("confirm_reset_button"),
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Keep data")
                }
            },
        )
    }
}
