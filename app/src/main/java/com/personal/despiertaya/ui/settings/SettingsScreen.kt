package com.personal.despiertaya.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.personal.despiertaya.ui.components.BarcodeScannerView
import com.personal.despiertaya.ui.home.HomeViewModel
import com.personal.despiertaya.ui.theme.CardBorder
import com.personal.despiertaya.ui.theme.CardSlate
import com.personal.despiertaya.ui.theme.CoralRed
import com.personal.despiertaya.ui.theme.MidnightBg
import com.personal.despiertaya.ui.theme.MintGreen
import com.personal.despiertaya.ui.theme.TextPrimary
import com.personal.despiertaya.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit
) {
    val barcodeSettings by viewModel.barcodeSettings.collectAsState()
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    var isScanning by remember { mutableStateOf(false) }
    var objectLabel by remember(barcodeSettings.label) {
        mutableStateOf(barcodeSettings.label ?: "")
    }

    Scaffold(
        containerColor = MidnightBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Ajustes",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightBg)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Código de barras / QR para el reto",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Guarda el código de barras de un producto del baño o la cocina (ej. pasta dental, jabón, frasco de café). Al sonar la alarma, deberás levantarte a escanear ese mismo código.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = objectLabel,
                        onValueChange = { objectLabel = it },
                        label = { Text("Nombre del objeto (opcional)") },
                        placeholder = { Text("Ej. Pasta dental del baño") },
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

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!barcodeSettings.codeValue.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MintGreen
                            )
                            Text(
                                text = " Guardado: ${barcodeSettings.label ?: "Objeto"} (${barcodeSettings.codeValue})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MintGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { isScanning = !isScanning },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = onAccent
                            )
                        ) {
                            Text(
                                text = if (isScanning) "Cerrar escáner" else "Escanear código",
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (!barcodeSettings.codeValue.isNullOrBlank()) {
                            OutlinedButton(onClick = { viewModel.clearBarcode() }) {
                                Text("Eliminar", color = CoralRed)
                            }
                        }
                    }

                    if (isScanning) {
                        Spacer(modifier = Modifier.height(16.dp))
                        BarcodeScannerView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            onBarcodeDetected = { detectedCode ->
                                viewModel.saveBarcode(
                                    codeValue = detectedCode,
                                    label = objectLabel.ifBlank { "Objeto del hogar" }
                                )
                                isScanning = false
                            }
                        )
                    }
                }
            }
        }
    }
}
