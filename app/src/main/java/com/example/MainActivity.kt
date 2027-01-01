package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AppPreferencesRepository
import com.example.core.DevotionalAudioPlayer
import com.example.core.KrishnaSpeechRecognizer
import com.example.core.KrishnaTtsManager
import com.example.core.L10n
import com.example.core.LocalAppPreferences
import com.example.core.configureAppCheck
import com.example.data.FirestoreRepository
import com.example.data.GitaDatasetRepository
import com.example.data.KrishnaAiRepository
import com.example.ui.AiResponseState
import com.example.ui.DataUiState
import com.example.ui.KrishnaViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GitaBookshelfAndFlipbookScreen
import com.example.ui.screens.HomeAndGuidanceScreen
import com.example.ui.screens.LiveKrishnaQaScreen
import com.example.ui.screens.MeditationScreen
import com.example.ui.screens.MotivationJournalScreen
import com.example.ui.screens.OpeningWelcomeScreen
import com.example.ui.screens.ProfileAndAdminScreen
import com.example.ui.screens.signOutUser
import com.example.ui.theme.KrishnaAiTheme
import com.example.ui.theme.SacredGoldBright
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            KrishnaAppRoot()
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private data class NavTab(
    val titleHi: String,
    val titleEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun KrishnaAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsRepo = remember(context) { AppPreferencesRepository(context.applicationContext) }
    val localPrefs by prefsRepo.preferencesFlow.collectAsStateWithLifecycle(initialValue = LocalAppPreferences())

    var showWelcome by rememberSaveable { mutableStateOf(true) }
    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    KrishnaAiTheme(themeMode = localPrefs.themeMode) {
        AnimatedContent(
            targetState = when {
                showWelcome -> "welcome"
                currentUser == null -> "auth"
                else -> "main_${currentUser!!.uid}"
            },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "root_transition"
        ) { screenKey ->
            when {
                screenKey == "welcome" -> {
                    OpeningWelcomeScreen(
                        language = localPrefs.language,
                        welcomePhotoUri = localPrefs.welcomePhotoUri,
                        onPhotoSelected = { uri ->
                            scope.launch { prefsRepo.setWelcomePhotoUri(uri.toString()) }
                        },
                        onContinue = { showWelcome = false }
                    )
                }

                screenKey == "auth" || currentUser == null -> {
                    AuthScreen(
                        language = localPrefs.language,
                        onLanguageChange = { lang ->
                            scope.launch { prefsRepo.setLanguage(lang) }
                        },
                        onAuthSuccess = { }
                    )
                }

                else -> {
                    val uid = currentUser!!.uid
                    key(uid) {
                        AuthenticatedKrishnaApp(
                            currentUserId = uid,
                            localPrefs = localPrefs,
                            prefsRepo = prefsRepo
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthenticatedKrishnaApp(
    currentUserId: String,
    localPrefs: LocalAppPreferences,
    prefsRepo: AppPreferencesRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: KrishnaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                KrishnaViewModel(
                    firestoreRepository = FirestoreRepository(db),
                    aiRepository = KrishnaAiRepository(),
                    prefsRepository = AppPreferencesRepository(app),
                    datasetRepository = GitaDatasetRepository(app, db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val ttsManager = remember(context) { KrishnaTtsManager(context.applicationContext) }
    val speechRecognizer = remember(context) { KrishnaSpeechRecognizer(context.applicationContext) }
    val audioPlayer = remember { DevotionalAudioPlayer() }

    DisposableEffect(Unit) {
        onDispose {
            ttsManager.release()
            speechRecognizer.stopListening()
            audioPlayer.stop()
        }
    }

    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarks.collectAsStateWithLifecycle()
    val conversationsState by viewModel.conversations.collectAsStateWithLifecycle()
    val journalState by viewModel.journalEntries.collectAsStateWithLifecycle()
    val managedContent by viewModel.managedContent.collectAsStateWithLifecycle()
    val adminContent by viewModel.adminAllContent.collectAsStateWithLifecycle()
    val adminReports by viewModel.adminReports.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val datasetRecords by viewModel.datasetRecords.collectAsStateWithLifecycle()
    val cloudDatasetIds by viewModel.cloudDatasetIds.collectAsStateWithLifecycle()
    val datasetValidation by viewModel.datasetValidation.collectAsStateWithLifecycle()
    val cloudBackups by viewModel.cloudBackups.collectAsStateWithLifecycle()
    val readingProgress by viewModel.readingProgress.collectAsStateWithLifecycle()
    val syncProgress by viewModel.syncProgress.collectAsStateWithLifecycle()

    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val activeTopicKey by viewModel.activeTopicKey.collectAsStateWithLifecycle()
    val activeMode by viewModel.activeMode.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val qaLanguage by viewModel.qaLanguage.collectAsStateWithLifecycle()
    val liveQaMessages by viewModel.liveQaMessages.collectAsStateWithLifecycle()
    val qaState by viewModel.qaState.collectAsStateWithLifecycle()

    val isSpeaking by ttsManager.isSpeaking.collectAsStateWithLifecycle()
    val isMuted by ttsManager.isMuted.collectAsStateWithLifecycle()
    val activeUtteranceTag by ttsManager.activeUtteranceTag.collectAsStateWithLifecycle()
    val isListening by speechRecognizer.isListening.collectAsStateWithLifecycle()
    val partialSpeechText by speechRecognizer.partialText.collectAsStateWithLifecycle()
    val isAudioPlaying by audioPlayer.isPlaying.collectAsStateWithLifecycle()
    val activeTrackKey by audioPlayer.activeTrackKey.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val language = localPrefs.language
    LaunchedEffect(language) {
        viewModel.initQaLanguageIfUnset(language)
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var tab0SubMode by rememberSaveable { mutableIntStateOf(0) }

    val startVoiceInput = {
        if (selectedTab == 0 && tab0SubMode == 0) {
            speechRecognizer.startListening(
                language = qaLanguage.code,
                onResult = { spoken ->
                    viewModel.askLiveQa(
                        question = spoken,
                        inputMode = "voice",
                        speakResponse = true,
                        ttsManager = ttsManager
                    )
                },
                onError = { err ->
                    scope.launch { snackbarHostState.showSnackbar(err) }
                }
            )
        } else {
            speechRecognizer.startListening(
                language = language,
                onResult = { spoken ->
                    viewModel.askKrishna(
                        userPrompt = spoken,
                        topicKey = activeTopicKey,
                        topicContext = activeTopicKey,
                        language = language,
                        speakResponse = true,
                        ttsManager = ttsManager
                    )
                },
                onError = { err ->
                    scope.launch { snackbarHostState.showSnackbar(err) }
                }
            )
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceInput()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar(
                    L10n.text(
                        language,
                        "माइक अनुमति नहीं मिली; आप टेक्स्ट मोड में लिखकर संवाद कर सकते हैं।",
                        "Microphone permission denied; you can continue in Text mode."
                    )
                )
            }
        }
    }

    val handleMicToggle = {
        if (isListening) {
            speechRecognizer.stopListening()
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                startVoiceInput()
            } else {
                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val tabs = listOf(
        NavTab("श्रीकृष्ण", "Krishna", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
        NavTab("गीता ज्ञान", "Gita", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
        NavTab("ध्यान शांति", "Peace", Icons.Rounded.SelfImprovement, Icons.Outlined.SelfImprovement),
        NavTab("प्रेरणा", "Journal", Icons.Rounded.Book, Icons.Outlined.Book),
        NavTab("प्रोफ़ाइल", "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
    )

    val profile = (profileState as? DataUiState.Success)?.data
    val bookmarks = (bookmarksState as? DataUiState.Success)?.data.orEmpty()
    val bookmarkKeys = remember(bookmarks) {
        bookmarks.map { "ch${it.chapterNumber}_v${it.verseNumber}" }.toSet()
    }
    val conversations = (conversationsState as? DataUiState.Success)?.data.orEmpty()
    val journalEntries = (journalState as? DataUiState.Success)?.data.orEmpty()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Digital Certification",
                            style = MaterialTheme.typography.titleLarge,
                            color = SacredGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        tabs.forEachIndexed { index, tab ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == index) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = L10n.text(language, tab.titleHi, tab.titleEn)
                                    )
                                },
                                label = {
                                    Text(L10n.text(language, tab.titleHi, tab.titleEn), maxLines = 1)
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.background,
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        tabs.forEachIndexed { index, tab ->
                            NavigationRailItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == index) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = L10n.text(language, tab.titleHi, tab.titleEn)
                                    )
                                },
                                label = { Text(L10n.text(language, tab.titleHi, tab.titleEn)) }
                            )
                        }
                    }
                }

                when (selectedTab) {
                    0 -> Column(modifier = Modifier.fillMaxSize()) {
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            val subModes = listOf(
                                L10n.text(language, "लाइव प्रश्नोत्तर", "Live Q&A") to "tab0_live_qa",
                                L10n.text(language, "9 विषय", "9 Topics") to "tab0_topics"
                            )
                            subModes.forEachIndexed { index, (label, tag) ->
                                SegmentedButton(
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = subModes.size),
                                    onClick = { tab0SubMode = index },
                                    selected = tab0SubMode == index,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag(tag),
                                    label = { Text(label, maxLines = 1) }
                                )
                            }
                        }

                        if (tab0SubMode == 0) {
                            LiveKrishnaQaScreen(
                                qaLanguage = qaLanguage,
                                messages = liveQaMessages,
                                qaState = qaState,
                                conversations = conversations,
                                bookmarkKeys = bookmarkKeys,
                                isListening = isListening,
                                isSpeaking = isSpeaking,
                                activeUtteranceTag = activeUtteranceTag,
                                partialSpeechText = partialSpeechText,
                                onQaLanguageChange = { viewModel.setQaLanguage(it) },
                                onSendQuestion = { q ->
                                    viewModel.askLiveQa(
                                        question = q,
                                        inputMode = "text",
                                        speakResponse = false,
                                        ttsManager = ttsManager
                                    )
                                },
                                onMicToggle = handleMicToggle,
                                onReadAloud = { msgId, ans ->
                                    viewModel.readQaAnswerAloud(msgId, ans, ttsManager)
                                },
                                onReadHistoryAloud = { tag, text ->
                                    ttsManager.speak(text, qaLanguage.code, utteranceTag = tag)
                                },
                                onStopAudio = {
                                    ttsManager.stop()
                                    speechRecognizer.stopListening()
                                },
                                onClearSession = { viewModel.clearLiveQaSession() },
                                onToggleBookmark = { record, isBookmarked ->
                                    viewModel.toggleBookmark(record.toGitaShloka(), isBookmarked, language)
                                },
                                onRetryLast = { q ->
                                    viewModel.askLiveQa(
                                        question = q,
                                        inputMode = "text",
                                        speakResponse = false,
                                        ttsManager = ttsManager
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            HomeAndGuidanceScreen(
                                language = language,
                                activeMode = activeMode,
                                activeTopicKey = activeTopicKey,
                                aiState = aiState,
                                chatMessages = chatMessages,
                                managedContent = managedContent,
                                isSpeaking = isSpeaking,
                                isListening = isListening,
                                isMuted = isMuted,
                                onModeSelected = { mode -> viewModel.setConversationMode(mode) },
                                onMicToggle = handleMicToggle,
                                onMuteToggle = { ttsManager.toggleMute() },
                                onReplay = { ttsManager.replay() },
                                onStopAudio = {
                                    ttsManager.stop()
                                    speechRecognizer.stopListening()
                                },
                                onClearChat = { viewModel.clearActiveChat() },
                                onSendPrompt = { prompt, topicKey, topicContext ->
                                    viewModel.askKrishna(
                                        userPrompt = prompt,
                                        topicKey = topicKey,
                                        topicContext = topicContext,
                                        language = language,
                                        speakResponse = activeMode != "text",
                                        ttsManager = ttsManager
                                    )
                                }
                            )
                        }
                    }

                    1 -> GitaBookshelfAndFlipbookScreen(
                        language = language,
                        datasetRecords = datasetRecords,
                        bookmarks = bookmarks,
                        readingProgress = readingProgress,
                        onToggleBookmark = { shloka, bookmarked ->
                            viewModel.toggleBookmark(shloka, bookmarked, language)
                        },
                        onSaveReadingProgress = { chapterId, lastShloka, totalInChapter ->
                            viewModel.saveReadingProgress(chapterId, lastShloka, totalInChapter)
                        },
                        onSpeakText = { text -> ttsManager.speak(text, language) }
                    )

                    2 -> MeditationScreen(
                        language = language,
                        isAudioPlaying = isAudioPlaying,
                        activeTrackKey = activeTrackKey,
                        onToggleAudioTrack = { trackKey -> audioPlayer.startTrack(trackKey) },
                        onStopAudio = { audioPlayer.stop() },
                        onSpeakText = { text -> ttsManager.speak(text, language) }
                    )

                    3 -> MotivationJournalScreen(
                        language = language,
                        notificationsEnabled = localPrefs.notificationsEnabled,
                        journalEntries = journalEntries,
                        managedContent = managedContent,
                        onToggleNotifications = { enabled ->
                            viewModel.updatePreferences(notificationsEnabled = enabled)
                        },
                        onAddJournal = { title, reflection, mood, promptType ->
                            viewModel.addJournalEntry(title, reflection, mood, promptType, language)
                        },
                        onDeleteJournal = { id -> viewModel.deleteJournalEntry(id) }
                    )

                    4 -> ProfileAndAdminScreen(
                        language = language,
                        themeMode = localPrefs.themeMode,
                        welcomePhotoUri = localPrefs.welcomePhotoUri,
                        profile = profile,
                        bookmarks = bookmarks,
                        conversations = conversations,
                        isAdmin = isAdmin,
                        adminContent = adminContent,
                        adminReports = adminReports,
                        datasetRecords = datasetRecords,
                        cloudDatasetIds = cloudDatasetIds,
                        datasetValidation = datasetValidation,
                        cloudBackups = cloudBackups,
                        syncProgress = syncProgress,
                        onLanguageChange = { lang -> viewModel.updatePreferences(language = lang) },
                        onThemeModeChange = { theme -> viewModel.updatePreferences(themeMode = theme) },
                        onDailyGoalChange = { mins -> viewModel.updatePreferences(dailyGoalMinutes = mins) },
                        onWelcomePhotoPicked = { uri ->
                            scope.launch { prefsRepo.setWelcomePhotoUri(uri.toString()) }
                        },
                        onProfilePhotoPicked = { uri ->
                            viewModel.updatePreferences(photoUrl = uri.toString())
                        },
                        onSubmitReport = { cat, msg -> viewModel.submitReport(cat, msg, language) },
                        onSaveAdminContent = { id, type, tHi, tEn, bHi, bEn, ch, v, act ->
                            viewModel.saveAdminContent(id, type, tHi, tEn, bHi, bEn, ch, v, act, language)
                        },
                        onUpdateReportStatus = { id, status, note ->
                            viewModel.updateAdminReportStatus(id, status, note)
                        },
                        onUpsertDatasetRecord = { record ->
                            viewModel.upsertDatasetRecord(record, language)
                        },
                        onDeleteDatasetRecord = { id ->
                            viewModel.deleteDatasetRecord(id, language)
                        },
                        onSyncDatasetToCloud = {
                            viewModel.syncDatasetToCloud(language)
                        },
                        onImportDatasetUri = { uri, format, syncToCloud ->
                            viewModel.importDatasetFromUri(uri, format, syncToCloud, language)
                        },
                        onExportDatasetUri = { uri, format ->
                            viewModel.exportDatasetToUri(uri, format, language)
                        },
                        onCreateBackupSnapshot = { label, format ->
                            viewModel.createBackupSnapshot(label, format, language)
                        },
                        onSignOut = {
                            ttsManager.stop()
                            audioPlayer.stop()
                            signOutUser(credentialManager, scope)
                        },
                        onDeleteAccount = {
                            ttsManager.stop()
                            audioPlayer.stop()
                            viewModel.deleteAccountAndData {
                                signOutUser(credentialManager, scope)
                            }
                        }
                    )
                }
            }
        }
    }
}
