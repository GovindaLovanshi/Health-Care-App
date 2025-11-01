package com.example.healthtech.Screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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

sealed class ChatItem {
    data class Bot(val text: String) : ChatItem()
    data class User(val text: String) : ChatItem()
    data class Risk(val level: String, val title: String, val bullets: List<String>) : ChatItem()
}

@Composable
fun SymptomsCheckerScreen() {
    val bgTop = Color(0xFF0F1624)
    val bgBottom = Color(0xFF0B0F14)
    val accent = Color(0xFF90CAF9)

    var input by remember { mutableStateOf("") }
    var chips by remember { mutableStateOf(listOf("Yes", "No")) }
    var items by remember {
        mutableStateOf(
            listOf<ChatItem>(
                ChatItem.Bot("Hi Govinda! Describe your main symptom. You can say \"fever since yesterday\"."),
                ChatItem.User("Headache and nasal congestion"),
                ChatItem.Bot("Do you also have cough?"),
                ChatItem.Bot("How long have you had symptoms?")
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Symptom checker", color = Color(0xFFECEFF1), fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
            ChatList(items = items)

            AnimatedVisibility(visible = chips.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    chips.forEach { c ->
                        Text(
                            text = c,
                            color = Color(0xFFE0E6EA),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF1A2538))
                                .border(1.dp, Color(0xFF273349), RoundedCornerShape(50))
                                .clickable {
                                    items = items + ChatItem.User(c)
                                    if (c == "No") {
                                        items = items + ChatItem.Bot("Provisional risk: Moderate. Tap to see next steps.") + ChatItem.Risk(
                                            level = "Moderate",
                                            title = "Likely viral fever; monitor hydration",
                                            bullets = listOf("Drink fluids, rest, check temp 3x/day")
                                        )
                                        chips = emptyList()
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Type your symptom...", color = Color(0xFF78909C)) },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFE0E6EA)),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(Modifier.size(10.dp))
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(accent).clickable {
                        if (input.isNotBlank()) {
                            items = items + ChatItem.User(input)
                            input = ""
                        }
                    },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Send, contentDescription = null, tint = Color.Black) }
            }
        }
    }
}

@Composable
private fun ChatList(items: List<ChatItem>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier) {
        items(items) { it ->
            when (it) {
                is ChatItem.Bot -> BotBubble(it.text)
                is ChatItem.User -> UserBubble(it.text)
                is ChatItem.Risk -> RiskCard(it)
            }
        }
    }
}

@Composable
private fun BotBubble(text: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF121A2B))
                .border(1.dp, Color(0xFF22314A), RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) { Text(text, color = Color(0xFFE0E6EA)) }
    }
}

@Composable
private fun UserBubble(text: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF1F2C44))
                .border(1.dp, Color(0xFF2F4161), RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) { Text(text, color = Color(0xFFECEFF1)) }
    }
}

@Composable
private fun RiskCard(risk: ChatItem.Risk) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF121A2B)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFFFFC107)))
                Spacer(Modifier.size(10.dp))
                Text(risk.level, color = Color(0xFFECEFF1), fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(10.dp))
            Text(risk.title, color = Color(0xFFECEFF1), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Text("Do now", color = Color(0xFFE3F2FD), fontWeight = FontWeight.SemiBold)
            risk.bullets.forEach { b -> Text("• $b", color = Color(0xFFCFD8DC)) }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun SymptomsCheckerPreview() {
    Surface(color = Color(0xFF0B0F14)) { SymptomsCheckerScreen() }
}


