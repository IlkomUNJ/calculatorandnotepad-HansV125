package com.example.calculatorreal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculatorreal.ui.theme.CalculatorRealTheme

enum class Screen {
    Boarding,
    Calculator,
    NotesHub,
    TextEditor
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorRealTheme {
                AppNavigator()
            }
        }
    }
}

@Composable
fun AppNavigator() {
    var currentScreen by remember { mutableStateOf(Screen.Boarding) }
    var selectedNoteId by remember { mutableStateOf<Int?>(null) }
    val notesViewModel: NotesViewModel = viewModel()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (currentScreen) {
            Screen.Boarding -> {
                BoardingScreen(
                    onNavigateToCalculator = { currentScreen = Screen.Calculator },
                    onNavigateToTextEditor = { currentScreen = Screen.NotesHub }
                )
            }
            Screen.Calculator -> {
                CalculatorScreen(
                    onGoBack = { currentScreen = Screen.Boarding }
                )
            }
            Screen.NotesHub -> {
                NotesHubScreen(
                    notesViewModel = notesViewModel,
                    onGoBack = { currentScreen = Screen.Boarding },
                    onNoteClick = { noteId ->
                        selectedNoteId = noteId
                        currentScreen = Screen.TextEditor
                    }
                )
            }
            Screen.TextEditor -> {
                TextEditorScreen(
                    noteId = selectedNoteId,
                    notesViewModel = notesViewModel,
                    onGoBack = { currentScreen = Screen.NotesHub }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    CalculatorRealTheme {
        AppNavigator()
    }
}

