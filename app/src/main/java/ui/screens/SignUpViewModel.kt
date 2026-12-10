package ui.screens

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SignUpUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val acceptedTerms: Boolean = false,
    val emailOptIn: Boolean = false,
    val passwordVisible: Boolean = false,
    val attempted: Boolean = false,
    val confirmedEmail: String = "",
    val isLoading: Boolean = false,
    val authError: String? = null
) {
    val nameValid get() = fullName.trim().isNotEmpty()
    val emailValid get() = authEmailValid(email)
    val emailSuggestion get() = authEmailSuggestion(email)

    val needsEmailConfirmation get() =
        emailSuggestion != null &&
                confirmedEmail != email.trim()

    val passwordValid get() =
        password.length >= 8 &&
                password.any { it.isDigit() }

    val formValid get() =
        nameValid &&
                emailValid &&
                !needsEmailConfirmation &&
                passwordValid &&
                acceptedTerms
}

sealed interface SignUpEvent {
    data class NameChanged(val value: String) : SignUpEvent
    data class EmailChanged(val value: String) : SignUpEvent
    data class PasswordChanged(val value: String) : SignUpEvent
    data class TermsChanged(val value: Boolean) : SignUpEvent
    data class EmailOptInChanged(val value: Boolean) : SignUpEvent
    data object TogglePasswordVisibility : SignUpEvent
    data object EmailConfirmed : SignUpEvent
    data object Submitted : SignUpEvent
}

class SignUpViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState = _uiState.asStateFlow()

    // Retain the newly created account while this ViewModel is alive.
    // Retrying a failed save must not create the account again.
    private var pendingUser: FirebaseUser? = null
    private var registrationCompleted = false

    fun onEvent(event: SignUpEvent) {
        // Keep the submitted details stable during network operations.
        if (_uiState.value.isLoading) return

        _uiState.update { state ->
            when (event) {
                is SignUpEvent.NameChanged ->
                    state.copy(
                        fullName = event.value,
                        authError = null
                    )

                is SignUpEvent.EmailChanged ->
                    state.copy(
                        email = event.value,
                        confirmedEmail = "",
                        authError = null
                    )

                is SignUpEvent.PasswordChanged ->
                    state.copy(
                        password = event.value,
                        authError = null
                    )

                is SignUpEvent.TermsChanged ->
                    state.copy(acceptedTerms = event.value)

                is SignUpEvent.EmailOptInChanged ->
                    state.copy(emailOptIn = event.value)

                SignUpEvent.TogglePasswordVisibility ->
                    state.copy(
                        passwordVisible = !state.passwordVisible
                    )

                SignUpEvent.EmailConfirmed ->
                    state.copy(
                        confirmedEmail = state.email.trim()
                    )

                SignUpEvent.Submitted ->
                    state.copy(attempted = true)
            }
        }
    }

    fun signUp(onSuccess: () -> Unit) {
        if (_uiState.value.isLoading || registrationCompleted) return

        onEvent(SignUpEvent.Submitted)

        val state = _uiState.value
        if (!state.formValid) return

        val existingPendingUser = pendingUser

        if (existingPendingUser != null) {
            if (auth.currentUser?.uid != existingPendingUser.uid) {
                showError(
                    "Your session changed. Please return to Login."
                )
                return
            }

            if (!existingPendingUser.email.equals(
                    state.email.trim(),
                    ignoreCase = true
                )
            ) {
                showError(
                    "An account was already created for " +
                            "${existingPendingUser.email}. " +
                            "Use that email to retry saving your profile."
                )
                return
            }

            startLoading()
            saveProfile(existingPendingUser, state, onSuccess)
            return
        }

        startLoading()

        auth.createUserWithEmailAndPassword(
            state.email.trim(),
            state.password
        ).addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                showError(
                    task.exception?.localizedMessage
                        ?: "Account creation failed."
                )
                return@addOnCompleteListener
            }

            val user = task.result?.user

            if (user == null) {
                showError(
                    "Unable to load the new account. " +
                            "Please return to Login."
                )
                return@addOnCompleteListener
            }

            pendingUser = user
            saveProfile(user, state, onSuccess)
        }
    }

    private fun saveProfile(
        user: FirebaseUser,
        state: SignUpUiState,
        onSuccess: () -> Unit
    ) {
        val profile = UserProfileChangeRequest.Builder()
            .setDisplayName(state.fullName.trim())
            .build()

        user.updateProfile(profile)
            .addOnCompleteListener { profileTask ->
                if (!profileTask.isSuccessful) {
                    showError(
                        "Account created, but the name could not be saved. " +
                                "Tap Sign Up again to retry."
                    )
                    return@addOnCompleteListener
                }

                saveUserDocument(user, state, onSuccess)
            }
    }

    private fun saveUserDocument(
        user: FirebaseUser,
        state: SignUpUiState,
        onSuccess: () -> Unit
    ) {
        if (auth.currentUser?.uid != user.uid) {
            showError(
                "Your session changed. Please return to Login."
            )
            return
        }

        val userData = hashMapOf<String, Any>(
            "uid" to user.uid,
            "fullName" to state.fullName.trim(),
            "email" to (user.email ?: state.email.trim()),
            "acceptedTerms" to state.acceptedTerms,
            "emailOptIn" to state.emailOptIn,
            "createdAt" to FieldValue.serverTimestamp()
        )

        firestore.collection("users")
            .document(user.uid)
            .set(userData, SetOptions.merge())
            .addOnCompleteListener { saveTask ->
                if (!saveTask.isSuccessful) {
                    showError(
                        "Account created, but profile data could not " +
                                "be saved. Check your connection and " +
                                "Firestore permissions, then tap Sign Up " +
                                "again to retry."
                    )
                    return@addOnCompleteListener
                }

                registrationCompleted = true
                pendingUser = null

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authError = null,
                        password = "",
                        passwordVisible = false
                    )
                }

                onSuccess()
            }
    }

    private fun startLoading() {
        _uiState.update {
            it.copy(
                isLoading = true,
                authError = null
            )
        }
    }

    private fun showError(message: String) {
        _uiState.update {
            it.copy(
                isLoading = false,
                authError = message
            )
        }
    }
}