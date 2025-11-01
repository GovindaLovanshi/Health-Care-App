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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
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
// Data Model
// ------------------------------
data class Dependent(
    val name: String,
    val relation: String,
    val age: Int,
    val avatarColor: Color,
    val caregiversShared: Int
)

// ------------------------------
// Self-Contained Screen
// ------------------------------
@Composable
fun FamilyCaregiversScreen() {
    val bgTop = Color(0xFF0F1624)
    val bgBottom = Color(0xFF0B0F14)
    val accent = Color(0xFF90CAF9)

    // Local state — now self-contained
    val dependents = remember {
        mutableStateListOf(
            Dependent("Arun", "Child", 5, Color(0xFFFFCC80), 1),
            Dependent("Meera", "Child", 8, Color(0xFFB39DDB), 1),
            Dependent("Asha", "Mother", 45, Color(0xFF80DEEA), 0)
        )
    }

    val actingAs = remember { "Govinda" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        val infinite = rememberInfiniteTransition(label = "family-bg")
        val shift = infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(16000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shift"
        ).value

        // Animated subtle glow
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.04f * (0.5f + 0.5f * shift)), Color.Transparent)
                )
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Family / Caregivers",
                color = Color(0xFFECEFF1),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { }
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .weight(1f)
                    ) {
                        Text(
                            actingAs,
                            color = Color(0xFFECEFF1),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("Acting as: $actingAs", color = Color(0xFF90A4AE))
                    }
                    Icon(
                        Icons.Rounded.ArrowDropDown,
                        contentDescription = null,
                        tint = Color(0xFF90A4AE),
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(dependents) { dependent ->
                    DependentCard(dependent)
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            // Just add sample data for demo
                            dependents.add(
                                Dependent(
                                    "New Member",
                                    "Other",
                                    22,
                                    Color(0xFF81D4FA),
                                    0
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, Color(0xFF2A3A53), RoundedCornerShape(18.dp))
                            .background(Color(0xFF0F1A2C))
                            .padding(2.dp)
                    ) {
                        Text("Add dependent", color = Color(0xFFECEFF1), fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

// ------------------------------
// Card for Each Dependent
// ------------------------------
@Composable
private fun DependentCard(dependent: Dependent) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(dependent.avatarColor.copy(alpha = 0.35f))
                )
                Spacer(Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${dependent.name} (${dependent.relation})",
                        color = Color(0xFFECEFF1),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("${dependent.age} years old", color = Color(0xFF90A4AE))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = Color(0xFF90A4AE),
                        modifier = Modifier.clickable { }
                    )
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = null,
                        tint = Color(0xFFEF9A9A),
                        modifier = Modifier.clickable { }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            val shareText =
                if (dependent.caregiversShared > 0) "Shared with ${dependent.caregiversShared} caregiver(s)"
                else "No caregiver"
            Text(shareText, color = Color(0xFFB0BEC5))
        }
    }
}

// ------------------------------
// Preview
// ------------------------------
@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun FamilyCaregiversPreview() {
    Surface(color = Color(0xFF0B0F14)) {
        FamilyCaregiversScreen()
    }
}
