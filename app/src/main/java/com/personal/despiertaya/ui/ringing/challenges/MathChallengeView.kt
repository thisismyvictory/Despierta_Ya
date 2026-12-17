package com.personal.despiertaya.ui.ringing.challenges

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.despiertaya.data.model.MathDifficulty
import com.personal.despiertaya.ui.theme.CardBorder
import com.personal.despiertaya.ui.theme.CardSlate
import com.personal.despiertaya.ui.theme.CoralRed
import com.personal.despiertaya.ui.theme.MintGreen
import com.personal.despiertaya.ui.theme.TextPrimary
import com.personal.despiertaya.ui.theme.TextSecondary
import kotlin.random.Random

private data class MathProblem(val expression: String, val answer: Int)

private const val OPERATIONS_PER_EXERCISE = 3

private fun generateMathProblem(difficulty: MathDifficulty): MathProblem {
    return when (difficulty) {
        MathDifficulty.EASY -> {
            val a = Random.nextInt(2, 10)
            val b = Random.nextInt(2, 10)
            MathProblem("$a + $b = ?", a + b)
        }
        MathDifficulty.MEDIUM -> {
            if (Random.nextBoolean()) {
                val a = Random.nextInt(15, 90)
                val b = Random.nextInt(12, 85)
                MathProblem("$a + $b = ?", a + b)
            } else {
                val a = Random.nextInt(35, 99)
                val b = Random.nextInt(11, a) // guarantees non-negative result
                MathProblem("$a - $b = ?", a - b)
            }
        }
        MathDifficulty.HARD -> {
            if (Random.nextBoolean()) {
                val a = Random.nextInt(11, 26)
                val b = Random.nextInt(11, 19)
                MathProblem("$a × $b = ?", a * b)
            } else {
                val a = Random.nextInt(11, 20)
                val b = Random.nextInt(11, 16)
                val c = Random.nextInt(10, 50)
                MathProblem("$a × $b + $c = ?", a * b + c)
            }
        }
    }
}

@Composable
fun MathChallengeView(
    difficulty: MathDifficulty,
    exerciseIndex: Int,
    onSolved: () -> Unit
) {
    var operationStep by remember(exerciseIndex) { mutableIntStateOf(1) }
    val problem = remember(difficulty, exerciseIndex, operationStep) {
        generateMathProblem(difficulty)
    }
    var input by remember(exerciseIndex, operationStep) { mutableStateOf("") }
    var errorMessage by remember(exerciseIndex, operationStep) { mutableStateOf<String?>(null) }

    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary

    fun submit() {
        val parsed = input.trim().toIntOrNull()
        if (parsed == problem.answer) {
            errorMessage = null
            if (operationStep >= OPERATIONS_PER_EXERCISE) {
                onSolved()
            } else {
                operationStep++
            }
        } else {
            errorMessage = "Incorrecto, intenta de nuevo"
            input = ""
        }
    }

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
                text = "Resuelve (${difficulty.displayName})",
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Operación $operationStep de $OPERATIONS_PER_EXERCISE",
                style = MaterialTheme.typography.labelLarge,
                color = MintGreen
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = problem.expression,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = input,
                onValueChange = { value ->
                    if (value.all { it.isDigit() }) {
                        input = value
                        errorMessage = null
                    }
                },
                placeholder = { Text("Tu respuesta") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = errorMessage!!, color = CoralRed, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = { submit() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = onAccent
                    )
                ) {
                    Text("Comprobar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
