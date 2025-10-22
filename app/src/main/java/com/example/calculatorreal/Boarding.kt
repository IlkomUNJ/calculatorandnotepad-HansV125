package com.example.calculatorreal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.calculatorreal.ui.theme.CalculatorRealTheme

@Composable
fun BoardingScreen(
    onNavigateToCalculator: () -> Unit,
    onNavigateToTextEditor: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "I am a Boarding Screen",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onNavigateToCalculator) {
            Text("Calculator")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onNavigateToTextEditor) {
            Text("Text Editor")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BoardingScreenPreview() {
    CalculatorRealTheme {
        Surface {
            BoardingScreen(onNavigateToCalculator = {}, onNavigateToTextEditor = {})
        }
    }
}
