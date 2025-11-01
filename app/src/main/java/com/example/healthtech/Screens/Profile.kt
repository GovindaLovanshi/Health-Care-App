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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen() {
    // ✅ All local data here (no arguments)
    val name = "Govinda"
    val age =  21
    val dob = "Dec 26, 2003"
    val gender = "Male"
    val language = "English"
    val memberSince = "Member since Jan 2024"
    val lastLogin = "Last login: Oct 28, 2025"
    var remindersEnabled by remember { mutableStateOf(true) }

    val bgTop = Color(0xFF0F1624)
    val bgBottom = Color(0xFF0B0F14)
    val accent = Color(0xFF90CAF9)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        val infinite = rememberInfiniteTransition(label = "profile-bg")
        val shift = infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                tween(15000, easing = FastOutSlowInEasing),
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Profile", color = Color(0xFFECEFF1), fontSize = 28.sp, fontWeight = FontWeight.Bold)

            // --- Profile Card ---
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1B2A3F))
                            .border(2.dp, accent.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🙂", fontSize = 28.sp)
                    }

                    Spacer(Modifier.size(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(name, color = Color(0xFFECEFF1), fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                        Text("$age • $dob", color = Color(0xFFB0BEC5))
                        Text(gender, color = Color(0xFF90A4AE))
                    }
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = Color(0xFF90A4AE))
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text("$memberSince • $lastLogin", color = Color(0xFF90A4AE))
                }
            }

            // --- Settings ---
            SectionHeader("Language & Accessibility")
            SettingRow(title = "Language", trailing = language)
            DividerLine()
            SettingRow(title = "Accessibility shortcuts")

            SectionHeader("Reminders & Notifications")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF121A2B))
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enable reminders", color = Color(0xFFE0E6EA), fontSize = 16.sp)
                }
                Switch(
                    checked = remindersEnabled,
                    onCheckedChange = { remindersEnabled = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = accent)
                )
            }

            SectionHeader("Emergency contacts & Caregiver access")
            SettingRow(title = "Emergency contacts", chevron = true)
            DividerLine()
            SettingRow(title = "Caregiver access", chevron = true)

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text.uppercase(),
        color = Color(0xFFE3F2FD),
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun SettingRow(
    title: String,
    trailing: String? = null,
    chevron: Boolean = trailing == null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF121A2B))
            .clickable { /* no action */ }
            .padding(16.dp)
    ) {
        Text(title, color = Color(0xFFE0E6EA), modifier = Modifier.weight(1f), fontSize = 16.sp)
        if (trailing != null) {
            Text(trailing, color = Color(0xFFB0BEC5))
        }
        if (chevron) {
            Icon(Icons.Rounded.Home, contentDescription = null, tint = Color(0xFF90A4AE))
        }
    }
}

@Composable
private fun DividerLine() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0xFF1E2940))
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun ProfilePreview() {
    Surface(color = Color(0xFF0B0F14)) {
        ProfileScreen()
    }
}
