package com.apcacademy.ui.screens.lecture

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apcacademy.data.model.Chapter
import com.apcacademy.data.model.ChaptersData
import com.apcacademy.data.model.Comment
import com.apcacademy.data.model.Lecture
import com.apcacademy.data.model.User
import com.apcacademy.data.repository.AuthRepository
import com.apcacademy.data.repository.CommentRepository
import com.apcacademy.data.repository.LectureRepository
import com.apcacademy.ui.util.NetworkObserver
import com.apcacademy.ui.util.NetworkStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LectureUiState(
    val lecture: Lecture? = null,
    val chapter: Chapter? = null,
    val relatedLectures: List<Lecture> = emptyList(),
    val comments: List<Comment> = emptyList(),
    val currentUser: User? = null,
    val selectedSessionId: String = "",
    val isOnline: Boolean = true,
    val isLoading: Boolean = true
)

@HiltViewModel
class LectureViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val lectureRepository: LectureRepository,
    private val commentRepository: CommentRepository,
    private val networkObserver: NetworkObserver
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(LectureUiState())
    val uiState: StateFlow<LectureUiState> = _uiState.asStateFlow()
    
    init {
        observeNetwork()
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
    
    fun loadLecture(chapterId: Int, lectureId: String) {
        val chapter = ChaptersData.getChapterById(chapterId)
        _uiState.value = _uiState.value.copy(chapter = chapter)
        
        viewModelScope.launch {
            authRepository.observeAuthState().collect { authState ->
                val user = authState.currentUser
                val sessionId = user?.purchasedSessions?.firstOrNull() ?: ""
                
                _uiState.value = _uiState.value.copy(
                    currentUser = user,
                    selectedSessionId = sessionId
                )
                
                if (sessionId.isNotEmpty()) {
                    loadLectureData(sessionId, chapterId, lectureId)
                    loadComments(lectureId)
                    incrementViewCount(sessionId, lectureId)
                }
            }
        }
    }
    
    private fun loadLectureData(sessionId: String, chapterId: Int, lectureId: String) {
        viewModelScope.launch {
            lectureRepository.observeLecture(sessionId, lectureId).collect { lecture ->
                _uiState.value = _uiState.value.copy(
                    lecture = lecture,
                    isLoading = false
                )
            }
        }
        
        // Load related lectures from same chapter
        viewModelScope.launch {
            lectureRepository.observeLectures(sessionId).collect { allLectures ->
                val related = allLectures
                    .filter { it.chapterId == chapterId && it.id != lectureId }
                    .take(5)
                _uiState.value = _uiState.value.copy(relatedLectures = related)
            }
        }
    }
    
    private fun loadComments(lectureId: String) {
        viewModelScope.launch {
            commentRepository.observeComments(lectureId).collect { comments ->
                _uiState.value = _uiState.value.copy(comments = comments)
            }
        }
    }
    
    private fun incrementViewCount(sessionId: String, lectureId: String) {
        viewModelScope.launch {
            lectureRepository.incrementViewCount(sessionId, lectureId)
        }
    }
    
    fun addComment(text: String) {
        val user = _uiState.value.currentUser ?: return
        val lectureId = _uiState.value.lecture?.id ?: return
        
        viewModelScope.launch {
            val comment = Comment(
                userId = user.uid,
                userName = user.name,
                userPicture = user.picture,
                text = text
            )
            commentRepository.addComment(lectureId, comment)
        }
    }
    
    fun voteComment(commentId: String, voteType: String) {
        val user = _uiState.value.currentUser ?: return
        val lectureId = _uiState.value.lecture?.id ?: return
        
        viewModelScope.launch {
            commentRepository.voteComment(lectureId, commentId, user.uid, voteType)
        }
    }
}
