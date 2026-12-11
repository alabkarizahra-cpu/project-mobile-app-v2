package ui.screens

import androidx.lifecycle.ViewModel
import data.JournalEntry
import data.JournalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TravelJournalUiState(
    val entries: List<JournalEntry> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

class TravelJournalViewModel : ViewModel() {
    private val repository = JournalRepository()
    private val _uiState = MutableStateFlow(TravelJournalUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadEntries()
    }

    fun loadEntries() {
        if (_uiState.value.isLoading || _uiState.value.isSaving) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        repository.getEntries()
            .addOnSuccessListener { entries ->
                _uiState.update {
                    it.copy(entries = entries, isLoading = false)
                }
            }
            .addOnFailureListener {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Couldn't load your memories. Please try again."
                    )
                }
            }
    }

    fun addEntry(entry: JournalEntry, onSaved: () -> Unit) {
        if (_uiState.value.isSaving || _uiState.value.isLoading) return

        val isEditing = entry.id.isNotBlank()
        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        val saveTask = if (isEditing) {
            repository.updateEntry(entry)
        } else {
            repository.addEntry(entry)
        }

        saveTask
            .addOnSuccessListener {
                _uiState.update { state ->
                    val entries = if (entry.id.isBlank()) {
                        state.entries
                    } else {
                        state.entries
                            .map { existing ->
                                if (existing.id == entry.id) entry else existing
                            }
                            .sortedByDescending { it.date }
                    }

                    state.copy(entries = entries, isSaving = false, errorMessage = null)
                }

                onSaved()

                if (entry.id.isBlank()) {
                    loadEntries()
                }
            }
            .addOnFailureListener { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Couldn't save your memory."
                    )
                }
            }
    }}