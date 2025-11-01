package com.example.healthtech.Screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class Mood(val label: String, val emoji: String) {
    VERY_SAD("Very sad", "😟"),
    SAD("Sad", "☹️"),
    OKAY("Okay", "🙂"),
    HAPPY("Happy", "😊"),
    VERY_HAPPY("Very happy", "😃")
}

@Composable
fun MHExerciseScreen() {
    val bgTop = Color(0xFF0F1624)
    val bgBottom = Color(0xFF0B0F14)
    val accent = Color(0xFF90CAF9)

    var selectedMood by remember { mutableStateOf(Mood.OKAY) }
    var energy by remember { mutableStateOf(0.75f) }
    var note by remember { mutableStateOf(TextFieldValue("")) }
    var sleepHours by remember { mutableStateOf(7.5f) }
    var sleepQuality by remember { mutableStateOf("Good") }
    var toggleLateScreens by remember { mutableStateOf(false) }
    var toggleCaffeine by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        val infinite = rememberInfiniteTransition(label = "mh-bg")
        val shift by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                tween(15000, easing = FastOutSlowInEasing),
                RepeatMode.Restart
            ),
            label = "shift"
        )

        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.05f * (0.5f + 0.5f * shift)), Color.Transparent)
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "How do you feel today?",
                color = Color(0xFFECEFF1),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            // Mood Section
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Mood.values().forEach { mood ->
                    val chosen = mood == selectedMood
                    val glow by animateFloatAsState(
                        targetValue = if (chosen) 1f else 0f,
                        animationSpec = tween(300),
                        label = "mood"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(if (chosen) accent.copy(alpha = 0.18f) else Color(0xFF182235))
                                .border(
                                    1.dp,
                                    if (chosen) accent.copy(alpha = 0.45f) else Color(0xFF273349),
                                    CircleShape
                                )
                                .clickable { selectedMood = mood }
                        ) { Text(mood.emoji, fontSize = 26.sp) }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            mood.label,
                            color = Color(0xFFB0BEC5),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Text("Energy", color = Color(0xFFE3F2FD), fontWeight = FontWeight.SemiBold)
            EnergySliderNoArgs(energy) { energy = it }
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Low", color = Color(0xFF90A4AE), modifier = Modifier.weight(1f))
                Text("High", color = Color(0xFF90A4AE))
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = {
                    Text("Add a note (what’s on your mind?)", color = Color(0xFF78909C))
                },
                leadingIcon = {
                    Icon(Icons.Rounded.MoreVert, contentDescription = null, tint = Color(0xFF90A4AE))
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFE0E6EA)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Text("What affected you today?", color = Color(0xFFE3F2FD), fontWeight = FontWeight.SemiBold)
            ChipsRowNoArgs()

            SleepSectionNoArgs(sleepHours, sleepQuality) { newHours, newQuality ->
                sleepHours = newHours
                sleepQuality = newQuality
            }

            ToggleRowNoArgs("Late screens", toggleLateScreens) { toggleLateScreens = it }
            ToggleRowNoArgs("Caffeine after 6 PM", toggleCaffeine) { toggleCaffeine = it }

            SuggestionCardNoArgs()
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ✅ No argument versions

@Composable
private fun EnergySliderNoArgs(currentValue: Float, onValueChange: (Float) -> Unit) {
    val track = Color(0xFF263244)
    val fill = Color(0xFF64B5F6)
    val animated by animateFloatAsState(
        targetValue = currentValue.coerceIn(0f, 1f),
        animationSpec = tween(450),
        label = "energy"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(50))
            .background(track)
            .clickable {
                val next = if (currentValue < 1f) currentValue + 0.1f else 0f
                onValueChange(next)
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animated)
                .height(10.dp)
                .background(fill)
        )
    }
}

@Composable
private fun ChipsRowNoArgs() {
    val labels = listOf("Work", "Study", "Health", "Sleep", "Money", "Weather", "Social", "Travel")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        labels.forEach { label ->
            Text(
                text = label,
                color = Color(0xFFCFD8DC),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1A2538))
                    .border(1.dp, Color(0xFF273349), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun SleepSectionNoArgs(hours: Float, quality: String, onUpdate: (Float, String) -> Unit) {
    Text(
        "Sleep: ${String.format("%.1f", hours)}h",
        color = Color(0xFFE3F2FD),
        fontWeight = FontWeight.SemiBold
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF2A344A))
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        listOf("Poor", "Fair", "Good", "None").forEach { label ->
            val chosen = label == quality
            val bg = if (chosen) Color(0xFF90CAF9) else Color(0xFF182235)
            val color = if (chosen) Color.Black else Color(0xFFB0BEC5)
            Text(
                label,
                color = color,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
                    .border(
                        1.dp,
                        if (chosen) Color(0xFF90CAF9) else Color(0xFF273349),
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { onUpdate(hours, label) }
                    .padding(vertical = 10.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ToggleRowNoArgs(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF64B5F6))
        )
        Spacer(Modifier.size(10.dp))
        Text(label, color = Color(0xFFE0E6EA))
    }
}

@Composable
private fun SuggestionCardNoArgs() {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1B2A3F))
            ) {
                Icon(Icons.Rounded.MailOutline, contentDescription = null, tint = Color(0xFFFFF176))
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Today’s suggestion", color = Color(0xFFECEFF1), fontWeight = FontWeight.SemiBold)
                Text("Take a 10-minute walk outside to reset.", color = Color(0xFFB0BEC5))
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF64B5F6))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black)
                    Spacer(Modifier.size(6.dp))
                    Text("Done", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun MHExercisePreview() {
    Surface(color = Color(0xFF0B0F14)) {
        MHExerciseScreen()
    }
}
