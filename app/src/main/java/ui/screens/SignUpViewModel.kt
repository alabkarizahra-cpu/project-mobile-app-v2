
package ui.screens

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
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

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState = _uiState.asStateFlow()

    fun onEvent(event: SignUpEvent) {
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
        onEvent(SignUpEvent.Submitted)

        val state = _uiState.value
        if (!state.formValid || state.isLoading) return

        _uiState.update {
            it.copy(isLoading = true, authError = null)
        }

        auth.createUserWithEmailAndPassword(
            state.email.trim(),
            state.password
        ).addOnCompleteListener { task ->

            if (!task.isSuccessful) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authError =
                            task.exception?.localizedMessage
                                ?: "Account creation failed."
                    )
                }
                return@addOnCompleteListener
            }

            val user = auth.currentUser

            if (user == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authError = "Unable to load the new account."
                    )
                }
                return@addOnCompleteListener
            }

            val profile = UserProfileChangeRequest.Builder()
                .setDisplayName(state.fullName.trim())
                .build()

            user.updateProfile(profile)
                .addOnCompleteListener { profileTask ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authError = if (profileTask.isSuccessful)
                                null
                            else "Account created, but name could not be saved."
                        )
                    }

                    if (profileTask.isSuccessful) {
                        onSuccess()
                    }
                }
        }
    }
}
