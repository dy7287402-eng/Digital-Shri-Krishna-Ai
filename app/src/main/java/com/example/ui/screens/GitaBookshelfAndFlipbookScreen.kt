package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.core.L10n
import com.example.data.BhagavadGitaRepository
import com.example.data.BookmarkedShloka
import com.example.data.GitaChapter
import com.example.data.GitaDatasetRecord
import com.example.data.GitaShloka
import com.example.data.ReadingProgress
import com.example.ui.theme.GlassDevotionalCard
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.SacredGoldBright
import com.example.ui.theme.SaffronPrimary
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private enum class ReadingMode(val labelHi: String, val labelEn: String) {
    BOTH("संस्कृत + हिन्दी", "Sanskrit + Hindi"),
    SANSKRIT("केवल संस्कृत", "Sanskrit"),
    HINDI("केवल हिन्दी", "Hindi"),
    ENGLISH("English", "English")
}

@Composable
fun GitaBookshelfAndFlipbookScreen(
    language: String,
    datasetRecords: List<GitaDatasetRecord>,
    bookmarks: List<BookmarkedShloka>,
    readingProgress: Map<Int, ReadingProgress>,
    onToggleBookmark: (GitaShloka, Boolean) -> Unit,
    onSaveReadingProgress: (chapterId: Int, lastShloka: Int, totalInChapter: Int) -> Unit,
    onSpeakText: (String) -> Unit
) {
    var selectedChapterNumber by remember { mutableStateOf<Int?>(null) }
    var initialShlokaNumber by remember { mutableIntStateOf(1) }

    val recordsByChapter = remember(datasetRecords) {
        datasetRecords
            .sortedWith(compareBy({ it.chapter_id }, { it.shloka_number }))
            .groupBy { it.chapter_id.toInt() }
    }

    val bookmarkedKeys = remember(bookmarks) {
        bookmarks.map { "ch${it.chapterNumber}_v${it.verseNumber}" }.toSet()
    }

    if (selectedChapterNumber == null) {
        GitaBookshelfView(
            language = language,
            datasetRecords = datasetRecords,
            recordsByChapter = recordsByChapter,
            bookmarkedKeys = bookmarkedKeys,
            readingProgress = readingProgress,
            onOpenChapter = { chapterNum, startVerse ->
                initialShlokaNumber = startVerse
                selectedChapterNumber = chapterNum
            },
            onToggleBookmark = onToggleBookmark,
            onSpeakText = onSpeakText
        )
    } else {
        val activeChapterNum = selectedChapterNumber!!
        val chapterMeta = remember(activeChapterNum) {
            BhagavadGitaRepository.chapters.firstOrNull { it.number == activeChapterNum }
                ?: BhagavadGitaRepository.chapters.first()
        }
        val chapterRecords = recordsByChapter[activeChapterNum].orEmpty()

        BackHandler {
            selectedChapterNumber = null
        }

        GitaFlipbookReaderView(
            language = language,
            chapterMeta = chapterMeta,
            records = chapterRecords,
            initialShlokaNumber = initialShlokaNumber,
            bookmarkedKeys = bookmarkedKeys,
            onBack = { selectedChapterNumber = null },
            onSelectChapter = { nextChapter ->
                initialShlokaNumber = readingProgress[nextChapter]?.last_shloka_number?.toInt() ?: 1
                selectedChapterNumber = nextChapter
            },
            onToggleBookmark = onToggleBookmark,
            onSaveReadingProgress = onSaveReadingProgress,
            onSpeakText = onSpeakText
        )
    }
}

@Composable
private fun GitaBookshelfView(
    language: String,
    datasetRecords: List<GitaDatasetRecord>,
    recordsByChapter: Map<Int, List<GitaDatasetRecord>>,
    bookmarkedKeys: Set<String>,
    readingProgress: Map<Int, ReadingProgress>,
    onOpenChapter: (Int, Int) -> Unit,
    onToggleBookmark: (GitaShloka, Boolean) -> Unit,
    onSpeakText: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showBookmarksOnly by remember { mutableStateOf(false) }

    val totalRead = remember(readingProgress) {
        readingProgress.values.sumOf { it.completed_shlokas.toInt() }.coerceAtMost(700)
    }
    val bhavarthCount = remember(datasetRecords) {
        datasetRecords.count { it.hindi_bhavarth.isNotBlank() }
    }

    val searchResults = remember(searchQuery, datasetRecords, showBookmarksOnly, bookmarkedKeys) {
        val q = searchQuery.trim().lowercase()
        val base = if (showBookmarksOnly) {
            datasetRecords.filter { "ch${it.chapter_id}_v${it.shloka_number}" in bookmarkedKeys }
        } else {
            datasetRecords
        }
        if (q.isBlank()) {
            if (showBookmarksOnly) base else emptyList()
        } else {
            base.filter { rec ->
                "${rec.chapter_id}.${rec.shloka_number}".contains(q) ||
                    rec.sanskrit_text.lowercase().contains(q) ||
                    rec.hindi_translation.lowercase().contains(q) ||
                    rec.hindi_bhavarth.lowercase().contains(q) ||
                    rec.english_translation.lowercase().contains(q) ||
                    rec.chapter_name.lowercase().contains(q)
            }.take(80)
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero banner
        item(span = { GridItemSpan(maxLineSpan) }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SacredGoldBright.copy(alpha = 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(164.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_gita_hero_1797594331273),
                        contentDescription = L10n.text(
                            language,
                            "श्रीमद्भगवद्गीता डिजिटल पुस्तक संग्रह",
                            "Digital Bhagavad Gita Bookshelf"
                        ),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.9f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = L10n.text(
                                language,
                                "श्रीमद्भगवद्गीता डिजिटल ग्रंथालय",
                                "Digital Bhagavad Gita Bookshelf"
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = SacredGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = L10n.text(
                                language,
                                "18 अध्याय • ${datasetRecords.size}/700 सत्यापित श्लोक • 3D फ्लिपबुक रीडर",
                                "18 Chapters • ${datasetRecords.size}/700 Verified Shlokas • 3D Flipbook"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (totalRead / 700f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = SacredGoldBright,
                            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = L10n.text(
                                language,
                                "पठन प्रगति: $totalRead / 700 श्लोक",
                                "Reading progress: $totalRead / 700 verses"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Search & Filter bar
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gita_search_input"),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = L10n.text(language, "खोज साफ़ करें", "Clear search")
                                )
                            }
                        }
                    },
                    label = {
                        Text(
                            L10n.text(
                                language,
                                "कोई भी श्लोक खोजें (जैसे 2.47, कर्म, अर्जुन)",
                                "Search any shloka (e.g. 2.47, karma, duty)"
                            )
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = !showBookmarksOnly,
                        onClick = { showBookmarksOnly = false },
                        label = { Text(L10n.text(language, "सभी 18 अध्याय", "All 18 Chapters")) },
                        modifier = Modifier.testTag("filter_all_chapters_chip")
                    )
                    FilterChip(
                        selected = showBookmarksOnly,
                        onClick = { showBookmarksOnly = true },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Bookmark,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                L10n.text(
                                    language,
                                    "सहेजे गए (${bookmarkedKeys.size})",
                                    "Saved (${bookmarkedKeys.size})"
                                )
                            )
                        },
                        modifier = Modifier.testTag("filter_saved_shlokas_chip")
                    )
                }
            }
        }

        // Source attribution & accuracy status card
        item(span = { GridItemSpan(maxLineSpan) }) {
            GlassDevotionalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                borderColor = SacredGoldBright.copy(alpha = 0.25f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = SacredGoldBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = L10n.text(
                                language,
                                "स्रोत: सार्वजनिक डोमेन संस्कृत पाठ • सरल हिन्दी एवं अंग्रेज़ी अनुवाद © 2026 Ankita Sharma (readgita.com)",
                                "Source: Public-domain Sanskrit • Plain Hindi & English translations © 2026 Ankita Sharma (readgita.com)"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = L10n.text(
                                language,
                                "भावार्थ स्थिति: $bhavarthCount / ${datasetRecords.size} प्रविष्ट • अपूर्ण भावार्थ स्वतः नहीं बनाए जाते।",
                                "Hindi bhavarth status: $bhavarthCount / ${datasetRecords.size} entered • Blank entries remain unfabricated."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (bhavarthCount == datasetRecords.size && datasetRecords.isNotEmpty()) {
                                PeacockTeal
                            } else {
                                SaffronPrimary
                            }
                        )
                    }
                }
            }
        }

        if (searchQuery.isNotBlank() || showBookmarksOnly) {
            if (searchResults.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (showBookmarksOnly && searchQuery.isBlank()) {
                                L10n.text(
                                    language,
                                    "अभी कोई श्लोक सहेजा नहीं गया है। किसी अध्याय को खोलें और बुकमार्क आइकन दबाएँ।",
                                    "No saved shlokas yet. Open any chapter to bookmark your favorites."
                                )
                            } else {
                                L10n.text(
                                    language,
                                    "कोई मेल खाने वाला श्लोक नहीं मिला।",
                                    "No matching shlokas found."
                                )
                            },
                            modifier = Modifier.padding(18.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(
                    items = searchResults,
                    key = { "sr_${it.docId}" },
                    span = { GridItemSpan(maxLineSpan) }
                ) { rec ->
                    val shloka = rec.toGitaShloka()
                    val isBookmarked = shloka.key in bookmarkedKeys
                    SearchResultShlokaCard(
                        record = rec,
                        language = language,
                        isBookmarked = isBookmarked,
                        onOpenInFlipbook = {
                            onOpenChapter(rec.chapter_id.toInt(), rec.shloka_number.toInt())
                        },
                        onBookmark = { onToggleBookmark(shloka, isBookmarked) },
                        onSpeak = {
                            onSpeakText(
                                buildString {
                                    append(rec.sanskrit_text)
                                    if (rec.hindi_translation.isNotBlank()) {
                                        append("\n")
                                        append(rec.hindi_translation)
                                    }
                                    if (language == "en" && rec.english_translation.isNotBlank()) {
                                        append("\n")
                                        append(rec.english_translation)
                                    }
                                }
                            )
                        }
                    )
                }
            }
        } else {
            items(
                items = BhagavadGitaRepository.chapters,
                key = { "shelf_ch_${it.number}" }
            ) { chapter ->
                val verses = recordsByChapter[chapter.number].orEmpty()
                val progress = readingProgress[chapter.number]
                val expectedCount = chapter.verseCount
                val loadedCount = verses.size
                val completed = progress?.completed_shlokas?.toInt() ?: 0
                val resumeVerse = (progress?.last_shloka_number?.toInt() ?: 1).coerceIn(1, loadedCount.coerceAtLeast(1))

                ChapterBookCard(
                    chapter = chapter,
                    language = language,
                    loadedCount = loadedCount,
                    expectedCount = expectedCount,
                    completedCount = completed,
                    onClick = { onOpenChapter(chapter.number, resumeVerse) }
                )
            }
        }
    }
}

@Composable
private fun ChapterBookCard(
    chapter: GitaChapter,
    language: String,
    loadedCount: Int,
    expectedCount: Int,
    completedCount: Int,
    onClick: () -> Unit
) {
    val accentColor = when (chapter.number % 3) {
        1 -> SacredGoldBright
        2 -> PeacockTeal
        else -> SaffronPrimary
    }
    val progressFraction = (completedCount.toFloat() / expectedCount.coerceAtLeast(1)).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.78f)
            .clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 18.dp, bottomEnd = 18.dp))
            .clickable(onClick = onClick)
            .testTag("bookshelf_chapter_${chapter.number}"),
        shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 18.dp, bottomEnd = 18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Book spine edge
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.85f),
                                accentColor.copy(alpha = 0.25f)
                            )
                        )
                    )
            )

            // Front cover
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accentColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = if (language == "en") "CH ${chapter.number}" else "अध्याय ${chapter.number}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = accentColor.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (language == "en") chapter.englishName else chapter.hindiName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = chapter.sanskritName,
                        style = MaterialTheme.typography.labelSmall,
                        color = SacredGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = L10n.text(
                            language,
                            "$loadedCount/$expectedCount श्लोक",
                            "$loadedCount/$expectedCount verses"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = accentColor,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                    )
                    if (completedCount > 0) {
                        Text(
                            text = L10n.text(
                                language,
                                "${(progressFraction * 100).toInt()}% पढ़ा गया",
                                "${(progressFraction * 100).toInt()}% read"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultShlokaCard(
    record: GitaDatasetRecord,
    language: String,
    isBookmarked: Boolean,
    onOpenInFlipbook: () -> Unit,
    onBookmark: () -> Unit,
    onSpeak: () -> Unit
) {
    GlassDevotionalCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenInFlipbook)
            .testTag("search_result_${record.docId}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SacredGoldBright.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "${record.chapter_id}.${record.shloka_number} • ${record.chapter_name}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SacredGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onSpeak) {
                        Icon(
                            Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = L10n.text(language, "सुनें", "Listen")
                        )
                    }
                    IconButton(onClick = onBookmark) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = L10n.text(language, "बुकमार्क", "Bookmark"),
                            tint = if (isBookmarked) SacredGoldBright else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Text(
                text = record.sanskrit_text,
                style = MaterialTheme.typography.bodyLarge,
                color = SacredGoldBright,
                fontWeight = FontWeight.Medium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (language == "en" && record.english_translation.isNotBlank()) {
                    record.english_translation
                } else {
                    record.hindi_translation
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = L10n.text(language, "3D फ्लिपबुक में खोलें →", "Open in 3D Flipbook →"),
                style = MaterialTheme.typography.labelSmall,
                color = PeacockTeal,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GitaFlipbookReaderView(
    language: String,
    chapterMeta: GitaChapter,
    records: List<GitaDatasetRecord>,
    initialShlokaNumber: Int,
    bookmarkedKeys: Set<String>,
    onBack: () -> Unit,
    onSelectChapter: (Int) -> Unit,
    onToggleBookmark: (GitaShloka, Boolean) -> Unit,
    onSaveReadingProgress: (chapterId: Int, lastShloka: Int, totalInChapter: Int) -> Unit,
    onSpeakText: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var readingMode by remember { mutableStateOf(ReadingMode.BOTH) }
    var showChapterMenu by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }

    val startPage = remember(records, initialShlokaNumber) {
        val idx = records.indexOfFirst { it.shloka_number.toInt() == initialShlokaNumber }
        if (idx >= 0) idx else 0
    }

    val pagerState = rememberPagerState(
        initialPage = startPage.coerceIn(0, (records.size - 1).coerceAtLeast(0)),
        pageCount = { records.size.coerceAtLeast(1) }
    )

    // Jump to initial verse when switching chapters
    LaunchedEffect(chapterMeta.number, records.size, initialShlokaNumber) {
        if (records.isNotEmpty()) {
            val target = records.indexOfFirst { it.shloka_number.toInt() == initialShlokaNumber }
                .takeIf { it >= 0 } ?: 0
            if (pagerState.currentPage != target) {
                pagerState.scrollToPage(target)
            }
        }
    }

    // Persist reading progress whenever page settles
    LaunchedEffect(pagerState.settledPage, chapterMeta.number, records.size) {
        val rec = records.getOrNull(pagerState.settledPage)
        if (rec != null) {
            onSaveReadingProgress(
                chapterMeta.number,
                rec.shloka_number.toInt(),
                chapterMeta.verseCount
            )
        }
    }

    val currentRecord = records.getOrNull(pagerState.currentPage)
    val currentShloka = currentRecord?.toGitaShloka()
    val isCurrentBookmarked = currentShloka?.key in bookmarkedKeys

    Column(modifier = Modifier.fillMaxSize()) {
        // Top reader bar
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("flipbook_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = L10n.text(language, "पुस्तकालय पर वापस जाएँ", "Back to bookshelf")
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showChapterMenu = true }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .testTag("flipbook_chapter_selector")
                        ) {
                            Text(
                                text = if (language == "en") {
                                    "Ch ${chapterMeta.number}: ${chapterMeta.englishName} ▾"
                                } else {
                                    "अध्याय ${chapterMeta.number}: ${chapterMeta.hindiName} ▾"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = SacredGoldBright,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (currentRecord != null) {
                                    L10n.text(
                                        language,
                                        "पृष्ठ ${pagerState.currentPage + 1} / ${records.size} • श्लोक ${currentRecord.chapter_id}.${currentRecord.shloka_number}",
                                        "Page ${pagerState.currentPage + 1} / ${records.size} • Verse ${currentRecord.chapter_id}.${currentRecord.shloka_number}"
                                    )
                                } else {
                                    L10n.text(language, "लोड हो रहा है…", "Loading…")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        DropdownMenu(
                            expanded = showChapterMenu,
                            onDismissRequest = { showChapterMenu = false }
                        ) {
                            BhagavadGitaRepository.chapters.forEach { ch ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (language == "en") {
                                                "${ch.number}. ${ch.englishName} (${ch.verseCount})"
                                            } else {
                                                "${ch.number}. ${ch.hindiName} (${ch.verseCount})"
                                            }
                                        )
                                    },
                                    onClick = {
                                        showChapterMenu = false
                                        onSelectChapter(ch.number)
                                    }
                                )
                            }
                        }
                    }

                    if (currentRecord != null && currentShloka != null) {
                        IconButton(
                            onClick = {
                                val textToSpeak = when (readingMode) {
                                    ReadingMode.SANSKRIT -> currentRecord.sanskrit_text
                                    ReadingMode.HINDI -> listOf(
                                        currentRecord.hindi_translation,
                                        currentRecord.hindi_bhavarth
                                    ).filter { it.isNotBlank() }.joinToString("\n")
                                    ReadingMode.ENGLISH -> currentRecord.english_translation
                                        .ifBlank { currentRecord.hindi_translation }
                                    ReadingMode.BOTH -> listOf(
                                        currentRecord.sanskrit_text,
                                        currentRecord.hindi_translation,
                                        currentRecord.hindi_bhavarth
                                    ).filter { it.isNotBlank() }.joinToString("\n")
                                }
                                onSpeakText(textToSpeak)
                            },
                            modifier = Modifier.testTag("flipbook_speak_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = L10n.text(language, "श्लोक सुनें", "Listen to shloka")
                            )
                        }
                        IconButton(
                            onClick = { onToggleBookmark(currentShloka, isCurrentBookmarked) },
                            modifier = Modifier.testTag("flipbook_bookmark_button")
                        ) {
                            Icon(
                                if (isCurrentBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = L10n.text(language, "बुकमार्क करें", "Bookmark verse"),
                                tint = if (isCurrentBookmarked) SacredGoldBright else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Reading mode pills
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ReadingMode.entries) { mode ->
                        FilterChip(
                            selected = readingMode == mode,
                            onClick = { readingMode = mode },
                            label = {
                                Text(
                                    text = if (language == "en") mode.labelEn else mode.labelHi,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            modifier = Modifier.testTag("reading_mode_${mode.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // 3D Page-Turning Flipbook Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (records.isEmpty()) {
                GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = L10n.text(
                            language,
                            "इस अध्याय के श्लोक लोड हो रहे हैं…",
                            "Loading shlokas for this chapter…"
                        ),
                        modifier = Modifier.padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("flipbook_pager"),
                    pageSpacing = 12.dp
                ) { pageIndex ->
                    val record = records[pageIndex]
                    val pageOffset = (
                        (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                    )
                    val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                cameraDistance = 14f * density
                                transformOrigin = if (pageOffset >= 0f) {
                                    TransformOrigin(0f, 0.5f)
                                } else {
                                    TransformOrigin(1f, 0.5f)
                                }
                                rotationY = (pageOffset * -62f).coerceIn(-75f, 75f)
                                val scale = lerp(1f, 0.88f, absOffset)
                                scaleX = scale
                                scaleY = scale
                                alpha = lerp(1f, 0.42f, absOffset)
                            }
                    ) {
                        FlipbookPageCard(
                            record = record,
                            chapterMeta = chapterMeta,
                            readingMode = readingMode,
                            language = language,
                            pageIndex = pageIndex,
                            totalPages = records.size,
                            turnIntensity = absOffset
                        )
                    }
                }
            }
        }

        // Bottom Prev / Jump / Next bar
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            tonalElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        if (pagerState.currentPage > 0) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        } else if (chapterMeta.number > 1) {
                            onSelectChapter(chapterMeta.number - 1)
                        }
                    },
                    enabled = pagerState.currentPage > 0 || chapterMeta.number > 1,
                    modifier = Modifier.testTag("flipbook_prev_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(L10n.text(language, "पिछला", "Prev"))
                }

                TextButton(
                    onClick = { showJumpDialog = true },
                    modifier = Modifier.testTag("flipbook_jump_button")
                ) {
                    Text(
                        text = if (currentRecord != null) {
                            "${currentRecord.chapter_id}.${currentRecord.shloka_number} / ${chapterMeta.verseCount}"
                        } else "—",
                        style = MaterialTheme.typography.titleSmall,
                        color = SacredGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = {
                        if (pagerState.currentPage < records.lastIndex) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else if (chapterMeta.number < 18) {
                            onSelectChapter(chapterMeta.number + 1)
                        }
                    },
                    enabled = pagerState.currentPage < records.lastIndex || chapterMeta.number < 18,
                    modifier = Modifier.testTag("flipbook_next_button")
                ) {
                    Text(L10n.text(language, "अगला", "Next"))
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    if (showJumpDialog) {
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = {
                Text(
                    L10n.text(
                        language,
                        "अध्याय ${chapterMeta.number} — श्लोक चुनें",
                        "Chapter ${chapterMeta.number} — Jump to Verse"
                    )
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        records.forEachIndexed { idx, rec ->
                            val isCurrent = idx == pagerState.currentPage
                            FilterChip(
                                selected = isCurrent,
                                onClick = {
                                    showJumpDialog = false
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                },
                                label = { Text("${rec.shloka_number}") }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text(L10n.text(language, "बंद करें", "Close"))
                }
            }
        )
    }
}

@Composable
private fun FlipbookPageCard(
    record: GitaDatasetRecord,
    chapterMeta: GitaChapter,
    readingMode: ReadingMode,
    language: String,
    pageIndex: Int,
    totalPages: Int,
    turnIntensity: Float
) {
    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 22.dp, bottomEnd = 22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, SacredGoldBright.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Book spine crease shadow on the left
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .fillMaxHeight()
                    .align(Alignment.CenterStart)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Subtle dynamic page-turn curl shade on right edge
            if (turnIntensity > 0.02f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.35f * turnIntensity)
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 18.dp, top = 18.dp, bottom = 14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header ribbon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = chapterMeta.sanskritName,
                        style = MaterialTheme.typography.labelLarge,
                        color = SacredGoldBright
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SacredGoldBright.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${record.chapter_id}.${record.shloka_number}",
                            style = MaterialTheme.typography.titleSmall,
                            color = SacredGoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                HorizontalDivider(color = SacredGoldBright.copy(alpha = 0.3f))

                // Sanskrit text
                if (readingMode == ReadingMode.BOTH || readingMode == ReadingMode.SANSKRIT) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = L10n.text(language, "मूल संस्कृत श्लोक", "Original Sanskrit"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = record.sanskrit_text.ifBlank {
                                L10n.text(language, "पाठ उपलब्ध नहीं", "Text unavailable")
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = SacredGoldBright,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Hindi translation
                if (readingMode == ReadingMode.BOTH || readingMode == ReadingMode.HINDI) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = L10n.text(language, "सरल हिन्दी अनुवाद", "Hindi Translation"),
                            style = MaterialTheme.typography.labelLarge,
                            color = PeacockTeal,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = record.hindi_translation.ifBlank {
                                L10n.text(language, "हिन्दी अनुवाद लंबित है", "Hindi translation pending")
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    // Simple Hindi Bhavarth — honestly marked when blank
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.dp,
                            if (record.hindi_bhavarth.isNotBlank()) PeacockTeal.copy(alpha = 0.4f)
                            else SaffronPrimary.copy(alpha = 0.35f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = L10n.text(language, "सरल हिन्दी भावार्थ", "Simple Hindi Bhavarth"),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (record.hindi_bhavarth.isNotBlank()) PeacockTeal else SaffronPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = record.hindi_bhavarth.ifBlank {
                                    L10n.text(
                                        language,
                                        "इस श्लोक का विस्तृत भावार्थ अभी एडमिन द्वारा जोड़ा जाना शेष है (अनुमानित पाठ नहीं दिखाया गया)।",
                                        "Detailed Hindi bhavarth is pending admin entry (kept blank to avoid fabricated commentary)."
                                    )
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontStyle = if (record.hindi_bhavarth.isBlank()) FontStyle.Italic else FontStyle.Normal
                            )
                        }
                    }
                }

                // English translation
                if (readingMode == ReadingMode.ENGLISH || (readingMode == ReadingMode.BOTH && language == "en")) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = L10n.text(language, "अंग्रेज़ी अनुवाद", "English Translation"),
                            style = MaterialTheme.typography.labelLarge,
                            color = SacredGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = record.english_translation.ifBlank {
                                L10n.text(language, "अंग्रेज़ी अनुवाद उपलब्ध नहीं", "English translation unavailable")
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                // Chapter summary on first verse page
                if (pageIndex == 0 && record.chapter_summary.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = L10n.text(language, "अध्याय सारांश", "Chapter Summary"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SacredGoldBright
                            )
                            Text(
                                text = record.chapter_summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f, fill = false))

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = record.source_reference.ifBlank { "Bhagavad Gita ${record.chapter_id}.${record.shloka_number}" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${pageIndex + 1} / $totalPages",
                        style = MaterialTheme.typography.labelSmall,
                        color = SacredGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
