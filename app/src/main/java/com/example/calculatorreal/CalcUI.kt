package com.example.calculatorreal

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel


@Composable
    fun CalculatorScreen(viewModel: CalculatorViewModel = viewModel(), onGoBack: () -> Unit) {
        BackHandler(enabled = true) {
            onGoBack()
        }
        val displayValue = viewModel.displayValue
        val onButtonClick: (String) -> Unit = { buttonText ->
            viewModel.onButtonClick(buttonText)
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = displayValue, modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 32.dp),
                textAlign = TextAlign.End, fontSize = 48.sp
            )
            Column(modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)) {
                val buttonRows = listOf(
                    listOf("√", "!", "^", "!"),
                    listOf("sin", "cos", "tan", "ln"),
                    listOf("inv", "π", "e", "log"),
                    listOf("AC", "()", "%", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "−"),
                    listOf("1", "2", "3", "+"),
                    listOf("⌫", "0", ".", "=")
                )

                buttonRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row.forEach { buttonText ->
                            CalcButton(
                                textButton = buttonText,
                                modifier = Modifier.weight(1f),
                                buttonAction = { onButtonClick(buttonText) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

    }
    @Composable
    fun CalcButton(modifier: Modifier = Modifier, textButton: String, buttonAction: () -> Unit) {
        val screenWidth = LocalConfiguration.current.screenWidthDp.dp
        val buttonWidth = screenWidth / 4
        val buttonHeight = buttonWidth * 0.6f
        val fontSize = (buttonWidth.value * 0.3).sp
        Button(modifier = Modifier
            .size(width = buttonWidth, height = buttonHeight)
            .padding(all = 1.dp), onClick = buttonAction, contentPadding = PaddingValues(all = 0.dp), shape = RoundedCornerShape(percent = 50)) {
            Text(text = textButton, fontSize = fontSize, textAlign = TextAlign.Center)
        }
    }

