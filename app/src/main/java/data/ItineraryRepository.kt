package data

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import ui.screens.BuildMyDayUiState

class ItineraryRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun saveItinerary(state: BuildMyDayUiState): Task<String> {
        val uid = auth.currentUser?.uid
            ?: return Tasks.forException(
                IllegalStateException("Sign in to save your day.")
            )

        val plan = state.itinerary
            ?: return Tasks.forException(
                IllegalStateException("Generate an itinerary first.")
            )

        val document = firestore.collection("users")
            .document(uid)
            .collection("itineraries")
            .document()

        val stops = plan.stops.mapIndexed { index, place ->
            val start = state.startMinutes +
                index * (plan.visitMinutes + 15)

            mapOf(
                "placeKey" to place.imageName,
                "category" to place.category,
                "mapsQuery" to place.mapsQuery,
                "startMinutes" to start,
                "endMinutes" to start + plan.visitMinutes
            )
        }

        val data = mapOf(
            "id" to document.id,
            "title" to "My Day in ${state.startingPoint}",
            "startingPoint" to state.startingPoint,
            "interests" to state.selectedInterests,
            "durationHours" to plan.safeHours,
            "startMinutes" to state.startMinutes,
            "endMinutes" to plan.endMinutes,
            "generation" to state.generation,
            "totalMinutes" to plan.totalMinutes,
            "travelMinutes" to plan.travelMinutes,
            "visitMinutes" to plan.visitMinutes,
            "flexibleMinutes" to plan.flexibleMinutes,
            "stops" to stops,
            "createdAt" to FieldValue.serverTimestamp()
        )

        return document.set(data).continueWith { task ->
            if (!task.isSuccessful) {
                throw task.exception
                    ?: Exception("Failed to save itinerary.")
            }
            document.id
        }
    }

    fun getSavedItinerary(id: String): Task<SavedItinerary> {
        val uid = auth.currentUser?.uid
            ?: return Tasks.forException(
                IllegalStateException("Sign in to view your itinerary.")
            )

        if (id.isBlank()) {
            return Tasks.forException(
                IllegalArgumentException("Invalid itinerary ID.")
            )
        }

        return firestore.collection("users")
            .document(uid)
            .collection("itineraries")
            .document(id)
            .get()
            .continueWith { task ->
                if (!task.isSuccessful) {
                    throw task.exception
                        ?: Exception("Failed to load itinerary.")
                }

                val document = task.result

                check(auth.currentUser?.uid == uid) {
                    "User account changed."
                }

                document.toObject(SavedItinerary::class.java)
                    ?.copy(id = document.id)
                    ?: throw IllegalStateException("Itinerary not found.")
            }
    }

    fun getSavedItineraries(): Task<List<SavedItinerary>> {
        val uid = auth.currentUser?.uid
            ?: return Tasks.forException(
                IllegalStateException("Sign in to view saved itineraries.")
            )

        return firestore.collection("users")
            .document(uid)
            .collection("itineraries")
            .get()
            .continueWith { task ->
                if (!task.isSuccessful) {
                    throw task.exception
                        ?: Exception("Failed to load itineraries.")
                }

                task.result.documents.mapNotNull { document ->
                    document.toObject(SavedItinerary::class.java)
                        ?.copy(id = document.id)
                }
            }
    }
}


data class SavedItinerary(
    val id: String = "",
    val title: String = "",
    val startingPoint: String = "",
    val interests: List<String> = emptyList(),
    val durationHours: Int = 0,
    val startMinutes: Int = 0,
    val endMinutes: Int = 0,
    val generation: Int = 0,
    val totalMinutes: Int = 0,
    val travelMinutes: Int = 0,
    val visitMinutes: Int = 0,
    val flexibleMinutes: Int = 0,
    val stops: List<SavedItineraryStop> = emptyList()
)

data class SavedItineraryStop(
    val placeKey: String = "",
    val category: String = "",
    val mapsQuery: String? = null,
    val startMinutes: Int = 0,
    val endMinutes: Int = 0
)
