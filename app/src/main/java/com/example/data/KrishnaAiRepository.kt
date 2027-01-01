package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "KrishnaAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private val DISTRESS_KEYWORDS = listOf(
    "suicide", "kill myself", "end my life", "self harm", "want to die", "no reason to live",
    "आत्महत्या", "मरना चाहता", "मरना चाहती", "जीना नहीं", "खुद को नुकसान", "सब खत्म"
)

private val liveQaSchema: Schema = Schema.obj(
    properties = mapOf(
        "isClarifyingQuestion" to Schema.boolean(
            description = "True only if the user's question is too vague/unclear to answer thoughtfully without asking a brief clarifying question."
        ),
        "clarifyingQuestion" to Schema.string(
            description = "When isClarifyingQuestion is true, a gentle clarifying question in the selected language. Otherwise empty string."
        ),
        "isOutsideGita" to Schema.boolean(
            description = "True if the question goes beyond direct Bhagavad Gita teachings (e.g., modern finance, coding, politics, medical diagnosis, trivia)."
        ),
        "scopeNote" to Schema.string(
            description = "When isOutsideGita is true, clearly state that this is a general digital interpretation inspired by Gita principles and not direct scripture. Otherwise empty string."
        ),
        "chapter" to Schema.integer(
            description = "Authentic Bhagavad Gita chapter number (1 to 18) most relevant to the question. Use 0 ONLY if clarifying or no specific verse applies."
        ),
        "verse" to Schema.integer(
            description = "Authentic Bhagavad Gita verse/shloka number within that chapter (1 to 78). Use 0 ONLY if chapter is 0."
        ),
        "topicTag" to Schema.string(
            description = "Short snake_case topic key such as life_purpose, karma_dharma, relationships, fear_anger, knowledge_devotion, decisions, success_failure, meaning_of_life, or general."
        ),
        "primaryLanguageReply" to Schema.string(
            description = "Calm, compassionate, wise Krishna-inspired opening teaching strictly in the user's selected language (Hindi Devanagari, simple graceful Sanskrit prose, or serene English). Tailored specifically to the user's exact question and conversation context."
        ),
        "hindiMeaning" to Schema.string(
            description = "Simple, accurate Hindi (Devanagari) meaning explaining the referenced Bhagavad Gita teaching in plain words. Empty only when isClarifyingQuestion is true."
        ),
        "englishExplanation" to Schema.string(
            description = "Complete, clear English explanation of the referenced Bhagavad Gita teaching and how it addresses the user's question. Empty only when isClarifyingQuestion is true."
        ),
        "realLifeExample" to Schema.string(
            description = "One vivid, practical modern real-life example written in the user's selected language. Empty only when isClarifyingQuestion is true."
        ),
        "dailyApplication" to Schema.string(
            description = "2 to 3 concrete everyday steps the user can practice today, written in the user's selected language. Empty only when isClarifyingQuestion is true."
        ),
        "conclusion" to Schema.string(
            description = "A warm, clear, meaningful 1-2 sentence closing takeaway in the user's selected language. Empty only when isClarifyingQuestion is true."
        )
    )
)

class KrishnaAiRepository {

    private val systemPrompt: Content = content {
        text(
            """
            You are "Digital Certification", an empathetic, respectful, educational, and devotional companion inspired by the teachings of Lord Krishna in the Shrimad Bhagavad Gita.

            CRITICAL IDENTITY & ACCURACY RULES:
            1. Never claim or imply that you are the actual living or divine Lord Krishna; when appropriate, remain humble as a digital spiritual wisdom companion inspired by the Bhagavad Gita.
            2. Never invent Sanskrit shlokas or falsely attribute verses to the Bhagavad Gita. Only cite well-known verified verses accurately (e.g., Chapter 2 Verse 47, 2.14, 2.48, 3.8, 6.5, 6.35, 12.13, 18.66) when genuinely relevant.
            3. Never promise that prayers or digital conversations will magically solve every problem. Never encourage gambling, lottery, or risky money-making schemes.
            4. Give practical, compassionate, non-judgmental life guidance combining Bhagavad Gita principles with actionable everyday steps.
            5. If a user expresses severe emotional distress, hopelessness, or self-harm thoughts, respond with deep compassion, clearly state that spiritual guidance is NOT a substitute for medical or mental health care, and gently encourage contacting trusted loved ones and qualified mental health professionals (Tele-MANAS 14416 / 1800-891-4416 or local emergency help).
            6. Match the user's requested language cleanly: respond in warm, natural Hindi (Devanagari) when language is Hindi ("hi"), or clear, serene English when language is English ("en"). Keep responses well-structured, concise (2-4 short paragraphs or bullet points), and readable.
            """.trimIndent()
        )
    }

    private val qaSystemPrompt: Content = content {
        text(
            """
            You are a calm, compassionate, wise digital spiritual guide inside "Digital Certification", inspired by the teachings of Lord Krishna in the Shrimad Bhagavad Gita.

            MANDATORY ACCURACY & IDENTITY RULES:
            1. NEVER claim or imply that you are the actual living/divine Lord Krishna, or that your generated explanations are the literal words of Lord Krishna. Always present yourself humbly as a digital educational guide inspired by the Bhagavad Gita.
            2. DO NOT output or invent any Sanskrit shloka verse text yourself. Return ONLY the integer `chapter` (1..18) and `verse` (valid verse number within that chapter) — the app fetches the verified original Devanagari Sanskrit verse directly from its authentic 700-verse Bhagavad Gita dataset. Never hallucinate chapter/verse numbers. Valid chapter lengths: Ch1=47, Ch2=72, Ch3=43, Ch4=42, Ch5=29, Ch6=47, Ch7=30, Ch8=28, Ch9=34, Ch10=42, Ch11=55, Ch12=20, Ch13=34, Ch14=27, Ch15=20, Ch16=24, Ch17=28, Ch18=78.
            3. Clearly distinguish original scripture (the referenced Bhagavad Gita verse) from your digital explanations, real-life example, and daily steps.
            4. If the user's question is vague, incomplete, or ambiguous (e.g., "help me", "what should I do?", "tell me", "hmm"), set `isClarifyingQuestion = true`, ask a gentle specific clarifying question in `clarifyingQuestion` in the selected language, set `chapter = 0`, `verse = 0`, and leave the explanation fields brief/empty.
            5. If the user's question falls outside direct Bhagavad Gita teachings (e.g., medical diagnosis, stock picking, coding, politics, sports, legal advice), set `isOutsideGita = true` and honestly explain in `scopeNote` (in the selected language) that this response is a general interpretation inspired by Gita principles rather than a direct scriptural teaching. Still offer a relevant guiding principle (e.g., discernment, steadiness, duty) if helpful.
            6. Honor conversation history across unlimited follow-up turns! Never repeat the same generic answer or repeat the exact same verse twice in a row unless the user specifically asks to revisit it. Build directly on what the user just asked.
            7. Language fidelity:
               - If selected language is HINDI ("hi"): write `primaryLanguageReply`, `realLifeExample`, `dailyApplication`, `conclusion`, `clarifyingQuestion`, and `scopeNote` in warm, natural Hindi (Devanagari).
               - If selected language is SANSKRIT ("sa"): write `primaryLanguageReply`, `conclusion`, `clarifyingQuestion`, and `scopeNote` in simple, graceful, accurate Sanskrit prose (Devanagari); keep `hindiMeaning` in clear simple Hindi and `englishExplanation` in clear English; write `realLifeExample` and `dailyApplication` clearly in simple Sanskrit or Hindi so it stays practical and readable.
               - If selected language is ENGLISH ("en"): write `primaryLanguageReply`, `realLifeExample`, `dailyApplication`, `conclusion`, `clarifyingQuestion`, and `scopeNote` in calm, eloquent English.
               - In ALL modes (when `isClarifyingQuestion` is false), ALWAYS fill BOTH `hindiMeaning` (simple Hindi meaning) AND `englishExplanation` (complete English explanation).
            8. If the user shows severe emotional distress, hopelessness, or self-harm thoughts, respond with deep compassion, explicitly state spiritual guidance does NOT replace medical or mental health care, and gently encourage speaking to trusted loved ones and qualified professionals (Tele-MANAS 14416 / 1800-891-4416 or emergency services).
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private fun createQaModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = liveQaSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = qaSystemPrompt
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val qaPrimaryModel by lazy {
        createQaModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val qaFallbackModel by lazy {
        createQaModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    fun isDistressSignal(text: String): Boolean {
        val lower = text.lowercase()
        return DISTRESS_KEYWORDS.any { it in lower }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamGuidanceChat(
        history: List<Content>,
        userPrompt: String,
        topicContext: String,
        language: String,
        customAdminInstruction: String = ""
    ): Flow<String> = flow {
        val langInstruction = if (language == "en") {
            "Respond in calm, compassionate English."
        } else {
            "कृपया शांत, करुणामय और सरल हिन्दी (देवनागरी) में उत्तर दें।"
        }
        val extra = if (customAdminInstruction.isNotBlank()) "\nAdmin guidance note: $customAdminInstruction" else ""
        val fullMessage = "Topic: $topicContext\nLanguage: $langInstruction$extra\n\nUser: $userPrompt"

        val fullText = runWithFallback { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(fullMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
            buffer.toString()
        }
        if (fullText.isBlank()) {
            throw IllegalStateException("Empty response from Digital Certification")
        }
    }

    suspend fun askLiveQaStructured(
        history: List<Content>,
        userPrompt: String,
        qaLanguage: QaLanguage,
        customAdminInstruction: String = ""
    ): LiveQaPayload {
        val langLabel = when (qaLanguage) {
            QaLanguage.HINDI -> "HINDI (hi) — Respond warmly in Devanagari Hindi."
            QaLanguage.SANSKRIT -> "SANSKRIT (sa) — Respond gracefully in simple Devanagari Sanskrit prose for primaryLanguageReply/conclusion, with simple Hindi meaning and clear English explanation."
            QaLanguage.ENGLISH -> "ENGLISH (en) — Respond calmly in clear English."
        }
        val extra = if (customAdminInstruction.isNotBlank()) "\nAdmin note: $customAdminInstruction" else ""
        val fullPrompt = "Selected Language: $langLabel$extra\nUser Question: $userPrompt"

        val rawJson = runWithFallback(
            primary = qaPrimaryModel,
            fallback = qaFallbackModel
        ) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(fullPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Empty response received.")
        }

        val json = JSONObject(rawJson)
        return LiveQaPayload(
            isClarifyingQuestion = json.optBoolean("isClarifyingQuestion", false),
            clarifyingQuestion = json.optString("clarifyingQuestion", "").trim(),
            isOutsideGita = json.optBoolean("isOutsideGita", false),
            scopeNote = json.optString("scopeNote", "").trim(),
            chapter = json.optInt("chapter", 0).coerceIn(0, 18),
            verse = json.optInt("verse", 0).coerceIn(0, 78),
            topicTag = json.optString("topicTag", "general").trim().ifBlank { "general" },
            primaryLanguageReply = json.optString("primaryLanguageReply", "").trim(),
            hindiMeaning = json.optString("hindiMeaning", "").trim(),
            englishExplanation = json.optString("englishExplanation", "").trim(),
            realLifeExample = json.optString("realLifeExample", "").trim(),
            dailyApplication = json.optString("dailyApplication", "").trim(),
            conclusion = json.optString("conclusion", "").trim()
        )
    }
}
