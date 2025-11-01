package com.example.healthtech.Screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class NotificationItem(
    val iconType: String,
    val title: String,
    val subtitle: String,
    val trailing: String
)

@Composable
fun NotificationsScreen() {
    // 🔹 Dummy Data (Previously passed as parameters)
    val countsHeader = "3 unread"
    val subHeader = "2 meds · 1 appointment"
    val filters = listOf("All", "Unread", "Meds", "Appointments", "Reports")
    val selectedFilter = "All"

    val today = listOf(
        NotificationItem("med", "Dolo 650 — next dose due", "Due at 8:00 PM · Tap to mark taken", "5m"),
        NotificationItem("appt", "Annual check-up", "In 30 minutes · Tap to view", "1h")
    )
    val yesterday = listOf(
        NotificationItem("report", "Blood test results available", "Tap to open report", "6h")
    )
    val earlier = listOf(
        NotificationItem("mood", "Mood: Anxious", "Tap to log", "2d")
    )

    // 🔹 UI Colors
    val bgTop = Color(0xFF0F1624)
    val bgBottom = Color(0xFF0B0F14)
    val accent = Color(0xFF90CAF9)
    var filter by remember { mutableStateOf(selectedFilter) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        val infinite = rememberInfiniteTransition(label = "notif-bg")
        val shift = infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                tween(16000, easing = FastOutSlowInEasing),
                RepeatMode.Restart
            ),
            label = "shift"
        ).value

        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    listOf(
                        accent.copy(alpha = 0.04f * (0.5f + 0.5f * shift)),
                        Color.Transparent
                    )
                )
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Text(countsHeader, color = Color(0xFFECEFF1), fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(subHeader, color = Color(0xFF90A4AE), modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))

            FilterRow(filters = filters, selected = filter, onSelect = { filter = it }, accent = accent)
            Spacer(Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (today.isNotEmpty()) {
                    item { SectionHeader("Today") }
                    items(today.size) { i -> NotificationCard(today[i]) }
                }
                if (yesterday.isNotEmpty()) {
                    item { SectionHeader("Yesterday") }
                    items(yesterday.size) { i -> NotificationCard(yesterday[i]) }
                }
                if (earlier.isNotEmpty()) {
                    item { SectionHeader("Earlier") }
                    items(earlier.size) { i -> NotificationCard(earlier[i]) }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(filters: List<String>, selected: String, onSelect: (String) -> Unit, accent: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        filters.forEach { label ->
            val chosen = label == selected
            val bg = if (chosen) accent.copy(alpha = 0.22f) else Color(0xFF1A2538)
            val border = if (chosen) accent.copy(alpha = 0.45f) else Color(0xFF273349)
            Text(
                text = label,
                color = if (chosen) Color(0xFFEAF4FF) else Color(0xFFB0BEC5),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(bg)
                    .border(1.dp, border, RoundedCornerShape(50))
                    .clickable { onSelect(label) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        color = Color(0xFFE3F2FD),
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 6.dp)
    )
}

@Composable
private fun NotificationCard(item: NotificationItem) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
            val icon = when (item.iconType) {
                "med" -> Icons.Rounded.Add
                "appt" -> Icons.Rounded.Home
                else -> Icons.Rounded.Lock
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1B2A3F)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color(0xFF90CAF9))
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.title,
                    color = Color(0xFFECEFF1),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(item.subtitle, color = Color(0xFF90A4AE))
            }
            Spacer(Modifier.size(10.dp))
            Text(item.trailing, color = Color(0xFF90A4AE))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun NotificationsPreview() {
    Surface(color = Color(0xFF0B0F14)) {
        NotificationsScreen()
    }
}
