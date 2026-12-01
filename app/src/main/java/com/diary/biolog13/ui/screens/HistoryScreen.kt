package com.diary.biolog13.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.diary.biolog13.data.local.MeasurementEntity
import com.diary.biolog13.ui.components.BigActionButton
import com.diary.biolog13.ui.theme.AlertRed
import com.diary.biolog13.ui.theme.AlertRedContainer
import com.diary.biolog13.ui.theme.PrimaryGreen
import com.diary.biolog13.ui.theme.SecondaryTeal
import com.diary.biolog13.utils.PdfGenerator
import com.diary.biolog13.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(viewModel: MainViewModel) {
    val measurements by viewModel.allMeasurements.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    val context = LocalContext.current
    val medications by viewModel.allMedications.collectAsState()

    var editingMeasurement by remember { mutableStateOf<MeasurementEntity?>(null) }
    var deletingMeasurement by remember { mutableStateOf<MeasurementEntity?>(null) }

    val thirtyDaysMillis = 30L * 24 * 60 * 60 * 1000
    val monthAgo = System.currentTimeMillis() - thirtyDaysMillis
    val lastMonthMeasurements = measurements.filter { it.timestamp >= monthAgo }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "История и отчеты",
                style = MaterialTheme.typography.headlineLarge
            )
        }

        item {
            BigActionButton(
                text = "ОТПРАВИТЬ ОТЧЕТ ВРАЧУ (PDF)",
                icon = Icons.Default.Share,
                enabled = lastMonthMeasurements.isNotEmpty() || medications.isNotEmpty(),
                onClick = {
                    PdfGenerator.generateAndSharePdf(
                        context = context,
                        profile = profile,
                        measurements = lastMonthMeasurements.reversed(),
                        medications = medications
                    )
                }
            )
        }


        if (lastMonthMeasurements.size >= 2) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "График давления за месяц",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Красная пунктирная линия — порог 140 мм рт.ст.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AlertRed
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        BloodPressureChart(measurements = lastMonthMeasurements.reversed())
                    }
                }
            }
        }

        item {
            Text(
                text = "Все записи (${measurements.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (measurements.isEmpty()) {
            item {
                Text(
                    text = "Записей пока нет.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            items(measurements) { item ->
                HistoryMeasurementCard(
                    item = item,
                    onEdit = { editingMeasurement = item },
                    onDelete = { deletingMeasurement = item }
                )
            }
        }
    }

    if (editingMeasurement != null) {
        AddMeasurementDialog(
            existingMeasurement = editingMeasurement,
            onDismiss = { editingMeasurement = null },
            onSave = { sys, dia, pulse, mood, tags ->
                viewModel.validateAndSaveMeasurement(
                    systolicStr = sys,
                    diastolicStr = dia,
                    pulseStr = pulse,
                    moodIndex = mood,
                    tags = tags,
                    existingMeasurement = editingMeasurement
                )
            }
        )
    }
    if (deletingMeasurement != null) {
        AlertDialog(
            onDismissRequest = { deletingMeasurement = null },
            title = {
                Text(
                    text = "Удалить запись?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Замер ${deletingMeasurement!!.systolic}/${deletingMeasurement!!.diastolic} будет удален без возможности восстановления.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteMeasurement(deletingMeasurement!!)
                        deletingMeasurement = null
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = "УДАЛИТЬ",
                        color = AlertRed,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletingMeasurement = null },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = "ОТМЕНА",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }
}

@Composable
private fun BloodPressureChart(measurements: List<MeasurementEntity>) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        val minVal = 40f
        val maxVal = 220f
        val range = maxVal - minVal

        val dangerY = size.height - ((140f - minVal) / range) * size.height
        drawLine(
            color = AlertRed,
            start = Offset(0f, dangerY),
            end = Offset(size.width, dangerY),
            strokeWidth = 4f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
        )

        val stepX = size.width / (measurements.size - 1).coerceAtLeast(1)

        val sysPath = Path()
        val diaPath = Path()

        measurements.forEachIndexed { index, m ->
            val x = index * stepX
            val ySys = size.height - ((m.systolic - minVal) / range) * size.height
            val yDia = size.height - ((m.diastolic - minVal) / range) * size.height

            if (index == 0) {
                sysPath.moveTo(x, ySys)
                diaPath.moveTo(x, yDia)
            } else {
                sysPath.lineTo(x, ySys)
                diaPath.lineTo(x, yDia)
            }

            val pointColor = if (m.systolic >= 140 || m.diastolic >= 90) AlertRed else PrimaryGreen
            drawCircle(color = pointColor, radius = 8f, center = Offset(x, ySys))
            drawCircle(color = SecondaryTeal, radius = 6f, center = Offset(x, yDia))
        }

        drawPath(path = sysPath, color = PrimaryGreen, style = Stroke(width = 5f))
        drawPath(path = diaPath, color = SecondaryTeal, style = Stroke(width = 4f))
    }
}

@Composable
private fun HistoryMeasurementCard(
    item: MeasurementEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isHigh = item.systolic >= 140 || item.diastolic >= 90
    val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(item.timestamp))
    val moods = listOf("😟 Плохо", "😐 Нормально", "🙂 Хорошо")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(
            containerColor = if (isHigh) AlertRedContainer else Color.White
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${item.systolic} / ${item.diastolic}",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isHigh) AlertRed else MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Пульс: ${item.pulse}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$dateStr • ${moods.getOrElse(item.moodIndex) { "" }}",
                style = MaterialTheme.typography.bodyLarge
            )
            if (item.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Теги: ${item.tags}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Изменить", style = MaterialTheme.typography.bodyMedium)
                }

                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AlertRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Удалить", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
