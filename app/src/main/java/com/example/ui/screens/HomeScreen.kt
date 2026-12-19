package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DhikrCategory
import com.example.data.PrayerTimeCalculator
import com.example.data.PrayerTimeEntry
import com.example.data.PrayerType
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.VolumeUp
import com.example.ui.NoorTab
import com.example.ui.NoorUiState
import com.example.ui.SubScreen
import com.example.ui.components.performGentleHaptic
import com.example.ui.components.shareArabicText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

@Composable
fun HomeScreen(
    state: NoorUiState,
    onOpenSettings: () -> Unit,
    onTogglePrayer: (PrayerType) -> Unit,
    onNavigateTab: (NoorTab) -> Unit,
    onOpenSubScreen: (SubScreen) -> Unit,
    onOpenAdhkarCategory: (DhikrCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val noorColors = LocalNoorColors.current
    val completedCount = state.daySchedule.entries.count { it.type.isObligatory && it.isCompleted }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = AmiriFontFamily,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = state.daySchedule.gregorianDateAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = onOpenSettings,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.testTag("home_city_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = noorColors.gold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = state.activeLocationName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.settings_action),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Hero Prayer Banner
            item {
                val animatedProgress by animateFloatAsState(
                    targetValue = state.daySchedule.progressToNext,
                    animationSpec = spring(),
                    label = "prayerProgress"
                )
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_hero_card"),
                    shape = RoundedCornerShape(26.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_prayer_hero),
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
                                            Color(0xA6061F18),
                                            Color(0xBF06261E),
                                            Color(0xE8041712)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0x38E0B45A)
                                ) {
                                    Text(
                                        text = state.daySchedule.hijriDateAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFF6D992),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }

                                Text(
                                    text = stringResource(R.string.next_prayer_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFCDE5DC)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = state.daySchedule.nextPrayer.nameAr,
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = AmiriFontFamily,
                                            color = Color.White
                                        )
                                    )
                                    val nextEntry = state.daySchedule.entries.firstOrNull {
                                        it.type == state.daySchedule.nextPrayer
                                    }
                                    if (nextEntry != null) {
                                        Text(
                                            text = nextEntry.formattedTime,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFFF6D992)
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = stringResource(R.string.remaining_time_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFCDE5DC)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = PrayerTimeCalculator.formatCountdown(state.daySchedule.remainingMillis),
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFeatureSettings = "tnum",
                                            color = Color.White
                                        )
                                    )
                                }
                            }

                            // Subtle progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0x3DFFFFFF))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedProgress.coerceAtLeast(0.03f))
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color(0xFF4EC29C),
                                                    Color(0xFFE5BE67)
                                                )
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = stringResource(R.string.quick_morning_adhkar),
                        icon = Icons.Rounded.WbSunny,
                        tint = noorColors.gold,
                        onClick = { onOpenAdhkarCategory(DhikrCategory.MORNING) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_morning_adhkar")
                    )
                    QuickActionTile(
                        title = stringResource(R.string.quick_evening_adhkar),
                        icon = Icons.Rounded.NightsStay,
                        tint = MaterialTheme.colorScheme.tertiary,
                        onClick = { onOpenAdhkarCategory(DhikrCategory.EVENING) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_evening_adhkar")
                    )
                    QuickActionTile(
                        title = stringResource(R.string.quick_qibla),
                        icon = Icons.Outlined.Explore,
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenSubScreen(SubScreen.QIBLA) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_qibla")
                    )
                    QuickActionTile(
                        title = stringResource(R.string.quick_tasbih),
                        icon = Icons.Rounded.TouchApp,
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigateTab(NoorTab.TASBIH) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_tasbih")
                    )
                }
            }

            // Sanctuary Quick Strip: Build Paradise & Self-Accountability
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { onOpenSubScreen(SubScreen.PARADISE) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_paradise_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Park,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "ابني جنتك",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${state.prefs.hasanaatPoints} نقطة • ${state.prefs.totalParadiseItems} غِراس",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = { onOpenSubScreen(SubScreen.MUHASABAH) },
                        shape = RoundedCornerShape(18.dp),
                        color = noorColors.goldContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, noorColors.gold.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_muhasabah_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Checklist,
                                contentDescription = null,
                                tint = noorColors.gold,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "حاسب نفسك",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = noorColors.onGoldContainer,
                                    maxLines = 1
                                )
                                Text(
                                    text = "مراجعة أعمال اليوم",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Quick Strip: Adhan & Voice Dhikr
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { onOpenSubScreen(SubScreen.ADHAN) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_adhan_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = noorColors.gold,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "الأذان",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${state.muezzins.size} مؤذناً وتنبيه",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = { onOpenSubScreen(SubScreen.VOICE_DHIKR) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (state.prefs.voiceDhikrEnabled) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (state.prefs.voiceDhikrEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_voice_dhikr_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RecordVoiceOver,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "ذكر بالصوت",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (state.prefs.voiceDhikrEnabled) {
                                        "مفعّل كل ${state.prefs.voiceDhikrIntervalMinutes} د"
                                    } else {
                                        "كل 10 دقائق تلقائياً"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (state.prefs.voiceDhikrEnabled) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Prayer Times Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.prayer_times_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.prayer_progress_format, completedCount),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        state.daySchedule.entries.forEach { entry ->
                            PrayerRow(
                                entry = entry,
                                onToggleComplete = {
                                    performGentleHaptic(context, state.prefs.hapticsEnabled)
                                    onTogglePrayer(entry.type)
                                }
                            )
                        }
                    }
                }
            }

            // Daily Verse Card
            item {
                ReflectionCard(
                    label = stringResource(R.string.verse_of_the_day),
                    body = state.dailyVerse.text,
                    source = state.dailyVerse.surahRef,
                    containerColor = noorColors.goldContainer.copy(alpha = 0.55f),
                    accentColor = noorColors.gold,
                    isVerse = true,
                    onShare = {
                        shareArabicText(
                            context,
                            "${state.dailyVerse.text}\n(${state.dailyVerse.surahRef})",
                            context.getString(R.string.verse_of_the_day)
                        )
                    },
                    modifier = Modifier.testTag("daily_verse_card")
                )
            }

            // Daily Hadith Card
            item {
                ReflectionCard(
                    label = stringResource(R.string.hadith_of_the_day),
                    body = state.dailyHadith.text,
                    source = state.dailyHadith.source,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    accentColor = MaterialTheme.colorScheme.primary,
                    isVerse = false,
                    onShare = {
                        shareArabicText(
                            context,
                            "${state.dailyHadith.text}\n(${state.dailyHadith.source})",
                            context.getString(R.string.hadith_of_the_day)
                        )
                    },
                    modifier = Modifier.testTag("daily_hadith_card")
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PrayerRow(
    entry: PrayerTimeEntry,
    onToggleComplete: () -> Unit
) {
    val noorColors = LocalNoorColors.current
    val bgColor by animateColorAsState(
        targetValue = when {
            entry.isNext -> noorColors.activePrayerBg
            else -> Color.Transparent
        },
        label = "prayerRowBg"
    )
    val icon = when (entry.type) {
        PrayerType.FAJR -> Icons.Rounded.WbTwilight
        PrayerType.SUNRISE -> Icons.Rounded.WbSunny
        PrayerType.DHUHR -> Icons.Rounded.LightMode
        PrayerType.ASR -> Icons.Rounded.FilterDrama
        PrayerType.MAGHRIB -> Icons.Rounded.Brightness3
        PrayerType.ISHA -> Icons.Rounded.DarkMode
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .clickable(enabled = entry.type.isObligatory, onClick = onToggleComplete)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("prayer_row_${entry.type.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (entry.isNext) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (entry.isNext) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(19.dp)
                )
            }

            Column {
                Text(
                    text = entry.type.nameAr,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = if (entry.isNext) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                if (entry.isNext) {
                    Text(
                        text = stringResource(R.string.next_prayer_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = entry.formattedTime,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (entry.isNext) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )

            if (entry.type.isObligatory) {
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.testTag("prayer_check_${entry.type.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = if (entry.isCompleted) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Outlined.Circle
                        },
                        contentDescription = entry.type.nameAr,
                        tint = if (entry.isCompleted) {
                            noorColors.completedTint
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }
        }
    }
}

@Composable
private fun ReflectionCard(
    label: String,
    body: String,
    source: String,
    containerColor: Color,
    accentColor: Color,
    isVerse: Boolean,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isVerse) Icons.Rounded.AutoAwesome else Icons.Outlined.MenuBook,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor
                    )
                }

                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.share_action),
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = body,
                style = if (isVerse) {
                    MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 23.sp,
                        lineHeight = 40.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 34.sp
                    )
                },
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = source,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
