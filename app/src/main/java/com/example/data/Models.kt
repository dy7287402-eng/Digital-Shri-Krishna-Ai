package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val preferredLanguage: String = "hi",
    val themeMode: String = "night",
    val dailyGoalMinutes: Long = 15L,
    val notificationsEnabled: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to userId,
            "displayName" to displayName.take(80).ifBlank { "Devotee" },
            "email" to email.take(120),
            "photoUrl" to photoUrl?.take(500),
            "preferredLanguage" to if (preferredLanguage == "en") "en" else "hi",
            "themeMode" to if (themeMode in listOf("day", "night", "system")) themeMode else "night",
            "dailyGoalMinutes" to dailyGoalMinutes.coerceIn(1L, 180L),
            "notificationsEnabled" to notificationsEnabled,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class BookmarkedShloka(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chapterNumber: Long = 1L,
    val verseNumber: Long = 1L,
    val sanskrit: String = "",
    val hindiMeaning: String = "",
    val note: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "chapterNumber" to chapterNumber.coerceIn(1L, 18L),
        "verseNumber" to verseNumber.coerceIn(1L, 78L),
        "sanskrit" to sanskrit.take(1500),
        "hindiMeaning" to hindiMeaning.take(2000),
        "note" to note.take(1000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ConversationTurn(
    @DocumentId val id: String = "",
    val userId: String = "",
    val topicKey: String = "general",
    val mode: String = "text",
    val userMessage: String = "",
    val krishnaReply: String = "",
    val citedShloka: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "topicKey" to topicKey.take(80).ifBlank { "general" },
        "mode" to if (mode in listOf("text", "voice", "live")) mode else "text",
        "userMessage" to userMessage.take(2000),
        "krishnaReply" to krishnaReply.take(6000),
        "citedShloka" to citedShloka.take(200),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class JournalEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val reflection: String = "",
    val mood: String = "peaceful",
    val promptType: String = "journal",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "title" to title.take(120).ifBlank { "Reflection" },
        "reflection" to reflection.take(3000),
        "mood" to mood.take(40).ifBlank { "peaceful" },
        "promptType" to if (promptType in listOf("morning", "night", "lesson", "journal")) promptType else "journal",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ManagedContent(
    @DocumentId val id: String = "",
    val contentType: String = "daily_message",
    val titleHi: String = "",
    val titleEn: String = "",
    val bodyHi: String = "",
    val bodyEn: String = "",
    val chapter: Long = 0L,
    val verse: Long = 0L,
    val active: Boolean = true,
    val updatedBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "contentType" to if (contentType in listOf("daily_message", "gita_shloka", "ai_settings", "announcement")) contentType else "daily_message",
        "titleHi" to titleHi.take(200).ifBlank { "संदेश" },
        "titleEn" to titleEn.take(200).ifBlank { "Message" },
        "bodyHi" to bodyHi.take(4000).ifBlank { "—" },
        "bodyEn" to bodyEn.take(4000).ifBlank { "—" },
        "chapter" to chapter.coerceIn(0L, 18L),
        "verse" to verse.coerceIn(0L, 78L),
        "active" to active,
        "updatedBy" to updatedBy,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class UserReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "feedback",
    val message: String = "",
    val status: String = "open",
    val adminNote: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "category" to if (category in listOf("feedback", "content_accuracy", "safety", "bug")) category else "feedback",
        "message" to message.take(2000),
        "status" to "open",
        "adminNote" to "",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

data class GitaChapter(
    val number: Int,
    val sanskritName: String,
    val hindiName: String,
    val englishName: String,
    val verseCount: Int,
    val summaryHi: String,
    val summaryEn: String
)

data class GitaShloka(
    val chapter: Int,
    val verse: Int,
    val sanskrit: String,
    val hindiMeaning: String,
    val simpleExplanationHi: String,
    val simpleExplanationEn: String,
    val practicalApplicationHi: String,
    val practicalApplicationEn: String
) {
    val key: String get() = "ch${chapter}_v${verse}"
}

data class GuidanceTopic(
    val key: String,
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String,
    val recommendedShloka: String,
    val seedPromptHi: String,
    val seedPromptEn: String
)

@Keep
@IgnoreExtraProperties
data class GitaDatasetRecord(
    @DocumentId val id: String = "",
    val chapter_id: Long = 1L,
    val chapter_name: String = "",
    val shloka_number: Long = 1L,
    val sanskrit_text: String = "",
    val hindi_translation: String = "",
    val hindi_bhavarth: String = "",
    val english_translation: String = "",
    val chapter_summary: String = "",
    val source_reference: String = "",
    val active: Boolean = true,
    val updatedBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val docId: String
        get() = "ch%02d_v%03d".format(java.util.Locale.US, chapter_id, shloka_number)

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "chapter_id" to chapter_id.coerceIn(1L, 18L),
        "chapter_name" to chapter_name.take(200),
        "shloka_number" to shloka_number.coerceIn(1L, 78L),
        "sanskrit_text" to sanskrit_text.take(2500),
        "hindi_translation" to hindi_translation.take(3500),
        "hindi_bhavarth" to hindi_bhavarth.take(5000),
        "english_translation" to english_translation.take(3500),
        "chapter_summary" to chapter_summary.take(2500),
        "source_reference" to source_reference.take(500),
        "active" to active,
        "updatedBy" to uid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(uid: String): Map<String, Any> = mapOf(
        "chapter_id" to chapter_id.coerceIn(1L, 18L),
        "chapter_name" to chapter_name.take(200),
        "shloka_number" to shloka_number.coerceIn(1L, 78L),
        "sanskrit_text" to sanskrit_text.take(2500),
        "hindi_translation" to hindi_translation.take(3500),
        "hindi_bhavarth" to hindi_bhavarth.take(5000),
        "english_translation" to english_translation.take(3500),
        "chapter_summary" to chapter_summary.take(2500),
        "source_reference" to source_reference.take(500),
        "active" to active,
        "updatedBy" to uid,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toGitaShloka(): GitaShloka = GitaShloka(
        chapter = chapter_id.toInt(),
        verse = shloka_number.toInt(),
        sanskrit = sanskrit_text,
        hindiMeaning = hindi_translation,
        simpleExplanationHi = hindi_bhavarth,
        simpleExplanationEn = english_translation,
        practicalApplicationHi = "",
        practicalApplicationEn = ""
    )
}

@Keep
@IgnoreExtraProperties
data class ReadingProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chapter_id: Long = 1L,
    val last_shloka_number: Long = 1L,
    val completed_shlokas: Long = 0L,
    val percent_complete: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "chapter_id" to chapter_id.coerceIn(1L, 18L),
        "last_shloka_number" to last_shloka_number.coerceIn(1L, 78L),
        "completed_shlokas" to completed_shlokas.coerceIn(0L, 78L),
        "percent_complete" to percent_complete.coerceIn(0L, 100L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "last_shloka_number" to last_shloka_number.coerceIn(1L, 78L),
        "completed_shlokas" to completed_shlokas.coerceIn(0L, 78L),
        "percent_complete" to percent_complete.coerceIn(0L, 100L),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class DatasetBackupMeta(
    @DocumentId val id: String = "",
    val label: String = "",
    val record_count: Long = 0L,
    val chapters_complete: Long = 0L,
    val bhavarth_count: Long = 0L,
    val createdBy: String = "",
    val checksum: String = "",
    val notes: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "label" to label.take(200).ifBlank { "Gita Dataset Snapshot" },
        "record_count" to record_count.coerceAtLeast(0L),
        "chapters_complete" to chapters_complete.coerceIn(0L, 18L),
        "bhavarth_count" to bhavarth_count.coerceAtLeast(0L),
        "createdBy" to uid,
        "checksum" to checksum.take(128),
        "notes" to notes.take(1000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

data class DatasetValidationReport(
    val totalRecords: Int = 0,
    val expectedTotal: Int = 700,
    val completeChapters: Int = 0,
    val chapterCounts: Map<Int, Int> = emptyMap(),
    val missingChapters: List<Int> = emptyList(),
    val duplicateKeys: List<String> = emptyList(),
    val missingSanskritCount: Int = 0,
    val missingHindiCount: Int = 0,
    val missingSourceCount: Int = 0,
    val bhavarthFilledCount: Int = 0,
    val bhavarthPendingCount: Int = 0,
    val englishFilledCount: Int = 0
)

enum class QaLanguage(
    val code: String,
    val nativeLabel: String,
    val englishLabel: String,
    val speechLocaleTag: String
) {
    HINDI("hi", "हिन्दी", "Hindi", "hi-IN"),
    SANSKRIT("sa", "संस्कृतम्", "Sanskrit", "hi-IN"),
    ENGLISH("en", "English", "English", "en-IN");

    companion object {
        fun fromCode(code: String): QaLanguage =
            entries.firstOrNull { it.code == code } ?: HINDI
    }
}

data class LiveQaPayload(
    val isClarifyingQuestion: Boolean = false,
    val clarifyingQuestion: String = "",
    val isOutsideGita: Boolean = false,
    val scopeNote: String = "",
    val chapter: Int = 0,
    val verse: Int = 0,
    val topicTag: String = "general",
    val primaryLanguageReply: String = "",
    val hindiMeaning: String = "",
    val englishExplanation: String = "",
    val realLifeExample: String = "",
    val dailyApplication: String = "",
    val conclusion: String = ""
)

data class LiveQaAnswer(
    val payload: LiveQaPayload,
    val verifiedShloka: GitaDatasetRecord?,
    val language: QaLanguage,
    val showDistressBanner: Boolean = false
) {
    val citationLabel: String
        get() = if (verifiedShloka != null) {
            "BG ${verifiedShloka.chapter_id}.${verifiedShloka.shloka_number}"
        } else {
            ""
        }

    fun toReadableText(): String = buildString {
        if (payload.isClarifyingQuestion && payload.clarifyingQuestion.isNotBlank()) {
            append(payload.clarifyingQuestion.trim())
            return@buildString
        }
        if (payload.primaryLanguageReply.isNotBlank()) {
            append(payload.primaryLanguageReply.trim())
        }
        if (verifiedShloka != null) {
            append("\n\n[Bhagavad Gita ${verifiedShloka.chapter_id}.${verifiedShloka.shloka_number}]\n")
            append(verifiedShloka.sanskrit_text.trim())
        }
        if (payload.isOutsideGita && payload.scopeNote.isNotBlank()) {
            append("\n\nScope Note: ${payload.scopeNote.trim()}")
        }
        if (payload.hindiMeaning.isNotBlank()) {
            append("\n\nसरल हिन्दी अर्थ:\n${payload.hindiMeaning.trim()}")
        }
        if (payload.englishExplanation.isNotBlank()) {
            append("\n\nEnglish Explanation:\n${payload.englishExplanation.trim()}")
        }
        if (payload.realLifeExample.isNotBlank()) {
            append("\n\nPractical Example:\n${payload.realLifeExample.trim()}")
        }
        if (payload.dailyApplication.isNotBlank()) {
            append("\n\nEveryday Application:\n${payload.dailyApplication.trim()}")
        }
        if (payload.conclusion.isNotBlank()) {
            append("\n\nConclusion:\n${payload.conclusion.trim()}")
        }
    }.trim()

    fun toSpeechText(): String {
        if (payload.isClarifyingQuestion && payload.clarifyingQuestion.isNotBlank()) {
            return payload.clarifyingQuestion.trim()
        }
        return when (language) {
            QaLanguage.ENGLISH -> buildString {
                if (payload.primaryLanguageReply.isNotBlank()) append(payload.primaryLanguageReply).append(". ")
                if (payload.englishExplanation.isNotBlank() && payload.englishExplanation != payload.primaryLanguageReply) {
                    append(payload.englishExplanation).append(". ")
                }
                if (payload.realLifeExample.isNotBlank()) append("Example: ").append(payload.realLifeExample).append(". ")
                if (payload.dailyApplication.isNotBlank()) append(payload.dailyApplication).append(". ")
                if (payload.conclusion.isNotBlank()) append(payload.conclusion)
            }.trim()
            QaLanguage.SANSKRIT -> buildString {
                if (verifiedShloka != null) {
                    append("भगवद्गीता अध्यायः ${verifiedShloka.chapter_id}, श्लोकः ${verifiedShloka.shloka_number}। ")
                    append(verifiedShloka.sanskrit_text).append("। ")
                }
                if (payload.primaryLanguageReply.isNotBlank()) append(payload.primaryLanguageReply).append("। ")
                if (payload.hindiMeaning.isNotBlank()) append(payload.hindiMeaning).append("। ")
                if (payload.conclusion.isNotBlank()) append(payload.conclusion)
            }.trim()
            QaLanguage.HINDI -> buildString {
                if (payload.primaryLanguageReply.isNotBlank()) append(payload.primaryLanguageReply).append("। ")
                if (payload.hindiMeaning.isNotBlank() && payload.hindiMeaning != payload.primaryLanguageReply) {
                    append(payload.hindiMeaning).append("। ")
                }
                if (payload.realLifeExample.isNotBlank()) append("उदाहरण: ").append(payload.realLifeExample).append("। ")
                if (payload.dailyApplication.isNotBlank()) append(payload.dailyApplication).append("। ")
                if (payload.conclusion.isNotBlank()) append(payload.conclusion)
            }.trim()
        }
    }
}

data class LiveQaMessage(
    val id: String,
    val isUser: Boolean,
    val userText: String = "",
    val answer: LiveQaAnswer? = null,
    val topicTag: String = "general",
    val mode: String = "text",
    val language: QaLanguage = QaLanguage.HINDI,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class QaStarterQuestion(
    val key: String,
    val labelHi: String,
    val labelEn: String,
    val labelSa: String,
    val promptHi: String,
    val promptEn: String,
    val promptSa: String
) {
    fun label(lang: QaLanguage): String = when (lang) {
        QaLanguage.HINDI -> labelHi
        QaLanguage.SANSKRIT -> labelSa
        QaLanguage.ENGLISH -> labelEn
    }

    fun prompt(lang: QaLanguage): String = when (lang) {
        QaLanguage.HINDI -> promptHi
        QaLanguage.SANSKRIT -> promptSa
        QaLanguage.ENGLISH -> promptEn
    }
}

object LiveQaDefaults {
    val starterQuestions: List<QaStarterQuestion> = listOf(
        QaStarterQuestion(
            key = "life_purpose",
            labelHi = "जीवन का उद्देश्य",
            labelEn = "Life & Purpose",
            labelSa = "जीवनोद्देश्यम्",
            promptHi = "मानव जीवन का सच्चा उद्देश्य क्या है और मुझे अपनी दिशा कैसे समझनी चाहिए?",
            promptEn = "What is the true purpose of human life, and how can I discover my direction?",
            promptSa = "मानवजीवनस्य वास्तविकम् उद्देश्यं किम् अस्ति?"
        ),
        QaStarterQuestion(
            key = "karma_dharma",
            labelHi = "कर्म और धर्म",
            labelEn = "Karma & Dharma",
            labelSa = "कर्म धर्मश्च",
            promptHi = "कर्म और धर्म का सही अर्थ क्या है, और फल की चिंता किए बिना काम कैसे करें?",
            promptEn = "What do Karma and Dharma really mean, and how do I act without worrying about results?",
            promptSa = "कर्म धर्मश्च कः? फलापेक्षां विना कर्म कथं करणीयम्?"
        ),
        QaStarterQuestion(
            key = "happiness_relations",
            labelHi = "सुख, दुख व रिश्ते",
            labelEn = "Relationships",
            labelSa = "सुखदुःखम्",
            promptHi = "सुख-दुख के उतार-चढ़ाव में शांत रहकर रिश्तों को प्रेम और सम्मान से कैसे निभाएँ?",
            promptEn = "How do I stay balanced in happiness and sadness while nurturing healthy relationships?",
            promptSa = "सुखदुःखयोः समत्वेन सम्बन्धेषु शान्तिः कथं रक्षणीया?"
        ),
        QaStarterQuestion(
            key = "anger_self_control",
            labelHi = "भय, क्रोध व संयम",
            labelEn = "Fear & Anger",
            labelSa = "भयं क्रोधः संयमः",
            promptHi = "भय, क्रोध और बेचैनी के समय धैर्य और आत्म-नियंत्रण कैसे बनाए रखें?",
            promptEn = "How can I cultivate patience and self-control when facing fear and anger?",
            promptSa = "भये क्रोधे च धैर्यम् आत्मसंयमः च कथं स्थापनीयौ?"
        ),
        QaStarterQuestion(
            key = "knowledge_devotion",
            labelHi = "ज्ञान और भक्ति",
            labelEn = "Knowledge & Devotion",
            labelSa = "ज्ञानं भक्तिश्च",
            promptHi = "भगवद्गीता के अनुसार ज्ञान, भक्ति और अध्यात्म का जीवन में क्या महत्व है?",
            promptEn = "According to the Bhagavad Gita, how do knowledge and devotion work together?",
            promptSa = "भगवद्गीतानुसारं ज्ञानभक्त्योः समन्वयः कथं भवति?"
        ),
        QaStarterQuestion(
            key = "right_wrong",
            labelHi = "सही और गलत निर्णय",
            labelEn = "Decisions",
            labelSa = "उचितानुचितनिर्णयः",
            promptHi = "जब मन उलझन में हो तो सही और गलत के बीच उचित निर्णय कैसे लें?",
            promptEn = "When my mind is confused, how should I decide between right and wrong?",
            promptSa = "मोहकाले उचितम् अनुचितं वा कथं निर्णेयम्?"
        ),
        QaStarterQuestion(
            key = "success_failure",
            labelHi = "सफलता व असफलता",
            labelEn = "Success & Failure",
            labelSa = "सफलता विफलता च",
            promptHi = "असफलता से निराश हुए बिना अपनी जिम्मेदारियों को पूरे उत्साह से कैसे निभाएँ?",
            promptEn = "How do I handle failure without losing hope and fulfill my responsibilities?",
            promptSa = "विफलतायां निराशां त्यक्त्वा स्वकर्तव्यं कथं पालनीयम्?"
        ),
        QaStarterQuestion(
            key = "meaning_of_life",
            labelHi = "गीता का सार",
            labelEn = "Meaning of Life",
            labelSa = "गीतासारः",
            promptHi = "श्रीमद्भगवद्गीता के अनुसार एक शांत, सार्थक और संतुलित जीवन कैसे जिएँ?",
            promptEn = "According to the Bhagavad Gita, how can one live a meaningful and peaceful life?",
            promptSa = "श्रीमद्भगवद्गीतानुसारं शान्तं सार्थकं च जीवनं कथं जीव्यम्?"
        )
    )
}


