package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.GummyPackSize
import com.example.data.JourneyProfile
import com.example.data.ProductCatalog
import com.example.data.ProductSelection
import com.example.data.SerumSize

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialProfile: JourneyProfile?,
    isEditingExisting: Boolean,
    onComplete: (JourneyProfile) -> Unit,
    onTryDemo: () -> Unit,
    onCancelEdit: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    var selectedProduct by remember(initialProfile) {
        mutableStateOf(initialProfile?.product ?: ProductSelection.SERUM)
    }
    var serumConcern by remember(initialProfile) {
        mutableStateOf(initialProfile?.serumConcern ?: ProductCatalog.serumConcerns.first())
    }
    var gummyConcern by remember(initialProfile) {
        mutableStateOf(initialProfile?.gummyConcern ?: ProductCatalog.gummyConcerns.first())
    }
    var serumSize by remember(initialProfile) {
        mutableStateOf(initialProfile?.serumSize ?: SerumSize.ML_25)
    }
    var serumEstimatedDays by remember(initialProfile) {
        mutableIntStateOf(initialProfile?.serumEstimatedDays ?: SerumSize.ML_25.defaultEstimatedDays)
    }
    var gummyPack by remember(initialProfile) {
        mutableStateOf(initialProfile?.gummyPack ?: GummyPackSize.PACK_30)
    }
    var startDateIso by remember(initialProfile) {
        mutableStateOf(initialProfile?.startDateIso ?: DateUtils.todayIso())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Calm header (no marketing landing page)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Spa,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(24.dp),
                    )
                }
                Column {
                    Text(
                        text = if (isEditingExisting) "Update your routine" else "Hair Journey",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "90-Day Companion · Stays on your device",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (!isEditingExisting) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Want to preview a 90-day journey first?",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onTryDemo,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("try_demo_button_onboarding"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Try demo data")
                        }
                    }
                }
            }

            // 1. Product selection
            SetupSectionCard(stepNumber = "1", title = "What are you using?") {
                ProductSelection.entries.forEach { option ->
                    SelectableRadioRow(
                        selected = selectedProduct == option,
                        title = option.label,
                        subtitle = when (option) {
                            ProductSelection.SERUM -> "Twice daily · 2 min scalp massage"
                            ProductSelection.GUMMIES -> "1 gummy daily · after any meal"
                            ProductSelection.BOTH -> "Track both serum and gummies together"
                        },
                        onClick = { selectedProduct = option },
                        testTag = "product_option_${option.name.lowercase()}",
                    )
                }
            }

            // 2. Concern options (exact wording from product pages)
            SetupSectionCard(stepNumber = "2", title = "What is your main concern?") {
                if (selectedProduct.usesSerum) {
                    if (selectedProduct == ProductSelection.BOTH) {
                        Text(
                            text = "Serum Roll-On concern",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    ProductCatalog.serumConcerns.forEach { concern ->
                        SelectableRadioRow(
                            selected = serumConcern == concern,
                            title = concern,
                            subtitle = null,
                            onClick = { serumConcern = concern },
                            testTag = "serum_concern_${concern.hashCode()}",
                        )
                    }
                }

                if (selectedProduct.usesGummies) {
                    if (selectedProduct == ProductSelection.BOTH) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Biotin Gummies stage",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    ProductCatalog.gummyConcerns.forEach { concern ->
                        SelectableRadioRow(
                            selected = gummyConcern == concern,
                            title = concern,
                            subtitle = null,
                            onClick = { gummyConcern = concern },
                            testTag = "gummy_concern_${concern.hashCode()}",
                        )
                    }
                }
            }

            // 3. Pack size + editable serum days
            SetupSectionCard(stepNumber = "3", title = "Which pack did you start with?") {
                if (selectedProduct.usesSerum) {
                    Text(
                        text = "Serum Roll-On bottle size",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SerumSize.entries.forEach { size ->
                            FilterChip(
                                selected = serumSize == size,
                                onClick = {
                                    serumSize = size
                                    serumEstimatedDays = size.defaultEstimatedDays
                                },
                                label = { Text(size.label) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("serum_size_${size.ml}"),
                            )
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "My bottle lasts about (est.):",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { serumEstimatedDays = (serumEstimatedDays - 1).coerceAtLeast(10) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("onboarding_serum_days_minus"),
                                    ) {
                                        Icon(Icons.Outlined.Remove, contentDescription = "Decrease estimated days")
                                    }
                                    Text(
                                        text = "$serumEstimatedDays days",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    IconButton(
                                        onClick = { serumEstimatedDays = (serumEstimatedDays + 1).coerceAtMost(120) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("onboarding_serum_days_plus"),
                                    ) {
                                        Icon(Icons.Outlined.Add, contentDescription = "Increase estimated days")
                                    }
                                }
                            }
                            Text(
                                text = "Bottle days are not stated on the page. 25 mL ≈ 28 days (customer reports); 50 mL ≈ 56 days (assumption).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                if (selectedProduct.usesGummies) {
                    if (selectedProduct == ProductSelection.BOTH) {
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(
                        text = "Biotin Gummies pack (1 gummy/day)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GummyPackSize.entries.forEach { pack ->
                            FilterChip(
                                selected = gummyPack == pack,
                                onClick = { gummyPack = pack },
                                label = { Text("${pack.count} gummies") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("gummy_pack_${pack.count}"),
                            )
                        }
                    }
                }
            }

            // 4. Start date
            SetupSectionCard(stepNumber = "4", title = "When did you start (or plan to start)?") {
                val todayIso = DateUtils.todayIso()
                val yesterdayIso = DateUtils.offsetFromTodayIso(-1)

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = startDateIso == todayIso,
                        onClick = { startDateIso = todayIso },
                        label = { Text("Today") },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("start_date_today"),
                    )
                    FilterChip(
                        selected = startDateIso == yesterdayIso,
                        onClick = { startDateIso = yesterdayIso },
                        label = { Text("Yesterday") },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("start_date_yesterday"),
                    )
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("start_date_pick_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(DateUtils.formatDisplay(startDateIso))
                    }
                }

                val dayNumber = DateUtils.journeyDayNumber(startDateIso, todayIso)
                if (dayNumber < 1) {
                    Text(
                        text = "Future start date selected — your 90-day timeline will begin in ${1 - dayNumber} day(s).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            // Primary action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (isEditingExisting && onCancelEdit != null) {
                    OutlinedButton(
                        onClick = onCancelEdit,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("cancel_setup_button"),
                    ) {
                        Text("Cancel")
                    }
                }
                Button(
                    onClick = {
                        onComplete(
                            JourneyProfile(
                                product = selectedProduct,
                                serumConcern = serumConcern,
                                gummyConcern = gummyConcern,
                                serumSize = serumSize,
                                serumEstimatedDays = serumEstimatedDays,
                                gummyPack = gummyPack,
                                startDateIso = startDateIso,
                            ),
                        )
                    },
                    modifier = Modifier
                        .weight(1.6f)
                        .height(52.dp)
                        .testTag("start_timeline_button"),
                ) {
                    Text(
                        text = if (isEditingExisting) "Save changes" else "Start my 90-day timeline",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Text(
                text = "${ProductCatalog.PRODUCT_PAGE_NOTE} Suitable for women above 18 per the product page.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.isoToEpochMillis(startDateIso),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            startDateIso = DateUtils.epochMillisToIso(millis)
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("Set date")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun SetupSectionCard(
    stepNumber: String,
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = stepNumber,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            content()
        }
    }
}

@Composable
private fun SelectableRadioRow(
    selected: Boolean,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.background
        },
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(role = Role.RadioButton, onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            RadioButton(selected = selected, onClick = null)
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
