package ui.screens

import androidx.lifecycle.ViewModel
import data.SavedPlacesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SavedPlacesUiState(
    val savedPlaces: List<PlaceExperience> = emptyList(),
    val selectedTopTab: String = "Places",
    val selectedCategory: String = "All",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class SavedPlacesViewModel : ViewModel() {
    private val savedPlacesRepository = SavedPlacesRepository()

    private val allCatalogPlaces: List<PlaceExperience> =
        (RiyadhDemoData.places + AdditionalExperienceData.places).distinctBy { it.id }

    private val _uiState = MutableStateFlow(SavedPlacesUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadSavedPlaces()
    }

    fun loadSavedPlaces() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        savedPlacesRepository.getSavedPlaceIds()
            .addOnSuccessListener { savedIds ->
                val matchedPlaces = allCatalogPlaces.filter { it.id in savedIds }
                _uiState.update {
                    it.copy(
                        savedPlaces = matchedPlaces,
                        isLoading = false
                    )
                }
            }
            .addOnFailureListener {
                _uiState.update {
                    it.copy(
                        savedPlaces = emptyList(),
                        isLoading = false,
                        errorMessage = "Sign in to view your saved places."
                    )
                }
            }
    }

    fun onSelectTopTab(tab: String) {
        _uiState.update { it.copy(selectedTopTab = tab) }
    }

    fun onSelectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun removeSavedPlace(placeId: String) {
        val previousList = _uiState.value.savedPlaces
        _uiState.update {
            it.copy(savedPlaces = previousList.filterNot { place -> place.id == placeId })
        }

        savedPlacesRepository.removeSavedPlace(placeId)
            .addOnFailureListener {
                _uiState.update {
                    it.copy(
                        savedPlaces = previousList,
                        errorMessage = "Couldn't remove place. Please try again."
                    )
                }
            }
    }
}