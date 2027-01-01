package com.studynote.pro.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studynote.pro.data.local.NoteEntity
import com.studynote.pro.data.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotesUiState(
    val notes: List<NoteEntity> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true
)

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val repository: NoteRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<NotesUiState> = combine(
        repository.observeAllNotes(),
        searchQuery
    ) { notes, query ->
        val trimmed = query.trim()
        val filtered = if (trimmed.isEmpty()) {
            notes
        } else {
            notes.filter { note ->
                note.title.contains(trimmed, ignoreCase = true) ||
                    note.content.contains(trimmed, ignoreCase = true) ||
                    note.subject.contains(trimmed, ignoreCase = true)
            }
        }
        NotesUiState(
            notes = filtered,
            searchQuery = query,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotesUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun saveNote(id: Long = 0L, title: String, content: String, subject: String = "") {
        val cleanTitle = title.trim()
        val cleanContent = content.trim()
        if (cleanTitle.isEmpty() && cleanContent.isEmpty()) return

        viewModelScope.launch {
            repository.upsertNote(
                NoteEntity(
                    id = id,
                    title = cleanTitle.ifEmpty { "Untitled Note" },
                    content = cleanContent,
                    subject = subject.trim()
                )
            )
        }
    }

    fun togglePin(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }
}
