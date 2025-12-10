package com.apcacademy.ui.screens.live

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apcacademy.data.model.LiveClass
import com.apcacademy.data.model.User
import com.apcacademy.data.repository.AuthRepository
import com.apcacademy.data.repository.LiveClassRepository
import com.apcacademy.ui.util.NetworkObserver
import com.apcacademy.ui.util.NetworkStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LiveUiState(
    val liveClass: LiveClass? = null,
    val currentUser: User? = null,
    val selectedSessionId: String = "",
    val hasAccess: Boolean = false,
    val isOnline: Boolean = true,
    val isLoading: Boolean = true
)

@HiltViewModel
class LiveViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val liveClassRepository: LiveClassRepository,
    private val networkObserver: NetworkObserver
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(LiveUiState())
    val uiState: StateFlow<LiveUiState> = _uiState.asStateFlow()
    
    init {
        observeNetwork()
        loadData()
    }
    
    private fun observeNetwork() {
        viewModelScope.launch {
            networkObserver.observeNetworkStatus().collect { status ->
                _uiState.value = _uiState.value.copy(
                    isOnline = status == NetworkStatus.Available
                )
            }
        }
    }
    
    private fun loadData() {
        viewModelScope.launch {
            authRepository.observeAuthState().collect { authState ->
                val user = authState.currentUser
                val sessionId = user?.purchasedSessions?.firstOrNull() ?: ""
                val hasAccess = user?.isAdmin == true || user?.purchasedSessions?.isNotEmpty() == true
                
                _uiState.value = _uiState.value.copy(
                    currentUser = user,
                    selectedSessionId = sessionId,
                    hasAccess = hasAccess,
                    isLoading = authState.isLoading
                )
                
                if (sessionId.isNotEmpty() && hasAccess) {
                    observeLiveClass(sessionId)
                }
            }
        }
    }
    
    private fun observeLiveClass(sessionId: String) {
        viewModelScope.launch {
            liveClassRepository.observeLiveClass(sessionId).collect { liveClass ->
                _uiState.value = _uiState.value.copy(
                    liveClass = liveClass,
                    isLoading = false
                )
            }
        }
    }
    
    // Admin functions
    fun startLiveClass(title: String, youtubeUrl: String, chapterId: Int) {
        val sessionId = _uiState.value.selectedSessionId
        if (sessionId.isEmpty()) return
        
        viewModelScope.launch {
            val liveClass = LiveClass(
                id = sessionId,
                title = title,
                chapterId = chapterId,
                youtubeUrl = youtubeUrl,
                sessionId = sessionId,
                isLive = true
            )
            liveClassRepository.startLiveClass(liveClass)
        }
    }
    
    fun endLiveClass() {
        val sessionId = _uiState.value.selectedSessionId
        if (sessionId.isEmpty()) return
        
        viewModelScope.launch {
            liveClassRepository.endLiveClass(sessionId)
        }
    }
}
