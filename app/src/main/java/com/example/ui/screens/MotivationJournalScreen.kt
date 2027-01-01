package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.DevotionalNotifier
import com.example.core.L10n
import com.example.data.BhagavadGitaRepository
import com.example.data.JournalEntry
import com.example.data.ManagedContent
import com.example.ui.theme.GlassDevotionalCard
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.SacredGoldBright
import java.util.Calendar

@Composable
fun MotivationJournalScreen(
    language: String,
    notificationsEnabled: Boolean,
    journalEntries: List<JournalEntry>,
    managedContent: List<ManagedContent>,
    onToggleNotifications: (Boolean) -> Unit,
    onAddJournal: (title: String, reflection: String, mood: String, promptType: String) -> Unit,
    onDeleteJournal: (String) -> Unit
) {
    val context = LocalContext.current
    var titleInput by remember { mutableStateOf("") }
    var reflectionInput by remember { mutableStateOf("") }
    var selectedPromptType by remember { mutableStateOf("journal") }
    var selectedMood by remember { mutableStateOf("peaceful") }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleNotifications(granted)
        if (granted) {
            DevotionalNotifier.sendReminderNotification(
                context,
                L10n.text(language, "श्रीकृष्ण दैनिक प्रेरणा", "Daily Krishna Motivation"),
                L10n.text(
                    language,
                    "दैनिक गीता श्लोक एवं आत्मचिंतन रिमाइंडर सक्रिय हो गया है।",
                    "Daily Bhagavad Gita wisdom reminders are now active."
                )
            )
        }
    }

    val dayIndex = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val dailyShloka = remember(dayIndex) {
        val list = BhagavadGitaRepository.verifiedShlokas
        list[dayIndex % list.size]
    }
    val adminMessages = remember(managedContent) {
        managedContent.filter { it.contentType == "daily_message" && it.active }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = L10n.text(language, "दैनिक प्रेरणा एवं चिंतन जर्नल", "Daily Motivation & Journal"),
                style = MaterialTheme.typography.headlineMedium,
                color = SacredGoldBright
            )
        }

        // Notification Reminder Card
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = SacredGoldBright)
                        Column {
                            Text(
                                text = L10n.text(language, "दैनिक प्रेरणा रिमाइंडर", "Daily Wisdom Reminders"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = L10n.text(
                                    language,
                                    "प्रातः व रात्रि चिंतन सूचना (आपकी अनुमति से)",
                                    "Morning & night reflection alerts with permission"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onToggleNotifications(enable)
                                if (enable) {
                                    DevotionalNotifier.sendReminderNotification(
                                        context,
                                        L10n.text(language, "श्रीकृष्ण दैनिक प्रेरणा", "Daily Krishna Motivation"),
                                        L10n.text(
                                            language,
                                            "आज का संदेश: शांत मन से श्रेष्ठ कर्म करें।",
                                            "Today's wisdom: Act calmly and wholeheartedly."
                                        )
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }

        // Daily Pillars: Morning Motivation, Night Reflection, Positive Thinking, Daily Life Lesson
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = SacredGoldBright)
                        Text(
                            text = L10n.text(language, "प्रातः प्रेरणा (Morning Motivation)", "Morning Motivation"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = adminMessages.firstOrNull()?.let { L10n.text(language, it.bodyHi, it.bodyEn) }
                            ?: L10n.text(
                                language,
                                "आज का दिन भय और तुलना से मुक्त होकर एक नया सार्थक प्रयास करने का अवसर है। अपने कर्म को पूरी निष्ठा से करें।",
                                "Today is a fresh chance to act with courage, free from fear and comparison."
                            ),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.LightMode, contentDescription = null, tint = SacredGoldBright)
                        Text(
                            text = L10n.text(language, "सकारात्मक सोच एवं दैनिक जीवन पाठ", "Positive Thinking & Life Lesson"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = L10n.text(language, dailyShloka.practicalApplicationHi, dailyShloka.practicalApplicationEn),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Text(
                            text = L10n.text(language, "रात्रि आत्मचिंतन (Night Reflection)", "Night Reflection"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = L10n.text(
                            language,
                            "सोने से पहले दिन के 3 आभार लिखें और जो बातें आपके नियंत्रण में नहीं थीं उन्हें शांतिपूर्वक जाने दें।",
                            "Before sleep, write 3 moments of gratitude and peacefully release what was outside your control."
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Daily Gita Shloka
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = L10n.text(
                            language,
                            "आज का गीता श्लोक (${dailyShloka.chapter}.${dailyShloka.verse})",
                            "Daily Gita Shloka (${dailyShloka.chapter}.${dailyShloka.verse})"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = SacredGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(text = dailyShloka.sanskrit, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(text = dailyShloka.hindiMeaning, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Personal Motivation Journal Form
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = L10n.text(language, "व्यक्तिगत प्रेरणा जर्नल लिखें", "Write Personal Motivation Journal"),
                        style = MaterialTheme.typography.titleMedium,
                        color = SacredGoldBright,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "morning" to L10n.text(language, "प्रातः", "Morning"),
                            "night" to L10n.text(language, "रात्रि", "Night"),
                            "lesson" to L10n.text(language, "सीख", "Lesson"),
                            "journal" to L10n.text(language, "जर्नल", "Journal")
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = selectedPromptType == key,
                                onClick = { selectedPromptType = key },
                                label = { Text(label) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_title_input"),
                        label = { Text(L10n.text(language, "शीर्षक", "Title")) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = reflectionInput,
                        onValueChange = { reflectionInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_reflection_input"),
                        label = { Text(L10n.text(language, "आज का चिंतन और संकल्प...", "Today's reflection and intention...")) },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "peaceful" to L10n.text(language, "शांत", "Peaceful"),
                            "grateful" to L10n.text(language, "कृतज्ञ", "Grateful"),
                            "hopeful" to L10n.text(language, "आशावान", "Hopeful")
                        ).forEach { (moodKey, moodLabel) ->
                            FilterChip(
                                selected = selectedMood == moodKey,
                                onClick = { selectedMood = moodKey },
                                label = { Text(moodLabel) }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (titleInput.isNotBlank() && reflectionInput.isNotBlank()) {
                                onAddJournal(titleInput, reflectionInput, selectedMood, selectedPromptType)
                                titleInput = ""
                                reflectionInput = ""
                            }
                        },
                        enabled = titleInput.isNotBlank() && reflectionInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_journal_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SacredGoldBright,
                            contentColor = RoyalBlueDeep
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(L10n.text(language, "जर्नल सहेजें", "Save Reflection"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (journalEntries.isEmpty()) {
            item {
                GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = L10n.text(
                            language,
                            "अभी कोई जर्नल प्रविष्टि नहीं है। ऊपर अपना पहला दैनिक चिंतन सहेजें।",
                            "No journal entries yet. Save your first daily reflection above."
                        ),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(journalEntries, key = { it.id.ifBlank { it.title + (it.createdAt?.seconds ?: 0L) } }) { entry ->
                GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = SacredGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(text = entry.reflection, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${entry.promptType} • ${entry.mood}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        if (entry.id.isNotBlank()) {
                            IconButton(onClick = { onDeleteJournal(entry.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = L10n.text(language, "हटाएं", "Delete entry")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
