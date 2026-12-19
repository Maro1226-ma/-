package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TextDecrease
import androidx.compose.material.icons.outlined.TextIncrease
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioPlayerState
import com.example.data.AyahItem
import com.example.data.ReciterInfo
import com.example.data.RecitersData
import com.example.data.SurahDetail
import com.example.data.SurahMeta
import com.example.ui.NoorUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import java.util.Locale

private enum class QuranSubTab(val titleAr: String) {
    MUSHAF("المصحف"),
    HIFZ("التحفيظ بالتكرار"),
    TEST_HIFZ("اختبر حفظك")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    state: NoorUiState,
    onRetrySurahList: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onCloseSurah: () -> Unit,
    onLoadTafsir: (Int) -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onSelectReciter: (String) -> Unit,
    onPlaySurah: (Int, String, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekAudio: (Int) -> Unit,
    onSetRepeat: (Int) -> Unit,
    onSetSpeed: (Float) -> Unit,
    onStopAudio: () -> Unit,
    onToggleMemorized: (Int) -> Unit,
    onAwardHifzPoints: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableStateOf(QuranSubTab.MUSHAF) }
    var searchQuery by remember { mutableStateOf("") }
    var showReciterSheet by remember { mutableStateOf(false) }
    var showTafsirSheet by remember { mutableStateOf(false) }
    val selectedReciter = remember(state.prefs.selectedReciterId) {
        RecitersData.findById(state.prefs.selectedReciterId)
    }

    if (state.selectedSurah != null && activeSubTab == QuranSubTab.MUSHAF) {
        BackHandler { onCloseSurah() }
    }

    if (showReciterSheet) {
        ReciterPickerSheet(
            selectedReciterId = selectedReciter.id,
            onSelectReciter = {
                onSelectReciter(it)
                showReciterSheet = false
            },
            onDismiss = { showReciterSheet = false }
        )
    }

    if (showTafsirSheet && state.selectedSurah != null) {
        ModalBottomSheet(
            onDismissRequest = { showTafsirSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "التفسير الميسر — ${state.selectedSurah.meta.nameAr}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = AmiriFontFamily,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                if (state.isLoadingTafsir) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (state.selectedSurahTafsir.isEmpty()) {
                    Text(
                        text = "تعذّر تحميل التفسير حالياً. تحقق من اتصال الإنترنت.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    state.selectedSurahTafsir.forEach { item ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "الآية ${item.numberInSurah}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = item.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Show surah reader full screen if selected in Mushaf mode
        if (state.selectedSurah != null && activeSubTab == QuranSubTab.MUSHAF) {
            SurahReaderView(
                surah = state.selectedSurah,
                reciter = selectedReciter,
                fontScale = state.prefs.quranFontScale,
                isMemorized = state.selectedSurah.meta.number.toString() in state.prefs.memorizedSurahNumbers,
                isThisPlaying = state.audioState.currentSurahNumber == state.selectedSurah.meta.number && state.audioState.isPlaying,
                onBack = onCloseSurah,
                onOpenReciters = { showReciterSheet = true },
                onPlay = { onPlaySurah(state.selectedSurah.meta.number, state.selectedSurah.meta.nameAr, 1) },
                onTogglePlayPause = onTogglePlayPause,
                onAdjustFont = onAdjustFontScale,
                onOpenTafsir = {
                    showTafsirSheet = true
                    onLoadTafsir(state.selectedSurah.meta.number)
                },
                onToggleMemorized = { onToggleMemorized(state.selectedSurah.meta.number) },
                modifier = Modifier.weight(1f)
            )
        } else {
            // Header + reciter pill + tabs
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "القرآن الكريم",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = AmiriFontFamily,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = "114 سورة • 40 قارئاً • ${state.prefs.memorizedSurahNumbers.size} محفوظة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        onClick = { showReciterSheet = true },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.testTag("quran_reciter_picker_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = selectedReciter.nameAr.split(" ").take(2).joinToString(" "),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                TabRow(
                    selectedTabIndex = activeSubTab.ordinal,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.clip(RoundedCornerShape(14.dp))
                ) {
                    QuranSubTab.entries.forEach { tab ->
                        Tab(
                            selected = activeSubTab == tab,
                            onClick = { activeSubTab = tab },
                            text = {
                                Text(
                                    text = tab.titleAr,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }

            when (activeSubTab) {
                QuranSubTab.MUSHAF -> {
                    SurahListSection(
                        state = state,
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        onRetry = onRetrySurahList,
                        onOpenSurah = onOpenSurah,
                        onPlaySurah = { s -> onPlaySurah(s.number, s.nameAr, 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
                QuranSubTab.HIFZ -> {
                    HifzRepetitionTab(
                        state = state,
                        reciter = selectedReciter,
                        onOpenSurah = onOpenSurah,
                        onPlayRepeat = { num, name, repeat -> onPlaySurah(num, name, repeat) },
                        onOpenReciters = { showReciterSheet = true },
                        onToggleMemorized = onToggleMemorized,
                        modifier = Modifier.weight(1f)
                    )
                }
                QuranSubTab.TEST_HIFZ -> {
                    TestHifzTab(
                        state = state,
                        onOpenSurah = onOpenSurah,
                        onAwardPoints = onAwardHifzPoints,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Persistent Mini Audio Player Bar
        AnimatedVisibility(visible = state.audioState.currentSurahNumber != null) {
            QuranAudioBar(
                audio = state.audioState,
                reciter = RecitersData.findById(state.audioState.currentReciterId),
                onTogglePlayPause = onTogglePlayPause,
                onSeek = onSeekAudio,
                onCycleRepeat = {
                    val next = when (state.audioState.repeatTarget) {
                        1 -> 3
                        3 -> 5
                        5 -> 0
                        else -> 1
                    }
                    onSetRepeat(next)
                },
                onCycleSpeed = {
                    val next = when (state.audioState.playbackSpeed) {
                        1.0f -> 1.25f
                        1.25f -> 0.75f
                        else -> 1.0f
                    }
                    onSetSpeed(next)
                },
                onStop = onStopAudio
            )
        }
    }
}

@Composable
private fun SurahListSection(
    state: NoorUiState,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onRetry: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onPlaySurah: (SurahMeta) -> Unit,
    modifier: Modifier = Modifier
) {
    val noorColors = LocalNoorColors.current
    val filtered = remember(state.surahList, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) state.surahList
        else state.surahList.filter { it.nameAr.contains(q) || it.number.toString() == q }
    }

    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        when {
            state.isLoadingSurahList -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text("جارٍ تحميل سور القرآن الكريم…", style = MaterialTheme.typography.bodyMedium)
                }
            }
            state.surahListError != null && state.surahList.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(state.surahListError, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = onRetry) { Text("إعادة المحاولة") }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("ابحث باسم السورة أو رقمها…") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .testTag("quran_search_input")
                        )
                    }

                    if (state.isLoadingSurah) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("جارٍ فتح السورة…", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    items(filtered, key = { it.number }) { surah ->
                        val isMem = surah.number.toString() in state.prefs.memorizedSurahNumbers
                        val isPlaying = state.audioState.currentSurahNumber == surah.number && state.audioState.isPlaying
                        Surface(
                            onClick = { onOpenSurah(surah.number) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isPlaying) noorColors.gold else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("surah_item_${surah.number}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${surah.number}",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = surah.nameAr,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = AmiriFontFamily,
                                                    fontSize = 20.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isMem) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = "محفوظة",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${surah.revelationTypeAr} • ${surah.ayahCount} آية",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onPlaySurah(surah) },
                                    modifier = Modifier.testTag("play_surah_${surah.number}")
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                                        contentDescription = "تشغيل التلاوة",
                                        tint = if (isPlaying) noorColors.gold else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SurahReaderView(
    surah: SurahDetail,
    reciter: ReciterInfo,
    fontScale: Float,
    isMemorized: Boolean,
    isThisPlaying: Boolean,
    onBack: () -> Unit,
    onOpenReciters: () -> Unit,
    onPlay: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onAdjustFont: (Float) -> Unit,
    onOpenTafsir: () -> Unit,
    onToggleMemorized: () -> Unit,
    modifier: Modifier = Modifier
) {
    val noorColors = LocalNoorColors.current
    Column(modifier = modifier.fillMaxSize()) {
        // Reader toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah.meta.nameAr,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = AmiriFontFamily,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Text(
                    text = "${surah.meta.revelationTypeAr} • ${surah.meta.ayahCount} آية",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { onAdjustFont(-0.1f) }) {
                Icon(Icons.Outlined.TextDecrease, contentDescription = "تصغير")
            }
            IconButton(onClick = { onAdjustFont(0.1f) }) {
                Icon(Icons.Outlined.TextIncrease, contentDescription = "تكبير")
            }
            IconButton(onClick = onToggleMemorized) {
                Icon(
                    imageVector = if (isMemorized) Icons.Rounded.BookmarkAdded else Icons.Outlined.BookmarkAdd,
                    contentDescription = "حفظت السورة",
                    tint = if (isMemorized) noorColors.gold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Actions strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = if (isThisPlaying) onTogglePlayPause else onPlay,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isThisPlaying) "إيقاف مؤقت" else "استمع (${reciter.nameAr.split(" ").first()})")
            }
            OutlinedButton(
                onClick = onOpenTafsir,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("التفسير")
            }
            OutlinedButton(
                onClick = onOpenReciters,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Outlined.Person, contentDescription = "القراء", modifier = Modifier.size(18.dp))
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (surah.meta.number != 9 && surah.meta.number != 1) {
                item {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = (24f * fontScale).sp,
                            color = noorColors.gold
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }
            }

            items(surah.ayahs, key = { it.numberInSurah }) { ayah ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${ayah.text} ﴿${ayah.numberInSurah}﴾",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = (23f * fontScale).sp,
                                lineHeight = (44f * fontScale).sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HifzRepetitionTab(
    state: NoorUiState,
    reciter: ReciterInfo,
    onOpenSurah: (Int) -> Unit,
    onPlayRepeat: (Int, String, Int) -> Unit,
    onOpenReciters: () -> Unit,
    onToggleMemorized: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val noorColors = LocalNoorColors.current
    var targetSurahNum by remember { mutableIntStateOf(state.selectedSurah?.meta?.number ?: state.prefs.lastReadSurah) }
    var repeatCount by remember { mutableIntStateOf(3) }
    var hideTextMode by remember { mutableStateOf(false) }
    var sessionRepeatsDone by remember { mutableIntStateOf(0) }

    LaunchedEffect(targetSurahNum) {
        if (state.selectedSurah?.meta?.number != targetSurahNum) {
            onOpenSurah(targetSurahNum)
        }
    }

    val quickSurahs = listOf(1 to "الفاتحة", 112 to "الإخلاص", 113 to "الفلق", 114 to "الناس", 67 to "الملك", 18 to "الكهف", 36 to "يس")
    val activeDetail = state.selectedSurah?.takeIf { it.meta.number == targetSurahNum }
    val isMem = targetSurahNum.toString() in state.prefs.memorizedSurahNumbers

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "التحفيظ بالتكرار الذكي",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "اختر سورة، حدّد عدد مرات التكرار الصوتي مع القارئ (${reciter.nameAr})، وفعّل وضع الإخفاء لمراجعة الحفظ ذاتياً.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 3, 5, 10, 0).forEach { r ->
                            FilterChip(
                                selected = repeatCount == r,
                                onClick = { repeatCount = r },
                                label = { Text(if (r == 0) "∞" else "${r}x") }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = {
                                val name = activeDetail?.meta?.nameAr ?: "سورة $targetSurahNum"
                                onPlayRepeat(targetSurahNum, name, repeatCount)
                                sessionRepeatsDone += 1
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ابدأ التكرار")
                        }
                        OutlinedButton(onClick = { hideTextMode = !hideTextMode }) {
                            Icon(
                                if (hideTextMode) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = "إخفاء النص",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        OutlinedButton(onClick = onOpenReciters) {
                            Icon(Icons.Rounded.Headphones, contentDescription = "القارئ", modifier = Modifier.size(18.dp))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("مرات الترديد بالجلسة: $sessionRepeatsDone", style = MaterialTheme.typography.labelMedium)
                        TextButton(onClick = { onToggleMemorized(targetSurahNum) }) {
                            Icon(
                                if (isMem) Icons.Rounded.CheckCircle else Icons.Outlined.BookmarkAdd,
                                contentDescription = null,
                                tint = noorColors.gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isMem) "محفوظة ✓" else "تحديد كمحفوظة (+50)")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickSurahs.take(4).forEach { (num, label) ->
                    FilterChip(
                        selected = targetSurahNum == num,
                        onClick = { targetSurahNum = num },
                        label = { Text(label) }
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickSurahs.drop(4).forEach { (num, label) ->
                    FilterChip(
                        selected = targetSurahNum == num,
                        onClick = { targetSurahNum = num },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (state.isLoadingSurah) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else if (activeDetail != null) {
            items(activeDetail.ayahs, key = { it.numberInSurah }) { ayah ->
                var revealed by remember(hideTextMode, ayah.numberInSurah) { mutableStateOf(!hideTextMode) }
                Surface(
                    onClick = { revealed = !revealed },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (revealed) "${ayah.text} ﴿${ayah.numberInSurah}﴾" else "الآية ﴿${ayah.numberInSurah}﴾ — اضغط لإظهار الآية لاختبار نفسك",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = if (revealed) AmiriFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                                fontSize = if (revealed) 22.sp else 14.sp,
                                lineHeight = if (revealed) 40.sp else 22.sp
                            ),
                            color = if (revealed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (revealed) 1f else 0.78f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TestHifzTab(
    state: NoorUiState,
    onOpenSurah: (Int) -> Unit,
    onAwardPoints: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val noorColors = LocalNoorColors.current
    var targetSurahNum by remember { mutableIntStateOf(1) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOpt by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }

    val availableChoices = listOf(1 to "الفاتحة", 112 to "الإخلاص", 113 to "الفلق", 114 to "الناس", 67 to "الملك")

    LaunchedEffect(targetSurahNum) {
        if (state.selectedSurah?.meta?.number != targetSurahNum) {
            onOpenSurah(targetSurahNum)
        }
        currentIndex = 0
        selectedOpt = -1
    }

    val ayahs = state.selectedSurah?.takeIf { it.meta.number == targetSurahNum }?.ayahs.orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = noorColors.goldContainer.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "اختبر حفظك",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                    color = noorColors.onGoldContainer
                )
                Text(
                    text = "تظهر لك آية، واختر الآية التي تليها مباشرةً من كتاب الله. النتيجة الحالية: $score",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            availableChoices.take(4).forEach { (num, label) ->
                FilterChip(
                    selected = targetSurahNum == num,
                    onClick = { targetSurahNum = num },
                    label = { Text(label) }
                )
            }
        }

        if (state.isLoadingSurah) {
            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (ayahs.size >= 3) {
            val promptIdx = currentIndex % (ayahs.size - 1)
            val promptAyah = ayahs[promptIdx]
            val correctAyah = ayahs[promptIdx + 1]
            val options = remember(promptIdx, targetSurahNum, ayahs.size) {
                val distractors = ayahs.filter { it.numberInSurah != correctAyah.numberInSurah && it.numberInSurah != promptAyah.numberInSurah }
                    .shuffled()
                    .take(3)
                (listOf(correctAyah) + distractors).shuffled()
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "ما الآية التي تلي هذه الآية؟ (رقم ${promptAyah.numberInSurah})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${promptAyah.text} ﴿${promptAyah.numberInSurah}﴾",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 23.sp,
                            lineHeight = 42.sp
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            options.forEachIndexed { idx, opt ->
                val isCorrect = opt.numberInSurah == correctAyah.numberInSurah
                val bg = when {
                    selectedOpt == -1 -> MaterialTheme.colorScheme.surface
                    isCorrect -> MaterialTheme.colorScheme.primaryContainer
                    selectedOpt == idx -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                }
                Surface(
                    onClick = {
                        if (selectedOpt == -1) {
                            selectedOpt = idx
                            if (isCorrect) {
                                score += 1
                                onAwardPoints(10L)
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = bg,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = opt.text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 36.sp
                        ),
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (selectedOpt != -1) {
                Button(
                    onClick = {
                        currentIndex += 1
                        selectedOpt = -1
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("الآية التالية")
                }
            }
        } else {
            Text(
                text = "اختر سورة متصلة بالإنترنت لبدء اختبار الحفظ.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReciterPickerSheet(
    selectedReciterId: String,
    onSelectReciter: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var q by remember { mutableStateOf("") }
    val filtered = remember(q) {
        val t = q.trim()
        if (t.isEmpty()) RecitersData.reciters
        else RecitersData.reciters.filter { it.nameAr.contains(t) || it.styleAr.contains(t) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "اختر القارئ (${RecitersData.reciters.size} قارئاً)",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AmiriFontFamily,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            OutlinedTextField(
                value = q,
                onValueChange = { q = it },
                placeholder = { Text("ابحث باسم القارئ…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.id }) { reciter ->
                    val selected = reciter.id == selectedReciterId
                    Surface(
                        onClick = { onSelectReciter(reciter.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(reciter.nameAr, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text(reciter.styleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuranAudioBar(
    audio: AudioPlayerState,
    reciter: ReciterInfo,
    onTogglePlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleSpeed: () -> Unit,
    onStop: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            if (audio.errorMessage != null) {
                Text(
                    text = audio.errorMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = audio.currentSurahName,
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = reciter.nameAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onCycleSpeed) {
                        Text("${audio.playbackSpeed}x", style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(onClick = onCycleRepeat) {
                        Text(
                            if (audio.repeatTarget == 0) "∞" else "${audio.currentRepeat}/${audio.repeatTarget}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    IconButton(onClick = onTogglePlayPause) {
                        if (audio.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = if (audio.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "تشغيل أو إيقاف"
                            )
                        }
                    }
                    IconButton(onClick = onStop) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق المشغل", modifier = Modifier.size(20.dp))
                    }
                }
            }

            if (audio.durationMs > 0) {
                Slider(
                    value = audio.positionMs.toFloat().coerceIn(0f, audio.durationMs.toFloat()),
                    onValueChange = { onSeek(it.toInt()) },
                    valueRange = 0f..audio.durationMs.toFloat(),
                    modifier = Modifier.height(22.dp)
                )
            }
        }
    }
}
