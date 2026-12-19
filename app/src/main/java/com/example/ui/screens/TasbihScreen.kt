package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.IslamicContent
import com.example.data.TasbihPhrase
import com.example.ui.NoorUiState
import com.example.ui.components.performGentleHaptic
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private val GoldAccent = Color(0xFFE5BE67)
private val EmeraldGlow = Color(0xFF4EC29C)
private val IvoryLight = Color(0xFFF6F2E8)

@Composable
fun TasbihScreen(
    state: NoorUiState,
    onSelectPhrase: (String) -> Unit,
    onSetGoal: (Int) -> Unit,
    onIncrement: () -> Boolean,
    onReset: () -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onAddCustomPhrase: (String) -> Unit,
    onDeleteCustomPhrase: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allPhrases = remember(state.prefs.customTasbihPhrases) {
        IslamicContent.defaultTasbihPhrases + state.prefs.customTasbihPhrases
    }
    val activePhrase = remember(allPhrases, state.prefs.tasbihPhraseId) {
        allPhrases.firstOrNull { it.id == state.prefs.tasbihPhraseId } ?: allPhrases.first()
    }

    var bounceTrigger by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var customInput by remember { mutableStateOf("") }

    LaunchedEffect(bounceTrigger) {
        if (bounceTrigger) {
            delay(110L)
            bounceTrigger = false
        }
    }

    val circleScale by animateFloatAsState(
        targetValue = if (bounceTrigger) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tasbihScale"
    )

    val goal = state.prefs.tasbihGoal
    val progressTarget = if (goal > 0) {
        (state.prefs.tasbihCount.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    } else {
        ((state.prefs.tasbihCount % 33) / 33f)
    }
    val animatedArc by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "tasbihArc"
    )

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(stringResource(R.string.tasbih_add_custom)) },
            text = {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { customInput = it },
                    placeholder = { Text(stringResource(R.string.tasbih_custom_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tasbih_custom_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customInput.isNotBlank()) {
                            onAddCustomPhrase(customInput)
                            customInput = ""
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("tasbih_custom_save")
                ) {
                    Text(stringResource(R.string.tasbih_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(stringResource(R.string.adhkar_cancel))
                }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Serene emerald arabesque backdrop
        Image(
            painter = painterResource(id = R.drawable.img_tasbih_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x99051D17),
                            Color(0x7A06211A),
                            Color(0xC2041611)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.tasbih_title),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = AmiriFontFamily,
                        color = IvoryLight
                    )
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onToggleHaptics(!state.prefs.hapticsEnabled) },
                        modifier = Modifier.testTag("tasbih_haptics_toggle")
                    ) {
                        Icon(
                            imageVector = if (state.prefs.hapticsEnabled) {
                                Icons.Rounded.Vibration
                            } else {
                                Icons.Outlined.Vibration
                            },
                            contentDescription = stringResource(R.string.tasbih_haptics),
                            tint = if (state.prefs.hapticsEnabled) GoldAccent else Color(0x88FFFFFF)
                        )
                    }
                    IconButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("tasbih_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = stringResource(R.string.tasbih_reset_counter),
                            tint = IvoryLight
                        )
                    }
                    IconButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("tasbih_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = stringResource(R.string.tasbih_add_custom),
                            tint = GoldAccent
                        )
                    }
                }
            }

            // Phrase selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allPhrases.forEach { phrase ->
                    val selected = phrase.id == activePhrase.id
                    Surface(
                        onClick = { onSelectPhrase(phrase.id) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) GoldAccent else Color(0x2EFFFFFF),
                        border = BorderStroke(
                            1.dp,
                            if (selected) GoldAccent else Color(0x40E5BE67)
                        ),
                        modifier = Modifier.testTag("tasbih_phrase_${phrase.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = phrase.text,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color(0xFF1A2218) else IvoryLight,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Active phrase display
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = activePhrase.text,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = AmiriFontFamily,
                        color = GoldAccent,
                        fontSize = 30.sp
                    ),
                    textAlign = TextAlign.Center
                )
                if (activePhrase.isCustom) {
                    IconButton(onClick = { onDeleteCustomPhrase(activePhrase.id) }) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "حذف الذكر",
                            tint = Color(0xB3FFFFFF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Main Interactive Tasbih Ring
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 278.dp)
                    .aspectRatio(1f)
                    .scale(circleScale)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, color = GoldAccent),
                        onClick = {
                            bounceTrigger = true
                            val completed = onIncrement()
                            performGentleHaptic(
                                context,
                                state.prefs.hapticsEnabled,
                                strong = completed
                            )
                        }
                    )
                    .testTag("tasbih_tap_circle"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerRadius = size.minDimension / 2f * 0.94f
                    val ringRadius = outerRadius * 0.85f
                    val strokeWidth = 10.dp.toPx()

                    // Soft radial center glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x3D1B7B60), Color(0xD90A2820)),
                            center = center,
                            radius = outerRadius
                        ),
                        radius = outerRadius,
                        center = center
                    )

                    // Outer beaded ring (33 symbolic beads)
                    val beadCount = 33
                    val filledBeads = if (goal > 0) {
                        ((state.prefs.tasbihCount.toFloat() / goal.toFloat()) * beadCount).toInt()
                    } else {
                        state.prefs.tasbihCount % beadCount
                    }
                    for (i in 0 until beadCount) {
                        val angleRad = Math.toRadians((i * (360.0 / beadCount)) - 90.0)
                        val bx = center.x + (outerRadius * cos(angleRad)).toFloat()
                        val by = center.y + (outerRadius * sin(angleRad)).toFloat()
                        val active = i < filledBeads
                        drawCircle(
                            color = if (active) GoldAccent else Color(0x45E5BE67),
                            radius = if (active) 3.8.dp.toPx() else 2.2.dp.toPx(),
                            center = Offset(bx, by)
                        )
                    }

                    // Track circle
                    drawCircle(
                        color = Color(0x33FFFFFF),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = strokeWidth)
                    )

                    // Active sweep arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(EmeraldGlow, GoldAccent, EmeraldGlow)
                        ),
                        startAngle = -90f,
                        sweepAngle = animatedArc * 360f,
                        useCenter = false,
                        topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                        size = Size(ringRadius * 2f, ringRadius * 2f),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = state.prefs.tasbihCount.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 68.sp,
                            lineHeight = 72.sp,
                            color = IvoryLight,
                            fontFeatureSettings = "tnum"
                        )
                    )
                    Text(
                        text = if (goal > 0) "/ $goal" else stringResource(R.string.tasbih_unlimited),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = GoldAccent
                    )
                }
            }

            Text(
                text = stringResource(R.string.tasbih_tap_hint),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xC2EDEAE0),
                textAlign = TextAlign.Center
            )

            // Goal selector
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.tasbih_goal_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xC2EDEAE0)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(33, 99, 100, 1000, 0).forEach { target ->
                        val selected = goal == target
                        Surface(
                            onClick = { onSetGoal(target) },
                            shape = RoundedCornerShape(50),
                            color = if (selected) EmeraldGlow else Color(0x26FFFFFF),
                            border = BorderStroke(
                                1.dp,
                                if (selected) EmeraldGlow else Color(0x40FFFFFF)
                            ),
                            modifier = Modifier.testTag("tasbih_goal_$target")
                        ) {
                            Text(
                                text = if (target == 0) stringResource(R.string.tasbih_unlimited) else "$target",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (selected) Color(0xFF04241B) else IvoryLight,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            // Stats summary row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TasbihStatTile(
                    label = stringResource(R.string.tasbih_rounds_label),
                    value = String.format(Locale.US, "%,d", state.prefs.tasbihRounds),
                    modifier = Modifier.weight(1f)
                )
                TasbihStatTile(
                    label = stringResource(R.string.tasbih_lifetime_label),
                    value = String.format(Locale.US, "%,d", state.prefs.tasbihLifetime),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun TasbihStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color(0x2BFFFFFF),
        border = BorderStroke(1.dp, Color(0x38E5BE67))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = GoldAccent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = IvoryLight.copy(alpha = 0.85f)
            )
        }
    }
}
