package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.L10n
import com.example.data.BhagavadGitaRepository
import com.example.data.GuidanceTopic
import com.example.data.ManagedContent
import com.example.ui.AiResponseState
import com.example.ui.ChatBubble
import com.example.ui.components.KrishnaAvatarCard
import com.example.ui.theme.GlassDevotionalCard
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.SacredGoldBright

@Composable
fun HomeAndGuidanceScreen(
    language: String,
    activeMode: String,
    activeTopicKey: String,
    aiState: AiResponseState,
    chatMessages: List<ChatBubble>,
    managedContent: List<ManagedContent>,
    isSpeaking: Boolean,
    isListening: Boolean,
    isMuted: Boolean,
    onModeSelected: (String) -> Unit,
    onMicToggle: () -> Unit,
    onMuteToggle: () -> Unit,
    onReplay: () -> Unit,
    onStopAudio: () -> Unit,
    onClearChat: () -> Unit,
    onSendPrompt: (prompt: String, topicKey: String, topicContext: String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var selectedTopic by remember(activeTopicKey) {
        mutableStateOf(
            BhagavadGitaRepository.guidanceTopics.find { it.key == activeTopicKey }
                ?: BhagavadGitaRepository.guidanceTopics.first()
        )
    }

    val dailyAdminMessage = remember(managedContent) {
        managedContent.firstOrNull { it.contentType == "daily_message" && it.active }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Daily Krishna Message Banner
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SacredGoldBright
                        )
                        Text(
                            text = if (dailyAdminMessage != null) {
                                L10n.text(language, dailyAdminMessage.titleHi, dailyAdminMessage.titleEn)
                            } else {
                                L10n.text(language, "आज का श्रीकृष्ण संदेश", "Today's Krishna Wisdom")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = SacredGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (dailyAdminMessage != null) {
                            L10n.text(language, dailyAdminMessage.bodyHi, dailyAdminMessage.bodyEn)
                        } else {
                            L10n.text(
                                language,
                                "“कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।” — आज केवल अपने कर्तव्य पर शांत मन से ध्यान दें, परिणाम की चिंता छोड़कर श्रेष्ठ प्रयास करें।",
                                "Focus wholeheartedly on your righteous action today without anxiety over results (BG 2.47)."
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Digital 3D Krishna Avatar + Voice/Live Controls
        item {
            KrishnaAvatarCard(
                language = language,
                activeMode = activeMode,
                isSpeaking = isSpeaking,
                isListening = isListening,
                isMuted = isMuted,
                isGenerating = aiState is AiResponseState.Loading || aiState is AiResponseState.Streaming,
                onModeSelected = onModeSelected,
                onMicToggle = onMicToggle,
                onMuteToggle = onMuteToggle,
                onReplay = onReplay,
                onStop = onStopAudio
            )
        }

        // 9 Life Guidance Sections
        item {
            Column {
                Text(
                    text = L10n.text(language, "जीवन मार्गदर्शन विषय (9 विशेष क्षेत्र)", "Life Guidance Topics (9 Areas)"),
                    style = MaterialTheme.typography.titleLarge,
                    color = SacredGoldBright,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(BhagavadGitaRepository.guidanceTopics, key = { it.key }) { topic ->
                        GuidanceTopicChipCard(
                            topic = topic,
                            language = language,
                            isSelected = selectedTopic.key == topic.key,
                            onSelect = {
                                selectedTopic = topic
                                inputText = L10n.text(language, topic.seedPromptHi, topic.seedPromptEn)
                            }
                        )
                    }
                }
            }
        }

        // Selected Topic Preview + Ask Button
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Psychology,
                                contentDescription = null,
                                tint = SacredGoldBright
                            )
                            Text(
                                text = L10n.text(language, selectedTopic.titleHi, selectedTopic.titleEn),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (chatMessages.isNotEmpty()) {
                            IconButton(onClick = onClearChat) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = L10n.text(language, "संवाद साफ़ करें", "Clear chat")
                                )
                            }
                        }
                    }

                    Text(
                        text = "${L10n.text(language, selectedTopic.subtitleHi, selectedTopic.subtitleEn)} (${selectedTopic.recommendedShloka})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("krishna_prompt_input"),
                        label = {
                            Text(
                                L10n.text(
                                    language,
                                    "अपनी स्थिति या प्रश्न लिखें...",
                                    "Share your situation or question..."
                                )
                            )
                        },
                        maxLines = 4,
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                inputText = L10n.text(language, selectedTopic.seedPromptHi, selectedTopic.seedPromptEn)
                            }
                        ) {
                            Text(L10n.text(language, "सुझाया प्रश्न भरें", "Use Sample Question"))
                        }

                        Button(
                            onClick = {
                                val textToSend = inputText.trim()
                                if (textToSend.isNotEmpty()) {
                                    inputText = ""
                                    onSendPrompt(
                                        textToSend,
                                        selectedTopic.key,
                                        L10n.text(language, selectedTopic.titleHi, selectedTopic.titleEn)
                                    )
                                }
                            },
                            enabled = inputText.isNotBlank() && aiState !is AiResponseState.Loading,
                            modifier = Modifier.testTag("send_krishna_prompt_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SacredGoldBright,
                                contentColor = RoyalBlueDeep
                            )
                        ) {
                            Text(
                                text = L10n.text(language, "मार्गदर्शन लें", "Ask Krishna"),
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Streaming / Loading / Error state
        when (aiState) {
            is AiResponseState.Loading -> {
                item {
                    GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = SacredGoldBright)
                            Text(
                                text = L10n.text(
                                    language,
                                    "श्रीकृष्ण गीता के ज्ञान से उत्तर तैयार कर रहा है...",
                                    "Digital Certification is reflecting with Bhagavad Gita wisdom..."
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            is AiResponseState.Streaming -> {
                item {
                    GlassDevotionalCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = SacredGoldBright
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = L10n.text(language, "श्रीकृष्ण (लाइव स्ट्रीमिंग)", "Digital Certification (Streaming)"),
                                style = MaterialTheme.typography.labelLarge,
                                color = SacredGoldBright
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = aiState.text,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }

            is AiResponseState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            else -> Unit
        }

        // Conversation Messages
        items(chatMessages.reversed(), key = { it.id }) { bubble ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassDevotionalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (bubble.isUser) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                    }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (bubble.isUser) {
                                L10n.text(language, "आप", "You")
                            } else {
                                "Digital Certification"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (bubble.isUser) MaterialTheme.colorScheme.onPrimaryContainer else SacredGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = bubble.text,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                if (bubble.showDistressBanner) {
                    DistressCareBanner(language = language)
                }
            }
        }
    }
}

@Composable
private fun GuidanceTopicChipCard(
    topic: GuidanceTopic,
    language: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) SacredGoldBright.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) SacredGoldBright else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .width(210.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = L10n.text(language, topic.titleHi, topic.titleEn),
                style = MaterialTheme.typography.titleMedium,
                color = if (isSelected) SacredGoldBright else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = L10n.text(language, topic.subtitleHi, topic.subtitleEn),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = topic.recommendedShloka,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

@Composable
fun DistressCareBanner(language: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    text = L10n.text(
                        language,
                        "आपका जीवन अमूल्य है — कृपया सहायता लें",
                        "Your Life Matters — Please Reach Out for Support"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = L10n.text(
                    language,
                    "आध्यात्मिक मार्गदर्शन चिकित्सा या मानसिक स्वास्थ्य देखभाल का विकल्प नहीं है। कृपया किसी विश्वसनीय परिजन, मित्र और योग्य मानसिक स्वास्थ्य विशेषज्ञ से तुरंत बात करें।\n• Tele-MANAS (भारत): 14416 या 1800-891-4416\n• Kiran हेल्पलाइन: 1800-599-0019",
                    "Spiritual guidance is not a substitute for medical or mental health care. Please contact a trusted loved one and a qualified mental health professional right away.\n• Tele-MANAS (India): 14416 or 1800-891-4416\n• Kiran Helpline: 1800-599-0019"
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
