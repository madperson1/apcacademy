package com.apcacademy.data.repository

import android.content.Context
import android.content.Intent
import com.apcacademy.data.model.User
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Authentication state for the app.
 */
data class AuthState(
    val isLoggedIn: Boolean = false,
    val currentUser: User? = null,
    val firebaseUser: FirebaseUser? = null,
    val needsRegistration: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)

/**
 * Repository for Firebase Authentication operations.
 * Maps to website's auth.ts
 */
@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val database: FirebaseDatabase,
    private val googleSignInClient: GoogleSignInClient,
    @ApplicationContext private val context: Context
) {
    /**
     * Observe authentication state changes.
     */
    fun observeAuthState(): Flow<AuthState> = callbackFlow {
        val authListener = FirebaseAuth.AuthStateListener { auth ->
            val firebaseUser = auth.currentUser
            if (firebaseUser != null) {
                // User is signed in, check if profile exists
                database.reference.child("users").child(firebaseUser.uid)
                    .get()
                    .addOnSuccessListener { snapshot ->
                        if (snapshot.exists()) {
                            val userData = snapshot.getValue(User::class.java)
                            val isAdmin = firebaseUser.email == User.ADMIN_EMAIL || userData?.isAdmin == true
                            
                            if (userData?.isBanned == true) {
                                trySend(AuthState(
                                    isLoggedIn = false,
                                    error = "Your account has been suspended.",
                                    isLoading = false
                                ))
                                firebaseAuth.signOut()
                            } else {
                                trySend(AuthState(
                                    isLoggedIn = true,
                                    currentUser = userData?.copy(isAdmin = isAdmin),
                                    firebaseUser = firebaseUser,
                                    isLoading = false
                                ))
                            }
                        } else {
                            // Profile doesn't exist, needs registration
                            trySend(AuthState(
                                isLoggedIn = true,
                                firebaseUser = firebaseUser,
                                needsRegistration = true,
                                isLoading = false
                            ))
                        }
                    }
                    .addOnFailureListener { e ->
                        trySend(AuthState(
                            isLoggedIn = false,
                            error = e.message,
                            isLoading = false
                        ))
                    }
            } else {
                trySend(AuthState(isLoggedIn = false, isLoading = false))
            }
        }
        
        firebaseAuth.addAuthStateListener(authListener)
        
        awaitClose {
            firebaseAuth.removeAuthStateListener(authListener)
        }
    }
    
    /**
     * Get the Google Sign-In intent.
     */
    fun getGoogleSignInIntent(): Intent {
        return googleSignInClient.signInIntent
    }
    
    /**
     * Handle the result of Google Sign-In.
     */
    suspend fun handleGoogleSignInResult(data: Intent?): Result<FirebaseUser> {
        return try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            
            val authResult = firebaseAuth.signInWithCredential(credential).await()
            val user = authResult.user
            
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Sign in failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Sign out the current user.
     */
    suspend fun signOut() {
        googleSignInClient.signOut().await()
        firebaseAuth.signOut()
    }
    
    /**
     * Get current Firebase user.
     */
    fun getCurrentUser(): FirebaseUser? = firebaseAuth.currentUser
    
    /**
     * Get current user ID.
     */
    fun getCurrentUserId(): String? = firebaseAuth.currentUser?.uid
}
