package ui.screens

import androidx.lifecycle.ViewModel
import data.ExperiencesRepository
import data.SavedPlacesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ExploreUiState(
    val places: List<PlaceExperience> = emptyList(),
    val bookmarkedIds: Set<String> = emptySet(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val topRated: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ExploreViewModel : ViewModel() {
    private val experiencesRepository = ExperiencesRepository()
    private val savedPlacesRepository = SavedPlacesRepository()

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadExploreData()
    }

    fun loadExploreData() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        experiencesRepository.getExperiences()
            .addOnSuccessListener { experiences ->
                _uiState.update {
                    it.copy(places = experiences, isLoading = false)
                }
            }
            .addOnFailureListener {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Couldn't load experiences. Please try again."
                    )
                }
            }

        refreshSavedIds()
    }

    fun refreshSavedIds() {
        savedPlacesRepository.getSavedPlaceIds()
            .addOnSuccessListener { ids ->
                _uiState.update { it.copy(bookmarkedIds = ids) }
            }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onToggleTopRated() {
        _uiState.update { it.copy(topRated = !it.topRated) }
    }

    fun onResetFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategory = "All",
                topRated = false
            )
        }
    }

    fun onToggleBookmark(place: PlaceExperience) {
        val currentlySaved = place.id in _uiState.value.bookmarkedIds
        val updatedIds = if (currentlySaved) {
            _uiState.value.bookmarkedIds - place.id
        } else {
            _uiState.value.bookmarkedIds + place.id
        }

        // Optimistic UI update
        _uiState.update { it.copy(bookmarkedIds = updatedIds) }

        savedPlacesRepository.toggleSavedPlace(place, currentlySaved)
            .addOnFailureListener {
                // Revert if Firestore write fails
                val revertedIds = if (currentlySaved) {
                    _uiState.value.bookmarkedIds + place.id
                } else {
                    _uiState.value.bookmarkedIds - place.id
                }
                _uiState.update {
                    it.copy(
                        bookmarkedIds = revertedIds,
                        errorMessage = "Please sign in to save places."
                    )
                }
            }
    }
}