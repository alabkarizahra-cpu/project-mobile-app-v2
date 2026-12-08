package data
import com.google.firebase.auth.FirebaseAuth

class ProfileRepository {
    fun getDisplayName(): String? {
        return FirebaseAuth.getInstance().currentUser?.displayName
    }
}