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
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Simple data model
data class ExerciseItem(val title: String, val duration: String, val description: String)

@Composable
fun ExercisesScreen() {
    // ✅ Local data (no arguments)
    val statsThisWeek = "18 min"
    val statsStreak = "3 days"
    val filters = listOf("All", "Breathing", "Grounding", "CBT", "Favorites")
    val featured = ExerciseItem("Quick Reset", "Breathing (2 min)", "Reset in 2 minutes.")
    val recommended = listOf(
        ExerciseItem("Breathing", "2 min", "A simple breathing exercise"),
        ExerciseItem("Grounding", "5 min", "Bring attention to the present"),
        ExerciseItem("CBT Reflection", "7 min", "Challenge unhelpful thoughts")
    )

    // Colors
    val bgTop = Color(0xFF0F1624)
    val bgBottom = Color(0xFF0B0F14)
    val accent = Color(0xFF90CAF9)

    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(filters.first()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        val infinite = rememberInfiniteTransition(label = "ex-bg")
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
                    listOf(accent.copy(alpha = 0.04f * (0.5f + 0.5f * shift)), Color.Transparent)
                )
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Text("Exercises", color = Color(0xFFECEFF1), fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("Short guided practices for calm and clarity", color = Color(0xFF90A4AE))

            Spacer(Modifier.height(12.dp))
            StatsCard(statsThisWeek = statsThisWeek, statsStreak = statsStreak)

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF90A4AE)) },
                placeholder = { Text("Search breathing, grounding, CBT...", color = Color(0xFF78909C)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFE0E6EA)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(Modifier.height(10.dp))
            FilterRow(filters = filters, selected = selectedFilter, onSelect = { selectedFilter = it }, accent = accent)

            Spacer(Modifier.height(12.dp))
            FeaturedCard(item = featured)

            Spacer(Modifier.height(8.dp))
            Text("Recommended", color = Color(0xFFE3F2FD), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(recommended.size) { i ->
                    ExerciseRow(item = recommended[i])
                }
            }
        }
    }
}

@Composable
private fun StatsCard(statsThisWeek: String, statsStreak: String) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(statsThisWeek, color = Color(0xFFECEFF1), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text("This week", color = Color(0xFF90A4AE))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(statsStreak, color = Color(0xFFECEFF1), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text("Streak", color = Color(0xFF90A4AE))
            }
            Text("View trends", color = Color(0xFF90CAF9))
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
private fun FeaturedCard(item: ExerciseItem) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(item.title, color = Color(0xFFECEFF1), fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(item.duration, color = Color(0xFF90A4AE))
            Spacer(Modifier.height(8.dp))
            Text(item.description, color = Color(0xFFCFD8DC))
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = { /* Start */ },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E3B4E))
                ) { Text("Start", color = Color.White) }
                Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0F1A2C))
                        .border(1.dp, Color(0xFF22314A), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, tint = Color(0xFF90A4AE))
                    Spacer(Modifier.size(8.dp))
                    Text("Add to Favorites", color = Color(0xFFE0E6EA))
                }
                Spacer(Modifier.size(12.dp))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0F1A2C))
                        .border(1.dp, Color(0xFF22314A), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF90A4AE))
                    Spacer(Modifier.size(8.dp))
                    Text("Preview", color = Color(0xFFE0E6EA))
                }
            }
        }
    }
}

@Composable
private fun ExerciseRow(item: ExerciseItem) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, color = Color(0xFFECEFF1), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text(item.duration, color = Color(0xFF90A4AE))
                }
                Button(
                    onClick = { /* Start */ },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E3B4E))
                ) { Text("Start", color = Color.White) }
            }
            Spacer(Modifier.height(8.dp))
            Text(item.description, color = Color(0xFFB0BEC5))
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0F1A2C))
                        .border(1.dp, Color(0xFF22314A), RoundedCornerShape(10.dp))
                        .clickable { /* Favorite */ }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, tint = Color(0xFF90A4AE))
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0F1A2C))
                        .border(1.dp, Color(0xFF22314A), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF90A4AE))
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun ExercisesPreview() {
    Surface(color = Color(0xFF0B0F14)) {
        ExercisesScreen()
    }
}
