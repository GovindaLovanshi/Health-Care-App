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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ArrowBack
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

// ------------------------------
// Data Models
// ------------------------------
data class TimelineSymptom(
    val title: String,
    val severityLabel: String,
    val note: String,
    val time: String
)

data class TimelineMedication(
    val title: String,
    val time: String,
    val status: String
)

// ------------------------------
// Main Screen (No Arguments)
// ------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthTimelineScreen() {
    // Local Sample Data
    val symptom = TimelineSymptom(
        title = "Fever & cough",
        severityLabel = "Moderate",
        note = "The fever and cough are generally mild, but if it persists, consider a COVID test.",
        time = "9:12 AM"
    )
    val med = TimelineMedication(
        title = "Metformin 500 mg",
        time = "8:00 AM",
        status = "Taken on time"
    )
    val todayItems = listOf(symptom, med)

    val bgTop = Color(0xFF0F1624)
    val bgBottom = Color(0xFF0B0F14)
    val accent = Color(0xFF90CAF9)
    var selectedFilter by remember { mutableStateOf("Today") }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color(0xFFECEFF1)
                ),
                navigationIcon = {
                    IconButton(onClick = { /* handle back */ }) {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = Color(0xFFB0BEC5)
                        )
                    }
                },
                title = {
                    Column {
                        Text("Health Timeline", fontWeight = FontWeight.Bold)
                        Text("Your health events in order", color = Color(0xFF90A4AE), fontSize = 12.sp)
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
                .navigationBarsPadding()
                .padding(padding)
        ) {
            val infinite = rememberInfiniteTransition(label = "timeline-bg")
            val shift by infinite.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    tween(16000, easing = FastOutSlowInEasing),
                    RepeatMode.Restart
                ),
                label = "shift"
            )

            Canvas(modifier = Modifier.matchParentSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.04f * (0.5f + 0.5f * shift)), Color.Transparent)
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(8.dp))
                FilterRow(
                    filters = listOf("Today", "This week", "This month", "Custom"),
                    selected = selectedFilter,
                    onSelect = { selectedFilter = it },
                    accent = accent
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Mon, 21 Aug",
                    color = Color(0xFFECEFF1),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(vertical = 6.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 26.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(todayItems.size) { index ->
                        when (val item = todayItems[index]) {
                            is TimelineSymptom -> SymptomCard(item)
                            is TimelineMedication -> MedicationCard(item)
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------
// Filter Row
// ------------------------------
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

// ------------------------------
// Symptom Card
// ------------------------------
@Composable
private fun SymptomCard(item: TimelineSymptom) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(item.title, color = Color(0xFFECEFF1), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFFF3E0))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(item.severityLabel, color = Color(0xFF5D4037), fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.size(8.dp))
                Text("(started yesterday)", color = Color(0xFF90A4AE))
            }
            Spacer(Modifier.height(12.dp))
            Text(item.note, color = Color(0xFFCFD8DC))
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(item.time, color = Color(0xFF90A4AE))
                Spacer(Modifier.weight(1f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFECEFF1).copy(alpha = 0.08f))
                        .border(1.dp, Color(0xFF2A3A53), RoundedCornerShape(14.dp))
                        .clickable { /* handle view details */ }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text("View details", color = Color(0xFFECEFF1))
                    Spacer(Modifier.size(6.dp))
                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = Color(0xFFB0BEC5))
                }
            }
        }
    }
}

// ------------------------------
// Medication Card
// ------------------------------
@Composable
private fun MedicationCard(item: TimelineMedication) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF69F0AE))
                )
                Spacer(Modifier.size(10.dp))
                Text(item.title, color = Color(0xFFECEFF1), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(item.time, color = Color(0xFF90A4AE))
                Text("Taken on time", color = Color(0xFF90A4AE))
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Edit log", color = Color(0xFFE0E6EA), modifier = Modifier.clickable { })
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF90CAF9))
                        .clickable { /* handle mark taken */ }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text("Mark taken now", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ------------------------------
// Preview
// ------------------------------
@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun HealthTimelinePreview() {
    Surface(color = Color(0xFF0B0F14)) {
        HealthTimelineScreen()
    }
}
