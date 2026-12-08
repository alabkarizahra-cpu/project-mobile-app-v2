package ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LLBackground = Color(0xFFFAF8F3)
private val LLGreen = Color(0xFF176B52)
private val LLDark = Color(0xFF24303D)
private val LLGray = Color(0xFF718096)
private val LLBorder = Color(0xFFE7E5DF)
private val LLIconBackground = Color(0xFFE8F2EC)

@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    onSignUp: () -> Unit,
    onBack: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    LoginScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onLogin = { viewModel.login(onLogin) },
        onSignUp = onSignUp,
        onBack = onBack,
        onForgotPassword = { viewModel.resetPassword() }
    )
}

// Stateless Screen: state flows down, events flow up (UDF).
@Composable
fun LoginScreen(
    state: LoginUiState,
    onEvent: (LoginEvent) -> Unit,
    onLogin: () -> Unit,
    onSignUp: () -> Unit,
    onBack: () -> Unit,
    onForgotPassword: () -> Unit
) {
    val email = state.email
    val password = state.password
    val passwordVisible = state.passwordVisible
    val rememberMe = state.rememberMe
    val attempted = state.attempted
    val normalizedEmail = email.trim()
    val emailValid = state.emailValid
    val emailSuggestion = state.emailSuggestion
    val needsEmailConfirmation = state.needsEmailConfirmation
    val emailError = attempted && (!emailValid || needsEmailConfirmation)
    val passwordError = attempted && password.isBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LLBackground)
            .imePadding()
            .padding(horizontal = 24.dp)
    ) {

        // Scrollable upper section
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(16.dp))

            // App bar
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
                        tint = LLGreen,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Spacer(Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.login_header),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LLDark
                )
            }

            Spacer(Modifier.height(36.dp))

            // Location icon
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = LLIconBackground,
                        shape = RoundedCornerShape(17.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = stringResource(R.string.icon_location),
                    modifier = Modifier.size(29.dp),
                    tint = LLGreen
                )
            }

            Spacer(Modifier.height(24.dp))

            // Main title
            Text(
                text = stringResource(R.string.login_title),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 38.sp,
                color = LLDark
            )

            Spacer(Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.login_description),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = LLGray
            )

            Spacer(Modifier.height(26.dp))

            // Email
            Text(
                text = stringResource(R.string.login_email),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = LLDark
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    onEvent(LoginEvent.EmailChanged(it))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                placeholder = {
                    Text(
                        text = stringResource(R.string.login_email_placeholder),
                        fontSize = 14.sp,
                        color = LLGray
                    )
                },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = stringResource(R.string.icon_email),
                        modifier = Modifier.size(20.dp),
                        tint = LLGray
                    )
                },
                singleLine = true,
                isError = emailError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    focusedBorderColor = LLGreen,
                    unfocusedBorderColor = LLBorder,
                    cursorColor = LLGreen
                )
            )

            if (attempted && !emailValid) {
                Text(
                    text = stringResource(R.string.error_email_invalid),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(
                        start = 4.dp,
                        top = 5.dp
                    )
                )
            } else if (attempted && needsEmailConfirmation) {
                Text(
                    text = stringResource(R.string.login_review_email),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(
                        start = 4.dp,
                        top = 5.dp
                    )
                )
            }

            if (needsEmailConfirmation &&
                emailSuggestion != null
            ) {
                TextButton(
                    onClick = {
                        onEvent(LoginEvent.EmailChanged(emailSuggestion))
                    }
                ) {
                    Text(
                        text = stringResource(R.string.email_did_you_mean, emailSuggestion),
                        color = LLGreen,
                        fontSize = 13.sp
                    )
                }

                TextButton(
                    onClick = {
                        onEvent(LoginEvent.EmailConfirmed)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.email_correct),
                        color = LLGray,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Password
            Text(
                text = stringResource(R.string.login_password),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = LLDark
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { onEvent(LoginEvent.PasswordChanged(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                placeholder = {
                    Text(
                        text = stringResource(R.string.login_password_placeholder),
                        color = LLGray,
                        fontSize = 14.sp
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
                            onEvent(LoginEvent.TogglePasswordVisibility)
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
                            tint = LLGray,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    focusedBorderColor = LLGreen,
                    unfocusedBorderColor = LLBorder,
                    cursorColor = LLGreen
                )
            )

            if (passwordError) {
                Text(
                    text = stringResource(R.string.error_password_required),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(
                        start = 4.dp,
                        top = 5.dp
                    )
                )
            }

            Spacer(Modifier.height(12.dp))

            // Forgot password
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = stringResource(R.string.login_forgot_password),
                    modifier = Modifier.clickable {
                        onForgotPassword()
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LLGreen
                )
            }

            Spacer(Modifier.height(18.dp))

            // Keep me logged in
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = {
                        onEvent(LoginEvent.RememberMeChanged(it))
                    },
                    modifier = Modifier.size(22.dp),
                    colors = CheckboxDefaults.colors(
                        checkedColor = LLGreen
                    )
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = stringResource(R.string.login_remember_me),
                    fontSize = 13.sp,
                    color = LLDark
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.login_hint),
                fontSize = 12.sp,
                color = LLGray
            )

            state.authError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
            }

            state.resetMessage?.let { message ->
                Text(
                    text = message,
                    color = LLGreen,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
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
                    onEvent(LoginEvent.Submitted)

                    if (state.formValid) {
                        onLogin()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LLGreen
                )
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                Text(
                    text = stringResource(R.string.login_button),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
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
                    text = stringResource(R.string.login_new_user),
                    fontSize = 12.sp,
                    color = LLDark
                )

                Text(
                    text = stringResource(R.string.login_create_account),
                    modifier = Modifier.clickable {
                        onSignUp()
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = LLDark
                )
            }

            Spacer(Modifier.height(22.dp))
        }
    }
}
