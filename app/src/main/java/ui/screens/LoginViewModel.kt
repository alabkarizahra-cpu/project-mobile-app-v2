
package ui.screens

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val rememberMe: Boolean = true,
    val attempted: Boolean = false,
    val confirmedEmail: String = "",
    val isLoading: Boolean = false,
    val authError: String? = null,
    val resetMessage: String? = null
) {
    val emailValid get() = authEmailValid(email)
    val emailSuggestion get() = authEmailSuggestion(email)
    val needsEmailConfirmation get() =
        emailSuggestion != null &&
                confirmedEmail != email.trim()

    val formValid get() =
        emailValid &&
                !needsEmailConfirmation &&
                password.isNotBlank()
}

sealed interface LoginEvent {
    data class EmailChanged(val value: String) : LoginEvent
    data class PasswordChanged(val value: String) : LoginEvent
    data class RememberMeChanged(val value: Boolean) : LoginEvent
    data object TogglePasswordVisibility : LoginEvent
    data object EmailConfirmed : LoginEvent
    data object Submitted : LoginEvent
}

class LoginViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun onEvent(event: LoginEvent) {
        _uiState.update { state ->
            when (event) {
                is LoginEvent.EmailChanged ->
                    state.copy(
                        email = event.value,
                        confirmedEmail = "",
                        authError = null,
                        resetMessage = null
                    )

                is LoginEvent.PasswordChanged ->
                    state.copy(
                        password = event.value,
                        authError = null
                    )

                is LoginEvent.RememberMeChanged ->
                    state.copy(rememberMe = event.value)

                LoginEvent.TogglePasswordVisibility ->
                    state.copy(
                        passwordVisible = !state.passwordVisible
                    )

                LoginEvent.EmailConfirmed ->
                    state.copy(
                        confirmedEmail = state.email.trim()
                    )

                LoginEvent.Submitted ->
                    state.copy(attempted = true)
            }
        }
    }

    fun login(onSuccess: () -> Unit) {
        onEvent(LoginEvent.Submitted)

        val state = _uiState.value
        if (!state.formValid || state.isLoading) return

        _uiState.update {
            it.copy(isLoading = true, authError = null)
        }

        auth.signInWithEmailAndPassword(
            state.email.trim(),
            state.password
        ).addOnCompleteListener { task ->

            _uiState.update {
                it.copy(
                    isLoading = false,
                    authError = if (task.isSuccessful) null
                    else "Login failed. Check your email and password."
                )
            }

            if (task.isSuccessful) {
                onSuccess()
            }
        }
    }

    fun resetPassword() {
        val email = _uiState.value.email.trim()

        if (!authEmailValid(email)) {
            _uiState.update {
                it.copy(
                    authError = "Enter a valid email address first.",
                    resetMessage = null
                )
            }
            return
        }

        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true,
                authError = null,
                resetMessage = null
            )
        }

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authError = if (task.isSuccessful) null
                        else "Could not send reset email. Please try again.",
                        resetMessage = if (task.isSuccessful)
                            "If an account exists, check your email for reset instructions."
                        else null
                    )
                }
            }
    }
}
