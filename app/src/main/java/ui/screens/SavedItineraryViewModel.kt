package ui.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import data.ItineraryRepository
import data.SavedItinerary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SavedItineraryUiState(
    val saved: SavedItinerary? = null,
    val itinerary: GeneratedItinerary? = null,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val selectedTab: Int = 0
)

class SavedItineraryViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val repository = ItineraryRepository()

    private val _uiState = MutableStateFlow(
        SavedItineraryUiState(
            selectedTab = savedStateHandle["selectedTab"] ?: 0
        )
    )

    val uiState = _uiState.asStateFlow()

    init {
        loadItinerary()
    }

    fun loadItinerary() {
        val id = savedStateHandle.get<String>("itineraryId")

        if (id.isNullOrBlank()) {
            _uiState.update {
                it.copy(isLoading = false, hasError = true)
            }
            return
        }

        _uiState.update {
            it.copy(
                isLoading = true,
                hasError = false,
                saved = null,
                itinerary = null
            )
        }

        repository.getSavedItinerary(id)
            .addOnSuccessListener { saved ->
                val restored = runCatching {
                    ItineraryPlanner.restore(saved)
                }.getOrNull()

                _uiState.update {
                    it.copy(
                        saved = if (restored != null) saved else null,
                        itinerary = restored,
                        isLoading = false,
                        hasError = restored == null
                    )
                }
            }
            .addOnFailureListener {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        hasError = true
                    )
                }
            }
    }

    fun onTabChanged(index: Int) {
        _uiState.update {
            it.copy(selectedTab = index)
        }
        savedStateHandle["selectedTab"] = index
    }
}
