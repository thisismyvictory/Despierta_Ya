package com.personal.despiertaya.ui.home

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.personal.despiertaya.data.model.AlarmEntity
import com.personal.despiertaya.data.model.ChallengeType
import com.personal.despiertaya.ui.theme.AccentDarkText
import com.personal.despiertaya.ui.theme.AccentPalette
import com.personal.despiertaya.ui.theme.CardBorder
import com.personal.despiertaya.ui.theme.CardSlate
import com.personal.despiertaya.ui.theme.CoralRed
import com.personal.despiertaya.ui.theme.MidnightBg
import com.personal.despiertaya.ui.theme.MintGreen
import com.personal.despiertaya.ui.theme.TabularTimeLarge
import com.personal.despiertaya.ui.theme.TextPrimary
import com.personal.despiertaya.ui.theme.TextSecondary
import com.personal.despiertaya.util.CriticalPermissionsState
import com.personal.despiertaya.util.PermissionHelper
import java.time.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onAddAlarm: () -> Unit,
    onEditAlarm: (Long) -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val alarms by viewModel.alarms.collectAsState()
    val nextAlarmText by viewModel.nextAlarmText.collectAsState()
    val accentPalette by viewModel.accentPalette.collectAsState()

    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary

    var showAccentDialog by remember { mutableStateOf(false) }

    var permissionsState by remember {
        mutableStateOf(PermissionHelper.checkCriticalPermissions(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionsState = PermissionHelper.checkCriticalPermissions(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        permissionsState = PermissionHelper.checkCriticalPermissions(context)
    }

    if (showAccentDialog) {
        AccentColorDialog(
            selectedPalette = accentPalette,
            onSelect = { palette ->
                viewModel.selectAccentPalette(palette)
            },
            onDismiss = { showAccentDialog = false }
        )
    }

    Scaffold(
        containerColor = MidnightBg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "DespiertaYa",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = nextAlarmText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (nextAlarmText.startsWith("Suena")) accent else TextSecondary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showAccentDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Color de acento",
                            tint = accent
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Ajustes",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightBg
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddAlarm,
                containerColor = accent,
                contentColor = onAccent
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva alarma")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!permissionsState.allGranted) {
                item(key = "permissions_card") {
                    PermissionsWarningCard(
                        state = permissionsState,
                        onGrantExactAlarm = {
                            context.startActivity(PermissionHelper.exactAlarmSettingsIntent(context))
                        },
                        onGrantNotifications = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                context.startActivity(PermissionHelper.notificationSettingsIntent(context))
                            }
                        },
                        onOpenNotificationSettings = {
                            context.startActivity(PermissionHelper.notificationSettingsIntent(context))
                        },
                        onGrantFullScreen = {
                            context.startActivity(PermissionHelper.fullScreenIntentSettingsIntent(context))
                        }
                    )
                }
            }

            if (alarms.isEmpty()) {
                item(key = "empty_state") {
                    EmptyAlarmsCard(onAddAlarm = onAddAlarm)
                }
            } else {
                items(alarms, key = { it.id }) { alarm ->
                    AlarmCard(
                        alarm = alarm,
                        onToggle = { enabled -> viewModel.toggleAlarm(alarm, enabled) },
                        onClick = { onEditAlarm(alarm.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun AccentColorDialog(
    selectedPalette: AccentPalette,
    onSelect: (AccentPalette) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSlate,
        title = {
            Text(
                text = "Color de acento",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Elige un tono nocturno descansado para la vista:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                AccentPalette.entries.forEach { palette ->
                    val isSelected = palette == selectedPalette
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(palette) }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(palette.color)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) TextPrimary else CardBorder,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Seleccionado",
                                    tint = AccentDarkText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = palette.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (isSelected) TextPrimary else TextSecondary,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Listo", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun PermissionsWarningCard(
    state: CriticalPermissionsState,
    onGrantExactAlarm: () -> Unit,
    onGrantNotifications: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onGrantFullScreen: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        border = BorderStroke(1.dp, CoralRed.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = CoralRed,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Permisos críticos requeridos",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Para que la alarma suene puntual y abra en pantalla bloqueada, concede los permisos faltantes:",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (!state.exactAlarmGranted) {
                PermissionActionRow(
                    label = "Alarmas exactas",
                    buttonText = "Permitir",
                    onClick = onGrantExactAlarm
                )
            }
            if (!state.notificationsGranted) {
                PermissionActionRow(
                    label = "Notificaciones de alarma",
                    buttonText = "Activar",
                    onClick = onGrantNotifications,
                    secondaryAction = onOpenNotificationSettings
                )
            }
            if (!state.fullScreenIntentGranted) {
                PermissionActionRow(
                    label = "Pantalla completa en bloqueo",
                    buttonText = "Configurar",
                    onClick = onGrantFullScreen
                )
            }
        }
    }
}

@Composable
private fun PermissionActionRow(
    label: String,
    buttonText: String,
    onClick: () -> Unit,
    secondaryAction: (() -> Unit)? = null
) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "• $label",
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (secondaryAction != null) {
                OutlinedButton(
                    onClick = secondaryAction,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Ajustes", color = accent)
                }
            }
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = onAccent
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(buttonText, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AlarmCard(
    alarm: AlarmEntity,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        border = BorderStroke(
            1.dp,
            if (alarm.isEnabled) accent.copy(alpha = 0.45f) else CardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alarm.formattedTime(),
                    style = TabularTimeLarge,
                    color = if (alarm.isEnabled) TextPrimary else TextSecondary
                )
                if (alarm.label.isNotBlank()) {
                    Text(
                        text = alarm.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (alarm.isEnabled) TextPrimary else TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatDaysSummary(alarm),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (alarm.isEnabled) MintGreen else TextSecondary
                    )
                    if (alarm.vibrate) {
                        Icon(
                            imageVector = Icons.Default.Vibration,
                            contentDescription = "Vibración activa",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                val challengeSummary = when (alarm.challengeType) {
                    ChallengeType.MATH -> "${alarm.challengeType.displayName} (${alarm.mathDifficulty.displayName}) × ${alarm.repetitions}"
                    ChallengeType.SHAKE -> "${alarm.challengeType.displayName} (30) × ${alarm.repetitions}"
                    else -> "${alarm.challengeType.displayName} × ${alarm.repetitions}"
                }
                Text(
                    text = "Reto: $challengeSummary",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Switch(
                checked = alarm.isEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = onAccent,
                    checkedTrackColor = accent,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = CardBorder
                )
            )
        }
    }
}

@Composable
private fun EmptyAlarmsCard(onAddAlarm: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Alarm,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No tienes alarmas configuradas",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Crea una alarma con reto obligatorio para asegurarte de despertar.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddAlarm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = onAccent
                )
            ) {
                Text("Crear primera alarma", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun formatDaysSummary(alarm: AlarmEntity): String {
    if (!alarm.isRepeating()) return "Una sola vez"
    val labels = listOf(
        DayOfWeek.MONDAY to "Lun",
        DayOfWeek.TUESDAY to "Mar",
        DayOfWeek.WEDNESDAY to "Mié",
        DayOfWeek.THURSDAY to "Jue",
        DayOfWeek.FRIDAY to "Vie",
        DayOfWeek.SATURDAY to "Sáb",
        DayOfWeek.SUNDAY to "Dom"
    )
    val selected = labels.filter { alarm.isDaySelected(it.first) }.map { it.second }
    return when {
        selected.size == 7 -> "Todos los días"
        selected == listOf("Lun", "Mar", "Mié", "Jue", "Vie") -> "Lunes a Viernes"
        selected == listOf("Sáb", "Dom") -> "Fines de semana"
        else -> selected.joinToString(", ")
    }
}
