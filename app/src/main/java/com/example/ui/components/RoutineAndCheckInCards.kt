package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CheckInEntry
import com.example.data.DailyLogEntry
import com.example.data.DateUtils
import com.example.data.HairFallLevel
import com.example.data.JourneyProfile
import com.example.data.ProductCatalog
import com.example.data.ProgressStatus
import com.example.data.ReactionEntry
import com.example.data.ReactionType

@Composable
fun DailyRoutineCard(
    profile: JourneyProfile,
    todayDayNumber: Int,
    todayLog: DailyLogEntry,
    streakDays: Int,
    completedDaysCount: Int,
    onToggleSerumMorning: () -> Unit,
    onToggleSerumNight: () -> Unit,
    onToggleGummy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isFutureStart = todayDayNumber < 1
    val isTodayComplete = todayLog.isCompleteFor(profile.product)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_routine_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Today's Routine",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (streakDays > 0) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (streakDays > 0) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "$streakDays-day streak",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (streakDays > 0) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }

            if (isFutureStart) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                ) {
                    Text(
                        text = "Your routine starts on ${DateUtils.formatDisplay(profile.startDateIso)} (in ${1 - todayDayNumber} day(s)). Here is your daily checklist once you begin:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            } else {
                Text(
                    text = if (isTodayComplete) {
                        "Aaj ka routine complete! $completedDaysCount total day(s) logged."
                    } else {
                        "Bas roz lagate rahein — a day counts as complete once all today's steps are ticked."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isTodayComplete) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }

            if (profile.product.usesSerum) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Serum Roll-On (${profile.serumConcern})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    RoutineCheckRow(
                        checked = todayLog.serumMorning,
                        enabled = !isFutureStart,
                        label = "Morning — 2 min scalp massage",
                        onToggle = onToggleSerumMorning,
                        testTag = "checkbox_serum_morning",
                    )
                    RoutineCheckRow(
                        checked = todayLog.serumNight,
                        enabled = !isFutureStart,
                        label = "Night — 2 min scalp massage",
                        onToggle = onToggleSerumNight,
                        testTag = "checkbox_serum_night",
                    )
                    Text(
                        text = ProductCatalog.SERUM_INSTRUCTIONS,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (profile.product.usesGummies) {
                if (profile.product.usesSerum) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Biotin Hair Gummies (${profile.gummyConcern})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    RoutineCheckRow(
                        checked = todayLog.gummyAfterMeal,
                        enabled = !isFutureStart,
                        label = "1 gummy — after any meal",
                        onToggle = onToggleGummy,
                        testTag = "checkbox_gummy_meal",
                    )
                    Text(
                        text = "${ProductCatalog.GUMMY_INSTRUCTIONS} ${ProductCatalog.GUMMY_INGREDIENTS_NOTE}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RoutineCheckRow(
    checked: Boolean,
    enabled: Boolean,
    label: String,
    onToggle: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (checked) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        } else {
            MaterialTheme.colorScheme.background
        },
        border = BorderStroke(
            1.dp,
            if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(enabled = enabled, role = Role.Checkbox, onClick = onToggle)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheckInAndProgressCard(
    profile: JourneyProfile,
    checkIns: List<CheckInEntry>,
    progressStatus: ProgressStatus,
    nextCheckInDueInDays: Int,
    firstPhotoCheckIn: CheckInEntry?,
    latestPhotoCheckIn: CheckInEntry?,
    firstPhotoBitmap: Bitmap?,
    latestPhotoBitmap: Bitmap?,
    onAddCheckIn: (HairFallLevel, String, Uri?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showForm by remember { mutableStateOf(false) }
    var selectedHairFall by remember { mutableStateOf(HairFallLevel.MEDIUM) }
    var noteText by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pickedPhotoUri = uri
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("checkin_progress_card"),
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
                        imageVector = Icons.Outlined.TrendingUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Check-ins & Honest Progress",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Honest Progress Status Box
            val statusBg = when (progressStatus) {
                ProgressStatus.IMPROVING -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ProgressStatus.STEADY -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ProgressStatus.HIGHER_LATELY -> MaterialTheme.colorScheme.tertiaryContainer
                ProgressStatus.TOO_EARLY -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            }
            val statusTextColor = when (progressStatus) {
                ProgressStatus.IMPROVING -> MaterialTheme.colorScheme.onSecondaryContainer
                ProgressStatus.STEADY -> MaterialTheme.colorScheme.onPrimaryContainer
                ProgressStatus.HIGHER_LATELY -> MaterialTheme.colorScheme.onTertiaryContainer
                ProgressStatus.TOO_EARLY -> MaterialTheme.colorScheme.onSurface
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = statusBg,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Trend from your logs: ${progressStatus.label}",
                        style = MaterialTheme.typography.titleSmall,
                        color = statusTextColor,
                    )
                    Text(
                        text = progressStatus.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = statusTextColor.copy(alpha = 0.9f),
                    )
                    Text(
                        text = "Season, stress, and illness can change hair fall, and results vary from person to person.",
                        style = MaterialTheme.typography.bodySmall,
                        color = statusTextColor.copy(alpha = 0.85f),
                    )
                    Text(
                        text = "Note on continuing: some users noticed hair density drop after stopping, so plan ahead if you decide to keep going.",
                        style = MaterialTheme.typography.bodySmall,
                        color = statusTextColor.copy(alpha = 0.85f),
                    )
                }
            }

            // Due status + Log CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "2-week check-ins",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (nextCheckInDueInDays == 0) {
                            "Check-in due today"
                        } else {
                            "Next check-in in $nextCheckInDueInDays day(s)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = { showForm = !showForm },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_checkin_form_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FactCheck,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (showForm) "Close" else "Log check-in")
                }
            }

            AnimatedVisibility(visible = showForm) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Hair lost when combing or washing today",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HairFallLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = selectedHairFall == level,
                                    onClick = { selectedHairFall = level },
                                    label = { Text(level.label) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("hairfall_chip_${level.name.lowercase()}"),
                                )
                            }
                        }

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            label = { Text("Optional note (stress, wash day, baby hair)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkin_note_input"),
                            minLines = 2,
                            maxLines = 3,
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("pick_checkin_photo_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddAPhoto,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (pickedPhotoUri == null) "Add parting photo" else "Change photo")
                            }

                            if (pickedPhotoUri != null) {
                                Text(
                                    text = "Photo ready (shrunk locally)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onAddCheckIn(selectedHairFall, noteText, pickedPhotoUri)
                                noteText = ""
                                pickedPhotoUri = null
                                showForm = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_checkin_button"),
                        ) {
                            Text("Save check-in on device")
                        }
                    }
                }
            }

            // Side-by-side First vs Latest parting/hairline photos
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = "Parting / Hairline Photo Comparison",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (firstPhotoCheckIn == null) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "No photos yet. Adding a well-lit parting or hairline photo every 2 weeks lets you compare Day 1 against later months side by side.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PhotoCompareTile(
                        title = "First photo",
                        entry = firstPhotoCheckIn,
                        bitmap = firstPhotoBitmap,
                        startDateIso = profile.startDateIso,
                        modifier = Modifier.weight(1f),
                    )
                    if (latestPhotoCheckIn != null) {
                        PhotoCompareTile(
                            title = "Latest photo",
                            entry = latestPhotoCheckIn,
                            bitmap = latestPhotoBitmap,
                            startDateIso = profile.startDateIso,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Text(
                                    text = "Add a 2nd photo in your next check-in to compare side by side.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // Recent check-in entries list
            if (checkIns.isEmpty()) {
                Text(
                    text = "No check-ins logged yet. Your first 2-week check-in creates a baseline.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Recent check-ins (${checkIns.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    checkIns.asReversed().take(4).forEach { ci ->
                        val dayNum = DateUtils.journeyDayNumber(profile.startDateIso, ci.dateIso)
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "${DateUtils.formatShort(ci.dateIso)} (Day ${dayNum.coerceAtLeast(1)})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Hair fall: ${ci.hairFall.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                if (ci.note.isNotBlank()) {
                                    Text(
                                        text = ci.note,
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
}

@Composable
private fun PhotoCompareTile(
    title: String,
    entry: CheckInEntry,
    bitmap: Bitmap?,
    startDateIso: String,
    modifier: Modifier = Modifier,
) {
    val dayNum = DateUtils.journeyDayNumber(startDateIso, entry.dateIso).coerceAtLeast(1)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "$title from ${DateUtils.formatDisplay(entry.dateIso)}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = "Loading…",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = "$title · ${DateUtils.formatShort(entry.dateIso)} (Day $dayNum)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReactionLogCard(
    profile: JourneyProfile,
    reactions: List<ReactionEntry>,
    onAddReaction: (ReactionType, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedType by remember { mutableStateOf<ReactionType?>(null) }
    var noteText by remember { mutableStateOf("") }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("reaction_log_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Healing,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Scalp & Skin Reaction Log",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Text(
                text = "Noticing itching, dry scalp, acne, or extra shedding? Log it here for calm next steps.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ReactionType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = {
                            selectedType = if (selectedType == type) null else type
                        },
                        label = { Text(type.label) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("reaction_chip_${type.name.lowercase()}"),
                    )
                }
            }

            val activeType = selectedType
            AnimatedVisibility(visible = activeType != null) {
                if (activeType != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = ProductCatalog.reactionGuidance(activeType),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                        }

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            label = { Text("Optional details (when it started, mild/strong)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reaction_note_input"),
                            maxLines = 2,
                        )

                        Button(
                            onClick = {
                                onAddReaction(activeType, noteText)
                                noteText = ""
                                selectedType = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_reaction_button"),
                        ) {
                            Text("Save ${activeType.label.lowercase()} observation")
                        }
                    }
                }
            }

            if (reactions.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "Logged observations (${reactions.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                reactions.take(4).forEach { rx ->
                    val dayNum = DateUtils.journeyDayNumber(profile.startDateIso, rx.dateIso).coerceAtLeast(1)
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = rx.type.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${DateUtils.formatShort(rx.dateIso)} (Day $dayNum)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (rx.note.isNotBlank()) {
                                Text(
                                    text = rx.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = ProductCatalog.reactionGuidance(rx.type),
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
