package data
import com.google.firebase.auth.FirebaseAuth
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
class ProfileRepository {
    fun getDisplayName(): String? {
        return FirebaseAuth.getInstance().currentUser?.displayName
    }
    fun getInterests(): Task<List<String>> {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Sign in to view interests."))

        return FirebaseFirestore.getInstance()
            .collection("users")
            .document(userId)
            .get()
            .onSuccessTask { document ->
                val interests = (document.get("interests") as? List<*>)
                    .orEmpty()
                    .filterIsInstance<String>()

                Tasks.forResult(interests)
            }
    }
    fun getSavedPlansCount(): Task<Int> {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Tasks.forException(
                IllegalStateException("Sign in to view saved plans.")
            )

        return FirebaseFirestore.getInstance()
            .collection("users")
            .document(userId)
            .collection("itineraries")
            .get()
            .onSuccessTask { snapshot ->
                Tasks.forResult(snapshot.size())
            }
    }
    fun getJoinedCommunitiesCount(): Task<Int> {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Tasks.forException(
                IllegalStateException("Sign in to view joined communities.")
            )

        return FirebaseFirestore.getInstance()
            .collection("users")
            .document(userId)
            .collection("joinedCommunities")
            .get()
            .onSuccessTask { snapshot ->
                Tasks.forResult(snapshot.size())
            }
    }
    fun saveInterests(interests: List<String>): Task<Void> {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Sign in to save interests."))

        return FirebaseFirestore.getInstance()
            .collection("users")
            .document(userId)
            .set(mapOf("interests" to interests.distinct()), SetOptions.merge())
    }
}