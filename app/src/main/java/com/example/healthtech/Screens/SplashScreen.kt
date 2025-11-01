package com.example.healthtech.Screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Done

import androidx.compose.material.icons.rounded.Lock

import androidx.compose.material.icons.rounded.MoreVert

import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit = {},
    onGetStarted: () -> Unit = {},
    onLearnMore: () -> Unit = {},
    splashDuration: Long = 5000L
) {
    val bgTop = Color(0xFF0F1624)
    val bgBottom = Color(0xFF0B0F14)
    val accent = Color(0xFF34A8A8)
    val heartColor = Color(0xFF34A8A8)
    val crossColor = Color.White

    var isVisible by remember { mutableStateOf(false) }
    var showLoading by remember { mutableStateOf(false) }
    var showFeatures by remember { mutableStateOf(false) }
    var showButtons by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(500)
        isVisible = true
        delay(1000)
        showFeatures = true
        delay(1000)
        showButtons = true
        delay(1000)
        showLoading = true
        delay(splashDuration - 3500)
        onSplashComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .navigationBarsPadding()
    ) {
        // Animated background particles
        val infinite = rememberInfiniteTransition(label = "splash-bg")
        val shift = infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(8000, easing = FastOutSlowInEasing), RepeatMode.Restart),
            label = "shift"
        ).value

        Canvas(modifier = Modifier.fillMaxSize()) {
            // Floating particles effect
            for (i in 0..8) {
                val x = size.width * (0.1f + 0.8f * (i / 8f))
                val y = size.height * (0.2f + 0.6f * kotlin.math.sin(shift * Math.PI * 2 + i).toFloat())
                val radius = 4.dp.toPx() * (0.5f + 0.5f * kotlin.math.sin(shift * Math.PI + i).toFloat())
                drawCircle(
                    color = accent.copy(alpha = 0.1f),
                    radius = radius,
                    center = androidx.compose.ui.geometry.Offset(x, y)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
        ) {
            // Animated Heart Logo
            val heartScale by animateFloatAsState(
                targetValue = if (isVisible) 1f else 0f,
                animationSpec = tween(800, easing = FastOutSlowInEasing),
                label = "heart-scale"
            )
            val heartAlpha by animateFloatAsState(
                targetValue = if (isVisible) 1f else 0f,
                animationSpec = tween(600),
                label = "heart-alpha"
            )

            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(heartScale)
                    .alpha(heartAlpha)
            ) {
                // Heart shape with gradient
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val centerX = size.width / 2f
                    val centerY = size.height / 2f
                    val heartSize = size.minDimension * 0.4f
                    
                    // Heart shape using path
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(centerX, centerY + heartSize * 0.3f)
                        cubicTo(
                            centerX - heartSize * 0.5f, centerY - heartSize * 0.2f,
                            centerX - heartSize * 0.8f, centerY + heartSize * 0.1f,
                            centerX, centerY + heartSize * 0.6f
                        )
                        cubicTo(
                            centerX + heartSize * 0.8f, centerY + heartSize * 0.1f,
                            centerX + heartSize * 0.5f, centerY - heartSize * 0.2f,
                            centerX, centerY + heartSize * 0.3f
                        )
                    }
                    
                    drawPath(
                        path = path,
                        brush = Brush.radialGradient(
                            colors = listOf(heartColor, heartColor.copy(alpha = 0.8f)),
                            center = androidx.compose.ui.geometry.Offset(centerX, centerY)
                        )
                    )
                    
                    // Medical cross inside heart
                    val crossSize = heartSize * 0.3f
                    val strokeWidth = 6.dp.toPx()
                    drawLine(
                        color = crossColor,
                        start = androidx.compose.ui.geometry.Offset(centerX - crossSize/2, centerY),
                        end = androidx.compose.ui.geometry.Offset(centerX + crossSize/2, centerY),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = crossColor,
                        start = androidx.compose.ui.geometry.Offset(centerX, centerY - crossSize/2),
                        end = androidx.compose.ui.geometry.Offset(centerX, centerY + crossSize/2),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // App Name with animation
            val titleAlpha by animateFloatAsState(
                targetValue = if (isVisible) 1f else 0f,
                animationSpec = tween(600, delayMillis = 200),
                label = "title-alpha"
            )
            val titleOffset by animateFloatAsState(
                targetValue = if (isVisible) 0f else 30f,
                animationSpec = tween(600, delayMillis = 200),
                label = "title-offset"
            )

            Text(
                text = "MedMate",
                color = Color(0xFFECEFF1),
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(titleAlpha)
                    .padding(top = titleOffset.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tagline with animation
            val taglineAlpha by animateFloatAsState(
                targetValue = if (isVisible) 1f else 0f,
                animationSpec = tween(600, delayMillis = 400),
                label = "tagline-alpha"
            )
            val taglineOffset by animateFloatAsState(
                targetValue = if (isVisible) 0f else 30f,
                animationSpec = tween(600, delayMillis = 400),
                label = "tagline-offset"
            )

            Text(
                text = "Your AI Health Companion",
                color = Color(0xFF90A4AE),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(taglineAlpha)
                    .padding(top = taglineOffset.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Health Features Section
            val featuresAlpha by animateFloatAsState(
                targetValue = if (showFeatures) 1f else 0f,
                animationSpec = tween(600),
                label = "features-alpha"
            )
            val featuresOffset by animateFloatAsState(
                targetValue = if (showFeatures) 0f else 30f,
                animationSpec = tween(600),
                label = "features-offset"
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(featuresAlpha)
                    .padding(top = featuresOffset.dp)
            ) {
                Text(
                    text = "Comprehensive Health Management",
                    color = Color(0xFFE3F2FD),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Health Icons Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HealthFeatureIcon(
                        icon = Icons.Rounded.ThumbUp,
                        label = "Medication",
                        color = Color(0xFF64B5F6)
                    )
                    HealthFeatureIcon(
                        icon = Icons.Rounded.Lock,
                        label = "Vitals",
                        color = Color(0xFF4CAF50)
                    )
                    HealthFeatureIcon(
                        icon = Icons.Rounded.MoreVert,
                        label = "Mental",
                        color = Color(0xFFFF9800)
                    )
                    HealthFeatureIcon(
                        icon = Icons.Rounded.Done,
                        label = "Safety",
                        color = Color(0xFFE91E63)
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Action Buttons
            val buttonsAlpha by animateFloatAsState(
                targetValue = if (showButtons) 1f else 0f,
                animationSpec = tween(600),
                label = "buttons-alpha"
            )
            val buttonsOffset by animateFloatAsState(
                targetValue = if (showButtons) 0f else 30f,
                animationSpec = tween(600),
                label = "buttons-offset"
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(buttonsAlpha)
                    .padding(top = buttonsOffset.dp)
            ) {
                Button(
                    onClick = onGetStarted,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = "Get Started",
                        color = Color.Black,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Button(
                    onClick = onLearnMore,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .border(1.dp, accent, RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = "Learn More",
                        color = accent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Loading indicator with animation
            val loadingAlpha by animateFloatAsState(
                targetValue = if (showLoading) 1f else 0f,
                animationSpec = tween(400),
                label = "loading-alpha"
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(loadingAlpha)
            ) {
                CircularProgressIndicator(
                    color = accent,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(32.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Starting...",
                    color = Color(0xFF90A4AE),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun HealthFeatureIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color
) {
    val infinite = rememberInfiniteTransition(label = "icon-pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,

    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .scale(pulse)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f))
                .border(1.dp, color.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = Color(0xFFB0BEC5),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun SplashScreenPreview() {
    Surface(color = Color(0xFF0B0F14)) {
        SplashScreen()
    }
}