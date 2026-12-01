package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.MedicationCheckButton
import com.example.ui.components.WaterCupGauge
import com.example.ui.theme.LocalSeniorPalette

@Composable
fun DailyCareScreen(
    uiState: DailyCareUiState,
    onToggleMedication: (MedicationSlot) -> Unit,
    onAddWaterCup: () -> Unit,
    onRemoveWaterCup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSeniorPalette.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.ivoryBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        when (uiState) {
            DailyCareUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = palette.medDoneGreen,
                        modifier = Modifier.size(56.dp),
                        strokeWidth = 5.dp,
                    )
                }
            }

            is DailyCareUiState.Ready -> {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    val isExpandedWidth = maxWidth >= 720.dp

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = if (isExpandedWidth) 1000.dp else 600.dp),
                        ) {
                            DateHeaderCard(
                                formattedDate = uiState.formattedDate,
                                doneCount = uiState.medicationsDoneCount,
                                totalCount = uiState.totalMedications,
                                isAllDone = uiState.isAllMedicationsDone,
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            if (isExpandedWidth) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    MedicationSection(
                                        uiState = uiState,
                                        onToggleMedication = onToggleMedication,
                                        modifier = Modifier.weight(1f),
                                    )
                                    WaterTrackerSection(
                                        waterCups = uiState.waterCups,
                                        onAddWaterCup = onAddWaterCup,
                                        onRemoveWaterCup = onRemoveWaterCup,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            } else {
                                MedicationSection(
                                    uiState = uiState,
                                    onToggleMedication = onToggleMedication,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                Spacer(modifier = Modifier.height(28.dp))

                                WaterTrackerSection(
                                    waterCups = uiState.waterCups,
                                    onAddWaterCup = onAddWaterCup,
                                    onRemoveWaterCup = onRemoveWaterCup,
                                    modifier = Modifier.fillMaxWidth(),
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
private fun DateHeaderCard(
    formattedDate: String,
    doneCount: Int,
    totalCount: Int,
    isAllDone: Boolean,
) {
    val palette = LocalSeniorPalette.current
    val badgeBg by animateColorAsState(
        targetValue = if (isAllDone) palette.medDoneSoftBg else palette.ivoryCardWarm,
        label = "summary_badge_bg",
    )
    val badgeTextColor by animateColorAsState(
        targetValue = if (isAllDone) palette.medDoneSoftText else palette.inkSecondary,
        label = "summary_badge_text",
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = palette.ivoryCard,
        border = BorderStroke(2.dp, palette.ivoryBorder),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    tint = palette.medDoneGreen,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.headlineLarge,
                    color = palette.inkPrimary,
                    modifier = Modifier.testTag("today_date_text"),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = badgeBg,
                modifier = Modifier
                    .testTag("med_summary_badge")
                    .semantics(mergeDescendants = true) {},
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isAllDone) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = palette.medDoneSoftText,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = if (isAllDone) {
                            stringResource(R.string.med_all_done)
                        } else {
                            stringResource(R.string.med_summary_format, totalCount, doneCount)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun MedicationSection(
    uiState: DailyCareUiState.Ready,
    onToggleMedication: (MedicationSlot) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSeniorPalette.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            text = stringResource(R.string.med_section_title),
            style = MaterialTheme.typography.titleLarge,
            color = palette.inkPrimary,
            modifier = Modifier.padding(start = 4.dp),
        )

        MedicationCheckButton(
            label = stringResource(R.string.med_morning),
            icon = Icons.Rounded.WbTwilight,
            iconContentDescription = stringResource(R.string.cd_morning_icon),
            iconBackgroundColor = palette.morningIconBg,
            iconTintColor = palette.morningIconTint,
            isTaken = uiState.morningTaken,
            testTag = "med_button_morning",
            onClick = { onToggleMedication(MedicationSlot.MORNING) },
        )

        MedicationCheckButton(
            label = stringResource(R.string.med_lunch),
            icon = Icons.Rounded.WbSunny,
            iconContentDescription = stringResource(R.string.cd_lunch_icon),
            iconBackgroundColor = palette.lunchIconBg,
            iconTintColor = palette.lunchIconTint,
            isTaken = uiState.lunchTaken,
            testTag = "med_button_lunch",
            onClick = { onToggleMedication(MedicationSlot.LUNCH) },
        )

        MedicationCheckButton(
            label = stringResource(R.string.med_dinner),
            icon = Icons.Rounded.NightsStay,
            iconContentDescription = stringResource(R.string.cd_dinner_icon),
            iconBackgroundColor = palette.dinnerIconBg,
            iconTintColor = palette.dinnerIconTint,
            isTaken = uiState.dinnerTaken,
            testTag = "med_button_dinner",
            onClick = { onToggleMedication(MedicationSlot.DINNER) },
        )
    }
}

@Composable
private fun WaterTrackerSection(
    waterCups: Int,
    onAddWaterCup: () -> Unit,
    onRemoveWaterCup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSeniorPalette.current
    val haptics = LocalHapticFeedback.current
    val goalReached = waterCups >= 8

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = palette.waterCardBg,
        border = BorderStroke(2.dp, palette.waterCardBorder),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
        ) {
            Text(
                text = stringResource(R.string.water_section_title),
                style = MaterialTheme.typography.titleLarge,
                color = palette.inkPrimary,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
            ) {
                WaterCupGauge(
                    cups = waterCups,
                    goalCups = 8,
                    modifier = Modifier.size(width = 96.dp, height = 112.dp),
                )

                Spacer(modifier = Modifier.width(20.dp))

                Column(
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(R.string.water_cup_unit, waterCups),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.waterBlueDark,
                        modifier = Modifier.testTag("water_count_text"),
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (goalReached) {
                            stringResource(R.string.water_goal_reached)
                        } else {
                            stringResource(R.string.water_goal_hint)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (goalReached) palette.medDoneSoftText else palette.inkSecondary,
                    )
                }
            }

            if (waterCups > 0) {
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRemoveWaterCup()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("water_undo_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, palette.waterCardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.ivoryCard,
                        contentColor = palette.inkSecondary,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RemoveCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.water_undo_button),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAddWaterCup()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 84.dp)
                    .testTag("water_add_button"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.waterBlue,
                    contentColor = Color.White,
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 1.dp,
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalDrink,
                    contentDescription = stringResource(R.string.cd_water_drop),
                    modifier = Modifier.size(32.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.water_add_button),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
