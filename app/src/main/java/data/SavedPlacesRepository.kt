package data

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import ui.screens.PlaceExperience

data class SavedPlaceItem(
    val id: String = "",
    val title: String = "",
    val categoryBadge: String = "",
    val filterCategory: String = "",
    val locationText: String = "",
    val rating: Double = 0.0
)

class SavedPlacesRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private fun savedPlacesCollection(userId: String) =
        firestore.collection("users")
            .document(userId)
            .collection("savedPlaces")

    fun getSavedPlaceIds(): Task<Set<String>> {
        val userId = auth.currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Sign in to view saved places."))

        return savedPlacesCollection(userId)
            .get()
            .continueWith { task ->
                if (!task.isSuccessful) {
                    throw task.exception ?: Exception("Failed to load saved place IDs.")
                }
                task.result.documents.map { it.id }.toSet()
            }
    }

    fun getSavedPlaces(): Task<List<SavedPlaceItem>> {
        val userId = auth.currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Sign in to view saved places."))

        return savedPlacesCollection(userId)
            .get()
            .continueWith { task ->
                if (!task.isSuccessful) {
                    throw task.exception ?: Exception("Failed to load saved places.")
                }
                task.result.documents.mapNotNull { doc ->
                    doc.toObject(SavedPlaceItem::class.java)?.copy(id = doc.id)
                }
            }
    }

    fun toggleSavedPlace(place: PlaceExperience, isCurrentlySaved: Boolean): Task<Void> {
        val userId = auth.currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Sign in to save places."))

        val docRef = savedPlacesCollection(userId).document(place.id)

        return if (isCurrentlySaved) {
            docRef.delete()
        } else {
            docRef.set(
                mapOf(
                    "id" to place.id,
                    "title" to place.title,
                    "categoryBadge" to place.categoryBadge,
                    "filterCategory" to place.filterCategory,
                    "locationText" to place.locationText,
                    "rating" to place.rating
                )
            )
        }
    }

    fun removeSavedPlace(placeId: String): Task<Void> {
        val userId = auth.currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Sign in to remove saved places."))

        return savedPlacesCollection(userId)
            .document(placeId)
            .delete()
    }
}