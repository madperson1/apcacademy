package com.apcacademy.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apcacademy.data.model.Lecture
import com.apcacademy.data.model.Session
import com.apcacademy.data.model.User
import com.apcacademy.data.repository.AuthRepository
import com.apcacademy.data.repository.LectureRepository
import com.apcacademy.data.repository.SessionRepository
import com.apcacademy.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminUiState(
    val currentUser: User? = null,
    val sessions: List<Session> = emptyList(),
    val selectedSessionId: String = "",
    val lectures: List<Lecture> = emptyList(),
    val users: List<User> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
    private val lectureRepository: LectureRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()
    
    init {
        loadData()
    }
    
    private fun loadData() {
        viewModelScope.launch {
            authRepository.observeAuthState().collect { authState ->
                val user = authState.currentUser
                if (user?.isAdmin == true) {
                    _uiState.value = _uiState.value.copy(currentUser = user)
                    loadSessions()
                    loadUsers()
                }
            }
        }
    }
    
    private fun loadSessions() {
        viewModelScope.launch {
            sessionRepository.observeSessions().collect { sessions ->
                val selectedId = if (_uiState.value.selectedSessionId.isEmpty() && sessions.isNotEmpty()) {
                    sessions.first().id
                } else {
                    _uiState.value.selectedSessionId
                }
                
                _uiState.value = _uiState.value.copy(
                    sessions = sessions,
                    selectedSessionId = selectedId,
                    isLoading = false
                )
                
                if (selectedId.isNotEmpty()) {
                    loadLectures(selectedId)
                }
            }
        }
    }
    
    private fun loadLectures(sessionId: String) {
        viewModelScope.launch {
            lectureRepository.observeLectures(sessionId).collect { lectures ->
                _uiState.value = _uiState.value.copy(lectures = lectures)
            }
        }
    }
    
    private fun loadUsers() {
        viewModelScope.launch {
            val users = userRepository.getAllUsers()
            _uiState.value = _uiState.value.copy(users = users)
        }
    }
    
    fun selectSession(sessionId: String) {
        _uiState.value = _uiState.value.copy(selectedSessionId = sessionId)
        loadLectures(sessionId)
    }
    
    // Session management
    fun createSession(name: String, price: Int) {
        viewModelScope.launch {
            sessionRepository.createSession(name, price)
        }
    }
    
    fun updateSession(sessionId: String, name: String, price: Int) {
        viewModelScope.launch {
            sessionRepository.updateSession(sessionId, name, price)
        }
    }
    
    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            sessionRepository.deleteSession(sessionId)
        }
    }
    
    // Lecture management
    fun addLecture(title: String, videoId: String, chapterId: Int) {
        val sessionId = _uiState.value.selectedSessionId
        if (sessionId.isEmpty()) return
        
        viewModelScope.launch {
            val lecture = Lecture(
                videoId = videoId,
                title = title,
                chapterId = chapterId
            )
            lectureRepository.addLecture(sessionId, lecture)
        }
    }
    
    fun deleteLecture(lectureId: String) {
        val sessionId = _uiState.value.selectedSessionId
        if (sessionId.isEmpty()) return
        
        viewModelScope.launch {
            lectureRepository.deleteLecture(sessionId, lectureId)
        }
    }
    
    // User management
    fun grantAccess(userId: String) {
        val sessionId = _uiState.value.selectedSessionId
        if (sessionId.isEmpty()) return
        
        viewModelScope.launch {
            userRepository.grantSessionAccess(userId, sessionId)
            loadUsers()
        }
    }
    
    fun revokeAccess(userId: String) {
        val sessionId = _uiState.value.selectedSessionId
        if (sessionId.isEmpty()) return
        
        viewModelScope.launch {
            userRepository.revokeSessionAccess(userId, sessionId)
            loadUsers()
        }
    }
    
    fun toggleBan(userId: String, currentBanStatus: Boolean) {
        viewModelScope.launch {
            userRepository.toggleUserBan(userId, currentBanStatus)
            loadUsers()
        }
    }
}
