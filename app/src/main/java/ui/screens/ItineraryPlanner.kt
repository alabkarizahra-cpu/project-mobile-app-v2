package ui.screens

import com.example.project_mobile_app.R

data class ResultPlace(
    val nameId: Int,
    val category: String,
    val descriptionId: Int,
    val imageName: String,
    val mapLabelId: Int = nameId,
    val mapsQuery: String? = null
)

private val resultCatalog = listOf(
    ResultPlace(
        nameId = R.string.itinerary_souq,
        category = "Food",
        descriptionId = R.string.itinerary_souq_detail,
        imageName = "qaisariyah_souq",
        mapsQuery = "Qaisariyah Souq, Al Hofuf, Saudi Arabia"
    ),
    ResultPlace(
        nameId = R.string.itinerary_palace,
        category = "Heritage",
        descriptionId = R.string.itinerary_palace_detail,
        imageName = "ibrahim_palace",
        mapsQuery = "Ibrahim Palace, Al Hofuf, Saudi Arabia"
    ),
    ResultPlace(
        nameId = R.string.itinerary_workshop,
        category = "Crafts",
        descriptionId = R.string.itinerary_workshop_detail,
        imageName = "palm_workshop",
        mapLabelId = R.string.itinerary_workshop_short
    ),
    ResultPlace(
        nameId = R.string.itinerary_nature_stop,
        category = "Nature",
        descriptionId = R.string.itinerary_nature_detail,
        imageName = "nature_stop"
    ),
    ResultPlace(
        nameId = R.string.itinerary_art_stop,
        category = "Arts",
        descriptionId = R.string.itinerary_art_detail,
        imageName = "art_exhibition"
    )
)


data class GeneratedItinerary(
    val candidates: List<ResultPlace>,
    val stops: List<ResultPlace>,
    val safeHours: Int,
    val totalMinutes: Int,
    val travelMinutes: Int,
    val visitMinutes: Int,
    val visitsTotal: Int,
    val flexibleMinutes: Int,
    val endMinutes: Int,
    val breakStart: Int
)

object ItineraryPlanner {

    fun restore(saved: data.SavedItinerary): GeneratedItinerary {
        require(saved.stops.isNotEmpty()) {
            "Saved itinerary has no stops."
        }

        val stops = saved.stops.mapIndexed { index, stop ->
            val expectedStart = saved.startMinutes +
                index * (saved.visitMinutes + 15)

            require(
                stop.startMinutes == expectedStart &&
                stop.endMinutes == expectedStart + saved.visitMinutes
            ) {
                "Invalid saved itinerary timing."
            }

            val place = resultCatalog.firstOrNull {
                it.imageName == stop.placeKey
            } ?: throw IllegalStateException(
                "Saved place is unavailable."
            )

            place.copy(
                category = stop.category,
                mapsQuery = stop.mapsQuery
            )
        }

        val visitsTotal = stops.size * saved.visitMinutes

        return GeneratedItinerary(
            candidates = resultCatalog.filter {
                it.category in saved.interests
            },
            stops = stops,
            safeHours = saved.durationHours,
            totalMinutes = saved.totalMinutes,
            travelMinutes = saved.travelMinutes,
            visitMinutes = saved.visitMinutes,
            visitsTotal = visitsTotal,
            flexibleMinutes = saved.flexibleMinutes,
            endMinutes = saved.endMinutes,
            breakStart = saved.startMinutes +
                visitsTotal + saved.travelMinutes
        )
    }


    fun generate(
        interests: List<String>,
        durationHours: Int,
        startMinutes: Int,
        generation: Int
    ): GeneratedItinerary {
        val candidates = resultCatalog.filter { it.category in interests }
        val safeHours = durationHours.coerceIn(2, 6)
        val maximumStops = when (safeHours) {
            2 -> 1
            3, 4 -> 3
            else -> 5
        }
    
        val stops = if (candidates.isEmpty()) {
            emptyList()
        } else {
            val shift = Math.floorMod(generation, candidates.size)
            (candidates.drop(shift) + candidates.take(shift)).take(maximumStops)
        }
    
        val totalMinutes = safeHours * 60
        val travelMinutes = (stops.size - 1).coerceAtLeast(0) * 15
        val visitMinutes = if (stops.isEmpty()) {
            0
        } else {
            minOf(60, (totalMinutes - travelMinutes - 30).coerceAtLeast(0) / stops.size)
        }
        val visitsTotal = stops.size * visitMinutes
        val flexibleMinutes = totalMinutes - visitsTotal - travelMinutes
        val endMinutes = startMinutes + totalMinutes
        val breakStart = startMinutes + visitsTotal + travelMinutes

        return GeneratedItinerary(
            candidates = candidates,
            stops = stops,
            safeHours = safeHours,
            totalMinutes = totalMinutes,
            travelMinutes = travelMinutes,
            visitMinutes = visitMinutes,
            visitsTotal = visitsTotal,
            flexibleMinutes = flexibleMinutes,
            endMinutes = endMinutes,
            breakStart = breakStart
        )
    }
}
