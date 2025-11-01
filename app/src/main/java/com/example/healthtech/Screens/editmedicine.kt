package com.example.healthtech.Screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class FormType(val icon: ImageVector) {
    TABLET(Icons.Rounded.Info),
    CAPSULE(Icons.Rounded.Lock),
    BOTTLE(Icons.Rounded.CheckCircle),
    DROPS(Icons.Rounded.Done),
    SYRUP(Icons.Rounded.KeyboardArrowUp)
}

enum class Frequency { OD, BID, TID, QID, HS, PRN }
enum class Relation { BEFORE_FOOD, AFTER_FOOD, WITH_FOOD, NONE }

data class MedicineDraft(
    var name: String = "",
    var form: FormType = FormType.TABLET,
    var strength: String = "",
    var dose: String = "1 tablet",
    var frequency: Frequency = Frequency.OD,
    var durationMode: String = "Continuous",
    var relation: Relation = Relation.BEFORE_FOOD
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMedicineScreen() {
    val bgTop = Color(0xFF0F1624)
    val bgBottom = Color(0xFF0B0F14)
    val accent = Color(0xFF90CAF9)

    var draft by remember { mutableStateOf(MedicineDraft()) }
    var nameField by remember { mutableStateOf(TextFieldValue(draft.name)) }
    var strengthField by remember { mutableStateOf(TextFieldValue(draft.strength)) }
    var doseField by remember { mutableStateOf(TextFieldValue(draft.dose)) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color(0xFFECEFF1)
                ),
                navigationIcon = {
                    IconButton(onClick = { /* No-op for preview */ }) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = null, tint = Color(0xFFB0BEC5))
                    }
                },
                title = { Text("Add Medicine", fontWeight = FontWeight.SemiBold) },
                actions = {
                    TextButton(onClick = {
                        draft = draft.copy(
                            name = nameField.text,
                            strength = strengthField.text,
                            dose = doseField.text
                        )
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = accent)
                        Spacer(Modifier.size(6.dp))
                        Text("Save", color = accent)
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
                .imePadding()
                .padding(padding)
        ) {
            // Animated background
            val infinite = rememberInfiniteTransition(label = "edit-bg")
            val shift by infinite.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    tween(14000, easing = FastOutSlowInEasing),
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Reminders are guidance only. Follow your doctor's advice",
                    color = Color(0xFF90A4AE),
                    fontSize = 13.sp
                )

                SectionLabel("Name")
                OutlinedTextField(
                    value = nameField,
                    onValueChange = { nameField = it },
                    placeholder = { Text("Search generic or brand (e.g. Paracetamol)", color = Color(0xFF78909C)) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFE0E6EA)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                SectionLabel("Form")
                IconChoiceRow(
                    options = FormType.values().toList(),
                    selected = draft.form,
                    onSelect = { draft = draft.copy(form = it) },
                    accent = accent
                )

                SectionLabel("Strength")
                OutlinedTextField(
                    value = strengthField,
                    onValueChange = { strengthField = it },
                    placeholder = { Text("500 mg per tablet", color = Color(0xFF78909C)) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFE0E6EA)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                SectionLabel("Dose per intake")
                OutlinedTextField(
                    value = doseField,
                    onValueChange = { doseField = it },
                    placeholder = { Text("1 tablet", color = Color(0xFF78909C)) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFE0E6EA)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Text("Per dose", color = Color(0xFF607D8B), fontSize = 12.sp)

                SectionLabel("Frequency")
                FlowChips(
                    labels = Frequency.values().map { it.name },
                    selected = draft.frequency.name,
                    onSelect = { s -> draft = draft.copy(frequency = Frequency.valueOf(s)) },
                    accent = accent
                )
                TextButton(onClick = { }) { Text("Custom", color = Color(0xFF90CAF9)) }

                SectionLabel("Duration")
                Segmented3(
                    a = "Days",
                    b = "End date",
                    c = "Continuous",
                    selected = draft.durationMode,
                    onSelect = { draft = draft.copy(durationMode = it) },
                    accent = accent
                )

                SectionLabel("Relation to meals / sleep")
                FlowChips(
                    labels = listOf("Before food", "After food", "With food", "No relation"),
                    selected = when (draft.relation) {
                        Relation.BEFORE_FOOD -> "Before food"
                        Relation.AFTER_FOOD -> "After food"
                        Relation.WITH_FOOD -> "With food"
                        Relation.NONE -> "No relation"
                    },
                    onSelect = { s ->
                        draft = draft.copy(
                            relation = when (s) {
                                "Before food" -> Relation.BEFORE_FOOD
                                "After food" -> Relation.AFTER_FOOD
                                "With food" -> Relation.WITH_FOOD
                                else -> Relation.NONE
                            }
                        )
                    },
                    accent = accent
                )

                Spacer(Modifier.height(40.dp))
                Button(
                    onClick = {
                        draft = draft.copy(
                            name = nameField.text,
                            strength = strengthField.text,
                            dose = doseField.text
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Save medicine", color = Color.Black, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = Color(0xFFE3F2FD), fontWeight = FontWeight.SemiBold)
}

@Composable
private fun IconChoiceRow(options: List<FormType>, selected: FormType, onSelect: (FormType) -> Unit, accent: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        options.forEach { item ->
            val isSelected = item == selected
            val glow by animateFloatAsState(if (isSelected) 1f else 0f, tween(300), label = "glow")
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) accent.copy(alpha = 0.18f) else Color(0xFF172237))
                    .border(1.dp, if (isSelected) accent.copy(alpha = 0.45f) else Color(0xFF273349), RoundedCornerShape(14.dp))
                    .clickable(remember { MutableInteractionSource() }, null) { onSelect(item) }
            ) {
                Icon(item.icon, contentDescription = null, tint = Color(0xFFB0BEC5))
                if (glow > 0.5f) {
                    Box(modifier = Modifier.matchParentSize().background(accent.copy(alpha = 0.06f), RoundedCornerShape(14.dp)))
                }
            }
        }
    }
}

@Composable
private fun FlowChips(labels: List<String>, selected: String, onSelect: (String) -> Unit, accent: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        labels.forEach { label ->
            val isSelected = label == selected
            val bg = if (isSelected) accent.copy(alpha = 0.22f) else Color(0xFF1A2538)
            val border = if (isSelected) accent.copy(alpha = 0.45f) else Color(0xFF273349)
            Text(
                text = label,
                color = if (isSelected) Color(0xFFEAF4FF) else Color(0xFFB0BEC5),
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
private fun Segmented3(a: String, b: String, c: String, selected: String, onSelect: (String) -> Unit, accent: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        listOf(a, b, c).forEach { label ->
            val chosen = label == selected
            Text(
                text = label,
                color = if (chosen) Color.Black else Color(0xFFB0BEC5),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (chosen) accent else Color(0xFF172237))
                    .border(1.dp, if (chosen) accent else Color(0xFF273349), RoundedCornerShape(14.dp))
                    .clickable { onSelect(label) }
                    .padding(vertical = 12.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Composable
fun EditMedicinePreview() {
    Surface(color = Color(0xFF0B0F14)) {
        EditMedicineScreen()
    }
}
