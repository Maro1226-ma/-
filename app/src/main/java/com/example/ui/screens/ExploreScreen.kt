package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.NoorUiState
import com.example.ui.SubScreen
import com.example.ui.components.shareApp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

private data class HubFeature(
    val screen: SubScreen,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String
)

@Composable
fun ExploreScreen(
    state: NoorUiState,
    onOpenSubScreen: (SubScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val noorColors = LocalNoorColors.current
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val gold = noorColors.gold

    val interactiveGroup = listOf(
        HubFeature(
            screen = SubScreen.PARADISE,
            title = "ابني جنتك",
            subtitle = "شجرة، نخلة، منزل، وادٍ وقصر",
            icon = Icons.Rounded.Park,
            accent = primary,
            testTag = "hub_paradise"
        ),
        HubFeature(
            screen = SubScreen.QUIZ_GAME,
            title = "لعبة المسابقة",
            subtitle = "${state.allQuestions.size.coerceAtLeast(400)} سؤال وجواب",
            icon = Icons.Rounded.Quiz,
            accent = gold,
            testTag = "hub_quiz"
        ),
        HubFeature(
            screen = SubScreen.QUESTIONS_ENCYCLOPEDIA,
            title = "موسوعة الأسئلة",
            subtitle = "ابحث وتصفح جميع الأسئلة",
            icon = Icons.Rounded.Forum,
            accent = tertiary,
            testTag = "hub_questions_encyclopedia"
        ),
        HubFeature(
            screen = SubScreen.ACHIEVEMENTS,
            title = "الإنجازات والأوسمة",
            subtitle = "برونزي، فضي، ذهبي وماسي",
            icon = Icons.Rounded.EmojiEvents,
            accent = gold,
            testTag = "hub_achievements"
        )
    )

    val dailyGroup = listOf(
        HubFeature(
            screen = SubScreen.ADHAN,
            title = "الأذان والمؤذنون",
            subtitle = "أكثر من 50 مؤذناً وتنبيه الصلوات",
            icon = Icons.Rounded.VolumeUp,
            accent = gold,
            testTag = "hub_adhan"
        ),
        HubFeature(
            screen = SubScreen.VOICE_DHIKR,
            title = "الذكر بالصوت",
            subtitle = "يُذكّرك كل 10 دقائق بالصوت",
            icon = Icons.Rounded.RecordVoiceOver,
            accent = primary,
            testTag = "hub_voice_dhikr"
        ),
        HubFeature(
            screen = SubScreen.QIBLA,
            title = "بوصلة القبلة",
            subtitle = "اتجاه الكعبة والمسافة المباشرة",
            icon = Icons.Rounded.Explore,
            accent = primary,
            testTag = "hub_qibla"
        ),
        HubFeature(
            screen = SubScreen.MUHASABAH,
            title = "حاسب نفسك",
            subtitle = "مراجعة اليوم ودفتر التأملات",
            icon = Icons.Rounded.Checklist,
            accent = tertiary,
            testTag = "hub_muhasabah"
        ),
        HubFeature(
            screen = SubScreen.REMINDERS,
            title = "ذكّرني",
            subtitle = "تنبيهات الأذكار والسنن اليومية",
            icon = Icons.Rounded.NotificationsActive,
            accent = gold,
            testTag = "hub_reminders"
        ),
        HubFeature(
            screen = SubScreen.HIJRI_CALENDAR,
            title = "التقويم الهجري",
            subtitle = "الأشهر القمرية والمناسبات",
            icon = Icons.Rounded.CalendarMonth,
            accent = primary,
            testTag = "hub_hijri_calendar"
        )
    )

    val hadithGroup = listOf(
        HubFeature(
            screen = SubScreen.HADITH_CHECKER,
            title = "صحة الحديث",
            subtitle = "صحيح، ضعيف، موضوع أم إسرائيليات",
            icon = Icons.Rounded.FactCheck,
            accent = primary,
            testTag = "hub_hadith_checker"
        ),
        HubFeature(
            screen = SubScreen.BUKHARI,
            title = "صحيح البخاري",
            subtitle = "موسوعة الأبواب والأحاديث",
            icon = Icons.Rounded.MenuBook,
            accent = gold,
            testTag = "hub_bukhari"
        )
    )

    val libraryGroup = listOf(
        HubFeature(
            screen = SubScreen.SEERAH,
            title = "السيرة النبوية",
            subtitle = "محطات العهد المكي والمدني",
            icon = Icons.Rounded.Timeline,
            accent = primary,
            testTag = "hub_seerah"
        ),
        HubFeature(
            screen = SubScreen.TAJWEED,
            title = "تعليم التجويد",
            subtitle = "أحكام النون والميم والمدود",
            icon = Icons.Rounded.GraphicEq,
            accent = tertiary,
            testTag = "hub_tajweed"
        ),
        HubFeature(
            screen = SubScreen.QURANIC_BOOKS,
            title = "الكتب القرآنية",
            subtitle = "أمهات التفاسير وعلوم القرآن",
            icon = Icons.Rounded.LibraryBooks,
            accent = gold,
            testTag = "hub_quranic_books"
        ),
        HubFeature(
            screen = SubScreen.STORIES,
            title = "قصص وعبر",
            subtitle = "مواقف خالدة ودروس إيمانية",
            icon = Icons.Rounded.HistoryEdu,
            accent = primary,
            testTag = "hub_stories"
        ),
        HubFeature(
            screen = SubScreen.FIQH_BOOK,
            title = "كتاب الفقه",
            subtitle = "الطهارة، الصلاة، الصيام والزكاة",
            icon = Icons.Rounded.Balance,
            accent = tertiary,
            testTag = "hub_fiqh"
        )
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header + Sanctuary progress hero strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "استكشف المكتبة",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = "أدوات العبادة، المعرفة الإسلامية والألعاب الإيمانية",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hub_summary_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF0A4736),
                                            Color(0xFF116149),
                                            Color(0xFF0A3D2F)
                                        )
                                    )
                                )
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HeroStatItem(
                                    label = "نقاط الحسنات",
                                    value = state.prefs.hasanaatPoints.toString(),
                                    highlight = Color(0xFFF6D992)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(width = 1.dp, height = 34.dp)
                                        .background(Color(0x33FFFFFF))
                                )
                                HeroStatItem(
                                    label = "غِراس الجنة",
                                    value = state.prefs.totalParadiseItems.toString(),
                                    highlight = Color(0xFF9BF0CD)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(width = 1.dp, height = 34.dp)
                                        .background(Color(0x33FFFFFF))
                                )
                                HeroStatItem(
                                    label = "سور محفوظة",
                                    value = state.prefs.memorizedSurahNumbers.size.toString(),
                                    highlight = Color.White
                                )
                            }
                        }
                    }
                }
            }

            item {
                HubSection(
                    title = "المسابقات وبناء الجنة",
                    badge = "تفاعلي",
                    features = interactiveGroup,
                    onOpenSubScreen = onOpenSubScreen
                )
            }

            item {
                HubSection(
                    title = "أدوات اليوم والعبادة",
                    badge = "يومي",
                    features = dailyGroup,
                    onOpenSubScreen = onOpenSubScreen
                )
            }

            item {
                HubSection(
                    title = "علوم الحديث الشريف",
                    badge = "موثوق",
                    features = hadithGroup,
                    onOpenSubScreen = onOpenSubScreen
                )
            }

            item {
                HubSection(
                    title = "الموسوعة والمكتبة الإسلامية",
                    badge = "معرفة",
                    features = libraryGroup,
                    onOpenSubScreen = onOpenSubScreen
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = noorColors.gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "التطبيق والمشاركة",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HubFeatureCard(
                            feature = HubFeature(
                                screen = SubScreen.NONE,
                                title = "مشاركة التطبيق",
                                subtitle = "ادعُ من تحب لتحميل نور",
                                icon = Icons.Rounded.Share,
                                accent = primary,
                                testTag = "hub_share_app"
                            ),
                            onClick = { shareApp(context) },
                            modifier = Modifier.weight(1f)
                        )
                        HubFeatureCard(
                            feature = HubFeature(
                                screen = SubScreen.ABOUT,
                                title = "من نحن",
                                subtitle = "رسالة نور ومصادره",
                                icon = Icons.Rounded.Info,
                                accent = gold,
                                testTag = "hub_about_us"
                            ),
                            onClick = { onOpenSubScreen(SubScreen.ABOUT) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun HeroStatItem(
    label: String,
    value: String,
    highlight: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = highlight
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFDDEEE7)
        )
    }
}

@Composable
private fun HubSection(
    title: String,
    badge: String,
    features: List<HubFeature>,
    onOpenSubScreen: (SubScreen) -> Unit
) {
    val noorColors = LocalNoorColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = noorColors.gold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        val rows = features.chunked(2)
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { feature ->
                    HubFeatureCard(
                        feature = feature,
                        onClick = { onOpenSubScreen(feature.screen) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HubFeatureCard(
    feature: HubFeature,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.testTag(feature.testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(feature.accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = feature.icon,
                    contentDescription = null,
                    tint = feature.accent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = feature.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = feature.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
