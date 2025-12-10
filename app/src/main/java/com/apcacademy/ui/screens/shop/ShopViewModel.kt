package com.apcacademy.ui.screens.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apcacademy.data.model.Session
import com.apcacademy.data.model.User
import com.apcacademy.data.repository.AuthRepository
import com.apcacademy.data.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ShopUiState(
    val sessions: List<Session> = emptyList(),
    val currentUser: User? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()
    
    init {
        loadData()
    }
    
    private fun loadData() {
        viewModelScope.launch {
            authRepository.observeAuthState().collect { authState ->
                _uiState.value = _uiState.value.copy(currentUser = authState.currentUser)
            }
        }
        
        viewModelScope.launch {
            sessionRepository.observeSessions().collect { sessions ->
                _uiState.value = _uiState.value.copy(
                    sessions = sessions,
                    isLoading = false
                )
            }
        }
    }
    
    fun hasAccessToSession(sessionId: String): Boolean {
        val user = _uiState.value.currentUser ?: return false
        return user.isAdmin || user.purchasedSessions.contains(sessionId)
    }
}
