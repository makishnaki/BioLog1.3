package com.diary.biolog13.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.diary.biolog13.data.local.MedicationEntity
import com.diary.biolog13.ui.components.BigActionButton
import com.diary.biolog13.ui.theme.AlertRed
import com.diary.biolog13.ui.theme.AlertRedContainer
import com.diary.biolog13.ui.theme.NormalGreenText
import com.diary.biolog13.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val measurements by viewModel.allMeasurements.collectAsState()
    val medications by viewModel.allMedications.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    val today = LocalDate.now().toString()

    val takenCount = medications.count { it.lastTakenDate == today }
    val totalCount = medications.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Здравствуйте, ${profile.nickname}!",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (totalCount > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "План лекарств на сегодня: $takenCount из $totalCount",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (takenCount == totalCount) NormalGreenText else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            BigActionButton(
                text = "ЗАПИСАТЬ ДАВЛЕНИЕ",
                icon = Icons.Default.Add,
                onClick = { showAddDialog = true }
            )
        }

        item {
            val lastMeasurement = measurements.firstOrNull()
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(
                    containerColor = if (lastMeasurement != null && (lastMeasurement.systolic >= 140 || lastMeasurement.diastolic >= 90)) {
                        AlertRedContainer
                    } else {
                        Color.White
                    }
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Последний замер",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (lastMeasurement != null) {
                        val isHigh = lastMeasurement.systolic >= 140 || lastMeasurement.diastolic >= 90
                        val timeStr = SimpleDateFormat("dd.MM в HH:mm", Locale.getDefault())
                            .format(Date(lastMeasurement.timestamp))

                        Text(
                            text = "${lastMeasurement.systolic} / ${lastMeasurement.diastolic} мм рт.ст.",
                            style = MaterialTheme.typography.headlineLarge,
                            color = if (isHigh) AlertRed else MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Пульс: ${lastMeasurement.pulse} уд/мин • $timeStr",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    } else {
                        Text(
                            text = "Замеров пока нет. Нажмите зеленую кнопку выше, чтобы добавить первый.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Лекарства на сегодня",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (medications.isEmpty()) {
            item {
                Text(
                    text = "Список лекарств пуст. Добавьте расписание во вкладке «Лекарства».",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(medications) { med ->
                MedicationTodayCard(
                    medication = med,
                    isTakenToday = med.lastTakenDate == today,
                    onMarkTaken = { viewModel.markMedicationAsTaken(med) }
                )
            }
        }
    }

    if (showAddDialog) {
        AddMeasurementDialog(
            onDismiss = { showAddDialog = false },
            onSave = { sys, dia, pulse, mood, tags ->
                viewModel.validateAndSaveMeasurement(sys, dia, pulse, mood, tags)
            }
        )
    }
}

@Composable
private fun MedicationTodayCard(
    medication: MedicationEntity,
    isTakenToday: Boolean,
    onMarkTaken: () -> Unit
) {
    val timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", medication.hour, medication.minute)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = timeFormatted,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                if (isTakenToday) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = NormalGreenText
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Принято",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = NormalGreenText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${medication.name} (${medication.dosage})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (!isTakenToday) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onMarkTaken,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("ПРИНЯЛ", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
