package com.example.healthtech.Home

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.healthtech.Screens.HealthTimelineScreen
import com.example.healthtech.Screens.MHExerciseScreen
import com.example.healthtech.Screens.NotificationsScreen
import com.example.healthtech.Screens.PillReminderScreen
import com.example.healthtech.Screens.ProfileScreen
import com.example.healthtech.Screens.SOSEmergencyScreen
import com.example.healthtech.Screens.SymptomsCheckerScreen
import com.example.healthtech.Screens.TriagResult
import com.example.healthtech.navigation.Routes

// ---------------- DATA CLASSES ----------------
data class Shortcut(val title: String, val iconTint: Color, val icon: ImageVector)
data class NavItem(val label: String, val icon: ImageVector)

// ---------------- MAIN SCREEN ----------------
@Composable
fun HomeScreen() {
    val bgTop = Color(0xFF0F1624)
    val bgBottom = Color(0xFF0B0F14)
    val accent = Color(0xFF90CAF9)

    var query by remember { mutableStateOf("") }
    var selectedIndex by remember { mutableIntStateOf(0) }

    // Track which shortcut screen is open (if any)
    var selectedShortcut by remember { mutableStateOf<String?>(null) }

    val navItems = listOf(
        NavItem("Home", Icons.Default.Home),
        NavItem("Pill", Icons.Default.Create),
        NavItem("Time", Icons.Default.Favorite),
        NavItem("Exercise", Icons.Default.Info),
        NavItem("Profile", Icons.Default.Person)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0F1624),
                contentColor = Color(0xFFFFE0B2),
                tonalElevation = 3.dp,
                modifier = Modifier.padding(10.dp)
            ) {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedIndex == index,
                        onClick = {
                            selectedShortcut = null // reset shortcut navigation
                            selectedIndex = index
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = Color(0xFF90CAF9)
                            )
                        },
                        label = { Text(text = item.label) }
                    )
                }
            }
        }
    ) { paddingValues ->

        // Handle bottom navigation
        when (selectedIndex) {
            0 -> {
                // If shortcut selected → open that screen
                when (selectedShortcut) {
                    "Symptom\nChecker" -> SymptomsCheckerScreen()
                    "Pill\nReminder" ->PillReminderScreen()
                    "My\nReports" -> TriagResult()
                    "Mental\nHealth" -> MHExerciseScreen()
                    "Book a\nDoctor" -> NotificationsScreen()
                    "SOS\nEmergency" -> SOSEmergencyScreen()
                    else -> HomeContent(
                        bgTop, bgBottom, accent,
                        query, { query = it },
                        paddingValues,
                        onShortcutClick = { selectedShortcut = it } // update shortcut
                    )
                }
            }

            1 -> PillReminderScreen()
            2 -> TriagResult()
            3 -> MHExerciseScreen()
            4 -> ProfileScreen()
        }
    }
}

// ---------------- HOME CONTENT ----------------
@Composable
fun HomeContent(
    bgTop: Color,
    bgBottom: Color,
    accent: Color,
    query: String,
    onQueryChange: (String) -> Unit,
    paddingValues: PaddingValues,
    onShortcutClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .padding(paddingValues)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        val infinite = rememberInfiniteTransition(label = "home-bg")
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

        Column(modifier = Modifier.fillMaxSize()) {
            Text("Hi, Govinda", color = Color(0xFFECEFF1), fontSize = 34.sp, fontWeight = FontWeight.Black)
            Text("How can I help today?", color = Color(0xFF90A4AE))

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF90A4AE)) },
                placeholder = { Text("Search symptoms, medicines, doctors...", color = Color(0xFF78909C)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFE0E6EA)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(Modifier.height(12.dp))
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF2A2115)),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                    Text("2 medicines due", color = Color(0xFFFFCC80), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFFFE0B2))
                            .clickable { }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("Mark taken", color = Color(0xFF6D4C41), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            val shortcuts = listOf(
                Shortcut("Symptom\nChecker", Color(0xFFB388FF), Icons.Rounded.Add),
                Shortcut("Pill\nReminder", Color(0xFF26C6DA), Icons.Rounded.CheckCircle),
                Shortcut("My\nReports", Color(0xFF64B5F6), Icons.Rounded.Lock),
                Shortcut("Mental\nHealth", Color(0xFF4DB6AC), Icons.Rounded.Info),
                Shortcut("Book a\nDoctor", Color(0xFF90CAF9), Icons.Rounded.Build),
                Shortcut("SOS\nEmergency", Color(0xFFFF8A65), Icons.Rounded.ThumbUp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().height(260.dp)
            ) {
                items(shortcuts) { s ->
                    ShortcutTile(
                        s = s,
                        onClick = { onShortcutClick(s.title) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryCard(title = "Symptom Checker", subtitle = "Describe your symptoms")
                SummaryCard(title = "Pill Reminder", subtitle = "Next: Dolo 650 at 8:00 PM", progress = 0.86f)
            }
        }
    }
}

// ---------------- COMPONENTS ----------------
@Composable
private fun ShortcutTile(s: Shortcut, onClick: () -> Unit = {}) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(s.iconTint.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(s.icon, contentDescription = null, tint = s.iconTint)
            }
            Spacer(Modifier.height(10.dp))
            Text(s.title, color = Color(0xFFE0E6EA), fontSize = 14.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SummaryCard(title: String, subtitle: String, progress: Float? = null) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = Color(0xFFECEFF1), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, color = Color(0xFF90A4AE))
            if (progress != null) {
                Spacer(Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)).background(Color(0xFF24324A))) {
                    Box(modifier = Modifier.fillMaxWidth(progress).height(8.dp).background(Color(0xFF64B5F6)))
                }
                Spacer(Modifier.height(8.dp))
                Row {
                    Text("${(progress * 100).toInt()}%", color = Color(0xFFE0E6EA))
                    Spacer(Modifier.size(6.dp))
                    Text("Adherence", color = Color(0xFF90A4AE))
                }
            }
        }
    }
}

// ---------------- PLACEHOLDER SCREENS ----------------


@Composable
fun CenterText(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = Color(0xFFE0E6EA), fontSize = 22.sp, fontWeight = FontWeight.Medium)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun HomePreview() {
    Surface(color = Color(0xFF0B0F14)) { HomeScreen() }
}
