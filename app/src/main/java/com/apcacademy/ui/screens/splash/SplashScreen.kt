package com.apcacademy.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apcacademy.ui.theme.Secondary
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Animated splash screen matching the website's SplashScreen.tsx
 * Features: Orbiting atom animation, star background, gradient title
 */
@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit
) {
    // Trigger navigation after 3.5 seconds
    LaunchedEffect(Unit) {
        delay(3500)
        onSplashComplete()
    }
    
    // Animation states
    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    
    // Orbit rotation animation
    val orbitRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )
    
    // Nucleus pulse animation
    val nucleusPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    // Title fade-in animation
    var titleVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(500)
        titleVisible = true
    }
    
    val titleAlpha by animateFloatAsState(
        targetValue = if (titleVisible) 1f else 0f,
        animationSpec = tween(800),
        label = "titleAlpha"
    )
    
    // Generate static stars
    val stars = remember {
        List(100) {
            Star(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 2 + 1,
                alpha = Random.nextFloat() * 0.5f + 0.3f
            )
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1B2735),
                        Color(0xFF090A0F)
                    ),
                    radius = 1000f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Star background
        Canvas(modifier = Modifier.fillMaxSize()) {
            stars.forEach { star ->
                drawCircle(
                    color = Color.White.copy(alpha = star.alpha),
                    radius = star.size,
                    center = Offset(star.x * size.width, star.y * size.height)
                )
            }
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Atom animation
            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val centerX = size.width / 2
                    val centerY = size.height / 2
                    val orbitRadiusX = size.width * 0.4f
                    val orbitRadiusY = size.height * 0.15f
                    
                    // Draw orbit paths
                    listOf(0f, 60f, 120f).forEach { baseAngle ->
                        rotate(baseAngle, Offset(centerX, centerY)) {
                            drawOval(
                                color = Color.White.copy(alpha = 0.2f),
                                topLeft = Offset(centerX - orbitRadiusX, centerY - orbitRadiusY),
                                size = androidx.compose.ui.geometry.Size(orbitRadiusX * 2, orbitRadiusY * 2),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                            )
                        }
                    }
                    
                    // Draw electrons on each orbit
                    listOf(0f, 60f, 120f).forEachIndexed { index, baseAngle ->
                        val electronAngle = Math.toRadians((orbitRotation + index * 120).toDouble())
                        val electronX = centerX + (orbitRadiusX * cos(electronAngle) * cos(Math.toRadians(baseAngle.toDouble())) - orbitRadiusY * sin(electronAngle) * sin(Math.toRadians(baseAngle.toDouble()))).toFloat()
                        val electronY = centerY + (orbitRadiusX * cos(electronAngle) * sin(Math.toRadians(baseAngle.toDouble())) + orbitRadiusY * sin(electronAngle) * cos(Math.toRadians(baseAngle.toDouble()))).toFloat()
                        
                        // Electron glow
                        drawCircle(
                            color = Secondary.copy(alpha = 0.3f),
                            radius = 10.dp.toPx(),
                            center = Offset(electronX, electronY)
                        )
                        // Electron
                        drawCircle(
                            color = Secondary,
                            radius = 4.dp.toPx(),
                            center = Offset(electronX, electronY)
                        )
                    }
                    
                    // Nucleus
                    drawCircle(
                        color = Secondary,
                        radius = 15.dp.toPx() * nucleusPulse,
                        center = Offset(centerX, centerY)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Title with gradient
            Text(
                text = "APC ACADEMY",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = titleAlpha),
                textAlign = TextAlign.Center,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Tagline
            Text(
                text = "PHYSICS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.7f * titleAlpha),
                textAlign = TextAlign.Center,
                letterSpacing = 4.sp
            )
        }
    }
}

private data class Star(
    val x: Float,
    val y: Float,
    val size: Float,
    val alpha: Float
)
