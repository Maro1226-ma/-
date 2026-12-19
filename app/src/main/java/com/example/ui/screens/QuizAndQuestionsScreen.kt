package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuizQuestion
import com.example.ui.NoorUiState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.performGentleHaptic
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

@Composable
fun QuizGameScreen(
    state: NoorUiState,
    onRecordAnswer: (Boolean, Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val noorColors = LocalNoorColors.current

    val categories = remember(state.allQuestions) {
        listOf("الكل") + state.allQuestions.map { it.category }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("الكل") }
    var sessionSeed by remember { mutableIntStateOf(0) }

    val pool = remember(state.allQuestions, selectedCategory, sessionSeed) {
        val base = if (selectedCategory == "الكل") state.allQuestions else state.allQuestions.filter { it.category == selectedCategory }
        base.shuffled()
    }

    var currentIndex by remember(selectedCategory, sessionSeed) { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var selectedOptionIdx by remember(currentIndex, selectedCategory, sessionSeed) { mutableIntStateOf(-1) }

    val currentQ: QuizQuestion? = pool.getOrNull(currentIndex % pool.size.coerceAtLeast(1))
    val shuffledOptions = remember(currentQ?.id) {
        if (currentQ == null) emptyList()
        else currentQ.options.mapIndexed { idx, txt -> idx to txt }.shuffled()
    }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "لعبة اختبر ثقافتك",
            subtitle = "${state.allQuestions.size} سؤال وجواب إسلامي",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Stats Strip
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuizMiniStat("الصحيحة", "${state.prefs.quizCorrectAnswers}", Icons.Rounded.CheckCircle, Modifier.weight(1f))
                QuizMiniStat("السلسلة", "$streak", Icons.Rounded.LocalFireDepartment, Modifier.weight(1f))
                QuizMiniStat("النقاط", "${state.prefs.hasanaatPoints}", Icons.Rounded.Stars, Modifier.weight(1f))
            }

            // Category chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }

            if (currentQ == null) {
                Text("جارٍ تجهيز الأسئلة…", modifier = Modifier.padding(24.dp))
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = currentQ.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "سؤال ${(currentIndex % pool.size) + 1} / ${pool.size}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = currentQ.question,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 24.sp,
                                lineHeight = 38.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        )
                    }
                }

                // Options
                shuffledOptions.forEachIndexed { displayIdx, (origIdx, label) ->
                    val isCorrect = origIdx == currentQ.correctIndex
                    val isSelected = selectedOptionIdx == displayIdx
                    val bgColor = when {
                        selectedOptionIdx == -1 -> MaterialTheme.colorScheme.surface
                        isCorrect -> MaterialTheme.colorScheme.primaryContainer
                        isSelected -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                    }
                    val borderColor = when {
                        selectedOptionIdx == -1 -> MaterialTheme.colorScheme.outlineVariant
                        isCorrect -> MaterialTheme.colorScheme.primary
                        isSelected -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }

                    Surface(
                        onClick = {
                            if (selectedOptionIdx == -1) {
                                selectedOptionIdx = displayIdx
                                val newStreak = if (isCorrect) streak + 1 else 0
                                streak = newStreak
                                performGentleHaptic(context, state.prefs.hapticsEnabled, strong = isCorrect)
                                onRecordAnswer(isCorrect, newStreak)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(1.2.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_option_$displayIdx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 15.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (selectedOptionIdx != -1) {
                                if (isCorrect) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                } else if (isSelected) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = selectedOptionIdx != -1) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (currentQ.explanation.isNotBlank()) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = noorColors.goldContainer.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = noorColors.gold, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = currentQ.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = noorColors.onGoldContainer
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { currentIndex += 1 },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_next_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("السؤال التالي")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuizMiniStat(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    val noorColors = LocalNoorColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = noorColors.gold, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("$value ", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun QuestionsEncyclopediaScreen(
    state: NoorUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val noorColors = LocalNoorColors.current
    var query by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("الكل") }

    val categories = remember(state.allQuestions) {
        listOf("الكل") + state.allQuestions.map { it.category }.distinct()
    }
    val filtered = remember(state.allQuestions, query, selectedCat) {
        val t = query.trim()
        state.allQuestions.filter { q ->
            (selectedCat == "الكل" || q.category == selectedCat) &&
                (t.isEmpty() || q.question.contains(t) || q.options.getOrNull(q.correctIndex)?.contains(t) == true || q.explanation.contains(t))
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "موسوعة الأسئلة",
            subtitle = "${filtered.size} من أصل ${state.allQuestions.size} سؤالاً موثقاً",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث في موسوعة الأسئلة والأجوبة…") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCat == cat,
                            onClick = { selectedCat = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }
            items(filtered, key = { it.id }) { q ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(q.category, style = MaterialTheme.typography.labelSmall, color = noorColors.gold)
                        Text(
                            text = q.question,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily, fontSize = 19.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        ) {
                            Text(
                                text = "الجواب: ${q.options.getOrNull(q.correctIndex).orEmpty()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        if (q.explanation.isNotBlank()) {
                            Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}
