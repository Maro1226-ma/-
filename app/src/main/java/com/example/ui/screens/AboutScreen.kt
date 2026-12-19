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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.shareApp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val noorColors = LocalNoorColors.current

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SubScreenTopBar(
            title = "من نحن",
            subtitle = "رسالة تطبيق نور ومصادره",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Brand Hero Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF0A4736),
                                        Color(0xFF0E5A44),
                                        Color(0xFF073427)
                                    )
                                )
                            )
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x28F6D992)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFF6D992),
                                    modifier = Modifier.size(36.dp)
                                )
                            }

                            Text(
                                text = "نور",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 42.sp
                                ),
                                color = Color.White
                            )

                            Text(
                                text = "رفيقك الإسلامي اليومي للذكر والقرآن والمعرفة",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFDDEEE7),
                                textAlign = TextAlign.Center
                            )

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x30FFFFFF)
                            ) {
                                Text(
                                    text = "الإصدار ${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFF6D992),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Mission
            item {
                AboutInfoCard(
                    title = "رسالتنا",
                    icon = Icons.Rounded.Favorite,
                    accent = noorColors.gold,
                    body = "نهدف في تطبيق «نور» إلى تقديم تجربة إيمانية هادئة، موثوقة، وسهلة الاستخدام تساعد المسلم في يومه على المحافظة على الصلاة والذكر وتلاوة القرآن الكريم وحفظه، مع مكتبة علمية وتفاعلية تناسب الصغير والكبير، دون أي إعلانات أو مشتتات."
                )
            }

            // Features Overview
            item {
                AboutListCard(
                    title = "ماذا يقدّم لك نور؟",
                    icon = Icons.Rounded.AutoStories,
                    accent = MaterialTheme.colorScheme.primary,
                    items = listOf(
                        "مواقيت الصلاة الدقيقة بنظام 24 ساعة مع التقويم الهجري وبوصلة القبلة.",
                        "القرآن الكريم كاملاً مكتوباً بالرسم العثماني مع التفسير الميسّر وتلاوات 40 قارئاً.",
                        "خاصية التحفيظ بالتكرار، واختبار الحفظ، ولعبة المسابقة بأكثر من 400 سؤال وجواب.",
                        "الأذكار اليومية وموسوعة 500 دعاء مأثور مع البحث والمفضلة والسبحة الإلكترونية.",
                        "أبواب صحيح البخاري، فحص صحة الحديث، السيرة النبوية، الفقه، التجويد، وقصص وعبر.",
                        "أدوات التحفيز اليومي: ابني جنتك، حاسب نفسك، ذكّرني بالإشعارات، والإنجازات."
                    )
                )
            }

            // Sources
            item {
                AboutListCard(
                    title = "المصادر والاعتمادات",
                    icon = Icons.Rounded.MenuBook,
                    accent = MaterialTheme.colorScheme.tertiary,
                    items = listOf(
                        "نصوص القرآن الكريم والتفسير الميسّر عبر منصة AlQuran Cloud.",
                        "التلاوات الصوتية لـ 40 قارئاً عبر خدمة MP3Quran.",
                        "أبواب صحيح البخاري عبر قاعدة بيانات Hadith API المفتوحة.",
                        "مواقيت الصلاة واتجاه القبلة تُحسب فلكياً مباشرة على جهازك."
                    )
                )
            }

            // Privacy
            item {
                AboutInfoCard(
                    title = "الخصوصية والأمان",
                    icon = Icons.Rounded.Lock,
                    accent = MaterialTheme.colorScheme.primary,
                    body = "تطبيق «نور» خالٍ تماماً من الإعلانات ولا يتتبع نشاطك. تُحفظ جميع تفضيلاتك وأذكارك المفضلة وتقدّمك في الحفظ والجوائز محلياً على جهازك فقط. يُطلب إذن الموقع أو الإشعارات فقط عند تفعيلك لتحديد المدينة أو تذكيرات «ذكّرني»."
                )
            }

            // Trust note
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = noorColors.goldContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, noorColors.gold.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = noorColors.gold,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "نحرص على مراجعة المحتوى وتحرّي الصحيح؛ فإن وجدت ملاحظة أو خطأً فالمراجعة المستمرة منهجنا، وجزاك الله خيراً على دعمك ونشرك للتطبيق.",
                            style = MaterialTheme.typography.bodySmall,
                            color = noorColors.onGoldContainer
                        )
                    }
                }
            }

            // Share App CTA
            item {
                Button(
                    onClick = { shareApp(context) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("about_share_app_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "مشاركة التطبيق — الدالّ على الخير كفاعله",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun AboutInfoCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    body: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 26.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AboutListCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    items: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            items.forEach { line ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
