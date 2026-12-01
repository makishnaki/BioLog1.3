package com.diary.biolog13.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.diary.biolog13.ui.components.BigActionButton
import com.diary.biolog13.ui.theme.NormalGreenText
import com.diary.biolog13.viewmodel.MainViewModel

@Composable
fun ProfileScreen(viewModel: MainViewModel) {
    val profile by viewModel.userProfile.collectAsState()

    var nickname by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var isSavedMessageVisible by remember { mutableStateOf(false) }

    LaunchedEffect(profile) {
        nickname = profile.nickname
        age = profile.age
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Профиль пациента",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Эти данные хранятся только на вашем телефоне и добавляются в заголовок PDF-отчета для врача.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = {
                        nickname = it
                        isSavedMessageVisible = false
                    },
                    label = { Text("Ваше имя или никнейм", style = MaterialTheme.typography.bodyMedium) },
                    textStyle = MaterialTheme.typography.titleMedium,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = age,
                    onValueChange = {
                        age = it.filter { c -> c.isDigit() }.take(3)
                        isSavedMessageVisible = false
                    },
                    label = { Text("Возраст (полных лет)", style = MaterialTheme.typography.bodyMedium) },
                    placeholder = { Text("Например: 64", style = MaterialTheme.typography.bodyLarge) },
                    textStyle = MaterialTheme.typography.titleMedium,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                BigActionButton(
                    text = "СОХРАНИТЬ ДАННЫЕ",
                    icon = Icons.Default.Save,
                    onClick = {
                        viewModel.saveUserProfile(nickname, age)
                        isSavedMessageVisible = true
                    }
                )

                if (isSavedMessageVisible) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Данные сохранены!",
                        style = MaterialTheme.typography.titleMedium,
                        color = NormalGreenText
                    )
                }
            }
        }
    }
}
