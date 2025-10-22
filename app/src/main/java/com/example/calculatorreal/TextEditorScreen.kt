package com.example.calculatorreal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.runtime.*
import androidx.compose.ui.text.buildAnnotatedString
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculatorreal.ui.theme.CalculatorRealTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextEditorScreen(noteId: Int?, notesViewModel: NotesViewModel = viewModel(), onGoBack: () -> Unit) {
    BackHandler(enabled = true) {
        onGoBack()
    }
    val note = remember(noteId) { notesViewModel.getNoteById(noteId ?: -1) }

    var textFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                annotatedString = AnnotatedString(note?.content ?: "")
            )
        )
    }
    LaunchedEffect(textFieldValue) {
        notesViewModel.updateNoteContent(noteId ?: -1, textFieldValue.text)
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(note?.title ?: "Edit Note") },
                navigationIcon = {
                    IconButton(onClick = onGoBack) {
                        Icon(painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Go Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        textFieldValue =
                            textFieldValue.toggleSpanStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    }) {
                        Icon(painter = painterResource(id = R.drawable.ic_format_bold),
                            contentDescription = "Bold")
                    }

                    IconButton(onClick = {
                        textFieldValue =
                            textFieldValue.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_format_italic),
                            contentDescription = "Italic"
                        )
                    }

                    IconButton(onClick = {
                        textFieldValue =
                            textFieldValue.toggleSpanStyle(SpanStyle(textDecoration = TextDecoration.Underline))
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_format_underlined),
                            contentDescription = "Underline"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)) {
            OutlinedTextField(
                value = textFieldValue,
                onValueChange = { newValue -> textFieldValue = newValue },
                modifier = Modifier.fillMaxSize(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                )
            )
        }
    }
}

fun TextFieldValue.toggleSpanStyle(style: SpanStyle): TextFieldValue {
    val selection = this.selection
    if (selection.collapsed) return this

    val newAnnotatedString = buildAnnotatedString {
        append(this@toggleSpanStyle.text.substring(0, selection.start))
        pushStyle(style)

        append(this@toggleSpanStyle.text.substring(selection.start, selection.end))
        pop()

        append(this@toggleSpanStyle.text.substring(selection.end))
        this@toggleSpanStyle.annotatedString.spanStyles.forEach {
            addStyle(it.item, it.start, it.end)
        }
    }

    return this.copy(annotatedString = newAnnotatedString, selection = this.selection)
}

@Preview(showBackground = true)
@Composable
fun TextEditorScreenPreview() {
    CalculatorRealTheme {
        TextEditorScreen(noteId = 0, onGoBack = {})
    }
}