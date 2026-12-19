package com.example.ui.screens

import android.icu.util.IslamicCalendar
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AchievementTier
import com.example.data.EncyclopediaContent
import com.example.ui.NoorUiState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

private val hijriMonthNames = listOf(
    "محرّم", "صفر", "ربيع الأول", "ربيع الآخر",
    "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
    "رمضان", "شوّال", "ذو القعدة", "ذو الحجة"
)

@Composable
fun HijriCalendarScreen(
    state: NoorUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val noorColors = LocalNoorColors.current
    var monthOffset by remember { mutableIntStateOf(0) }

    val calendarData = remember(monthOffset) {
        val cal = IslamicCalendar().apply {
            set(IslamicCalendar.DAY_OF_MONTH, 1)
            add(IslamicCalendar.MONTH, monthOffset)
        }
        val year = cal.get(IslamicCalendar.YEAR)
        val monthIdx = cal.get(IslamicCalendar.MONTH) // 0..11
        val daysInMonth = cal.getActualMaximum(IslamicCalendar.DAY_OF_MONTH)
        val firstDayOfWeek = cal.get(IslamicCalendar.DAY_OF_WEEK) // 1=Sun..7=Sat

        val today = IslamicCalendar()
        val isCurrentMonth = today.get(IslamicCalendar.YEAR) == year && today.get(IslamicCalendar.MONTH) == monthIdx
        val todayDay = if (isCurrentMonth) today.get(IslamicCalendar.DAY_OF_MONTH) else -1

        Triple(
            "${hijriMonthNames.getOrElse(monthIdx) { "" }} $year هـ",
            Pair(monthIdx + 1, daysInMonth),
            Pair(firstDayOfWeek, todayDay)
        )
    }

    val monthTitle = calendarData.first
    val monthNumber1Based = calendarData.second.first
    val daysCount = calendarData.second.second
    val leadingBlanks = (calendarData.third.first - 1).coerceIn(0, 6)
    val todayDay = calendarData.third.second

    val monthOccasions = remember(monthNumber1Based) {
        EncyclopediaContent.islamicOccasions.filter { it.hijriMonth == monthNumber1Based }
    }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "التقويم الهجري",
            subtitle = state.daySchedule.gregorianDateAr,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { monthOffset -= 1 }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "الشهر السابق")
                            }
                            Text(
                                text = monthTitle,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = AmiriFontFamily,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            IconButton(onClick = { monthOffset += 1 }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "الشهر التالي")
                            }
                        }

                        // Week headers
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("ح", "ن", "ث", "ر", "خ", "ج", "س").forEach { d ->
                                Text(
                                    text = d,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Grid rows
                        val totalCells = leadingBlanks + daysCount
                        val rows = (totalCells + 6) / 7
                        for (r in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                for (c in 0..6) {
                                    val idx = r * 7 + c
                                    val dayNum = idx - leadingBlanks + 1
                                    if (dayNum in 1..daysCount) {
                                        val isToday = dayNum == todayDay
                                        val hasOccasion = monthOccasions.any { it.hijriDay == dayNum }
                                        val isWhiteDay = dayNum in listOf(13, 14, 15)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isToday -> MaterialTheme.colorScheme.primary
                                                        hasOccasion -> noorColors.goldContainer
                                                        isWhiteDay -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                        else -> Color.Transparent
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isToday || hasOccasion) FontWeight.Bold else FontWeight.Normal,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        Text(
                            text = "الأيام البيض المظلّلة بالزمردي الخفيف: 13، 14، 15 (يُسن صيامها).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text(
                    text = "المناسبات الإسلامية في هذا العام",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            items(EncyclopediaContent.islamicOccasions, key = { "${it.hijriMonth}_${it.hijriDay}" }) { occ ->
                val isThisMonth = occ.hijriMonth == monthNumber1Based
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isThisMonth) noorColors.goldContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (isThisMonth) noorColors.gold.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(occ.titleAr, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "${occ.hijriDay} ${hijriMonthNames[occ.hijriMonth - 1]}",
                                style = MaterialTheme.typography.labelSmall,
                                color = noorColors.gold
                            )
                            Text(occ.descriptionAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
fun AchievementsScreen(
    state: NoorUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTier by remember { mutableStateOf<AchievementTier?>(null) }

    fun currentValueFor(metricKey: String): Long = when (metricKey) {
        "tasbih" -> state.prefs.tasbihLifetime
        "quiz" -> state.prefs.quizCorrectAnswers.toLong()
        "paradise" -> state.prefs.totalParadiseItems.toLong()
        "hifz" -> state.prefs.memorizedSurahNumbers.size.toLong()
        "muhasabah" -> state.prefs.muhasabahTotalCount.toLong()
        "points" -> state.prefs.lifetimePoints
        else -> 0L
    }

    val filtered = remember(selectedTier) {
        if (selectedTier == null) EncyclopediaContent.achievements
        else EncyclopediaContent.achievements.filter { it.tier == selectedTier }
    }

    val unlockedCount = EncyclopediaContent.achievements.count { currentValueFor(it.metricKey) >= it.target }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "الإنجازات والأوسمة",
            subtitle = "مفتوح $unlockedCount من ${EncyclopediaContent.achievements.size} وساماً",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTier == null,
                        onClick = { selectedTier = null },
                        label = { Text("الكل") }
                    )
                    AchievementTier.entries.forEach { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier },
                            label = { Text(tier.labelAr) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { ach ->
                val cur = currentValueFor(ach.metricKey)
                val unlocked = cur >= ach.target
                val ratio = (cur.toFloat() / ach.target.toFloat()).coerceIn(0f, 1f)
                val tierColor = when (ach.tier) {
                    AchievementTier.BRONZE -> Color(0xFFB87333)
                    AchievementTier.SILVER -> Color(0xFF90A4AE)
                    AchievementTier.GOLD -> Color(0xFFD4A243)
                    AchievementTier.DIAMOND -> Color(0xFF38B6FF)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) tierColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.2.dp, if (unlocked) tierColor else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(tierColor.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = tierColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ach.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Surface(shape = RoundedCornerShape(50), color = tierColor.copy(alpha = 0.22f)) {
                                    Text(
                                        text = ach.tier.labelAr,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = tierColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = tierColor,
                                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = "${minOf(cur, ach.target)} / ${ach.target}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}
