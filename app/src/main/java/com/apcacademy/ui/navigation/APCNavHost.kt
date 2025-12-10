package com.apcacademy.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.apcacademy.ui.screens.admin.SessionsScreen
import com.apcacademy.ui.screens.admin.StudentsScreen
import com.apcacademy.ui.screens.admin.UploadScreen
import com.apcacademy.ui.screens.auth.AuthViewModel
import com.apcacademy.ui.screens.auth.LoginScreen
import com.apcacademy.ui.screens.auth.RegistrationScreen
import com.apcacademy.ui.screens.chapter.ChapterDetailsScreen
import com.apcacademy.ui.screens.home.HomeScreen
import com.apcacademy.ui.screens.lecture.LectureScreen
import com.apcacademy.ui.screens.live.LiveScreen
import com.apcacademy.ui.screens.profile.ProfileScreen
import com.apcacademy.ui.screens.shop.ShopScreen
import com.apcacademy.ui.screens.splash.SplashScreen

/**
 * Main navigation host for the app.
 * Handles all screen navigation with animations.
 */
@Composable
fun APCNavHost(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val authState by authViewModel.authState.collectAsState()
    
    NavHost(
        navController = navController,
        startDestination = Routes.Splash.route,
        enterTransition = {
            fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(300)
            )
        }
    ) {
        // Splash Screen
        composable(Routes.Splash.route) {
            SplashScreen(
                onSplashComplete = {
                    val destination = if (authState.isLoggedIn) {
                        if (authState.needsRegistration) Routes.Registration.route
                        else Routes.Home.route
                    } else {
                        Routes.Login.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Routes.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Login Screen
        composable(Routes.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.Home.route) {
                        popUpTo(Routes.Login.route) { inclusive = true }
                    }
                },
                onNeedsRegistration = {
                    navController.navigate(Routes.Registration.route) {
                        popUpTo(Routes.Login.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Registration Screen
        composable(Routes.Registration.route) {
            RegistrationScreen(
                onRegistrationComplete = {
                    navController.navigate(Routes.Home.route) {
                        popUpTo(Routes.Registration.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Home Screen
        composable(Routes.Home.route) {
            HomeScreen(
                onNavigateToChapter = { chapterId ->
                    navController.navigate(Routes.ChapterDetails.createRoute(chapterId))
                },
                onNavigateToShop = {
                    navController.navigate(Routes.Shop.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Routes.Profile.route)
                },
                onNavigateToLive = {
                    navController.navigate(Routes.Live.route)
                },
                onNavigateToAdmin = { route ->
                    navController.navigate(route)
                }
            )
        }
        
        // Chapter Details Screen
        composable(
            route = Routes.ChapterDetails.route,
            arguments = listOf(
                navArgument("chapterId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val chapterId = backStackEntry.arguments?.getInt("chapterId") ?: 1
            ChapterDetailsScreen(
                chapterId = chapterId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLecture = { lectureId ->
                    navController.navigate(Routes.Lecture.createRoute(chapterId, lectureId))
                },
                onNavigateToShop = {
                    navController.navigate(Routes.Shop.route)
                }
            )
        }
        
        // Lecture Screen
        composable(
            route = Routes.Lecture.route,
            arguments = listOf(
                navArgument("chapterId") { type = NavType.IntType },
                navArgument("lectureId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val chapterId = backStackEntry.arguments?.getInt("chapterId") ?: 1
            val lectureId = backStackEntry.arguments?.getString("lectureId") ?: ""
            LectureScreen(
                chapterId = chapterId,
                lectureId = lectureId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLecture = { newLectureId ->
                    navController.navigate(Routes.Lecture.createRoute(chapterId, newLectureId)) {
                        popUpTo(Routes.Lecture.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Shop Screen
        composable(Routes.Shop.route) {
            ShopScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Routes.Home.route) {
                        popUpTo(Routes.Shop.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Profile Screen
        composable(Routes.Profile.route) {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Routes.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        // Live Class Screen
        composable(Routes.Live.route) {
            LiveScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToShop = {
                    navController.navigate(Routes.Shop.route)
                }
            )
        }
        
        // Admin: Upload Screen
        composable(Routes.Upload.route) {
            UploadScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Admin: Students Screen
        composable(Routes.Students.route) {
            StudentsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Admin: Sessions Screen
        composable(Routes.Sessions.route) {
            SessionsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
