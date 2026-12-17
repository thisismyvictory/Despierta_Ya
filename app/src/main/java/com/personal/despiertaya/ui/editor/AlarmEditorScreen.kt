package com.personal.despiertaya.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.personal.despiertaya.data.model.ChallengeType
import com.personal.despiertaya.data.model.MathDifficulty
import com.personal.despiertaya.ui.components.WheelTimePickerSection
import com.personal.despiertaya.ui.home.HomeViewModel
import com.personal.despiertaya.ui.theme.CardBorder
import com.personal.despiertaya.ui.theme.CardSlate
import com.personal.despiertaya.ui.theme.CoralRed
import com.personal.despiertaya.ui.theme.MidnightBg
import com.personal.despiertaya.ui.theme.MintGreen
import com.personal.despiertaya.ui.theme.SurfaceElevated
import com.personal.despiertaya.ui.theme.TextPrimary
import com.personal.despiertaya.ui.theme.TextSecondary
import java.time.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmEditorScreen(
    alarmId: Long,
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit
) {
    LaunchedEffect(alarmId) {
        viewModel.loadAlarmForEdit(alarmId)
    }

    val loadedAlarm by viewModel.selectedAlarmForEdit.collectAsState()
    val barcodeSettings by viewModel.barcodeSettings.collectAsState()
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary

    Scaffold(
        containerColor = MidnightBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (alarmId <= 0L) "Nueva alarma" else "Editar alarma",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    if (alarmId > 0L) {
                        IconButton(onClick = { viewModel.deleteAlarm(alarmId, onBack) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar alarma",
                                tint = CoralRed
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightBg)
            )
        }
    ) { innerPadding ->
        val baseAlarm = loadedAlarm
        if (baseAlarm == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = accent)
            }
            return@Scaffold
        }

        var selectedHour24 by remember(baseAlarm.id) { mutableIntStateOf(baseAlarm.hour) }
        var selectedMinute by remember(baseAlarm.id) { mutableIntStateOf(baseAlarm.minute) }
        var label by remember(baseAlarm.id) { mutableStateOf(baseAlarm.label) }
        var daysMask by remember(baseAlarm.id) { mutableIntStateOf(baseAlarm.daysOfWeekMask) }
        var vibrate by remember(baseAlarm.id) { mutableStateOf(baseAlarm.vibrate) }
        var challengeType by remember(baseAlarm.id) { mutableStateOf(baseAlarm.challengeType) }
        var mathDifficulty by remember(baseAlarm.id) { mutableStateOf(baseAlarm.mathDifficulty) }
        var repetitions by remember(baseAlarm.id) { mutableIntStateOf(baseAlarm.repetitions.coerceIn(1, 5)) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            WheelTimePickerSection(
                hour24 = baseAlarm.hour,
                minute = baseAlarm.minute,
                daysOfWeekMask = daysMask,
                onTimeChanged = { newHour24, newMinute ->
                    selectedHour24 = newHour24
                    selectedMinute = newMinute
                }
            )

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Etiqueta (opcional)") },
                placeholder = { Text("Ej. Despertar para entrenar") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = accent,
                    unfocusedLabelColor = TextSecondary
                )
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Repetir días",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val days = listOf(
                        DayOfWeek.MONDAY to "L",
                        DayOfWeek.TUESDAY to "M",
                        DayOfWeek.WEDNESDAY to "X",
                        DayOfWeek.THURSDAY to "J",
                        DayOfWeek.FRIDAY to "V",
                        DayOfWeek.SATURDAY to "S",
                        DayOfWeek.SUNDAY to "D"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        days.forEach { (day, short) ->
                            val bit = 1 shl (day.value - 1)
                            val selected = (daysMask and bit) != 0
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) accent else SurfaceElevated)
                                    .border(1.dp, if (selected) accent else CardBorder, CircleShape)
                                    .clickable { daysMask = daysMask xor bit },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = short,
                                    color = if (selected) onAccent else TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Vibración continua",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Switch(
                        checked = vibrate,
                        onCheckedChange = { vibrate = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = onAccent,
                            checkedTrackColor = accent,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = CardBorder
                        )
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Reto obligatorio para apagar",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    ChallengeType.entries.forEach { type ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { challengeType = type }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = challengeType == type,
                                onClick = { challengeType = type },
                                colors = RadioButtonDefaults.colors(selectedColor = accent)
                            )
                            Column(modifier = Modifier.padding(start = 6.dp)) {
                                Text(
                                    text = type.displayName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = type.shortDescription,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    if (challengeType == ChallengeType.MATH) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Dificultad de matemáticas (3 operaciones por ejercicio)",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        MathDifficulty.entries.forEach { diff ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { mathDifficulty = diff }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = mathDifficulty == diff,
                                    onClick = { mathDifficulty = diff },
                                    colors = RadioButtonDefaults.colors(selectedColor = MintGreen)
                                )
                                Column(modifier = Modifier.padding(start = 4.dp)) {
                                    Text(diff.displayName, color = TextPrimary, fontWeight = FontWeight.Medium)
                                    Text(diff.example, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            }
                        }
                    }

                    if (challengeType == ChallengeType.BARCODE && barcodeSettings.codeValue.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Aún no has guardado ningún código de barras o QR en Ajustes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoralRed
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(onClick = onOpenSettings) {
                            Text("Ir a Ajustes para guardar código", color = accent)
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Repeticiones seguidas (1 a 5)",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (1..5).forEach { count ->
                            val selected = repetitions == count
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) accent else SurfaceElevated)
                                    .border(1.dp, if (selected) accent else CardBorder, RoundedCornerShape(12.dp))
                                    .clickable { repetitions = count },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$count",
                                    color = if (selected) onAccent else TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val toSave = baseAlarm.copy(
                        id = if (alarmId <= 0L) 0L else alarmId,
                        hour = selectedHour24,
                        minute = selectedMinute,
                        label = label.trim(),
                        isEnabled = true,
                        daysOfWeekMask = daysMask,
                        vibrate = vibrate,
                        challengeType = challengeType,
                        mathDifficulty = mathDifficulty,
                        repetitions = repetitions
                    )
                    viewModel.saveAlarm(toSave, onBack)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = onAccent
                )
            ) {
                Text(
                    text = "Guardar alarma",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
