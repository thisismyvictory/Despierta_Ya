package com.personal.despiertaya.ui.ringing.challenges

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.personal.despiertaya.data.model.MathDifficulty
import com.personal.despiertaya.ui.components.BarcodeScannerView
import com.personal.despiertaya.ui.theme.CardBorder
import com.personal.despiertaya.ui.theme.CardSlate
import com.personal.despiertaya.ui.theme.CoralRed
import com.personal.despiertaya.ui.theme.TextPrimary
import com.personal.despiertaya.ui.theme.TextSecondary

@Composable
fun BarcodeChallengeView(
    expectedBarcode: String?,
    expectedLabel: String?,
    exerciseIndex: Int,
    onSolved: () -> Unit
) {
    if (expectedBarcode.isNullOrBlank()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "No hay código guardado en Ajustes. Resuelve este reto alternativo:",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            MathChallengeView(
                difficulty = MathDifficulty.EASY,
                exerciseIndex = exerciseIndex,
                onSolved = onSolved
            )
        }
        return
    }

    var wrongScanMessage by remember(exerciseIndex) { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Escanea: ${expectedLabel ?: "Objeto guardado"}",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Apunta la cámara al código de barras o QR registrado",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))

            BarcodeScannerView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp),
                onBarcodeDetected = { scanned ->
                    if (scanned == expectedBarcode) {
                        wrongScanMessage = null
                        onSolved()
                    } else {
                        wrongScanMessage = "Código distinto ($scanned). Busca el de ${expectedLabel ?: "tu objeto"}."
                    }
                }
            )

            if (wrongScanMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = wrongScanMessage!!,
                    color = CoralRed,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
