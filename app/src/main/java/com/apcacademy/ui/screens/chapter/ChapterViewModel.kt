package com.apcacademy.ui.screens.chapter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apcacademy.data.model.Chapter
import com.apcacademy.data.model.ChaptersData
import com.apcacademy.data.model.Lecture
import com.apcacademy.data.model.User
import com.apcacademy.data.repository.AuthRepository
import com.apcacademy.data.repository.LectureRepository
import com.apcacademy.data.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChapterUiState(
    val chapter: Chapter? = null,
    val lectures: List<Lecture> = emptyList(),
    val currentUser: User? = null,
    val selectedSessionId: String = "",
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false
)

@HiltViewModel
class ChapterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val lectureRepository: LectureRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ChapterUiState())
    val uiState: StateFlow<ChapterUiState> = _uiState.asStateFlow()
    
    fun loadChapter(chapterId: Int) {
        val chapter = ChaptersData.getChapterById(chapterId)
        _uiState.value = _uiState.value.copy(chapter = chapter)
        
        viewModelScope.launch {
            authRepository.observeAuthState().collect { authState ->
                val user = authState.currentUser
                val sessionId = user?.purchasedSessions?.firstOrNull() ?: ""
                val hasAccess = user?.isAdmin == true || (user?.purchasedSessions?.isNotEmpty() == true)
                
                _uiState.value = _uiState.value.copy(
                    currentUser = user,
                    selectedSessionId = sessionId,
                    hasAccess = hasAccess,
                    isLoading = authState.isLoading
                )
                
                if (sessionId.isNotEmpty() && hasAccess) {
                    loadLectures(sessionId, chapterId)
                }
            }
        }
    }
    
    private fun loadLectures(sessionId: String, chapterId: Int) {
        viewModelScope.launch {
            lectureRepository.observeLectures(sessionId).collect { allLectures ->
                val chapterLectures = allLectures.filter { it.chapterId == chapterId }
                _uiState.value = _uiState.value.copy(
                    lectures = chapterLectures,
                    isLoading = false
                )
            }
        }
    }
}
