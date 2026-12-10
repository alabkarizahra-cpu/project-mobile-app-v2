package data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

/** Repository API for LocalLens authentication operations. */
interface AuthRepository {
    fun login(email: String, password: String, onComplete: (Result<Unit>) -> Unit)
    fun signUp(fullName: String, email: String, password: String, onComplete: (Result<Unit>) -> Unit)
    fun resetPassword(email: String, onComplete: (Result<Unit>) -> Unit)
}

/** The only class in this feature that directly accesses Firebase Authentication. */
class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {

    override fun login(email: String, password: String, onComplete: (Result<Unit>) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onComplete(Result.success(Unit))
                } else {
                    onComplete(Result.failure(task.exception ?: Exception("Login failed.")))
                }
            }
    }

    override fun signUp(
        fullName: String,
        email: String,
        password: String,
        onComplete: (Result<Unit>) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    onComplete(Result.failure(task.exception ?: Exception("Account creation failed.")))
                    return@addOnCompleteListener
                }

                val user = auth.currentUser
                if (user == null) {
                    onComplete(Result.failure(Exception("Unable to load the new account.")))
                    return@addOnCompleteListener
                }

                val profile = UserProfileChangeRequest.Builder()
                    .setDisplayName(fullName)
                    .build()

                user.updateProfile(profile).addOnCompleteListener { profileTask ->
                    if (profileTask.isSuccessful) {
                        onComplete(Result.success(Unit))
                    } else {
                        onComplete(Result.failure(Exception("Account created, but name could not be saved.", profileTask.exception)))
                    }
                }
            }
    }

    override fun resetPassword(email: String, onComplete: (Result<Unit>) -> Unit) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onComplete(Result.success(Unit))
                } else {
                    onComplete(Result.failure(task.exception ?: Exception("Could not send reset email.")))
                }
            }
    }
}
