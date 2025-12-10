package com.apcacademy.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apcacademy.data.model.Chapter
import com.apcacademy.data.model.ChaptersData
import com.apcacademy.data.model.Session
import com.apcacademy.data.model.User
import com.apcacademy.data.repository.AuthRepository
import com.apcacademy.data.repository.SessionRepository
import com.apcacademy.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val currentUser: User? = null,
    val sessions: List<Session> = emptyList(),
    val selectedSessionId: String = "",
    val chapters: List<Chapter> = ChaptersData.chapters,
    val isLoading: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadData()
    }
    
    private fun loadData() {
        viewModelScope.launch {
            // Observe auth state for current user
            authRepository.observeAuthState().collect { authState ->
                _uiState.value = _uiState.value.copy(
                    currentUser = authState.currentUser,
                    isLoading = authState.isLoading
                )
                
                // Load sessions when user is available
                if (authState.currentUser != null) {
                    loadSessions(authState.currentUser)
                }
            }
        }
    }
    
    private fun loadSessions(user: User) {
        viewModelScope.launch {
            sessionRepository.observeSessions().collect { sessions ->
                val selectedId = when {
                    _uiState.value.selectedSessionId.isNotEmpty() -> _uiState.value.selectedSessionId
                    user.isAdmin && sessions.isNotEmpty() -> sessions.first().id
                    user.purchasedSessions.isNotEmpty() -> user.purchasedSessions.first()
                    else -> ""
                }
                
                _uiState.value = _uiState.value.copy(
                    sessions = sessions,
                    selectedSessionId = selectedId
                )
            }
        }
    }
    
    fun selectSession(sessionId: String) {
        _uiState.value = _uiState.value.copy(selectedSessionId = sessionId)
    }
    
    fun hasAccessToContent(): Boolean {
        val user = _uiState.value.currentUser ?: return false
        return user.isAdmin || user.purchasedSessions.isNotEmpty()
    }
}
