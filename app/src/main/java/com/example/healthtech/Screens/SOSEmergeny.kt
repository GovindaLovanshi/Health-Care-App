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
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class SosContact(val name: String, val color: Color)

@Composable
fun SOSEmergencyScreen() {
    // ✅ Local data (no arguments)
    val locationAccuracy = "±10 m"
    val latLong = "22.7196° N, 75.8577° E"
    val lastUpdated = "14:25"
    val contacts = listOf(
        SosContact("Gaju", Color(0xFFFFCC80)),
        SosContact("Raju", Color(0xFFB39DDB)),
        SosContact("Ranja", Color(0xFF80DEEA))
    )

    val bgTop = Color(0xFF0F1624)
    val bgBottom = Color(0xFF0B0F14)
    val accent = Color(0xFFE53935)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Subtle moving glow background
        val infinite = rememberInfiniteTransition(label = "sos-bg")
        val shift by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                tween(14000, easing = FastOutSlowInEasing),
                RepeatMode.Restart
            ),
            label = "shift"
        )
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.08f * (0.5f + 0.5f * shift)), Color.Transparent)
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(Modifier.height(8.dp))

            // ✅ Hold button (trigger alert)
            HoldToSendButton(accent = accent, onComplete = {
                // Action after hold complete (e.g., send alert)
            })

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Send an alert to",
                    color = Color(0xFFECEFF1),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Your live location and a brief summary to selected contacts.",
                    color = Color(0xFFB0BEC5),
                    textAlign = TextAlign.Center
                )
            }

            LocationCard(
                accent = accent,
                accuracy = locationAccuracy,
                latlong = latLong,
                lastUpdated = lastUpdated
            )

            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Who will be notified",
                        color = Color(0xFFECEFF1),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(contacts) { c -> ContactRow(c) }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HoldToSendButton(accent: Color, onComplete: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(pressed) {
        if (pressed) {
            progress = 0f
            while (progress < 1f && pressed) {
                delay(50)
                progress += 0.05f
            }
            if (pressed) onComplete()
            pressed = false
            progress = 0f
        } else progress = 0f
    }

    val animated by animateFloatAsState(targetValue = progress, animationSpec = tween(150), label = "sos-progress")
    val halo = rememberInfiniteTransition(label = "halo").animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "haloAnim"
    ).value

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
        // Pulsing halo
        Box(
            modifier = Modifier
                .size((220 * halo).dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.12f))
        )
        Box(
            modifier = Modifier
                .size(220.dp)
                .clip(CircleShape)
                .background(Color(0xFF1C252F))
                .border(2.dp, accent.copy(alpha = 0.25f), CircleShape)
        )
        // Progress ring
        Canvas(modifier = Modifier.size(220.dp)) {
            val stroke = 10.dp.toPx()
            drawArc(
                color = Color(0xFF2E3B4E),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
            )
            drawArc(
                color = accent,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(170.dp)
                .clip(CircleShape)
                .background(accent)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = { pressed = true },
                        onPress = {
                            pressed = true
                            tryAwaitRelease()
                            pressed = false
                        }
                    )
                }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("HOLD", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                Text("TO SEND", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun LocationCard(accent: Color, accuracy: String, latlong: String, lastUpdated: String) {
    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF213145)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Current location", color = Color(0xFFECEFF1), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text("$accuracy · $latlong", color = Color(0xFFB0BEC5))
                Text("Last updated: $lastUpdated", color = Color(0xFF78909C), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ContactRow(contact: SosContact) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(contact.color.copy(alpha = 0.4f))
        )
        Spacer(Modifier.size(12.dp))
        Text(contact.name, color = Color(0xFFE0E6EA), fontSize = 16.sp, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.MoreVert, contentDescription = null, tint = Color(0xFF90A4AE))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun SOSEmergencyPreview() {
    Surface(color = Color(0xFF0B0F14)) {
        SOSEmergencyScreen()
    }
}
