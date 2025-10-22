package com.example.calculatorreal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesHubScreen(
    notesViewModel: NotesViewModel = viewModel(),
    onGoBack: () -> Unit,
    onNoteClick: (noteId: Int) -> Unit
) {
    BackHandler(enabled = true) {
        onGoBack()
    }

    val notes = notesViewModel.notes
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Notes") },
                actions = {
                    IconButton(onClick = {
                        notesViewModel.addNote()
                    }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add New Note")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (notes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No notes yet. Click '+' to add one.", textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
            ) {
                itemsIndexed(notes, key = { _, note -> note.id }) { index, note ->
                    val preview = note.content.ifEmpty { "Empty Note" }
                    NoteItem(
                        title = note.title,
                        contentPreview = preview,
                        onClick = { onNoteClick(note.id) }
                    )
                }
            }
        }
    }
}