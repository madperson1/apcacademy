package com.apcacademy.ui.screens.lecture

import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.apcacademy.data.model.Comment
import com.apcacademy.data.model.Lecture
import com.apcacademy.ui.theme.Primary
import com.apcacademy.ui.theme.Secondary
import com.apcacademy.ui.theme.getChapterColor

/**
 * Lecture screen with YouTube player and comments.
 * Matches website's LecturePage.tsx
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LectureScreen(
    chapterId: Int,
    lectureId: String,
    onNavigateBack: () -> Unit,
    onNavigateToLecture: (String) -> Unit,
    viewModel: LectureViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(chapterId, lectureId) {
        viewModel.loadLecture(chapterId, lectureId)
    }
    
    val chapterColor = getChapterColor(chapterId)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.lecture?.title ?: "Lecture",
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = chapterColor,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Primary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Video Player
                item {
                    if (uiState.isOnline) {
                        YouTubePlayer(
                            videoId = uiState.lecture?.videoId ?: "",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )
                    } else {
                        // No internet message
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WifiOff,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "No Internet Connection",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Video requires internet to play",
                                    color = Color.White.copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
                
                // Lecture info
                item {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = uiState.lecture?.title ?: "",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${uiState.lecture?.viewCount ?: 0} views",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            Text(
                                text = uiState.chapter?.title ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = chapterColor
                            )
                        }
                    }
                }
                
                // Related lectures
                if (uiState.relatedLectures.isNotEmpty()) {
                    item {
                        Text(
                            text = "More from this chapter",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    
                    items(uiState.relatedLectures) { lecture ->
                        RelatedLectureItem(
                            lecture = lecture,
                            onClick = { onNavigateToLecture(lecture.id) }
                        )
                    }
                }
                
                // Comments section
                item {
                    Divider(modifier = Modifier.padding(vertical = 16.dp))
                    
                    CommentSection(
                        comments = uiState.comments,
                        currentUser = uiState.currentUser,
                        onAddComment = { viewModel.addComment(it) },
                        onVote = { commentId, voteType ->
                            viewModel.voteComment(commentId, voteType)
                        }
                    )
                }
            }
        }
    }
}

/**
 * YouTube player using WebView
 */
@Composable
private fun YouTubePlayer(
    videoId: String,
    modifier: Modifier = Modifier
) {
    val embedUrl = "https://www.youtube.com/embed/$videoId?playsinline=1&autoplay=0"
    
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                loadUrl(embedUrl)
            }
        },
        update = { webView ->
            webView.loadUrl(embedUrl)
        },
        modifier = modifier
    )
}

@Composable
private fun RelatedLectureItem(
    lecture: Lecture,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(80.dp, 45.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Gray.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayCircle,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Text(
            text = lecture.title,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2
        )
    }
}

@Composable
private fun CommentSection(
    comments: List<Comment>,
    currentUser: com.apcacademy.data.model.User?,
    onAddComment: (String) -> Unit,
    onVote: (String, String) -> Unit
) {
    var commentText by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = "Comments (${comments.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Add comment
        if (currentUser != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = currentUser.picture,
                    contentDescription = null,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("Add a comment...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    trailingIcon = {
                        if (commentText.isNotBlank()) {
                            IconButton(onClick = {
                                onAddComment(commentText)
                                commentText = ""
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "Post",
                                    tint = Primary
                                )
                            }
                        }
                    },
                    singleLine = true
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Comments list
        comments.filter { !it.isHidden }.forEach { comment ->
            CommentItem(
                comment = comment,
                currentUserId = currentUser?.uid,
                onLike = { onVote(comment.id, "like") },
                onDislike = { onVote(comment.id, "dislike") }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        if (comments.isEmpty()) {
            Text(
                text = "No comments yet. Be the first to comment!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CommentItem(
    comment: Comment,
    currentUserId: String?,
    onLike: () -> Unit,
    onDislike: () -> Unit
) {
    val userVote = currentUserId?.let { comment.votes[it] }
    
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        AsyncImage(
            model = comment.userPicture,
            contentDescription = null,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = comment.userName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            Text(
                text = comment.text,
                style = MaterialTheme.typography.bodyMedium
            )
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                IconButton(
                    onClick = onLike,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (userVote == "like") Icons.Default.ThumbUp else Icons.Default.ThumbUpOffAlt,
                        contentDescription = "Like",
                        modifier = Modifier.size(16.dp),
                        tint = if (userVote == "like") Primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${comment.likeCount}",
                    style = MaterialTheme.typography.bodySmall
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                IconButton(
                    onClick = onDislike,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (userVote == "dislike") Icons.Default.ThumbDown else Icons.Default.ThumbDownOffAlt,
                        contentDescription = "Dislike",
                        modifier = Modifier.size(16.dp),
                        tint = if (userVote == "dislike") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${comment.dislikeCount}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
