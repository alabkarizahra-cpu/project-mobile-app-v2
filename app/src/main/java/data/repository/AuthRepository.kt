package data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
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
