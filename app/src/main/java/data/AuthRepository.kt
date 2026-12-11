package data

import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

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

    private val firestore = FirebaseFirestore.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun login(email: String, password: String) =
        auth.signInWithEmailAndPassword(email.trim(), password)

    fun createAccount(email: String, password: String) =
        auth.createUserWithEmailAndPassword(email.trim(), password)

    fun resetPassword(email: String) =
        auth.sendPasswordResetEmail(email.trim())


    fun updateProfile(user: FirebaseUser, fullName: String) =
        user.updateProfile(
            UserProfileChangeRequest.Builder()
                .setDisplayName(fullName.trim())
                .build()
        )

    fun saveUserDocument(
        user: FirebaseUser,
        fullName: String,
        email: String,
        acceptedTerms: Boolean,
        emailOptIn: Boolean
    ) = firestore.collection("users")
        .document(user.uid)
        .set(
            hashMapOf<String, Any>(
                "uid" to user.uid,
                "fullName" to fullName.trim(),
                "email" to (user.email ?: email.trim()),
                "acceptedTerms" to acceptedTerms,
                "emailOptIn" to emailOptIn,
                "createdAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        )
}
