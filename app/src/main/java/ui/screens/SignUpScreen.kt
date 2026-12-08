package ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import com.example.project_mobile_app.R
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SUBackground = Color(0xFFFAF8F3)
private val SUGreen = Color(0xFF176B52)
private val SUDark = Color(0xFF24303D)
private val SUGray = Color(0xFF718096)
private val SUBorder = Color(0xFFE7E5DF)
private val SUSuccessBackground = Color(0xFFE8F2EC)

@Composable
fun SignUpRoute(
    onSignUp: () -> Unit,
    onLogin: () -> Unit,
    onBack: () -> Unit,
    viewModel: SignUpViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    SignUpScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onSignUp = { viewModel.signUp(onSignUp) },
        onLogin = onLogin,
        onBack = onBack
    )
}

// Stateless Screen: state flows down, events flow up (UDF).
@Composable
fun SignUpScreen(
    state: SignUpUiState,
    onEvent: (SignUpEvent) -> Unit,
    onSignUp: () -> Unit,
    onLogin: () -> Unit,
    onBack: () -> Unit
) {
    val fullName = state.fullName
    val email = state.email
    val password = state.password
    val acceptedTerms = state.acceptedTerms
    val emailOptIn = state.emailOptIn
    val passwordVisible = state.passwordVisible
    val attempted = state.attempted
    val normalizedEmail = email.trim()
    val nameValid = state.nameValid
    val emailValid = state.emailValid
    val emailSuggestion = state.emailSuggestion
    val needsEmailConfirmation = state.needsEmailConfirmation
    val passwordValid = state.passwordValid
    val nameError = attempted && !nameValid
    val emailError = attempted && (!emailValid || needsEmailConfirmation)
    val passwordError = attempted && !passwordValid
    val termsError = attempted && !acceptedTerms
    val formValid = state.formValid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SUBackground)
            .imePadding()
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(16.dp))

            // Top app bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = SUGreen,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Spacer(Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.signup_header),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SUDark
                )
            }

            Spacer(Modifier.height(38.dp))

            // Heading
            Text(
                text = stringResource(R.string.signup_title),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 38.sp,
                color = SUDark
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.signup_description),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = SUGray
            )

            Spacer(Modifier.height(28.dp))

            // Full name
            SignUpLabel(stringResource(R.string.signup_full_name))

            OutlinedTextField(
                value = fullName,
                onValueChange = { onEvent(SignUpEvent.NameChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        stringResource(R.string.signup_name_placeholder),
                        fontSize = 14.sp,
                        color = SUGray
                    )
                },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.PersonOutline,
                        contentDescription = stringResource(R.string.icon_name),
                        tint = SUGray,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                isError = nameError,
                shape = RoundedCornerShape(12.dp),
                colors = signUpFieldColors()
            )

            if (nameError) {
                SignUpError(stringResource(R.string.error_name_required))
            }

            Spacer(Modifier.height(18.dp))

            // Email address
            SignUpLabel(stringResource(R.string.signup_email))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    onEvent(SignUpEvent.EmailChanged(it))
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        stringResource(R.string.login_email_placeholder),
                        fontSize = 14.sp,
                        color = SUGray
                    )
                },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = stringResource(R.string.icon_email),
                        tint = SUGray,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                isError = emailError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                shape = RoundedCornerShape(12.dp),
                colors = signUpFieldColors()
            )

            if (attempted && !emailValid) {
                SignUpError(stringResource(R.string.error_email_invalid))
            } else if (
                attempted && needsEmailConfirmation
            ) {
                SignUpError(stringResource(R.string.login_review_email))
            }

            if (
                needsEmailConfirmation &&
                emailSuggestion != null
            ) {
                TextButton(
                    onClick = {
                        onEvent(SignUpEvent.EmailChanged(emailSuggestion))
                    }
                ) {
                    Text(
                        text = stringResource(R.string.email_did_you_mean, emailSuggestion),
                        fontSize = 13.sp,
                        color = SUGreen
                    )
                }

                TextButton(
                    onClick = {
                        onEvent(SignUpEvent.EmailConfirmed)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.email_correct),
                        fontSize = 12.sp,
                        color = SUGray
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Password
            SignUpLabel(stringResource(R.string.signup_password))

            OutlinedTextField(
                value = password,
                onValueChange = { onEvent(SignUpEvent.PasswordChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        stringResource(R.string.signup_password_placeholder),
                        fontSize = 14.sp,
                        color = SUGray
                    )
                },
                singleLine = true,
                isError = passwordError,
                visualTransformation =
                    if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            onEvent(SignUpEvent.TogglePasswordVisibility)
                        }
                    ) {
                        Icon(
                            imageVector =
                                if (passwordVisible) {
                                    Icons.Outlined.Visibility
                                } else {
                                    Icons.Outlined.VisibilityOff
                                },
                            contentDescription =
                                if (passwordVisible) stringResource(R.string.action_hide_password) else stringResource(R.string.action_show_password),
                            tint = SUGray,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = signUpFieldColors()
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = stringResource(R.string.error_password_requirements),
                fontSize = 12.sp,
                color = if (passwordError) {
                    MaterialTheme.colorScheme.error
                } else {
                    SUGray
                }
            )

            // Password validation feedback
            if (passwordValid) {
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            SUSuccessBackground,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector =
                            Icons.Outlined.CheckCircleOutline,
                        contentDescription = stringResource(R.string.icon_password_valid),
                        tint = SUGreen,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = stringResource(R.string.signup_password_valid),
                        fontSize = 12.sp,
                        color = SUGray
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Terms checkbox
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = acceptedTerms,
                    onCheckedChange = {
                        onEvent(SignUpEvent.TermsChanged(it))
                    },
                    modifier = Modifier.size(22.dp),
                    colors = CheckboxDefaults.colors(
                        checkedColor = SUGreen
                    )
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = stringResource(R.string.signup_terms),
                    fontSize = 12.sp,
                    color = SUDark
                )
            }

            if (termsError) {
                SignUpError(
                    stringResource(R.string.error_terms_required)
                )
            }

            Spacer(Modifier.height(16.dp))

            // Optional email updates
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = emailOptIn,
                    onCheckedChange = {
                        onEvent(SignUpEvent.EmailOptInChanged(it))
                    },
                    modifier = Modifier.size(22.dp),
                    colors = CheckboxDefaults.colors(
                        checkedColor = SUGreen
                    )
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = stringResource(R.string.signup_email_updates),
                    fontSize = 12.sp,
                    color = SUDark
                )
            }

            state.authError?.let { error ->
                SignUpError(error)
            }

            Spacer(Modifier.height(20.dp))
        }

        // Bottom actions
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                enabled = !state.isLoading,
                onClick = {
                    onEvent(SignUpEvent.Submitted)

                    if (formValid) {
                        onSignUp()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SUGreen
                )
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                Icon(
                    imageVector = Icons.Outlined.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.signup_continue),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.signup_existing_account),
                    fontSize = 12.sp,
                    color = SUDark
                )

                Text(
                    text = stringResource(R.string.login_button),
                    modifier = Modifier.clickable {
                        onLogin()
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = SUDark
                )
            }

            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun SignUpLabel(label: String) {
    Text(
        text = label,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = SUDark
    )

    Spacer(Modifier.height(9.dp))
}

@Composable
private fun SignUpError(message: String) {
    Text(
        text = message,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(
            start = 4.dp,
            top = 5.dp
        )
    )
}

@Composable
private fun signUpFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        errorContainerColor = Color.White,
        focusedBorderColor = SUGreen,
        unfocusedBorderColor = SUBorder,
        cursorColor = SUGreen
    )
