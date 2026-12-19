package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TextDecrease
import androidx.compose.material.icons.outlined.TextIncrease
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.DhikrCategory
import com.example.data.DhikrItem
import com.example.data.DuaEntry
import com.example.data.IslamicContent
import com.example.ui.NoorUiState
import com.example.ui.components.performGentleHaptic
import com.example.ui.components.shareArabicText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

@Composable
fun AdhkarScreen(
    state: NoorUiState,
    onSelectCategory: (DhikrCategory) -> Unit,
    onIncrementDhikr: (String, Int) -> Unit,
    onResetCategory: (DhikrCategory) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleFavoriteDua: (String) -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeSubTab by remember { mutableIntStateOf(0) } // 0 = Adhkar, 1 = 500 Duas
    var showResetDialog by remember { mutableStateOf(false) }

    // Duas filter state
    var duaSearchQuery by remember { mutableStateOf("") }
    var selectedDuaCategory by remember { mutableStateOf("الكل") }

    val duaCategories = remember(state.allDuas) {
        val unique = state.allDuas.map { it.category }.distinct()
        listOf("الكل", "المفضلة") + unique
    }

    val filteredDuas = remember(state.allDuas, selectedDuaCategory, duaSearchQuery, state.prefs.favoriteDuaIds) {
        state.allDuas.filter { dua ->
            val matchCat = when (selectedDuaCategory) {
                "الكل" -> true
                "المفضلة" -> dua.id in state.prefs.favoriteDuaIds
                else -> dua.category == selectedDuaCategory
            }
            val q = duaSearchQuery.trim()
            val matchQuery = q.isEmpty() || dua.text.contains(q) || dua.category.contains(q) || dua.source.contains(q)
            matchCat && matchQuery
        }
    }

    val items = remember(state.selectedDhikrCategory, state.prefs.favoriteDhikrIds) {
        if (state.selectedDhikrCategory == DhikrCategory.FAVORITES) {
            IslamicContent.adhkarList.filter { it.id in state.prefs.favoriteDhikrIds }
        } else {
            IslamicContent.adhkarList.filter { it.category == state.selectedDhikrCategory }
        }
    }

    val completedItems = items.count { (state.dhikrProgress[it.id] ?: 0) >= it.targetCount }
    val categoryProgress by animateFloatAsState(
        targetValue = if (items.isEmpty()) 0f else completedItems.toFloat() / items.size.toFloat(),
        animationSpec = spring(),
        label = "adhkarProgress"
    )

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.adhkar_reset_title)) },
            text = { Text(stringResource(R.string.adhkar_reset_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        onResetCategory(state.selectedDhikrCategory)
                        showResetDialog = false
                    },
                    modifier = Modifier.testTag("adhkar_reset_confirm")
                ) {
                    Text(stringResource(R.string.adhkar_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.adhkar_cancel))
                }
            }
        )
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text("الأذكار اليومية", style = MaterialTheme.typography.titleSmall) },
                modifier = Modifier.testTag("adhkar_tab_daily")
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = {
                    val count = state.allDuas.size.takeIf { it > 0 } ?: 500
                    Text("موسوعة الأدعية ($count)", style = MaterialTheme.typography.titleSmall)
                },
                modifier = Modifier.testTag("adhkar_tab_duas")
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Artistic banner header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_adhkar_banner),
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
                                            Color(0x9906241C),
                                            Color(0xD906221B)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (activeSubTab == 0) {
                                        stringResource(R.string.adhkar_title)
                                    } else {
                                        "موسوعة 500 دعاء"
                                    },
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = AmiriFontFamily,
                                        color = Color.White
                                    )
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onAdjustFontScale(-0.1f) },
                                        modifier = Modifier.testTag("adhkar_font_decrease")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.TextDecrease,
                                            contentDescription = "تصغير الخط",
                                            tint = Color.White
                                        )
                                    }
                                    IconButton(
                                        onClick = { onAdjustFontScale(0.1f) },
                                        modifier = Modifier.testTag("adhkar_font_increase")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.TextIncrease,
                                            contentDescription = "تكبير الخط",
                                            tint = Color.White
                                        )
                                    }
                                    if (activeSubTab == 0) {
                                        IconButton(
                                            onClick = { showResetDialog = true },
                                            modifier = Modifier.testTag("adhkar_reset_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Refresh,
                                                contentDescription = stringResource(R.string.adhkar_reset_action),
                                                tint = Color(0xFFF6D992)
                                            )
                                        }
                                    }
                                }
                            }

                            if (activeSubTab == 0) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = state.selectedDhikrCategory.titleAr,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFFF6D992)
                                        )
                                        Text(
                                            text = "$completedItems / ${items.size}",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = Color.White
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color(0x40FFFFFF))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(categoryProgress.coerceAtLeast(0f))
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(Color(0xFFE5BE67))
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "القسم: $selectedDuaCategory",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFFF6D992)
                                    )
                                    Text(
                                        text = "${filteredDuas.size} دعاء",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (activeSubTab == 0) {
                // Daily Adhkar Category chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DhikrCategory.entries.forEach { category ->
                            val selected = state.selectedDhikrCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                label = {
                                    Text(
                                        text = category.titleAr,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                leadingIcon = if (category == DhikrCategory.FAVORITES) {
                                    {
                                        Icon(
                                            imageVector = if (selected) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("adhkar_cat_${category.name.lowercase()}")
                            )
                        }
                    }
                }

                if (items.isEmpty()) {
                    item { EmptyFavoritesCard(text = stringResource(R.string.adhkar_empty_favorites)) }
                } else {
                    items(items, key = { it.id }) { item ->
                        val currentCount = state.dhikrProgress[item.id] ?: 0
                        val isFavorite = item.id in state.prefs.favoriteDhikrIds
                        DhikrCard(
                            item = item,
                            currentCount = currentCount,
                            isFavorite = isFavorite,
                            fontScale = state.prefs.adhkarFontScale,
                            onIncrement = {
                                val wasDone = currentCount >= item.targetCount
                                if (!wasDone) {
                                    val completesNow = (currentCount + 1) >= item.targetCount
                                    performGentleHaptic(
                                        context,
                                        state.prefs.hapticsEnabled,
                                        strong = completesNow
                                    )
                                    onIncrementDhikr(item.id, item.targetCount)
                                }
                            },
                            onToggleFavorite = { onToggleFavorite(item.id) },
                            onShare = {
                                shareArabicText(
                                    context,
                                    "${item.text}\n(${item.source})",
                                    item.category.titleAr
                                )
                            }
                        )
                    }
                }
            } else {
                // 500 Duas Search & Category Filter
                item {
                    OutlinedTextField(
                        value = duaSearchQuery,
                        onValueChange = { duaSearchQuery = it },
                        placeholder = { Text("ابحث في 500 دعاء باللفظ أو الباب أو المصدر...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        trailingIcon = {
                            if (duaSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { duaSearchQuery = "" }) {
                                    Icon(Icons.Outlined.Clear, contentDescription = "مسح البحث")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("duas_search_field")
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        duaCategories.forEach { cat ->
                            val selected = selectedDuaCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { selectedDuaCategory = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelLarge) },
                                leadingIcon = if (cat == "المفضلة") {
                                    {
                                        Icon(
                                            imageVector = if (selected) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }

                if (filteredDuas.isEmpty()) {
                    item {
                        EmptyFavoritesCard(
                            text = if (selectedDuaCategory == "المفضلة") {
                                "لم تحفظ أي دعاء في المفضلة بعد. اضغط على أيقونة القلب لحفظ الأدعية المفضلة."
                            } else {
                                "لم يتم العثور على دعاء مطابق لبحثك."
                            }
                        )
                    }
                } else {
                    items(filteredDuas, key = { "dua_${it.id}" }) { dua ->
                        val isFav = dua.id in state.prefs.favoriteDuaIds
                        DuaCard(
                            dua = dua,
                            isFavorite = isFav,
                            fontScale = state.prefs.adhkarFontScale,
                            onToggleFavorite = { onToggleFavoriteDua(dua.id) },
                            onShare = {
                                shareArabicText(
                                    context,
                                    "${dua.text}\n(${dua.source})",
                                    dua.category
                                )
                            }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun EmptyFavoritesCard(text: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DuaCard(
    dua: DuaEntry,
    isFavorite: Boolean,
    fontScale: Float,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    val noorColors = LocalNoorColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dua_card_${dua.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = noorColors.goldContainer.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = dua.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = noorColors.onGoldContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "#${dua.id.removePrefix("d")}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = dua.text,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = (22f * fontScale).sp,
                    lineHeight = (38f * fontScale).sp,
                    fontWeight = FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dua.source,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.bookmark_action),
                            tint = if (isFavorite) noorColors.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.share_action),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DhikrCard(
    item: DhikrItem,
    currentCount: Int,
    isFavorite: Boolean,
    fontScale: Float,
    onIncrement: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    val noorColors = LocalNoorColors.current
    val isCompleted = currentCount >= item.targetCount
    val progressRatio by animateFloatAsState(
        targetValue = (currentCount.toFloat() / item.targetCount.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "dhikrItemProgress"
    )
    val cardBorderColor by animateColorAsState(
        targetValue = if (isCompleted) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        label = "dhikrBorder"
    )
    val counterBg by animateColorAsState(
        targetValue = if (isCompleted) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        label = "dhikrCounterBg"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onIncrement)
            .testTag("dhikr_card_${item.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(1.dp, cardBorderColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = item.text,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = (22f * fontScale).sp,
                        lineHeight = (38f * fontScale).sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                if (item.virtue.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = noorColors.goldContainer.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = noorColors.gold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = item.virtue,
                                style = MaterialTheme.typography.bodySmall,
                                color = noorColors.onGoldContainer
                            )
                        }
                    }
                }

                Text(
                    text = item.source,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Progress hairline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressRatio)
                        .height(3.dp)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }

            // Action bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("dhikr_fav_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.bookmark_action),
                            tint = if (isFavorite) noorColors.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("dhikr_share_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.share_action),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    onClick = onIncrement,
                    shape = RoundedCornerShape(50),
                    color = counterBg,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .testTag("dhikr_count_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.adhkar_completed),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = "$currentCount / ${item.targetCount}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
