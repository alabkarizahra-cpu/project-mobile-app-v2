package ui.screens

data class BuildMyDayUiState(
    val selectedInterests: List<String> =
        listOf("Heritage", "Food", "Crafts"),
    val selectedHours: Int = 4,
    val startHour: Int = 9,
    val startMinute: Int = 0,
    val startingPoint: String = "Al Hofuf, Al Ahsa",
    val searchText: String = "",
    val showResult: Boolean = false,
    val selectedTab: Int = 0,
    val generation: Int = 0,
    val itinerary: GeneratedItinerary? = null,
    val isSaving: Boolean = false,
    val savedItineraryId: String? = null,
    val message: String? = null
) {
    val startMinutes: Int
        get() = startHour * 60 + startMinute

    val canGenerate: Boolean
        get() = selectedInterests.isNotEmpty() &&
                startingPoint.isNotBlank()
}

sealed interface BuildMyDayEvent {
    data class InterestToggled(
        val interest: String
    ) : BuildMyDayEvent

    data class DurationChanged(
        val hours: Int
    ) : BuildMyDayEvent

    data class StartTimeChanged(
        val hour: Int,
        val minute: Int
    ) : BuildMyDayEvent

    data class StartingPointChanged(
        val value: String
    ) : BuildMyDayEvent

    data class TabChanged(
        val index: Int
    ) : BuildMyDayEvent

    data object GenerateItinerary : BuildMyDayEvent
    data object EditPlan : BuildMyDayEvent
    data object Regenerate : BuildMyDayEvent
    data object SaveDay : BuildMyDayEvent
    data object MessageDismissed : BuildMyDayEvent
}