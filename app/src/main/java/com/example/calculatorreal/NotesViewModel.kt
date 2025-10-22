package com.example.calculatorreal

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

data class Note(val id: Int, var title: String, var content: String)

class NotesViewModel : ViewModel() {
    val notes = mutableStateListOf<Note>()
    fun addNote() {
        val newNoteId = notes.size
        notes.add(
            Note(id = newNoteId, title = "New Note ${newNoteId + 1}", content = "")
        )
    }
    fun updateNoteContent(noteId: Int, newContent: String) {
        val note = notes.find { it.id == noteId }
        note?.let {
            val noteIndex = notes.indexOf(it)
            notes[noteIndex] = it.copy(content = newContent)
        }
    }
    fun getNoteById(noteId: Int): Note? {
        return notes.find { it.id == noteId }
    }
}