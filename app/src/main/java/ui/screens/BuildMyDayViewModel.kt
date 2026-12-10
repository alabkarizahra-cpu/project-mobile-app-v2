package ui.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BuildMyDayViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        BuildMyDayUiState(
            selectedInterests =
                savedStateHandle.get<ArrayList<String>>("interests")
                    ?.toList()
                    ?: listOf("Heritage", "Food", "Crafts"),

            selectedHours = savedStateHandle["hours"] ?: 4,
            startHour = savedStateHandle["startHour"] ?: 9,
            startMinute = savedStateHandle["startMinute"] ?: 0,

            startingPoint =
                savedStateHandle["startingPoint"]
                    ?: "Al Hofuf, Al Ahsa",

            searchText = savedStateHandle["searchText"] ?: "",
            showResult = savedStateHandle["showResult"] ?: false,
            selectedTab = savedStateHandle["selectedTab"] ?: 0,
            generation = savedStateHandle["generation"] ?: 0
        ).let { state ->
            if (state.showResult) {
                state.copy(itinerary = generatePlan(state))
            } else {
                state
            }
        }
    )

    val uiState = _uiState.asStateFlow()

    private fun generatePlan(
        state: BuildMyDayUiState,
        generation: Int = state.generation
    ): GeneratedItinerary =
        ItineraryPlanner.generate(
            interests = state.selectedInterests,
            durationHours = state.selectedHours,
            startMinutes = state.startMinutes,
            generation = generation
        )

    fun onEvent(event: BuildMyDayEvent) {
        _uiState.update { state ->
            when (event) {
                is BuildMyDayEvent.InterestToggled ->
                    state.copy(
                        selectedInterests =
                            if (event.interest in state.selectedInterests) {
                                state.selectedInterests - event.interest
                            } else {
                                state.selectedInterests + event.interest
                            }
                    )

                is BuildMyDayEvent.DurationChanged ->
                    if (event.hours in listOf(2, 4, 6)) {
                        state.copy(selectedHours = event.hours)
                    } else {
                        state
                    }

                is BuildMyDayEvent.StartTimeChanged ->
                    if (
                        event.hour in 0..23 &&
                        event.minute in 0..59
                    ) {
                        state.copy(
                            startHour = event.hour,
                            startMinute = event.minute
                        )
                    } else {
                        state
                    }

                is BuildMyDayEvent.StartingPointChanged ->
                    state.copy(
                        searchText = event.value,
                        startingPoint = event.value.trim().ifBlank {
                            "Al Hofuf, Al Ahsa"
                        }
                    )

                is BuildMyDayEvent.TabChanged ->
                    state.copy(selectedTab = event.index)

                BuildMyDayEvent.GenerateItinerary ->
                    if (state.canGenerate) {
                        state.copy(
                            showResult = true,
                            generation = 0,
                            itinerary = generatePlan(state, 0),
                            savedItineraryId = null,
                            selectedTab = 0,
                            message = null
                        )
                    } else {
                        state.copy(
                            message = "Select at least one interest."
                        )
                    }

                BuildMyDayEvent.EditPlan ->
                    state.copy(
                        showResult = false,
                        itinerary = null,
                        savedItineraryId = null,
                        message = null
                    )

                BuildMyDayEvent.Regenerate ->
                    state.copy(
                        generation = state.generation + 1,
                        itinerary = generatePlan(
                            state,
                            state.generation + 1
                        ),
                        savedItineraryId = null,
                        message = null
                    )

                BuildMyDayEvent.SaveDay ->
                    state.copy(
                        message = "Saving is not connected yet."
                    )

                BuildMyDayEvent.MessageDismissed ->
                    state.copy(message = null)
            }
        }

        saveState()
    }

    private fun saveState() {
        val state = _uiState.value

        savedStateHandle["interests"] =
            ArrayList(state.selectedInterests)

        savedStateHandle["hours"] = state.selectedHours
        savedStateHandle["startHour"] = state.startHour
        savedStateHandle["startMinute"] = state.startMinute
        savedStateHandle["startingPoint"] = state.startingPoint
        savedStateHandle["searchText"] = state.searchText
        savedStateHandle["showResult"] = state.showResult
        savedStateHandle["selectedTab"] = state.selectedTab
        savedStateHandle["generation"] = state.generation
    }
}