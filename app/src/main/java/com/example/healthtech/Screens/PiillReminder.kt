package com.example.healthtech.Screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Medication(
    val name: String,
    val strength: String,
    val form: String,
    val scheduleDisplay: String,
    val adherencePercent: Int,
    val tags: List<String>
)

@Composable
fun PillReminderScreen() {
    // Default data
    val upcoming = Medication(
        name = "Metformin",
        strength = "500 mg",
        form = "Tablet",
        scheduleDisplay = "08:00 · 20:00",
        adherencePercent = 86,
        tags = listOf("After food", "With water")
    )
    val dueNow = listOf(
        Medication("Amoxicillin", "250 mg", "Capsule", "8:00 · 20:00", 73, emptyList()),
        Medication("Cetirizine", "10 mg", "Tablet", "21:00", 92, emptyList())
    )
    val overdue = listOf(
        Medication("Lisinopril", "10 mg", "Tablet", "07:00", 85, emptyList())
    )

    // Local UI setup
    val bgTop = Color(0xFF0F1624)
    val bgBottom = Color(0xFF0B0F14)
    val accent = Color(0xFFFF8A80)

    var query by remember { mutableStateOf(TextFieldValue("")) }
    var selectedFilter by remember { mutableStateOf("Active") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Keep meds on time. Track adherence.",
                style = MaterialTheme.typography.titleLarge.copy(color = Color(0xFFECEFF1), fontWeight = FontWeight.SemiBold)
            )

            UpcomingCard(
                medication = upcoming,
                accent = accent,
                onMarkTaken = {},
                onSnooze = {},
                onSkip = {}
            )

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                AdherenceRing(percent = 0.86f, accent = Color(0xFF69F0AE))
                Spacer(Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("7-day:", color = Color(0xFFB0BEC5), fontSize = 14.sp)
                    Text("86%", color = Color(0xFFECEFF1), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = {}) {
                    Text("View insights", color = Color(0xFFB0BEC5))
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF90A4AE)) },
                placeholder = { Text("Search medicines...", color = Color(0xFF78909C)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFE0E6EA)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            FilterRow(
                filters = listOf("Active", "Paused", "Completed", "Morning"),
                selected = selectedFilter,
                onSelect = { selectedFilter = it },
                accent = accent
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item { SectionHeader("Due now") }
                items(dueNow) { med ->
                    MedicationRow(
                        medication = med,
                        actionText = "Mark Taken",
                        onAction = {}
                    )
                }
                item { SectionHeader("Overdue") }
                items(overdue) { med ->
                    MedicationRow(
                        medication = med,
                        actionText = "Mark Taken",
                        onAction = {}
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingCard(
    medication: Medication,
    accent: Color,
    onMarkTaken: () -> Unit,
    onSnooze: () -> Unit,
    onSkip: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "upcomingCard")
    val shift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "shift"
    )

    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF182132)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.background(Color(0xFF192338))) {
            Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                val radius = size.minDimension * (0.3f + 0.05f * kotlin.math.sin(shift * Math.PI).toFloat())
                drawCircle(color = accent.copy(alpha = 0.25f), radius = radius, center = Offset(size.width * 0.8f, size.height * 0.2f))
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "${medication.name} ${medication.strength}",
                    style = MaterialTheme.typography.titleLarge.copy(color = Color(0xFF1B1B1B)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFCDD2))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
                Spacer(Modifier.size(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = Color(0xFF263238))
                    Spacer(Modifier.size(6.dp))
                    Text("Due in 12 min", color = Color(0xFFECEFF1))
                }
                Spacer(Modifier.size(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Tag(text = "After food")
                    Tag(text = "With water", icon = Icons.Rounded.CheckCircle)
                }

                Spacer(Modifier.size(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(remember { MutableInteractionSource() }, null) { onMarkTaken() }) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF69F0AE))
                        Spacer(Modifier.size(8.dp))
                        Text("Mark Taken", color = Color(0xFFE0E6EA), fontWeight = FontWeight.Medium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(remember { MutableInteractionSource() }, null) { onSnooze() }) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFFB0BEC5))
                        Spacer(Modifier.size(8.dp))
                        Text("Snooze 10m", color = Color(0xFFB0BEC5))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(remember { MutableInteractionSource() }, null) { onSkip() }) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = Color(0xFFB0BEC5))
                        Spacer(Modifier.size(8.dp))
                        Text("Skip", color = Color(0xFFB0BEC5))
                    }
                }
            }
        }
    }
}

@Composable
private fun Tag(text: String, icon: ImageVector? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF233149))
            .border(1.dp, Color(0xFF2F3D55), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = Color(0xFFB0BEC5), modifier = Modifier.size(16.dp))
            Spacer(Modifier.size(6.dp))
        }
        Text(text, color = Color(0xFFCFD8DC))
    }
}

@Composable
private fun AdherenceRing(percent: Float, accent: Color) {
    val animated by animateFloatAsState(targetValue = percent.coerceIn(0f, 1f), animationSpec = tween(900), label = "adherence")
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
        Canvas(modifier = Modifier.size(64.dp)) {
            val track = Color(0xFF263244)
            val stroke = 8.dp.toPx()
            drawArc(color = track, startAngle = -90f, sweepAngle = 360f, useCenter = false, style = Stroke(width = stroke, cap = StrokeCap.Round))
            drawArc(color = accent, startAngle = -90f, sweepAngle = 360f * animated, useCenter = false, style = Stroke(width = stroke, cap = StrokeCap.Round))
        }
        Text(text = "${(animated * 100).toInt()}%", color = Color(0xFFECEFF1), fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun FilterRow(filters: List<String>, selected: String, onSelect: (String) -> Unit, accent: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        filters.forEach { f ->
            val isSelected = f == selected
            val bg = if (isSelected) accent.copy(alpha = 0.22f) else Color(0xFF1A2538)
            val border = if (isSelected) accent.copy(alpha = 0.45f) else Color(0xFF273349)
            Text(
                text = f,
                color = if (isSelected) Color(0xFFFFEBEE) else Color(0xFFB0BEC5),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(bg)
                    .border(1.dp, border, RoundedCornerShape(50))
                    .clickable { onSelect(f) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(text, color = Color(0xFFE3F2FD), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun MedicationRow(medication: Medication, actionText: String, onAction: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF111A2A))
            .border(1.dp, Color(0xFF1E2940), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0xFF1B263B))
                .border(1.dp, Color(0xFF2B3954), CircleShape)
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF455A64), modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("${medication.name} ${medication.strength}", color = Color(0xFFE0E6EA), fontWeight = FontWeight.SemiBold)
            Text(medication.form, color = Color(0xFF90A4AE), fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(medication.scheduleDisplay, color = Color(0xFFB0BEC5), fontSize = 12.sp)
                Text("·", color = Color(0xFF455A64))
                Text("After meals", color = Color(0xFFB0BEC5), fontSize = 12.sp)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${medication.adherencePercent}%", color = Color(0xFFE0E6EA))
            Spacer(Modifier.size(8.dp))
            TextButton(onClick = onAction) { Text(actionText, color = Color(0xFF90CAF9)) }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun PillReminderPreview() {
    Surface(color = Color(0xFF0B0F14)) {
        PillReminderScreen()
    }
}
