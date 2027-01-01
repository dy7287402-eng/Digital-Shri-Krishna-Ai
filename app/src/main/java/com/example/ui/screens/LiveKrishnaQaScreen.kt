package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ConversationTurn
import com.example.data.GitaDatasetRecord
import com.example.data.LiveQaAnswer
import com.example.data.LiveQaDefaults
import com.example.data.LiveQaMessage
import com.example.data.QaLanguage
import com.example.ui.QaUiState
import com.example.ui.theme.SacredGoldBright
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveKrishnaQaScreen(
    qaLanguage: QaLanguage,
    messages: List<LiveQaMessage>,
    qaState: QaUiState,
    conversations: List<ConversationTurn>,
    bookmarkKeys: Set<String>,
    isListening: Boolean,
    isSpeaking: Boolean,
    activeUtteranceTag: String?,
    partialSpeechText: String,
    onQaLanguageChange: (QaLanguage) -> Unit,
    onSendQuestion: (String) -> Unit,
    onMicToggle: () -> Unit,
    onReadAloud: (String, LiveQaAnswer) -> Unit,
    onReadHistoryAloud: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    onClearSession: () -> Unit,
    onToggleBookmark: (GitaDatasetRecord, Boolean) -> Unit,
    onRetryLast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by rememberSaveable { mutableStateOf("") }
    var showHistorySheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val isLoading = qaState is QaUiState.Loading
    val lastUserQuestion = remember(messages) {
        messages.lastOrNull { it.isUser }?.userText.orEmpty()
    }

    LaunchedEffect(messages.size, qaState) {
        val targetCount = messages.size +
            (if (isLoading) 1 else 0) +
            (if (qaState is QaUiState.Error) 1 else 0)
        if (targetCount > 0) {
            listState.animateScrollToItem(targetCount - 1)
        }
    }

    val submitCurrentInput = {
        val trimmed = inputText.trim()
        if (trimmed.isNotBlank() && !isLoading) {
            onSendQuestion(trimmed)
            inputText = ""
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 12.dp)
    ) {
        QaPortraitHeader(
            qaLanguage = qaLanguage,
            isListening = isListening,
            isSpeaking = isSpeaking,
            isLoading = isLoading,
            onNewSession = {
                onStopAudio()
                onClearSession()
            },
            onOpenHistory = { showHistorySheet = true }
        )

        Spacer(modifier = Modifier.height(6.dp))

        HonestIdentityBanner(qaLanguage = qaLanguage)

        Spacer(modifier = Modifier.height(6.dp))

        QaLanguageSelectorRow(
            selected = qaLanguage,
            onSelect = onQaLanguageChange
        )

        Spacer(modifier = Modifier.height(4.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(LiveQaDefaults.starterQuestions, key = { it.key }) { starter ->
                SuggestionChip(
                    onClick = {
                        if (!isLoading) onSendQuestion(starter.prompt(qaLanguage))
                    },
                    label = {
                        Text(
                            text = starter.label(qaLanguage),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        labelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("qa_starter_${starter.key}")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 12.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (messages.isEmpty() && !isLoading && qaState !is QaUiState.Error) {
                item(key = "qa_welcome_card") {
                    QaWelcomeCard(qaLanguage = qaLanguage)
                }
            }

            items(messages, key = { it.id }) { msg ->
                if (msg.isUser) {
                    QaUserBubble(text = msg.userText, mode = msg.mode)
                } else {
                    val answer = msg.answer
                    if (answer != null) {
                        val isThisSpeaking = isSpeaking && activeUtteranceTag == msg.id
                        QaAnswerCard(
                            messageId = msg.id,
                            answer = answer,
                            uiLanguage = qaLanguage,
                            bookmarkKeys = bookmarkKeys,
                            isThisSpeaking = isThisSpeaking,
                            onReadAloud = {
                                if (isThisSpeaking) onStopAudio()
                                else onReadAloud(msg.id, answer)
                            },
                            onToggleBookmark = onToggleBookmark
                        )
                    }
                }
            }

            if (isLoading) {
                item(key = "qa_loading") {
                    QaLoadingCard(qaLanguage = qaLanguage)
                }
            }

            if (qaState is QaUiState.Error) {
                item(key = "qa_error") {
                    QaErrorCard(
                        qaLanguage = qaLanguage,
                        errorMessage = qaState.message,
                        canRetry = lastUserQuestion.isNotBlank(),
                        onRetry = {
                            if (lastUserQuestion.isNotBlank()) onRetryLast(lastUserQuestion)
                        }
                    )
                }
            }
        }

        AnimatedVisibility(visible = isListening) {
            Surface(
                color = SacredGoldBright.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, SacredGoldBright.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = SacredGoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = partialSpeechText.ifBlank {
                            when (qaLanguage) {
                                QaLanguage.ENGLISH -> "Listening… speak your question clearly."
                                QaLanguage.SANSKRIT -> "शृणोमि… कृपया स्वप्रश्नं वदतु।"
                                QaLanguage.HINDI -> "सुन रहे हैं… कृपया अपना प्रश्न स्पष्ट रूप से बोलें।"
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        QaBottomComposer(
            inputText = inputText,
            qaLanguage = qaLanguage,
            isListening = isListening,
            isLoading = isLoading,
            onInputChange = { inputText = it },
            onSend = submitCurrentInput,
            onMicToggle = onMicToggle
        )

        Spacer(modifier = Modifier.height(6.dp))
    }

    if (showHistorySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            QaHistorySheetContent(
                qaLanguage = qaLanguage,
                conversations = conversations,
                isSpeaking = isSpeaking,
                activeUtteranceTag = activeUtteranceTag,
                onReadHistoryAloud = { tag, text ->
                    if (isSpeaking && activeUtteranceTag == tag) onStopAudio()
                    else onReadHistoryAloud(tag, text)
                },
                onClose = { showHistorySheet = false }
            )
        }
    }
}

@Composable
private fun QaPortraitHeader(
    qaLanguage: QaLanguage,
    isListening: Boolean,
    isSpeaking: Boolean,
    isLoading: Boolean,
    onNewSession: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val active = isListening || isSpeaking || isLoading
    val pulseTransition = rememberInfiniteTransition(label = "portrait_aura")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (active) 1.09f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_scale"
    )

    val statusText = when {
        isListening -> when (qaLanguage) {
            QaLanguage.ENGLISH -> "Listening to your voice…"
            QaLanguage.SANSKRIT -> "भवतः वाणीं शृणोमि…"
            QaLanguage.HINDI -> "आपकी वाणी सुनी जा रही है…"
        }
        isSpeaking -> when (qaLanguage) {
            QaLanguage.ENGLISH -> "Reading answer aloud…"
            QaLanguage.SANSKRIT -> "उत्तरं पठामि…"
            QaLanguage.HINDI -> "उत्तर पढ़कर सुनाया जा रहा है…"
        }
        isLoading -> when (qaLanguage) {
            QaLanguage.ENGLISH -> "Reflecting on Bhagavad Gita wisdom…"
            QaLanguage.SANSKRIT -> "गीताज्ञानं चिन्तयामि…"
            QaLanguage.HINDI -> "भगवद्गीता के ज्ञान पर चिंतन हो रहा है…"
        }
        else -> when (qaLanguage) {
            QaLanguage.ENGLISH -> "Ask any life question with verified Gita shlokas"
            QaLanguage.SANSKRIT -> "प्रमाणितगीताश्लोकैः सह प्रश्नं पृच्छतु"
            QaLanguage.HINDI -> "प्रमाणित गीता श्लोकों के साथ कोई भी प्रश्न पूछें"
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, SacredGoldBright.copy(alpha = if (active) 0.7f else 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(56.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    SacredGoldBright.copy(alpha = if (active) 0.55f else 0.28f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Image(
                    painter = painterResource(id = R.drawable.img_krishna_avatar_1797594331990),
                    contentDescription = "Digital portrait inspired by Shri Krishna",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(2.dp, SacredGoldBright, CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (qaLanguage) {
                        QaLanguage.ENGLISH -> "Shri Krishna Dialogue"
                        QaLanguage.SANSKRIT -> "श्रीकृष्ण संवादः"
                        QaLanguage.HINDI -> "श्रीकृष्ण संवाद"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SacredGoldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onNewSession,
                modifier = Modifier.testTag("qa_new_session_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddComment,
                    contentDescription = when (qaLanguage) {
                        QaLanguage.ENGLISH -> "Start new conversation"
                        QaLanguage.SANSKRIT -> "नूतनः संवादः"
                        QaLanguage.HINDI -> "नया संवाद शुरू करें"
                    },
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            IconButton(
                onClick = onOpenHistory,
                modifier = Modifier.testTag("qa_history_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = when (qaLanguage) {
                        QaLanguage.ENGLISH -> "Conversation history"
                        QaLanguage.SANSKRIT -> "संवाद-इतिहासः"
                        QaLanguage.HINDI -> "संवाद इतिहास"
                    },
                    tint = SacredGoldBright
                )
            }
        }
    }
}

@Composable
private fun HonestIdentityBanner(qaLanguage: QaLanguage) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = SacredGoldBright,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = when (qaLanguage) {
                    QaLanguage.ENGLISH -> "Educational guide inspired by Lord Krishna's Gita teachings. Original Sanskrit shlokas are shown separately from digital explanations."
                    QaLanguage.SANSKRIT -> "एषः भगवद्गीतोपदेशेभ्यः प्रेरितः शैक्षणिकः मार्गदर्शकः। मूलश्लोकाः व्याख्यानात् पृथक् दर्शिताः सन्ति।"
                    QaLanguage.HINDI -> "यह गीता उपदेशों से प्रेरित शैक्षणिक मार्गदर्शन है। मूल संस्कृत श्लोक डिजिटल व्याख्या व उदाहरणों से अलग दिखाए जाते हैं।"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QaLanguageSelectorRow(
    selected: QaLanguage,
    onSelect: (QaLanguage) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        QaLanguage.entries.forEach { lang ->
            val isSelected = lang == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(lang) },
                label = {
                    Text(
                        text = lang.nativeLabel,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SacredGoldBright.copy(alpha = 0.24f),
                    selectedLabelColor = SacredGoldBright
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    selectedBorderColor = SacredGoldBright,
                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("qa_lang_${lang.code}")
            )
        }
    }
}

@Composable
private fun QaWelcomeCard(qaLanguage: QaLanguage) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, SacredGoldBright.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = when (qaLanguage) {
                    QaLanguage.ENGLISH -> "Welcome, Seeker"
                    QaLanguage.SANSKRIT -> "स्वागतम्, जिज्ञासो"
                    QaLanguage.HINDI -> "स्वागत है, जिज्ञासु"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SacredGoldBright
            )
            Text(
                text = when (qaLanguage) {
                    QaLanguage.ENGLISH -> "Ask anything about life's purpose, karma, dharma, relationships, fear, anger, devotion, right decisions, or handling failure. Tap a topic above, type your question, or use the microphone. Follow-up questions remember this conversation."
                    QaLanguage.SANSKRIT -> "जीवनस्य उद्देश्यम्, कर्म, धर्मः, सम्बन्धाः, भयम्, क्रोधः, भक्तिः, निर्णयः वा विफलता — यत्किमपि पृच्छतु। प्रश्नं लिखतु अथवा ध्वनिना वदतु।"
                    QaLanguage.HINDI -> "जीवन का उद्देश्य, कर्म, धर्म, रिश्ते, भय, क्रोध, भक्ति, सही-गलत निर्णय या असफलता — कोई भी प्रश्न पूछें। ऊपर दिए विषय चुनें, लिखें या माइक से बोलें। अनुवर्ती प्रश्न इसी संवाद के संदर्भ को याद रखेंगे।"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun QaUserBubble(text: String, mode: String) {
    Row(
        horizontalArrangement = Arrangement.End,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (mode == "voice") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = SacredGoldBright,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Voice",
                            style = MaterialTheme.typography.labelSmall,
                            color = SacredGoldBright
                        )
                    }
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun QaAnswerCard(
    messageId: String,
    answer: LiveQaAnswer,
    uiLanguage: QaLanguage,
    bookmarkKeys: Set<String>,
    isThisSpeaking: Boolean,
    onReadAloud: () -> Unit,
    onToggleBookmark: (GitaDatasetRecord, Boolean) -> Unit
) {
    val payload = answer.payload
    val shloka = answer.verifiedShloka

    Surface(
        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, SacredGoldBright.copy(alpha = 0.38f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            // Header row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = when (answer.language) {
                        QaLanguage.ENGLISH -> "Digital Guidance (Inspired by Shri Krishna)"
                        QaLanguage.SANSKRIT -> "डिजिटल-मार्गदर्शनम् (श्रीकृष्णोपदेशप्रेरितम्)"
                        QaLanguage.HINDI -> "डिजिटल मार्गदर्शन (श्रीकृष्ण उपदेश प्रेरित)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = SacredGoldBright,
                    modifier = Modifier.weight(1f)
                )
                if (answer.citationLabel.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SacredGoldBright.copy(alpha = 0.18f),
                        border = BorderStroke(0.8.dp, SacredGoldBright.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = answer.citationLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SacredGoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (payload.isClarifyingQuestion && payload.clarifyingQuestion.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = when (answer.language) {
                                QaLanguage.ENGLISH -> "Clarifying Question"
                                QaLanguage.SANSKRIT -> "स्पष्टीकरणप्रश्नः"
                                QaLanguage.HINDI -> "स्पष्टीकरण के लिए प्रश्न"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = payload.clarifyingQuestion,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            } else {
                if (payload.isOutsideGita && payload.scopeNote.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = payload.scopeNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                if (payload.primaryLanguageReply.isNotBlank()) {
                    Text(
                        text = payload.primaryLanguageReply,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (shloka != null) {
                    val key = "ch${shloka.chapter_id}_v${shloka.shloka_number}"
                    val isBookmarked = key in bookmarkKeys
                    VerifiedShlokaBlock(
                        shloka = shloka,
                        language = answer.language,
                        isBookmarked = isBookmarked,
                        onToggleBookmark = { onToggleBookmark(shloka, isBookmarked) }
                    )
                }

                if (payload.hindiMeaning.isNotBlank()) {
                    QaSectionBlock(
                        icon = Icons.Rounded.MenuBook,
                        title = "सरल हिन्दी अर्थ (Simple Hindi Meaning)",
                        body = payload.hindiMeaning
                    )
                }

                if (payload.englishExplanation.isNotBlank()) {
                    QaSectionBlock(
                        icon = Icons.Rounded.Psychology,
                        title = "English Explanation",
                        body = payload.englishExplanation
                    )
                }

                if (payload.realLifeExample.isNotBlank()) {
                    QaSectionBlock(
                        icon = Icons.Rounded.Lightbulb,
                        title = when (answer.language) {
                            QaLanguage.ENGLISH -> "Practical Real-Life Example"
                            QaLanguage.SANSKRIT -> "व्यावहारिकम् उदाहरणम्"
                            QaLanguage.HINDI -> "व्यावहारिक उदाहरण (Practical Example)"
                        },
                        body = payload.realLifeExample
                    )
                }

                if (payload.dailyApplication.isNotBlank()) {
                    QaSectionBlock(
                        icon = Icons.Rounded.CheckCircle,
                        title = when (answer.language) {
                            QaLanguage.ENGLISH -> "How to Apply in Daily Life"
                            QaLanguage.SANSKRIT -> "दैनिकजीवने प्रयोगः"
                            QaLanguage.HINDI -> "दैनिक जीवन में उपयोग (Daily Application)"
                        },
                        body = payload.dailyApplication
                    )
                }

                if (payload.conclusion.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SacredGoldBright.copy(alpha = 0.12f),
                        border = BorderStroke(0.8.dp, SacredGoldBright.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = when (answer.language) {
                                    QaLanguage.ENGLISH -> "Conclusion"
                                    QaLanguage.SANSKRIT -> "निष्कर्षः"
                                    QaLanguage.HINDI -> "निष्कर्ष (Conclusion)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SacredGoldBright
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = payload.conclusion,
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (answer.showDistressBanner) {
                DistressCareBanner(language = if (uiLanguage == QaLanguage.ENGLISH) "en" else "hi")
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onReadAloud,
                    border = BorderStroke(
                        1.dp,
                        if (isThisSpeaking) MaterialTheme.colorScheme.error else SacredGoldBright.copy(alpha = 0.7f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isThisSpeaking) MaterialTheme.colorScheme.error else SacredGoldBright
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("qa_read_aloud_$messageId")
                ) {
                    Icon(
                        imageVector = if (isThisSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isThisSpeaking) {
                            when (answer.language) {
                                QaLanguage.ENGLISH -> "Stop Reading"
                                QaLanguage.SANSKRIT -> "विरामः"
                                QaLanguage.HINDI -> "पढ़ना रोकें"
                            }
                        } else {
                            when (answer.language) {
                                QaLanguage.ENGLISH -> "Read Answer Aloud"
                                QaLanguage.SANSKRIT -> "उच्चैः पठतु"
                                QaLanguage.HINDI -> "उत्तर सुनें"
                            }
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Text(
                    text = if (shloka != null) {
                        when (answer.language) {
                            QaLanguage.ENGLISH -> "Scripture • Digital commentary"
                            QaLanguage.SANSKRIT -> "मूलग्रन्थः • डिजिटलव्याख्या"
                            QaLanguage.HINDI -> "मूल श्लोक • डिजिटल व्याख्या"
                        }
                    } else {
                        when (answer.language) {
                            QaLanguage.ENGLISH -> "Digital reflection"
                            QaLanguage.SANSKRIT -> "डिजिटलचिन्तनम्"
                            QaLanguage.HINDI -> "डिजिटल चिंतन"
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun VerifiedShlokaBlock(
    shloka: GitaDatasetRecord,
    language: QaLanguage,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
        border = BorderStroke(1.2.dp, SacredGoldBright.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (language) {
                            QaLanguage.ENGLISH -> "Original Scripture • Bhagavad Gita ${shloka.chapter_id}.${shloka.shloka_number}"
                            QaLanguage.SANSKRIT -> "मूलश्लोकः • श्रीमद्भगवद्गीता ${shloka.chapter_id}.${shloka.shloka_number}"
                            QaLanguage.HINDI -> "मूल संस्कृत श्लोक • भगवद्गीता ${shloka.chapter_id}.${shloka.shloka_number}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = SacredGoldBright
                    )
                    if (shloka.chapter_name.isNotBlank()) {
                        Text(
                            text = shloka.chapter_name,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("qa_bookmark_${shloka.chapter_id}_${shloka.shloka_number}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark shloka",
                        tint = SacredGoldBright
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = shloka.sanskrit_text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (shloka.source_reference.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Verified Source: ${shloka.source_reference}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QaSectionBlock(
    icon: ImageVector,
    title: String,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SacredGoldBright,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = SacredGoldBright
            )
        }
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun QaLoadingCard(qaLanguage: QaLanguage) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, SacredGoldBright.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            CircularProgressIndicator(
                color = SacredGoldBright,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = when (qaLanguage) {
                    QaLanguage.ENGLISH -> "Finding relevant Bhagavad Gita shlokas and preparing your answer…"
                    QaLanguage.SANSKRIT -> "प्रासङ्गिकं गीताश्लोकम् अन्विष्यामि…"
                    QaLanguage.HINDI -> "प्रासंगिक गीता श्लोक खोजकर उत्तर तैयार किया जा रहा है…"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QaErrorCard(
    qaLanguage: QaLanguage,
    errorMessage: String,
    canRetry: Boolean,
    onRetry: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            if (canRetry) {
                OutlinedButton(
                    onClick = onRetry,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("qa_retry_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (qaLanguage) {
                            QaLanguage.ENGLISH -> "Retry"
                            QaLanguage.SANSKRIT -> "पुनः प्रयतताम्"
                            QaLanguage.HINDI -> "पुनः प्रयास करें"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QaBottomComposer(
    inputText: String,
    qaLanguage: QaLanguage,
    isListening: Boolean,
    isLoading: Boolean,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onMicToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, SacredGoldBright.copy(alpha = 0.45f)),
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = onMicToggle,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = if (isListening) SacredGoldBright else Color.Transparent,
                    contentColor = if (isListening) MaterialTheme.colorScheme.background else SacredGoldBright
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("qa_mic_button")
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    contentDescription = if (isListening) "Stop microphone" else "Ask by voice"
                )
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = onInputChange,
                placeholder = {
                    Text(
                        text = when (qaLanguage) {
                            QaLanguage.ENGLISH -> "Ask Shri Krishna…"
                            QaLanguage.SANSKRIT -> "श्रीकृष्णं पृच्छतु…"
                            QaLanguage.HINDI -> "श्रीकृष्ण से पूछें…"
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("qa_input_field")
            )

            FilledIconButton(
                onClick = onSend,
                enabled = inputText.isNotBlank() && !isLoading,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = SacredGoldBright,
                    contentColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("qa_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send question"
                )
            }
        }
    }
}

@Composable
private fun QaHistorySheetContent(
    qaLanguage: QaLanguage,
    conversations: List<ConversationTurn>,
    isSpeaking: Boolean,
    activeUtteranceTag: String?,
    onReadHistoryAloud: (String, String) -> Unit,
    onClose: () -> Unit
) {
    val dateFormat = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 240.dp, max = 560.dp)
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = SacredGoldBright
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when (qaLanguage) {
                    QaLanguage.ENGLISH -> "Conversation History"
                    QaLanguage.SANSKRIT -> "संवाद-इतिहासः"
                    QaLanguage.HINDI -> "संवाद इतिहास"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SacredGoldBright,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("qa_history_close")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close history"
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (conversations.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 36.dp)
            ) {
                Text(
                    text = when (qaLanguage) {
                        QaLanguage.ENGLISH -> "No saved questions yet. Your conversations will appear here."
                        QaLanguage.SANSKRIT -> "अद्यावधि कोऽपि संवादः न संगृहीतः।"
                        QaLanguage.HINDI -> "अभी तक कोई संवाद सहेजा नहीं गया है। आपके प्रश्न यहाँ दिखेंगे।"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(conversations, key = { it.id.ifBlank { "${it.userMessage}_${it.createdAt}" } }) { turn ->
                    var expanded by remember { mutableStateOf(false) }
                    val tag = "hist_${turn.id.ifBlank { turn.userMessage.hashCode().toString() }}"
                    val isThisSpeaking = isSpeaking && activeUtteranceTag == tag
                    val dateLabel = turn.createdAt?.toDate()?.let { dateFormat.format(it) } ?: ""

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = !expanded }
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = turn.userMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = if (expanded) "Collapse" else "Expand",
                                    tint = SacredGoldBright
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (turn.citedShloka.isNotBlank()) {
                                    Text(
                                        text = turn.citedShloka,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SacredGoldBright
                                    )
                                }
                                if (dateLabel.isNotBlank()) {
                                    Text(
                                        text = dateLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (expanded) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                Text(
                                    text = turn.krishnaReply,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                TextButton(
                                    onClick = { onReadHistoryAloud(tag, turn.krishnaReply) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isThisSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                        contentDescription = null,
                                        tint = SacredGoldBright,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isThisSpeaking) "Stop" else when (qaLanguage) {
                                            QaLanguage.ENGLISH -> "Read Aloud"
                                            QaLanguage.SANSKRIT -> "उच्चैः पठतु"
                                            QaLanguage.HINDI -> "सुनें"
                                        },
                                        color = SacredGoldBright
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
