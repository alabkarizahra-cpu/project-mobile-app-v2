
package ui.screens

import androidx.lifecycle.ViewModel
import data.TripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TripDetailsUiState(
    val title: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val dateLabel: String? = null,
    val itinerary: List<String> = emptyList(),
    val hasJoined: Boolean? = null,
    val isJoining: Boolean = false,
    val joinError: String? = null,
    val meetupPlace: String? = null,
    val meetupTime: String? = null,
    val hostName: String? = null,
    val durationLabel: String? = null,
    val categories: List<String> = emptyList()
)

class TripDetailsViewModel : ViewModel() {

    private val repository = TripRepository()

    private val _uiState = MutableStateFlow(TripDetailsUiState())
    val uiState = _uiState.asStateFlow()

    fun loadTrip(tripId: String?) {
        if (tripId.isNullOrBlank()) {
            _uiState.value = TripDetailsUiState(
                errorMessage = "No trip was selected."
            )
            return
        }

        _uiState.value = TripDetailsUiState(isLoading = true)

        repository.getTrip(tripId)
            .addOnSuccessListener { trip ->
                _uiState.value = TripDetailsUiState(
                    title = trip.title,
                    dateLabel = trip.dateLabel,
                    itinerary = trip.itinerary,
                    meetupPlace = trip.meetupPlace,
                    meetupTime = trip.meetupTime,
                    hostName = trip.hostName,
                    durationLabel = trip.durationLabel,
                    categories = trip.categories
                )

                repository.hasJoinedTrip(tripId)
                    .addOnSuccessListener { joined ->
                        _uiState.value = _uiState.value.copy(
                            hasJoined = joined
                        )
                    }
                    .addOnFailureListener {
                        _uiState.value = _uiState.value.copy(
                            joinError = "Couldn't check your join status. Reopen the trip to try again."
                        )
                    }
            }
            .addOnFailureListener { error ->
                _uiState.value = TripDetailsUiState(
                    errorMessage = error.message ?: "Couldn't load trip."
                )
            }
    }

    fun joinTrip(tripId: String?, onJoined: () -> Unit) {
        val state = _uiState.value

        if (tripId.isNullOrBlank() || state.hasJoined != false || state.isJoining) {
            return
        }

        _uiState.value = state.copy(
            isJoining = true,
            joinError = null
        )

        repository.joinTrip(tripId)
            .addOnSuccessListener {
                _uiState.value = _uiState.value.copy(
                    hasJoined = true,
                    isJoining = false
                )
                onJoined()
            }
            .addOnFailureListener {
                _uiState.value = _uiState.value.copy(
                    isJoining = false,
                    joinError = "Couldn't join the trip. Please try again."
                )
            }
    }

    fun leaveTrip(tripId: String?, onLeft: () -> Unit) {
        val state = _uiState.value

        if (tripId.isNullOrBlank() || state.hasJoined != true || state.isJoining) {
            return
        }

        _uiState.value = state.copy(
            isJoining = true,
            joinError = null
        )

        repository.leaveTrip(tripId)
            .addOnSuccessListener {
                _uiState.value = _uiState.value.copy(
                    hasJoined = false,
                    isJoining = false
                )
                onLeft()
            }
            .addOnFailureListener {
                _uiState.value = _uiState.value.copy(
                    isJoining = false,
                    joinError = "Couldn't leave the trip. Please try again."
                )
            }
    }
}
