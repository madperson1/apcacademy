package com.apcacademy.ui.screens.auth

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apcacademy.data.model.User
import com.apcacademy.data.repository.AuthRepository
import com.apcacademy.data.repository.AuthState
import com.apcacademy.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for authentication screens.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _authState = MutableStateFlow(AuthState(isLoading = true))
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private val _isSigningIn = MutableStateFlow(false)
    val isSigningIn: StateFlow<Boolean> = _isSigningIn.asStateFlow()
    
    init {
        observeAuthState()
    }
    
    private fun observeAuthState() {
        viewModelScope.launch {
            authRepository.observeAuthState().collect { state ->
                _authState.value = state
            }
        }
    }
    
    /**
     * Get the Google Sign-In intent.
     */
    fun getGoogleSignInIntent(): Intent {
        return authRepository.getGoogleSignInIntent()
    }
    
    /**
     * Handle the result of Google Sign-In.
     */
    fun handleSignInResult(data: Intent?) {
        viewModelScope.launch {
            _isSigningIn.value = true
            val result = authRepository.handleGoogleSignInResult(data)
            
            result.onSuccess { firebaseUser ->
                // Update last login if profile exists
                userRepository.updateLastLogin(firebaseUser.uid)
            }
            
            result.onFailure { error ->
                _authState.value = _authState.value.copy(
                    error = error.message ?: "Sign in failed"
                )
            }
            
            _isSigningIn.value = false
        }
    }
    
    /**
     * Register a new user with profile data.
     */
    fun registerUser(
        institution: String,
        phone: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val firebaseUser = authRepository.getCurrentUser() ?: return
        
        viewModelScope.launch {
            val user = User(
                uid = firebaseUser.uid,
                name = firebaseUser.displayName ?: "Student",
                email = firebaseUser.email ?: "",
                picture = firebaseUser.photoURL?.toString() ?: "",
                institution = institution,
                phone = phone,
                purchasedSessions = emptyList(),
                isAdmin = firebaseUser.email == User.ADMIN_EMAIL
            )
            
            val result = userRepository.registerUser(user)
            
            result.onSuccess {
                onSuccess()
            }
            
            result.onFailure { error ->
                onError(error.message ?: "Registration failed")
            }
        }
    }
    
    /**
     * Sign out the current user.
     */
    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
    
    /**
     * Clear any error state.
     */
    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
    }
}
