package com.personal.despiertaya.ui.ringing.challenges

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.personal.despiertaya.ui.theme.CardBorder
import com.personal.despiertaya.ui.theme.CardSlate
import com.personal.despiertaya.ui.theme.CoralRed
import com.personal.despiertaya.ui.theme.MintGreen
import com.personal.despiertaya.ui.theme.SurfaceElevated
import com.personal.despiertaya.ui.theme.TextPrimary
import com.personal.despiertaya.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun MemoryChallengeView(
    exerciseIndex: Int,
    onSolved: () -> Unit
) {
    var attemptSeed by remember(exerciseIndex) { mutableIntStateOf(0) }
    val sequence = remember(exerciseIndex, attemptSeed) {
        (0..8).shuffled().take(5)
    }

    var isShowingSequence by remember(exerciseIndex, attemptSeed) { mutableStateOf(true) }
    var activeHighlightCell by remember(exerciseIndex, attemptSeed) { mutableIntStateOf(-1) }
    var errorCell by remember(exerciseIndex, attemptSeed) { mutableIntStateOf(-1) }
    val tappedCorrectCells = remember(exerciseIndex, attemptSeed) { mutableStateListOf<Int>() }

    LaunchedEffect(exerciseIndex, attemptSeed) {
        isShowingSequence = true
        tappedCorrectCells.clear()
        errorCell = -1
        delay(450L)
        for (cell in sequence) {
            activeHighlightCell = cell
            delay(550L)
            activeHighlightCell = -1
            delay(200L)
        }
        isShowingSequence = false
    }

    val accent = MaterialTheme.colorScheme.primary

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isShowingSequence) {
                    "Memoriza la secuencia..."
                } else {
                    "Repite el orden (${tappedCorrectCells.size}/5)"
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (isShowingSequence) accent else TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (errorCell != -1) {
                    "Secuencia incorrecta, generando nueva..."
                } else {
                    "Toca las 5 casillas en el mismo orden"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (errorCell != -1) CoralRed else TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(0.78f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (col in 0 until 3) {
                            val cellIndex = row * 3 + col
                            val isLit = activeHighlightCell == cellIndex
                            val isCorrectTapped = tappedCorrectCells.contains(cellIndex)
                            val isError = errorCell == cellIndex

                            val targetColor = when {
                                isError -> CoralRed
                                isLit -> accent
                                isCorrectTapped -> MintGreen
                                else -> SurfaceElevated
                            }
                            val bgColor by animateColorAsState(targetValue = targetColor, label = "cellColor")

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bgColor)
                                    .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isShowingSequence && errorCell == -1) {
                                        val expected = sequence[tappedCorrectCells.size]
                                        if (cellIndex == expected) {
                                            tappedCorrectCells.add(cellIndex)
                                            if (tappedCorrectCells.size == sequence.size) {
                                                onSolved()
                                            }
                                        } else {
                                            errorCell = cellIndex
                                        }
                                    }
                            )
                        }
                    }
                }
            }

            if (errorCell != -1) {
                LaunchedEffect(errorCell) {
                    delay(800L)
                    attemptSeed++
                }
            }
        }
    }
}
