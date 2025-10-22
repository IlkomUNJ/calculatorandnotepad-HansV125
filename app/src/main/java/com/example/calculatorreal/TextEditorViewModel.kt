package com.example.calculatorreal

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// This data class holds the entire state of our editor UI.
data class EditorUiState(
    val textFieldValue: TextFieldValue = TextFieldValue(""),
    val isBoldActive: Boolean = false,
    val isItalicActive: Boolean = false,
    val isUnderlineActive: Boolean = false,
)

class TextEditorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState = _uiState.asStateFlow()

    fun onValueChange(newValue: TextFieldValue) {
        val oldTfv = _uiState.value.textFieldValue
        val selection = newValue.selection

        // Part 1: Update button states based on cursor position
        var isBold = false
        var isItalic = false
        var isUnderline = false

        if (selection.collapsed) {
            val cursorPosition = selection.start
            if (cursorPosition > 0) {
                val styles = newValue.annotatedString.spanStyles.filter {
                    it.start < cursorPosition && it.end >= cursorPosition
                }
                isBold = styles.any { it.item.fontWeight == FontWeight.Bold }
                isItalic = styles.any { it.item.fontStyle == FontStyle.Italic }
                isUnderline = styles.any { it.item.textDecoration == TextDecoration.Underline }
            }
        }

        // Part 2: Apply style while typing
        val isTyping = newValue.text.length > oldTfv.text.length
        val finalNewValue = if (isTyping && selection.collapsed) {
            val typedTextLength = newValue.text.length - oldTfv.text.length
            val start = selection.start - typedTextLength
            val end = selection.start

            if (start >= 0) {
                val newAnnotatedString = buildAnnotatedString {
                    append(newValue.annotatedString)
                    val boldStyle =
                        if (_uiState.value.isBoldActive) SpanStyle(fontWeight = FontWeight.Bold) else SpanStyle(
                            fontWeight = FontWeight.Normal
                        )
                    val italicStyle =
                        if (_uiState.value.isItalicActive) SpanStyle(fontStyle = FontStyle.Italic) else SpanStyle(
                            fontStyle = FontStyle.Normal
                        )
                    val underlineStyle =
                        if (_uiState.value.isUnderlineActive) SpanStyle(textDecoration = TextDecoration.Underline) else SpanStyle(
                            textDecoration = TextDecoration.None
                        )
                    addStyle(boldStyle, start, end)
                    addStyle(italicStyle, start, end)
                    addStyle(underlineStyle, start, end)
                }
                newValue.copy(annotatedString = newAnnotatedString)
            } else {
                newValue
            }
        } else {
            newValue
        }

        // Update the state with the new text and button states
        _uiState.update {
            it.copy(
                textFieldValue = finalNewValue,
                isBoldActive = isBold,
                isItalicActive = isItalic,
                isUnderlineActive = isUnderline
            )
        }
    }

    fun onClickBold() {
        val newState = !_uiState.value.isBoldActive
        _uiState.update { it.copy(isBoldActive = newState) }

        if (!_uiState.value.textFieldValue.selection.collapsed) {
            val style =
                if (newState) SpanStyle(fontWeight = FontWeight.Bold) else SpanStyle(fontWeight = FontWeight.Normal)
            applyStyleToSelection(style)
        }
    }

    fun onClickItalic() {
        val newState = !_uiState.value.isItalicActive
        _uiState.update { it.copy(isItalicActive = newState) }

        if (!_uiState.value.textFieldValue.selection.collapsed) {
            val style =
                if (newState) SpanStyle(fontStyle = FontStyle.Italic) else SpanStyle(fontStyle = FontStyle.Normal)
            applyStyleToSelection(style)
        }
    }

    fun onClickUnderline() {
        val newState = !_uiState.value.isUnderlineActive
        _uiState.update { it.copy(isUnderlineActive = newState) }

        if (!_uiState.value.textFieldValue.selection.collapsed) {
            val style =
                if (newState) SpanStyle(textDecoration = TextDecoration.Underline) else SpanStyle(
                    textDecoration = TextDecoration.None
                )
            applyStyleToSelection(style)
        }
    }

    private fun applyStyleToSelection(style: SpanStyle) {
        val tfv = _uiState.value.textFieldValue
        val newAnnotatedString = buildAnnotatedString {
            append(tfv.annotatedString)
            addStyle(style, tfv.selection.start, tfv.selection.end)
        }
        _uiState.update {
            it.copy(textFieldValue = tfv.copy(annotatedString = newAnnotatedString))
        }
    }

    fun loadInitialNote(note: Note?) {
        note?.content?.let { content ->
            _uiState.update { it.copy(textFieldValue = TextFieldValue(content)) }
        }
    }

    // You can add your save logic here as well
    fun onSave(notesViewModel: NotesViewModel, noteId: Int?) {
        notesViewModel.updateNoteContent(noteId ?: -1, _uiState.value.textFieldValue.text)
    }
}