package com.apcacademy.ui.navigation

/**
 * Navigation route definitions for the app.
 * Matches the website's routing structure in App.tsx.
 */
sealed class Routes(val route: String) {
    // Splash & Auth
    object Splash : Routes("splash")
    object Login : Routes("login")
    object Registration : Routes("registration")
    
    // Main screens
    object Home : Routes("home")
    object Shop : Routes("shop")
    object Profile : Routes("profile")
    object Live : Routes("live")
    
    // Chapter & Lecture screens with arguments
    object ChapterDetails : Routes("chapter/{chapterId}") {
        fun createRoute(chapterId: Int) = "chapter/$chapterId"
    }
    
    object Lecture : Routes("lecture/{chapterId}/{lectureId}") {
        fun createRoute(chapterId: Int, lectureId: String) = "lecture/$chapterId/$lectureId"
    }
    
    // Admin screens
    object Upload : Routes("upload")
    object Students : Routes("students")
    object Sessions : Routes("sessions")
    
    companion object {
        // Routes that show the bottom navigation bar
        val bottomNavRoutes = listOf(
            Home.route,
            Shop.route,
            Live.route,
            Profile.route
        )
        
        // Admin-only routes
        val adminRoutes = listOf(
            Upload.route,
            Students.route,
            Sessions.route
        )
    }
}
