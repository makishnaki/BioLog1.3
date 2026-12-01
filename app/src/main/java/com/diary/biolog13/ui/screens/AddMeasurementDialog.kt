package com.diary.biolog13.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.diary.biolog13.data.local.MeasurementEntity
import com.diary.biolog13.ui.components.BigActionButton
import com.diary.biolog13.ui.components.MoodSelector

@Composable
fun AddMeasurementDialog(
    existingMeasurement: MeasurementEntity? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, List<String>) -> String?
) {
    var systolic by remember { mutableStateOf(existingMeasurement?.systolic?.toString() ?: "") }
    var diastolic by remember { mutableStateOf(existingMeasurement?.diastolic?.toString() ?: "") }
    var pulse by remember { mutableStateOf(existingMeasurement?.pulse?.toString() ?: "") }
    var selectedMood by remember { mutableIntStateOf(existingMeasurement?.moodIndex ?: 1) }
    var selectedTags by remember {
        mutableStateOf(
            existingMeasurement?.tags
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: listOf()
        )
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (existingMeasurement != null) "Изменить замер" else "Новый замер",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = systolic,
                        onValueChange = { if (it.length <= 3) systolic = it.filter { c -> c.isDigit() } },
                        label = { Text("Верхнее", style = MaterialTheme.typography.bodyMedium) },
                        placeholder = { Text("120", style = MaterialTheme.typography.bodyLarge) },
                        textStyle = MaterialTheme.typography.titleLarge,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = diastolic,
                        onValueChange = { if (it.length <= 3) diastolic = it.filter { c -> c.isDigit() } },
                        label = { Text("Нижнее", style = MaterialTheme.typography.bodyMedium) },
                        placeholder = { Text("80", style = MaterialTheme.typography.bodyLarge) },
                        textStyle = MaterialTheme.typography.titleLarge,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pulse,
                    onValueChange = { if (it.length <= 3) pulse = it.filter { c -> c.isDigit() } },
                    label = { Text("Пульс (уд/мин)", style = MaterialTheme.typography.bodyMedium) },
                    placeholder = { Text("70", style = MaterialTheme.typography.bodyLarge) },
                    textStyle = MaterialTheme.typography.titleLarge,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                MoodSelector(
                    selectedMoodIndex = selectedMood,
                    onMoodSelected = { selectedMood = it },
                    selectedTags = selectedTags,
                    onTagToggle = { tag ->
                        selectedTags = if (selectedTags.contains(tag)) {
                            selectedTags - tag
                        } else {
                            selectedTags + tag
                        }
                    }
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                BigActionButton(
                    text = if (existingMeasurement != null) "СОХРАНИТЬ ИЗМЕНЕНИЯ" else "СОХРАНИТЬ ЗАМЕР",
                    icon = Icons.Default.Check,
                    onClick = {
                        val error = onSave(systolic, diastolic, pulse, selectedMood, selectedTags)
                        if (error == null) {
                            onDismiss()
                        } else {
                            errorMessage = error
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ОТМЕНА", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
