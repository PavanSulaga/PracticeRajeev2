package com.example.practicerajeev2

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practicerajeev2.datalayer.Note
import com.example.practicerajeev2.datalayer.NoteDatabase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val repository: NoteRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    var title: MutableState<String> = mutableStateOf(savedStateHandle.get<String>(TITLE_KEY) ?: "")
    var content: MutableState<String> = mutableStateOf(savedStateHandle.get<String>(CONTENT_KEY) ?: "")

    // Method to handle entered text state for title during config change
    fun onTitleChange(newTitle: String) {
        title.value = newTitle
        savedStateHandle[TITLE_KEY] = newTitle
    }

    // method to handle entered text state for content during config change
    fun onContentChange(newContent: String) {
        content.value = newContent
        savedStateHandle[CONTENT_KEY] = newContent
    }

    /*
    > Get all notes from Room DB
    > convert flow to stateflow and buffer time of 5 sec to stop observing the flow
     */
    val allNotes: StateFlow<List<Note>> = repository.allNotes.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    // Add new note to Room DB
    fun addNote() {
        viewModelScope.launch {
            repository.insert(Note(title = title.value, content = content.value))
        }
    }

    companion object {
        private const val TITLE_KEY = "title"
        private const val CONTENT_KEY = "content"
    }
}