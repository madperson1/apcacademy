package com.apcacademy.ui.screens.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.apcacademy.ui.components.ChapterCard
import com.apcacademy.ui.theme.Primary
import com.apcacademy.ui.theme.PrimaryDark
import com.apcacademy.ui.theme.Secondary
import kotlin.random.Random

/**
 * Home screen with Hero section and Chapters grid.
 * Matches website's HomePage.tsx + Hero.tsx
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToChapter: (Int) -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToLive: () -> Unit,
    onNavigateToAdmin: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = Secondary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "APC Academy",
                            color = Secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    // Session selector for admins with multiple sessions
                    if (uiState.currentUser?.isAdmin == true && uiState.sessions.isNotEmpty()) {
                        var expanded by remember { mutableStateOf(false) }
                        
                        Box {
                            TextButton(onClick = { expanded = true }) {
                                Text(
                                    text = uiState.sessions.find { it.id == uiState.selectedSessionId }?.name ?: "Select",
                                    color = Color.White,
                                    fontSize = 12.sp
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                uiState.sessions.forEach { session ->
                                    DropdownMenuItem(
                                        text = { Text(session.name) },
                                        onClick = {
                                            viewModel.selectSession(session.id)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    
                    // Live button
                    IconButton(onClick = onNavigateToLive) {
                        Icon(
                            imageVector = Icons.Default.LiveTv,
                            contentDescription = "Live",
                            tint = Color.White
                        )
                    }
                    
                    // Shop button
                    IconButton(onClick = onNavigateToShop) {
                        Icon(
                            imageVector = Icons.Default.Store,
                            contentDescription = "Shop",
                            tint = Color.White
                        )
                    }
                    
                    // Profile button
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profile",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Primary
                )
            )
        },
        bottomBar = {
            // Admin navigation bar
            if (uiState.currentUser?.isAdmin == true) {
                NavigationBar(
                    containerColor = Primary
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Home") },
                        selected = true,
                        onClick = { },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Secondary,
                            selectedTextColor = Secondary,
                            unselectedIconColor = Color.White.copy(alpha = 0.7f),
                            unselectedTextColor = Color.White.copy(alpha = 0.7f)
                        )
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Upload, contentDescription = null) },
                        label = { Text("Upload") },
                        selected = false,
                        onClick = { onNavigateToAdmin("upload") },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color.White.copy(alpha = 0.7f),
                            unselectedTextColor = Color.White.copy(alpha = 0.7f)
                        )
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.People, contentDescription = null) },
                        label = { Text("Students") },
                        selected = false,
                        onClick = { onNavigateToAdmin("students") },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color.White.copy(alpha = 0.7f),
                            unselectedTextColor = Color.White.copy(alpha = 0.7f)
                        )
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Category, contentDescription = null) },
                        label = { Text("Sessions") },
                        selected = false,
                        onClick = { onNavigateToAdmin("sessions") },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color.White.copy(alpha = 0.7f),
                            unselectedTextColor = Color.White.copy(alpha = 0.7f)
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Section
            HeroSection(
                onExploreClick = { /* Scroll to chapters */ }
            )
            
            // Chapters Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Physics Chapters",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                // Chapters grid (not inside LazyColumn)
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    uiState.chapters.forEach { chapter ->
                        ChapterCard(
                            chapter = chapter,
                            onClick = { onNavigateToChapter(chapter.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Hero section with animated gradient background
 */
@Composable
private fun HeroSection(
    onExploreClick: () -> Unit
) {
    // Particle animation
    val particles = remember {
        List(30) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 4 + 2,
                alpha = Random.nextFloat() * 0.3f + 0.1f
            )
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .background(
                Brush.linearGradient(
                    colors = listOf(Primary, PrimaryDark, Primary)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { particle ->
                drawCircle(
                    color = Color.White.copy(alpha = particle.alpha),
                    radius = particle.size,
                    center = Offset(particle.x * size.width, particle.y * size.height)
                )
            }
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Caring Your Physics Journey",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 36.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Master SSC Physics with comprehensive lessons, interactive quizzes, and expert guidance.",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = onExploreClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Secondary,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text(
                    text = "Explore Chapters",
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ArrowDownward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private data class Particle(
    val x: Float,
    val y: Float,
    val size: Float,
    val alpha: Float
)
