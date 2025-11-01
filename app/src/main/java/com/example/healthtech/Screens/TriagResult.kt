package com.example.healthtech.Screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class SeverityLevel {
    LOW, MODERATE, HIGH, CRITICAL
}

data class TriageResult(
    val title: String,
    val severity: SeverityLevel,
    val scorePercent: Int,
    val summary: String,
    val keySymptoms: List<String>,
    val recommendations: List<String>
)

@Composable
fun TriagResult() {
    // ✅ Using internal static sample data instead of arguments
    val result = remember {
        TriageResult(
            title = "Triage Result",
            severity = SeverityLevel.HIGH,
            scorePercent = 68,
            summary = "Based on your symptoms and vitals, there are signs of dehydration and elevated heart rate. Stay hydrated and reduce strenuous activity. If symptoms persist or worsen, seek medical advice.",
            keySymptoms = listOf("Fever", "Headache", "Fatigue", "Dizziness", "Rapid heartbeat", "Dry mouth"),
            recommendations = listOf(
                "Drink oral rehydration solution and water",
                "Rest in a cool, dark environment",
                "Monitor temperature every 4 hours",
                "Avoid caffeine and alcohol",
                "If chest pain occurs, call emergency services"
            )
        )
    }

    val darkBg = Color(0xFF0B0F14)
    val accent = when (result.severity) {
        SeverityLevel.LOW -> Color(0xFF4CAF50)
        SeverityLevel.MODERATE -> Color(0xFFFFC107)
        SeverityLevel.HIGH -> Color(0xFFFF7043)
        SeverityLevel.CRITICAL -> Color(0xFFE53935)
    }
    val gradient1 = Color(0xFF0F1B2E)
    val gradient2 = Color(0xFF0B0F14)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBackground(gradient1, gradient2))
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        AnimatedAuroraBackground(modifier = Modifier.matchParentSize(), accent = accent)

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            HeaderSection(result = result, accent = accent)

            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121826)),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SeverityGauge(score = result.scorePercent, accent = accent)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = result.summary,
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFCFD8DC), lineHeight = 20.sp)
                    )
                }
            }

            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121826)),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Key symptoms",
                        style = MaterialTheme.typography.titleMedium.copy(color = Color(0xFFE3F2FD), fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowChips(items = result.keySymptoms, accent = accent)
                }
            }

            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121826)),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Suggested next steps",
                        style = MaterialTheme.typography.titleMedium.copy(color = Color(0xFFE3F2FD), fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(result.recommendations) { rec ->
                            RecommendationRow(text = rec, accent = accent)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = { /* Share logic */ }, modifier = Modifier.weight(1f)) {
                    Text("Share", color = Color(0xFFB0BEC5))
                }
                Button(
                    onClick = { /* Find Care logic */ },
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.weight(2f)
                ) {
                    Text("Find Care Now", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(result: TriageResult, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        SeverityBadge(accent = accent, severity = result.severity)
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = result.title,
                style = MaterialTheme.typography.titleLarge.copy(color = Color(0xFFECEFF1), fontWeight = FontWeight.Bold)
            )
            Spacer(Modifier.size(4.dp))
            Text(
                text = severityLabel(result.severity),
                style = MaterialTheme.typography.bodyMedium.copy(color = accent)
            )
        }
        ScorePill(score = result.scorePercent, accent = accent)
    }
}

@Composable
private fun SeverityBadge(accent: Color, severity: SeverityLevel) {
    val infinite = rememberInfiniteTransition(label = "badge")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1800, easing = FastOutSlowInEasing)),
        label = "pulse"
    )

    val bg = Color(0xFF0E1624)

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(58.dp)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = 3.dp.toPx()
            drawCircle(color = accent.copy(alpha = 0.15f + 0.15f * pulse), style = Stroke(width = stroke))
            drawCircle(color = accent.copy(alpha = 0.08f * (1f - pulse)), radius = size.minDimension / 2f * (1.1f + pulse * 0.2f))
        }
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(bg)
                .border(1.dp, accent.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val icon = when (severity) {
                SeverityLevel.LOW -> Icons.Rounded.CheckCircle
                SeverityLevel.MODERATE -> Icons.Rounded.Info
                SeverityLevel.HIGH -> Icons.Rounded.Warning
                SeverityLevel.CRITICAL -> Icons.Rounded.CheckCircle
            }
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun ScorePill(score: Int, accent: Color) {
    val animatedScore by animateIntAsState(targetValue = score.coerceIn(0, 100), animationSpec = tween(800), label = "score")
    val track = Color(0xFF1B2233)
    Column(horizontalAlignment = Alignment.End) {
        Text("Risk", color = Color(0xFF90A4AE), fontSize = 12.sp)
        Spacer(Modifier.size(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(width = 120.dp, height = 10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(track)
            ) {
                val widthFraction = animatedScore / 100f
                Box(
                    modifier = Modifier
                        .fillMaxWidth(widthFraction)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accent)
                )
            }
            Spacer(Modifier.size(8.dp))
            Text("$animatedScore%", color = Color(0xFFECEFF1), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SeverityGauge(score: Int, accent: Color) {
    val animated by animateFloatAsState(targetValue = score.coerceIn(0, 100) / 100f, animationSpec = tween(900), label = "gauge")
    val track = Color(0xFF1A2333)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.size(84.dp)) {
            val stroke = 10.dp.toPx()
            val start = -210f
            val sweep = 240f
            drawArc(color = track, startAngle = start, sweepAngle = sweep, useCenter = false, style = Stroke(width = stroke, cap = StrokeCap.Round))
            drawArc(color = accent, startAngle = start, sweepAngle = sweep * animated, useCenter = false, style = Stroke(width = stroke, cap = StrokeCap.Round))
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("Overall risk score", color = Color(0xFFB0BEC5), fontSize = 12.sp)
            Spacer(Modifier.size(4.dp))
            Text(
                text = severityHeadline(score),
                style = MaterialTheme.typography.titleMedium.copy(color = Color(0xFFECEFF1), fontWeight = FontWeight.Medium)
            )
        }
    }
}

@Composable
private fun FlowChips(items: List<String>, accent: Color) {
    val rows = remember(items) { items.chunked(3) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { label -> Chip(label = label, accent = accent) }
            }
        }
    }
}

@Composable
private fun Chip(label: String, accent: Color) {
    val bg = Color(0xFF0E1726)
    val isShown by remember { mutableStateOf(true) }
    AnimatedVisibility(visible = isShown, enter = fadeIn(tween(300)), exit = fadeOut(tween(300))) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .shadow(2.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .background(bg)
                .border(1.dp, accent.copy(alpha = 0.18f), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.size(8.dp))
            Text(label, color = Color(0xFFCFD8DC))
        }
    }
}

@Composable
private fun RecommendationRow(text: String, accent: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0E1624))
            .border(1.dp, Color(0xFF1C2A3D), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.size(10.dp))
        Text(text, color = Color(0xFFE0E6EA), modifier = Modifier.weight(1f))
    }
}

@Composable
private fun AnimatedAuroraBackground(modifier: Modifier = Modifier, accent: Color) {
    val infinite = rememberInfiniteTransition(label = "aurora")
    val shift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing)),
        label = "shift"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val y1 = h * (0.15f + 0.05f * kotlin.math.sin(shift * Math.PI).toFloat())
        val y2 = h * (0.85f + 0.05f * kotlin.math.cos(shift * Math.PI).toFloat())
        drawRect(color = Color.Transparent)
        drawRect(brush = Brush.verticalGradient(colors = listOf(accent.copy(alpha = 0.08f), Color.Transparent), startY = 0f, endY = y1))
        drawRect(brush = Brush.verticalGradient(colors = listOf(Color.Transparent, accent.copy(alpha = 0.06f)), startY = y2, endY = h))
    }
}

private fun gradientBackground(c1: Color, c2: Color): Brush =
    Brush.linearGradient(listOf(c1, c2), start = Offset.Zero, end = Offset.Infinite)

private fun severityLabel(severity: SeverityLevel): String = when (severity) {
    SeverityLevel.LOW -> "Low severity"
    SeverityLevel.MODERATE -> "Moderate severity"
    SeverityLevel.HIGH -> "High severity"
    SeverityLevel.CRITICAL -> "Critical severity"
}

private fun severityHeadline(score: Int): String = when (score) {
    in 0..25 -> "Mild risk — monitor at home"
    in 26..50 -> "Moderate risk — consider advice"
    in 51..75 -> "High risk — seek care soon"
    else -> "Critical risk — immediate care needed"
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun TriagResultPreview() {
    Surface(color = Color(0xFF0B0F14)) {
        TriagResult()
    }
}
