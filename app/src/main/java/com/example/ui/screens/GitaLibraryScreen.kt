package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.L10n
import com.example.data.BhagavadGitaRepository
import com.example.data.BookmarkedShloka
import com.example.data.GitaChapter
import com.example.data.GitaShloka
import com.example.data.ManagedContent
import com.example.ui.theme.GlassDevotionalCard
import com.example.ui.theme.SacredGoldBright

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GitaLibraryScreen(
    language: String,
    bookmarks: List<BookmarkedShloka>,
    adminAddedContent: List<ManagedContent>,
    onToggleBookmark: (GitaShloka, Boolean) -> Unit,
    onSpeakText: (String) -> Unit
) {
    var selectedChapter by remember { mutableStateOf<GitaChapter?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedVerseSlot by remember { mutableIntStateOf(0) }

    if (selectedChapter != null) {
        BackHandler {
            selectedChapter = null
            selectedVerseSlot = 0
        }
    }

    val bookmarkedKeys = remember(bookmarks) {
        bookmarks.map { "ch${it.chapterNumber}_v${it.verseNumber}" }.toSet()
    }

    // Merge verified bundled shlokas + any Admin-added verified shlokas from Firestore
    val extraAdminShlokas = remember(adminAddedContent) {
        adminAddedContent
            .filter { it.contentType == "gita_shloka" && it.chapter in 1L..18L && it.verse >= 1L }
            .map {
                GitaShloka(
                    chapter = it.chapter.toInt(),
                    verse = it.verse.toInt(),
                    sanskrit = it.titleHi,
                    hindiMeaning = it.bodyHi,
                    simpleExplanationHi = it.bodyHi,
                    simpleExplanationEn = it.bodyEn,
                    practicalApplicationHi = it.titleEn,
                    practicalApplicationEn = it.bodyEn
                )
            }
    }

    val allVerifiedShlokas = remember(extraAdminShlokas) {
        (BhagavadGitaRepository.verifiedShlokas + extraAdminShlokas)
            .distinctBy { it.key }
            .sortedWith(compareBy({ it.chapter }, { it.verse }))
    }

    val filteredSearchShlokas = remember(searchQuery, allVerifiedShlokas) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) emptyList()
        else allVerifiedShlokas.filter {
            it.sanskrit.lowercase().contains(q) ||
                it.hindiMeaning.lowercase().contains(q) ||
                it.simpleExplanationHi.lowercase().contains(q) ||
                it.simpleExplanationEn.lowercase().contains(q) ||
                "${it.chapter}.${it.verse}".contains(q)
        }
    }

    if (selectedChapter == null) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_gita_hero_1797594331273),
                            contentDescription = L10n.text(language, "श्रीमद्भगवद्गीता ज्ञान केंद्र", "Bhagavad Gita Knowledge Center"),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.86f)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = L10n.text(language, "श्रीमद्भगवद्गीता ज्ञान केंद्र", "Bhagavad Gita Knowledge Center"),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SacredGoldBright
                                )
                                Text(
                                    text = L10n.text(
                                        language,
                                        "18 अध्याय • 700 श्लोक संरचना • प्रामाणिक श्लोक एवं अर्थ",
                                        "18 Chapters • 700 Verse Index • Verified Verses & Meanings"
                                    ),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gita_search_input"),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    label = {
                        Text(
                            L10n.text(
                                language,
                                "श्लोक, अध्याय (जैसे 2.47) या विषय खोजें",
                                "Search shlokas, verse (e.g. 2.47), or topic"
                            )
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            if (searchQuery.isNotBlank()) {
                if (filteredSearchShlokas.isEmpty()) {
                    item {
                        GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = L10n.text(
                                    language,
                                    "कोई मेल खाने वाला प्रमाणित श्लोक नहीं मिला। किसी अध्याय को खोलकर देखें।",
                                    "No matching verified shloka found. Try another term or browse chapters below."
                                ),
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    items(filteredSearchShlokas, key = { it.key }) { shloka ->
                        ShlokaCard(
                            shloka = shloka,
                            language = language,
                            isBookmarked = shloka.key in bookmarkedKeys,
                            onBookmarkClick = { onToggleBookmark(shloka, shloka.key in bookmarkedKeys) },
                            onSpeakClick = {
                                onSpeakText(
                                    "${shloka.sanskrit}\n${shloka.hindiMeaning}\n" +
                                        L10n.text(language, shloka.simpleExplanationHi, shloka.simpleExplanationEn)
                                )
                            }
                        )
                    }
                }
            } else {
                items(BhagavadGitaRepository.chapters, key = { it.number }) { chapter ->
                    val verifiedCount = allVerifiedShlokas.count { it.chapter == chapter.number }
                    GlassDevotionalCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { selectedChapter = chapter }
                            .testTag("gita_chapter_${chapter.number}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SacredGoldBright.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, SacredGoldBright.copy(alpha = 0.5f)),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${chapter.number}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = SacredGoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == "en") "Chapter ${chapter.number}: ${chapter.englishName}"
                                    else "अध्याय ${chapter.number}: ${chapter.hindiName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = chapter.sanskritName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SacredGoldBright
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = L10n.text(language, chapter.summaryHi, chapter.summaryEn),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = L10n.text(
                                        language,
                                        "कुल ${chapter.verseCount} श्लोक • $verifiedCount प्रमाणित श्लोक उपलब्ध",
                                        "${chapter.verseCount} total verses • $verifiedCount verified shlokas loaded"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        val chapter = selectedChapter!!
        val chapterShlokas = allVerifiedShlokas.filter { it.chapter == chapter.number }
        val shlokaByVerse = chapterShlokas.associateBy { it.verse }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = {
                        selectedChapter = null
                        selectedVerseSlot = 0
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = L10n.text(language, "वापस", "Back")
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Column {
                        Text(
                            text = if (language == "en") "Chapter ${chapter.number}: ${chapter.englishName}"
                            else "अध्याय ${chapter.number}: ${chapter.hindiName}",
                            style = MaterialTheme.typography.titleLarge,
                            color = SacredGoldBright
                        )
                        Text(
                            text = L10n.text(language, chapter.summaryHi, chapter.summaryEn),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // All 1..verseCount index chips (representing every verse of the 700-verse Gita)
            item {
                GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = L10n.text(
                                language,
                                "अध्याय ${chapter.number} श्लोक अनुक्रमणिका (1 – ${chapter.verseCount})",
                                "Chapter ${chapter.number} Verse Index (1 – ${chapter.verseCount})"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (1..chapter.verseCount).forEach { vNum ->
                                val hasVerified = shlokaByVerse.containsKey(vNum)
                                AssistChip(
                                    onClick = { selectedVerseSlot = vNum },
                                    label = {
                                        Text(
                                            text = if (hasVerified) "★ $vNum" else "$vNum",
                                            color = if (selectedVerseSlot == vNum) SacredGoldBright else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (selectedVerseSlot > 0) {
                val selected = shlokaByVerse[selectedVerseSlot]
                item {
                    if (selected != null) {
                        ShlokaCard(
                            shloka = selected,
                            language = language,
                            isBookmarked = selected.key in bookmarkedKeys,
                            onBookmarkClick = { onToggleBookmark(selected, selected.key in bookmarkedKeys) },
                            onSpeakClick = {
                                onSpeakText(
                                    "${selected.sanskrit}\n${selected.hindiMeaning}\n" +
                                        L10n.text(language, selected.simpleExplanationHi, selected.simpleExplanationEn)
                                )
                            }
                        )
                    } else {
                        GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = SacredGoldBright
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = L10n.text(
                                        language,
                                        "श्लोक ${chapter.number}.$selectedVerseSlot: प्रामाणिक संस्कृत पाठ की शुद्धता बनाए रखने हेतु यह श्लोक अभी एडमिन द्वारा सत्यापित प्रविष्टि की प्रतीक्षा में है। नीचे ★ चिह्नित प्रमाणित श्लोक पढ़ें।",
                                        "Verse ${chapter.number}.$selectedVerseSlot: To preserve scriptural accuracy without fabricating Sanskrit, this verse slot awaits verified text import via Admin Content Manager. Read ★ verified shlokas below."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            items(chapterShlokas, key = { it.key }) { shloka ->
                ShlokaCard(
                    shloka = shloka,
                    language = language,
                    isBookmarked = shloka.key in bookmarkedKeys,
                    onBookmarkClick = { onToggleBookmark(shloka, shloka.key in bookmarkedKeys) },
                    onSpeakClick = {
                        onSpeakText(
                            "${shloka.sanskrit}\n${shloka.hindiMeaning}\n" +
                                L10n.text(language, shloka.simpleExplanationHi, shloka.simpleExplanationEn)
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun ShlokaCard(
    shloka: GitaShloka,
    language: String,
    isBookmarked: Boolean,
    onBookmarkClick: () -> Unit,
    onSpeakClick: () -> Unit
) {
    GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SacredGoldBright.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = L10n.text(
                            language,
                            "अध्याय ${shloka.chapter} • श्लोक ${shloka.verse}",
                            "Chapter ${shloka.chapter} • Verse ${shloka.verse}"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = SacredGoldBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Row {
                    IconButton(onClick = onSpeakClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = L10n.text(language, "श्लोक सुनें", "Listen to shloka")
                        )
                    }
                    IconButton(onClick = onBookmarkClick) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = L10n.text(language, "सहेजें", "Bookmark shloka"),
                            tint = if (isBookmarked) SacredGoldBright else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = shloka.sanskrit,
                style = MaterialTheme.typography.titleLarge,
                color = SacredGoldBright,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            Spacer(Modifier.height(10.dp))

            Text(
                text = L10n.text(language, "हिन्दी अर्थ:", "Hindi Meaning:"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = shloka.hindiMeaning,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(8.dp))
            Text(
                text = L10n.text(language, "सरल व्याख्या:", "Simple Explanation:"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = L10n.text(language, shloka.simpleExplanationHi, shloka.simpleExplanationEn),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))
            Text(
                text = L10n.text(language, "दैनिक जीवन में उपयोग:", "Daily Life Application:"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = L10n.text(language, shloka.practicalApplicationHi, shloka.practicalApplicationEn),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
