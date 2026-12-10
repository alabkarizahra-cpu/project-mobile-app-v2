package data


import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestore
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
data class TripDetails(
    val title: String,
    val dateLabel: String,
    val itinerary: List<String> = emptyList(),
    val meetupPlace: String? = null,
    val meetupTime: String? = null,
    val hostName: String? = null,
    val durationLabel: String? = null,
    val categories: List<String> = emptyList()
)
class TripRepository {
    private val firestore = FirebaseFirestore.getInstance()

    fun getTripTitle(tripId: String): Task<String> {
        return firestore.collection("trips")
            .document(tripId)
            .get()
            .continueWith { task ->
                val document = task.result
                document.getString("title")
                    ?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Trip title is missing.")
            }
    }
    fun getTrip(tripId: String): Task<TripDetails> {
        return firestore.collection("trips")
            .document(tripId)
            .get()
            .continueWith { task ->
                val document = task.result

                val title = document.getString("title")
                    ?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Trip title is missing.")

                val dateLabel = document.getString("dateLabel")
                    ?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Trip date is missing.")

                val itinerary = (document.get("itinerary") as? List<*>)
                    ?.filterIsInstance<String>()
                    .orEmpty()

                TripDetails(
                    title = title,
                    dateLabel = dateLabel,
                    itinerary = itinerary,
                    meetupPlace = document.getString("meetupPlace"),
                    meetupTime = document.getString("meetupTime"),
                    hostName = document.getString("hostName")?.takeIf { it.isNotBlank()},
                    durationLabel = document.getString("durationLabel")?.takeIf { it.isNotBlank()
                    },
                    categories = (document.get("categories") as? List<*>)
                        .orEmpty()
                        .filterIsInstance<String>()
                        .filter { it.isNotBlank() }
                )
            }
    }
    fun hasJoinedTrip(tripId: String): Task<Boolean> {
        val membership = joinedTripDocument(tripId)
            ?: return Tasks.forException(IllegalStateException("Sign in first."))

        return membership.get().continueWith { task ->
            task.result.exists()
        }
    }

    fun joinTrip(tripId: String): Task<Unit> {
        val membership = joinedTripDocument(tripId)
            ?: return Tasks.forException(IllegalStateException("Sign in first."))

        return firestore.runTransaction { transaction ->
            if (!transaction.get(membership).exists()) {
                transaction.set(
                    membership,
                    mapOf("joinedAt" to FieldValue.serverTimestamp())
                )
            }
            Unit
        }
    }
    fun leaveTrip(tripId: String): Task<Void> {
        val membership = joinedTripDocument(tripId)
            ?: return Tasks.forException(
                IllegalStateException("Sign in to leave a trip.")
            )

        return membership.delete()
    }
    fun getLatestJoinedTripTitle(): Task<String?> {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Tasks.forResult<String?>(null)

        return firestore.collection("users")
            .document(userId)
            .collection("joinedTrips")
            .get()
            .continueWithTask { task ->
                val latestMembership = task.result.documents
                    .maxByOrNull { it.getTimestamp("joinedAt")?.seconds ?: Long.MIN_VALUE }

                if (latestMembership == null) {
                    Tasks.forResult<String?>(null)
                } else {
                    firestore.collection("trips")
                        .document(latestMembership.id)
                        .get()
                        .continueWith<String?> { tripTask ->
                            tripTask.result.getString("title")
                        }
                }
            }
    }
    private fun joinedTripDocument(tripId: String): DocumentReference? {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return null

        return firestore.collection("users")
            .document(userId)
            .collection("joinedTrips")
            .document(tripId)
    }
    fun getJoinedTrips(): Task<List<Pair<String, String>>> {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Tasks.forException(
                IllegalStateException("Sign in to view your trips.")
            )

        return firestore.collection("users")
            .document(userId)
            .collection("joinedTrips")
            .get()
            .onSuccessTask { memberships ->
                val tripTasks = memberships.documents.map { membership ->
                    firestore.collection("trips")
                        .document(membership.id)
                        .get()
                        .onSuccessTask { trip ->
                            val title = trip.getString("title")
                            Tasks.forResult(
                                title?.takeIf { it.isNotBlank() }?.let { trip.id to it }
                            )
                        }
                }

                Tasks.whenAllSuccess<Pair<String, String>?>(tripTasks)
                    .onSuccessTask { trips ->
                        Tasks.forResult(trips.filterNotNull().sortedBy { it.second })
                    }
            }
    }
}