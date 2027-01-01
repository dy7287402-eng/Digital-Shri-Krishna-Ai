package com.example.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppPreferencesRepository
import com.example.core.KrishnaTtsManager
import com.example.data.BookmarkedShloka
import com.example.data.ConversationTurn
import com.example.data.DatasetBackupMeta
import com.example.data.DatasetValidationReport
import com.example.data.FirestoreRepository
import com.example.data.GitaDatasetRecord
import com.example.data.GitaDatasetRepository
import com.example.data.GitaShloka
import com.example.data.ImportParseResult
import com.example.data.JournalEntry
import com.example.data.KrishnaAiRepository
import com.example.data.LiveQaAnswer
import com.example.data.LiveQaMessage
import com.example.data.ManagedContent
import com.example.data.QaLanguage
import com.example.data.ReadingProgress
import com.example.data.UserProfile
import com.example.data.UserReport
import com.google.firebase.Firebase
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val text: String) : AiResponseState
    data class Success(val text: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

sealed interface QaUiState {
    data object Idle : QaUiState
    data object Loading : QaUiState
    data class Error(val message: String) : QaUiState
}

data class ChatBubble(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val topicKey: String,
    val mode: String,
    val showDistressBanner: Boolean = false
)

class KrishnaViewModel(
    private val firestoreRepository: FirestoreRepository,
    private val aiRepository: KrishnaAiRepository,
    private val prefsRepository: AppPreferencesRepository,
    private val datasetRepository: GitaDatasetRepository,
    private val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "KrishnaVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _aiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val aiState: StateFlow<AiResponseState> = _aiState.asStateFlow()

    private val _activeChatMessages = MutableStateFlow<List<ChatBubble>>(emptyList())
    val activeChatMessages: StateFlow<List<ChatBubble>> = _activeChatMessages.asStateFlow()

    private val _activeTopicKey = MutableStateFlow("general")
    val activeTopicKey: StateFlow<String> = _activeTopicKey.asStateFlow()

    private val _activeMode = MutableStateFlow("text") // "text", "voice", "live"
    val activeMode: StateFlow<String> = _activeMode.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val aiHistory = mutableListOf<Content>()
    private var activeAiJob: Job? = null

    private val _qaLanguage = MutableStateFlow(QaLanguage.HINDI)
    val qaLanguage: StateFlow<QaLanguage> = _qaLanguage.asStateFlow()
    private var qaLanguageInitialized = false

    private val _liveQaMessages = MutableStateFlow<List<LiveQaMessage>>(emptyList())
    val liveQaMessages: StateFlow<List<LiveQaMessage>> = _liveQaMessages.asStateFlow()

    private val _qaState = MutableStateFlow<QaUiState>(QaUiState.Idle)
    val qaState: StateFlow<QaUiState> = _qaState.asStateFlow()

    private val qaHistory = mutableListOf<Content>()
    private var activeQaJob: Job? = null

    val userProfile: StateFlow<DataUiState<UserProfile?>> = firestoreRepository.observeUserProfile(currentUserId)
        .map<UserProfile?, DataUiState<UserProfile?>> { DataUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing profile", root)
            emit(DataUiState.Error(root.message ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DataUiState.Loading)

    val bookmarks: StateFlow<DataUiState<List<BookmarkedShloka>>> = firestoreRepository.observeBookmarks(currentUserId)
        .map<List<BookmarkedShloka>, DataUiState<List<BookmarkedShloka>>> { DataUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            emit(DataUiState.Error(root.message ?: "Failed to load bookmarks"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DataUiState.Loading)

    val conversations: StateFlow<DataUiState<List<ConversationTurn>>> = firestoreRepository.observeConversations(currentUserId)
        .map<List<ConversationTurn>, DataUiState<List<ConversationTurn>>> { DataUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            emit(DataUiState.Error(root.message ?: "Failed to load conversations"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DataUiState.Loading)

    val journalEntries: StateFlow<DataUiState<List<JournalEntry>>> = firestoreRepository.observeJournalEntries(currentUserId)
        .map<List<JournalEntry>, DataUiState<List<JournalEntry>>> { DataUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            emit(DataUiState.Error(root.message ?: "Failed to load journal"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DataUiState.Loading)

    private val adminContentFlow = firestoreRepository.observeManagedContent(isAdmin = true)
    private val publicContentFlow = firestoreRepository.observeManagedContent(isAdmin = false)

    val managedContent: StateFlow<List<ManagedContent>> = combine(
        _isAdmin,
        publicContentFlow
    ) { admin, items ->
        if (admin) items else items.filter { it.active }
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w(TAG, "Error observing managed content", firestoreError ?: error)
        emit(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val adminAllContent: StateFlow<List<ManagedContent>> = adminContentFlow
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val userReports: StateFlow<List<UserReport>> = firestoreRepository.observeReports(currentUserId, isAdmin = false)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val adminReports: StateFlow<List<UserReport>> = firestoreRepository.observeReports(currentUserId, isAdmin = true)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val _bundledDataset = MutableStateFlow<List<GitaDatasetRecord>>(emptyList())
    private val _syncProgress = MutableStateFlow<Pair<Int, Int>?>(null)
    val syncProgress: StateFlow<Pair<Int, Int>?> = _syncProgress.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val cloudDatasetFlow: StateFlow<List<GitaDatasetRecord>> = _isAdmin
        .flatMapLatest { admin -> datasetRepository.observeCloudDataset(admin) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing gita_dataset", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val cloudDatasetIds: StateFlow<Set<String>> = cloudDatasetFlow
        .map { list -> list.map { it.docId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val datasetRecords: StateFlow<List<GitaDatasetRecord>> = combine(
        _bundledDataset,
        cloudDatasetFlow,
        _isAdmin
    ) { bundled, cloud, admin ->
        datasetRepository.mergeDataset(bundled, cloud, admin)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val datasetValidation: StateFlow<DatasetValidationReport> = datasetRecords
        .map { datasetRepository.validateDataset(it) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            DatasetValidationReport()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val cloudBackups: StateFlow<List<DatasetBackupMeta>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) datasetRepository.observeBackups() else flowOf(emptyList())
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing dataset_backups", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val readingProgress: StateFlow<Map<Int, ReadingProgress>> = datasetRepository
        .observeReadingProgress(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing reading_progress", firestoreError ?: error)
            emit(emptyMap())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

    init {
        viewModelScope.launch {
            _bundledDataset.value = datasetRepository.loadBundledDataset()
        }
        viewModelScope.launch {
            val user = Firebase.auth.currentUser
            _isAdmin.value = firestoreRepository.checkIsAdmin(
                userId = currentUserId,
                email = user?.email,
                emailVerified = user?.isEmailVerified == true
            )
            firestoreRepository.ensureUserProfile(
                preferredLanguage = "hi",
                themeMode = "night",
                dailyGoalMinutes = 15
            )
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun setConversationMode(mode: String) {
        _activeMode.value = mode
    }

    fun setActiveTopic(topicKey: String) {
        _activeTopicKey.value = topicKey
    }

    fun clearActiveChat() {
        activeAiJob?.cancel()
        _activeChatMessages.value = emptyList()
        aiHistory.clear()
        _aiState.value = AiResponseState.Idle
    }

    fun initQaLanguageIfUnset(code: String) {
        if (!qaLanguageInitialized) {
            qaLanguageInitialized = true
            _qaLanguage.value = if (code == "en") QaLanguage.ENGLISH else QaLanguage.HINDI
        }
    }

    fun setQaLanguage(language: QaLanguage) {
        qaLanguageInitialized = true
        _qaLanguage.value = language
    }

    fun clearLiveQaSession() {
        activeQaJob?.cancel()
        _liveQaMessages.value = emptyList()
        qaHistory.clear()
        _qaState.value = QaUiState.Idle
    }

    fun readQaAnswerAloud(messageId: String, answer: LiveQaAnswer, ttsManager: KrishnaTtsManager) {
        ttsManager.speak(
            text = answer.toSpeechText(),
            language = answer.language.code,
            utteranceTag = messageId
        )
    }

    fun stopSpeaking(ttsManager: KrishnaTtsManager) {
        ttsManager.stop()
    }

    fun askLiveQa(
        question: String,
        inputMode: String,
        speakResponse: Boolean,
        ttsManager: KrishnaTtsManager
    ) {
        val clean = question.trim()
        if (clean.isBlank()) return

        val lang = _qaLanguage.value
        val safeMode = if (inputMode in listOf("text", "voice", "live")) inputMode else "text"
        val distress = aiRepository.isDistressSignal(clean)
        val userNow = System.currentTimeMillis()

        val userMessage = LiveQaMessage(
            id = "qu_$userNow",
            isUser = true,
            userText = clean,
            mode = safeMode,
            language = lang,
            timestampMillis = userNow
        )
        _liveQaMessages.value = _liveQaMessages.value + userMessage
        _qaState.value = QaUiState.Loading

        val customAdminNote = managedContent.value
            .firstOrNull { it.contentType == "ai_settings" && it.active }
            ?.let { if (lang == QaLanguage.ENGLISH) it.bodyEn else it.bodyHi }
            .orEmpty()

        activeQaJob?.cancel()
        activeQaJob = viewModelScope.launch {
            try {
                val payload = aiRepository.askLiveQaStructured(
                    history = qaHistory.toList(),
                    userPrompt = clean,
                    qaLanguage = lang,
                    customAdminInstruction = customAdminNote
                )

                val verifiedShloka = if (payload.chapter in 1..18 && payload.verse >= 1) {
                    datasetRecords.value.firstOrNull {
                        it.chapter_id.toInt() == payload.chapter &&
                            it.shloka_number.toInt() == payload.verse
                    }
                } else {
                    null
                }

                val answer = LiveQaAnswer(
                    payload = payload,
                    verifiedShloka = verifiedShloka,
                    language = lang,
                    showDistressBanner = distress
                )

                val summaryForHistory = buildString {
                    if (payload.isClarifyingQuestion && payload.clarifyingQuestion.isNotBlank()) {
                        append("Clarifying question: ").append(payload.clarifyingQuestion)
                    } else {
                        if (answer.citationLabel.isNotBlank()) {
                            append("Cited ").append(answer.citationLabel).append(". ")
                        }
                        append("Topic: ").append(payload.topicTag).append(". ")
                        if (payload.isOutsideGita) append("Scope: outside Gita. ")
                        append(payload.primaryLanguageReply.take(400))
                        if (payload.conclusion.isNotBlank()) {
                            append(" Conclusion: ").append(payload.conclusion.take(200))
                        }
                    }
                }
                qaHistory.add(content("user") { text(clean) })
                qaHistory.add(content("model") { text(summaryForHistory) })

                val replyNow = System.currentTimeMillis()
                val assistantMessage = LiveQaMessage(
                    id = "qa_$replyNow",
                    isUser = false,
                    answer = answer,
                    topicTag = payload.topicTag,
                    mode = safeMode,
                    language = lang,
                    timestampMillis = replyNow
                )
                _liveQaMessages.value = _liveQaMessages.value + assistantMessage
                _qaState.value = QaUiState.Idle

                if (speakResponse) {
                    readQaAnswerAloud(assistantMessage.id, answer, ttsManager)
                }

                firestoreRepository.saveConversationTurn(
                    topicKey = payload.topicTag.take(80).ifBlank { "general" },
                    mode = safeMode,
                    userMessage = clean.take(2000),
                    krishnaReply = answer.toReadableText().take(6000),
                    citedShloka = answer.citationLabel.take(200)
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Live Q&A timed out", e)
                _qaState.value = QaUiState.Error(
                    when (lang) {
                        QaLanguage.ENGLISH -> "Response took too long. Please check your connection and try again."
                        QaLanguage.SANSKRIT -> "उत्तरप्राप्तौ विलम्बः अभवत्। कृपया पुनः प्रयतताम्।"
                        QaLanguage.HINDI -> "उत्तर प्राप्त करने में अधिक समय लग गया। कृपया पुनः प्रयास करें।"
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Live Q&A error", e)
                _qaState.value = QaUiState.Error(
                    e.localizedMessage ?: when (lang) {
                        QaLanguage.ENGLISH -> "Unable to reach the guidance service. Please try again."
                        QaLanguage.SANSKRIT -> "सेवायां त्रुटिः जाता। कृपया पुनः प्रयतताम्।"
                        QaLanguage.HINDI -> "सेवा से जुड़ने में समस्या आई। कृपया पुनः प्रयास करें।"
                    }
                )
            }
        }
    }

    fun askKrishna(
        userPrompt: String,
        topicKey: String,
        topicContext: String,
        language: String,
        speakResponse: Boolean,
        ttsManager: KrishnaTtsManager
    ) {
        val cleanPrompt = userPrompt.trim()
        if (cleanPrompt.isBlank()) return

        _activeTopicKey.value = topicKey
        val mode = _activeMode.value
        val distressDetected = aiRepository.isDistressSignal(cleanPrompt)
        val userBubble = ChatBubble(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = cleanPrompt,
            topicKey = topicKey,
            mode = mode
        )
        _activeChatMessages.value = _activeChatMessages.value + userBubble
        _aiState.value = AiResponseState.Loading

        val customAdminNote = managedContent.value
            .firstOrNull { it.contentType == "ai_settings" && it.active }
            ?.let { if (language == "en") it.bodyEn else it.bodyHi }
            .orEmpty()

        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            try {
                val finalBuffer = StringBuilder()
                aiRepository.streamGuidanceChat(
                    history = aiHistory.toList(),
                    userPrompt = cleanPrompt,
                    topicContext = topicContext,
                    language = language,
                    customAdminInstruction = customAdminNote
                ).collect { partial ->
                    finalBuffer.clear()
                    finalBuffer.append(partial)
                    _aiState.value = AiResponseState.Streaming(partial)
                }

                val reply = finalBuffer.toString().trim()
                if (reply.isNotBlank()) {
                    aiHistory.add(content("user") { text(cleanPrompt) })
                    aiHistory.add(content("model") { text(reply) })
                    val assistantBubble = ChatBubble(
                        id = "k_${System.currentTimeMillis()}",
                        isUser = false,
                        text = reply,
                        topicKey = topicKey,
                        mode = mode,
                        showDistressBanner = distressDetected
                    )
                    _activeChatMessages.value = _activeChatMessages.value + assistantBubble
                    _aiState.value = AiResponseState.Success(reply)

                    if (speakResponse || mode == "voice" || mode == "live") {
                        ttsManager.speak(reply, language)
                    }

                    firestoreRepository.saveConversationTurn(
                        topicKey = topicKey,
                        mode = mode,
                        userMessage = cleanPrompt,
                        krishnaReply = reply,
                        citedShloka = topicKey
                    )
                } else {
                    _aiState.value = AiResponseState.Error("Empty response received.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI guidance timed out", e)
                _aiState.value = AiResponseState.Error(
                    if (language == "en") "Digital Certification took too long to respond. Please try again."
                    else "उत्तर प्राप्त करने में अधिक समय लग गया। कृपया पुनः प्रयास करें।"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Guidance error", e)
                _aiState.value = AiResponseState.Error(
                    e.localizedMessage ?: "Service error. Please check your connection."
                )
            }
        }
    }

    fun toggleBookmark(shloka: GitaShloka, currentlyBookmarked: Boolean, language: String) {
        viewModelScope.launch {
            val result = firestoreRepository.toggleBookmark(shloka, currentlyBookmarked)
            _statusMessage.value = if (result.isSuccess) {
                if (currentlyBookmarked) {
                    if (language == "en") "Removed from saved shlokas" else "सहेजे गए श्लोक से हटाया गया"
                } else {
                    if (language == "en") "Shloka saved to bookmarks" else "श्लोक सहेजा गया"
                }
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Bookmark failed"
            }
        }
    }

    fun addJournalEntry(
        title: String,
        reflection: String,
        mood: String,
        promptType: String,
        language: String
    ) {
        viewModelScope.launch {
            val result = firestoreRepository.addJournalEntry(title, reflection, mood, promptType)
            _statusMessage.value = if (result.isSuccess) {
                if (language == "en") "Journal reflection saved" else "चिंतन जर्नल सहेजा गया"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Save failed"
            }
        }
    }

    fun deleteJournalEntry(entryId: String) {
        viewModelScope.launch {
            firestoreRepository.deleteJournalEntry(entryId)
        }
    }

    fun updatePreferences(
        language: String? = null,
        themeMode: String? = null,
        displayName: String? = null,
        photoUrl: String? = null,
        dailyGoalMinutes: Int? = null,
        notificationsEnabled: Boolean? = null
    ) {
        viewModelScope.launch {
            language?.let { prefsRepository.setLanguage(it) }
            themeMode?.let { prefsRepository.setThemeMode(it) }
            dailyGoalMinutes?.let { prefsRepository.setDailyGoalMinutes(it) }
            notificationsEnabled?.let { prefsRepository.setNotificationsEnabled(it) }
            firestoreRepository.updateUserProfilePreferences(
                userId = currentUserId,
                displayName = displayName,
                photoUrl = photoUrl,
                preferredLanguage = language,
                themeMode = themeMode,
                dailyGoalMinutes = dailyGoalMinutes?.toLong(),
                notificationsEnabled = notificationsEnabled
            )
        }
    }

    fun submitReport(category: String, message: String, language: String) {
        viewModelScope.launch {
            val result = firestoreRepository.submitUserReport(category, message)
            _statusMessage.value = if (result.isSuccess) {
                if (language == "en") "Report submitted. Thank you." else "रिपोर्ट भेजी गई। धन्यवाद।"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Failed to submit report"
            }
        }
    }

    fun saveAdminContent(
        existingId: String?,
        contentType: String,
        titleHi: String,
        titleEn: String,
        bodyHi: String,
        bodyEn: String,
        chapter: Long,
        verse: Long,
        active: Boolean,
        language: String
    ) {
        viewModelScope.launch {
            val result = firestoreRepository.upsertManagedContent(
                existingId, contentType, titleHi, titleEn, bodyHi, bodyEn, chapter, verse, active
            )
            _statusMessage.value = if (result.isSuccess) {
                if (language == "en") "Content updated" else "सामग्री अपडेट हो गई"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Update failed"
            }
        }
    }

    fun updateAdminReportStatus(reportId: String, status: String, adminNote: String) {
        viewModelScope.launch {
            val result = firestoreRepository.updateReportStatus(reportId, status, adminNote)
            _statusMessage.value = if (result.isSuccess) "Report updated" else result.exceptionOrNull()?.localizedMessage
        }
    }

    fun saveReadingProgress(chapterId: Int, lastShloka: Int, totalInChapter: Int) {
        viewModelScope.launch {
            val existing = readingProgress.value[chapterId]
            datasetRepository.saveReadingProgress(
                userId = currentUserId,
                chapterId = chapterId,
                lastShlokaNumber = lastShloka,
                totalInChapter = totalInChapter,
                existingProgress = existing
            )
        }
    }

    fun upsertDatasetRecord(record: GitaDatasetRecord, language: String) {
        viewModelScope.launch {
            val existsInCloud = record.docId in cloudDatasetIds.value
            val result = datasetRepository.upsertDatasetRecord(record, existsInCloud)
            _statusMessage.value = if (result.isSuccess) {
                if (language == "en") "Saved shloka ${record.chapter_id}.${record.shloka_number} to cloud dataset."
                else "श्लोक ${record.chapter_id}.${record.shloka_number} क्लाउड डेटासेट में सहेजा गया।"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Failed to save dataset record"
            }
        }
    }

    fun deleteDatasetRecord(docId: String, language: String) {
        viewModelScope.launch {
            val result = datasetRepository.deleteDatasetRecord(docId)
            _statusMessage.value = if (result.isSuccess) {
                if (language == "en") "Cloud override deleted for $docId."
                else "$docId का क्लाउड रिकॉर्ड हटाया गया।"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Delete failed"
            }
        }
    }

    fun syncDatasetToCloud(language: String) {
        if (_syncProgress.value != null) return
        val records = datasetRecords.value
        if (records.isEmpty()) return
        viewModelScope.launch {
            _syncProgress.value = 0 to records.size
            val result = datasetRepository.syncRecordsToFirestore(records) { done, total ->
                _syncProgress.value = done to total
            }
            _syncProgress.value = null
            _statusMessage.value = if (result.isSuccess) {
                val count = result.getOrDefault(0)
                if (language == "en") "Synced $count shlokas to Firestore."
                else "$count श्लोक Firestore में सिंक हो गए।"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Cloud sync failed"
            }
        }
    }

    fun importDatasetFromUri(uri: Uri, displayName: String, syncToCloud: Boolean, language: String) {
        viewModelScope.launch {
            when (val parsed = datasetRepository.parseImportFile(uri, displayName)) {
                is ImportParseResult.Error -> {
                    _statusMessage.value = parsed.message
                }
                is ImportParseResult.Success -> {
                    // Merge into in-memory bundled view for immediate preview/validation
                    val existing = _bundledDataset.value.associateBy { it.docId }.toMutableMap()
                    parsed.records.forEach { existing[it.docId] = it }
                    _bundledDataset.value = existing.values
                        .sortedWith(compareBy({ it.chapter_id }, { it.shloka_number }))

                    if (syncToCloud) {
                        _syncProgress.value = 0 to parsed.records.size
                        val res = datasetRepository.syncRecordsToFirestore(parsed.records) { done, total ->
                            _syncProgress.value = done to total
                        }
                        _syncProgress.value = null
                        _statusMessage.value = if (res.isSuccess) {
                            "${parsed.summary} " + if (language == "en") "Synced to cloud." else "क्लाउड में सिंक किया गया।"
                        } else {
                            "${parsed.summary} Cloud sync error: ${res.exceptionOrNull()?.localizedMessage}"
                        }
                    } else {
                        _statusMessage.value = parsed.summary
                    }
                }
            }
        }
    }

    fun exportDatasetToUri(uri: Uri, format: String, language: String) {
        viewModelScope.launch {
            val records = datasetRecords.value
            val payload = if (format.equals("csv", ignoreCase = true)) {
                datasetRepository.exportToCsv(records)
            } else {
                datasetRepository.exportToJson(records)
            }
            val result = datasetRepository.writeTextToUri(uri, payload)
            _statusMessage.value = if (result.isSuccess) {
                if (language == "en") "Exported ${records.size} shlokas as ${format.uppercase()}."
                else "${records.size} श्लोक ${format.uppercase()} में निर्यात किए गए।"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Export failed"
            }
        }
    }

    fun createBackupSnapshot(label: String, notes: String, language: String) {
        viewModelScope.launch {
            val result = datasetRepository.createBackupSnapshot(
                label = label,
                notes = notes,
                records = datasetRecords.value
            )
            _statusMessage.value = if (result.isSuccess) {
                val meta = result.getOrNull()
                if (language == "en") "Backup snapshot saved (${meta?.record_count ?: 0} records)."
                else "बैकअप स्नैपशॉट सहेजा गया (${meta?.record_count ?: 0} रिकॉर्ड)।"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Backup failed"
            }
        }
    }

    fun deleteAccountAndData(onComplete: () -> Unit) {
        viewModelScope.launch {
            firestoreRepository.deleteAllUserData(currentUserId)
            try {
                Firebase.auth.currentUser?.delete()
            } catch (_: Exception) {
            }
            onComplete()
        }
    }
}
