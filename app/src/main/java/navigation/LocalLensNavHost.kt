
package com.example.project_mobile_app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import ui.screens.HomeScreen
import ui.screens.LoginRoute
import ui.screens.OnboardingScreen
import ui.screens.SignUpRoute
import ui.screens.SplashScreen

object LocalLensRoutes {
    const val Splash = "splash"
    const val Onboarding = "onboarding"
    const val Login = "login"
    const val SignUp = "signup"
    const val Home = "home"
}

@Composable
fun LocalLensNavHost() {
    val navController = rememberNavController()

    fun navigateToHome() {
        navController.navigate(LocalLensRoutes.Home) {
            popUpTo(LocalLensRoutes.Onboarding) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = LocalLensRoutes.Splash
    ) {

        // 01 - Splash
        composable(LocalLensRoutes.Splash) {
            LaunchedEffect(Unit) {
                delay(2000)

                navController.navigate(LocalLensRoutes.Onboarding) {
                    popUpTo(LocalLensRoutes.Splash) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            SplashScreen()
        }

        // 02 - Onboarding
        composable(LocalLensRoutes.Onboarding) {
            OnboardingScreen(
                onGetStarted = {
                    navController.navigate(LocalLensRoutes.Login) {
                        launchSingleTop = true
                    }
                },
                onSkip = {
                    navController.navigate(LocalLensRoutes.Login) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // 03 - Login
        composable(LocalLensRoutes.Login) {
            LoginRoute(
                onLogin = {
                    navigateToHome()
                },
                onSignUp = {
                    navController.navigate(LocalLensRoutes.SignUp) {
                        launchSingleTop = true
                    }
                },
                onBack = {
                    navController.popBackStack()
                },
                onForgotPassword = {
                    // Password reset is handled by LoginViewModel.
                }
            )
        }

        // 04 - Sign Up
        composable(LocalLensRoutes.SignUp) {
            SignUpRoute(
                onSignUp = {
                    navigateToHome()
                },
                onLogin = {
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // 05 - Home
        composable(LocalLensRoutes.Home) {
            HomeScreen()
        }
    }
}
