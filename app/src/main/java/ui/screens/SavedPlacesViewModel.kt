package ui.screens

import com.example.project_mobile_app.R

import androidx.lifecycle.ViewModel
import data.SavedPlacesRepository
import data.ItineraryRepository
import data.SavedItinerary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SavedPlacesUiState(
    val savedPlaces: List<PlaceExperience> = emptyList(),
    val savedItineraries: List<SavedItinerary> = emptyList(),
    val isLoadingItineraries: Boolean = false,
    val itineraryError: Int? = null,
    val selectedTopTab: String = "Places",
    val selectedCategory: String = "All",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class SavedPlacesViewModel : ViewModel() {
    private val savedPlacesRepository = SavedPlacesRepository()
    private val itineraryRepository = ItineraryRepository()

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

    fun loadSavedItineraries() {
        if (_uiState.value.isLoadingItineraries) return

        _uiState.update {
            it.copy(
                isLoadingItineraries = true,
                itineraryError = null,
                savedItineraries = emptyList()
            )
        }

        itineraryRepository.getSavedItineraries()
            .addOnSuccessListener { itineraries ->
                _uiState.update {
                    it.copy(
                        savedItineraries = itineraries,
                        isLoadingItineraries = false
                    )
                }
            }
            .addOnFailureListener {
                _uiState.update {
                    it.copy(
                        savedItineraries = emptyList(),
                        isLoadingItineraries = false,
                        itineraryError = R.string.saved_itineraries_load_error
                    )
                }
            }
    }

    fun onSelectTopTab(tab: String) {
        _uiState.update { it.copy(selectedTopTab = tab) }

        if (tab == "Itineraries") {
            loadSavedItineraries()
        }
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