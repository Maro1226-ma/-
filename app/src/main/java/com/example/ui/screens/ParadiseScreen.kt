package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Castle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material3.Button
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EncyclopediaContent
import com.example.data.ParadiseItemDef
import com.example.ui.NoorUiState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.performGentleHaptic
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

@Composable
fun ParadiseScreen(
    state: NoorUiState,
    onBuildItem: (String, Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val noorColors = LocalNoorColors.current
    val prefs = state.prefs

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "ابني جنتك",
            subtitle = "غِراسٌ تُبنى بالذكر والطاعات والعلم",
            onBack = onBack,
            actions = {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = noorColors.goldContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Stars, contentDescription = null, tint = noorColors.gold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${prefs.hasanaatPoints}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                            color = noorColors.onGoldContainer
                        )
                    }
                }
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Visual Paradise Canvas Scene
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                        ) {
                            ParadiseGardenCanvas(
                                trees = prefs.paradiseTrees,
                                palms = prefs.paradisePalms,
                                houses = prefs.paradiseHouses,
                                rivers = prefs.paradiseRivers,
                                palaces = prefs.paradisePalaces,
                                modifier = Modifier.fillMaxSize()
                            )

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x9906211A),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "إجمالي المعالم: ${prefs.totalParadiseItems}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFF6D992),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Inventory strip
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ParadiseCounterChip("أشجار", prefs.paradiseTrees, Modifier.weight(1f))
                        ParadiseCounterChip("نخيل", prefs.paradisePalms, Modifier.weight(1f))
                        ParadiseCounterChip("منازل", prefs.paradiseHouses, Modifier.weight(1f))
                        ParadiseCounterChip("وديان", prefs.paradiseRivers, Modifier.weight(1f))
                        ParadiseCounterChip("قصور", prefs.paradisePalaces, Modifier.weight(1f))
                    }
                }

                item {
                    Text(
                        text = "استبدل نقاط الطاعة بغِراس الجنة",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(EncyclopediaContent.paradiseItems, key = { it.id }) { item ->
                    val canAfford = prefs.hasanaatPoints >= item.costPoints
                    ParadiseShopCard(
                        item = item,
                        canAfford = canAfford,
                        onBuild = {
                            performGentleHaptic(context, prefs.hapticsEnabled, strong = true)
                            onBuildItem(item.id, item.costPoints)
                        }
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = noorColors.gold)
                            Text(
                                text = "اجمع نقاط الطاعة من: الصلوات اليومية (+25)، جولات السبحة (+15)، إجابات المسابقة (+10)، حفظ السور (+50)، ومحاسبة النفس اليومية (+15 إلى +30).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun ParadiseCounterChip(label: String, count: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ParadiseShopCard(
    item: ParadiseItemDef,
    canAfford: Boolean,
    onBuild: () -> Unit
) {
    val noorColors = LocalNoorColors.current
    val icon = when (item.id) {
        "tree" -> Icons.Rounded.Park
        "palm" -> Icons.Rounded.Park
        "house" -> Icons.Rounded.Home
        "river" -> Icons.Rounded.Water
        else -> Icons.Rounded.Castle
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.titleAr,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily, fontSize = 19.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.descriptionAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "ذِكر مُلهم: ${item.dhikrHint}",
                    style = MaterialTheme.typography.labelSmall,
                    color = noorColors.gold
                )
            }

            Button(
                onClick = onBuild,
                enabled = canAfford,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("build_${item.id}")
            ) {
                Text("${item.costPoints}")
            }
        }
    }
}

@Composable
private fun ParadiseGardenCanvas(
    trees: Int,
    palms: Int,
    houses: Int,
    rivers: Int,
    palaces: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Golden serene twilight sky
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0E4D45), Color(0xFF2F8B78), Color(0xFFF3DCA4))
            ),
            size = size
        )

        // Radiant sun glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF4C8), Color(0x00F5D68B)),
                center = Offset(w * 0.22f, h * 0.26f),
                radius = h * 0.42f
            ),
            radius = h * 0.42f,
            center = Offset(w * 0.22f, h * 0.26f)
        )

        // Distant rolling emerald hills
        val farHill = Path().apply {
            moveTo(0f, h * 0.65f)
            quadraticTo(w * 0.25f, h * 0.42f, w * 0.55f, h * 0.60f)
            quadraticTo(w * 0.80f, h * 0.46f, w, h * 0.62f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(farHill, color = Color(0xFF1F6E56))

        // Foreground lush meadow
        val nearHill = Path().apply {
            moveTo(0f, h * 0.72f)
            quadraticTo(w * 0.35f, h * 0.58f, w * 0.68f, h * 0.70f)
            quadraticTo(w * 0.88f, h * 0.64f, w, h * 0.74f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(nearHill, color = Color(0xFF2E8B57))

        // Flowing rivers/valleys
        if (rivers > 0) {
            val stream = Path().apply {
                moveTo(w * 0.48f, h * 0.62f)
                cubicTo(w * 0.32f, h * 0.76f, w * 0.68f, h * 0.84f, w * 0.42f, h)
                lineTo(w * 0.64f, h)
                cubicTo(w * 0.82f, h * 0.82f, w * 0.46f, h * 0.74f, w * 0.54f, h * 0.62f)
                close()
            }
            drawPath(
                stream,
                brush = Brush.verticalGradient(listOf(Color(0xFF9BE7FF), Color(0xFF2DA8C8)))
            )
        }

        // Palaces (white marble + golden dome)
        val palaceDrawCount = palaces.coerceAtMost(2)
        for (i in 0 until palaceDrawCount) {
            val px = w * (0.48f + i * 0.24f)
            val py = h * 0.54f
            drawRoundRect(
                color = Color(0xFFFAF5E8),
                topLeft = Offset(px - 26.dp.toPx(), py),
                size = Size(52.dp.toPx(), 36.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            // Golden dome
            drawCircle(
                color = Color(0xFFE0B45A),
                radius = 18.dp.toPx(),
                center = Offset(px, py)
            )
            // Minaret spires
            drawRect(color = Color(0xFFFAF5E8), topLeft = Offset(px - 31.dp.toPx(), py - 18.dp.toPx()), size = Size(6.dp.toPx(), 54.dp.toPx()))
            drawRect(color = Color(0xFFFAF5E8), topLeft = Offset(px + 25.dp.toPx(), py - 18.dp.toPx()), size = Size(6.dp.toPx(), 54.dp.toPx()))
        }

        // Houses
        val houseDrawCount = houses.coerceAtMost(4)
        for (i in 0 until houseDrawCount) {
            val hx = w * (0.18f + i * 0.19f)
            val hy = h * 0.67f
            drawRect(color = Color(0xFFF3ECE0), topLeft = Offset(hx - 14.dp.toPx(), hy), size = Size(28.dp.toPx(), 20.dp.toPx()))
            val roof = Path().apply {
                moveTo(hx, hy - 12.dp.toPx())
                lineTo(hx - 18.dp.toPx(), hy)
                lineTo(hx + 18.dp.toPx(), hy)
                close()
            }
            drawPath(roof, color = Color(0xFFC49234))
            drawRect(color = Color(0xFF0D5C46), topLeft = Offset(hx - 4.dp.toPx(), hy + 9.dp.toPx()), size = Size(8.dp.toPx(), 11.dp.toPx()))
        }

        // Palms
        val palmDrawCount = palms.coerceAtMost(6)
        for (i in 0 until palmDrawCount) {
            val px = w * (0.10f + i * 0.16f)
            val py = h * (0.64f + (i % 2) * 0.08f)
            drawLine(
                color = Color(0xFF795548),
                start = Offset(px, py + 24.dp.toPx()),
                end = Offset(px + 4.dp.toPx(), py - 14.dp.toPx()),
                strokeWidth = 4.dp.toPx()
            )
            for (angle in listOf(-30f, 30f, -70f, 70f)) {
                drawCircle(
                    color = Color(0xFF1A7A4C),
                    radius = 9.dp.toPx(),
                    center = Offset(px + 4.dp.toPx() + angle * 0.16f, py - 15.dp.toPx())
                )
            }
        }

        // Lush Trees
        val treeDrawCount = trees.coerceAtMost(8)
        for (i in 0 until treeDrawCount) {
            val tx = w * (0.06f + i * 0.125f)
            val ty = h * (0.76f + (i % 2) * 0.07f)
            drawRect(color = Color(0xFF6D4C41), topLeft = Offset(tx - 2.5.dp.toPx(), ty), size = Size(5.dp.toPx(), 16.dp.toPx()))
            drawCircle(color = Color(0xFF14633E), radius = 12.dp.toPx(), center = Offset(tx, ty - 4.dp.toPx()))
            drawCircle(color = Color(0xFF2EA368), radius = 8.dp.toPx(), center = Offset(tx - 3.dp.toPx(), ty - 7.dp.toPx()))
        }
    }
}
