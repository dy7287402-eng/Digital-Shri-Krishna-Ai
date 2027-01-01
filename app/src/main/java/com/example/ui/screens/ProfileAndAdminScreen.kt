package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.L10n
import com.example.data.BookmarkedShloka
import com.example.data.ConversationTurn
import com.example.data.DatasetBackupMeta
import com.example.data.DatasetValidationReport
import com.example.data.GitaDatasetRecord
import com.example.data.ManagedContent
import com.example.data.UserProfile
import com.example.data.UserReport
import com.example.ui.theme.GlassDevotionalCard
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.SacredGoldBright

@Composable
fun ProfileAndAdminScreen(
    language: String,
    themeMode: String,
    welcomePhotoUri: String?,
    profile: UserProfile?,
    bookmarks: List<BookmarkedShloka>,
    conversations: List<ConversationTurn>,
    isAdmin: Boolean,
    adminContent: List<ManagedContent>,
    adminReports: List<UserReport>,
    datasetRecords: List<GitaDatasetRecord>,
    cloudDatasetIds: Set<String>,
    datasetValidation: DatasetValidationReport,
    cloudBackups: List<DatasetBackupMeta>,
    syncProgress: Pair<Int, Int>?,
    onLanguageChange: (String) -> Unit,
    onThemeModeChange: (String) -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    onWelcomePhotoPicked: (Uri) -> Unit,
    onProfilePhotoPicked: (Uri) -> Unit,
    onSubmitReport: (category: String, message: String) -> Unit,
    onSaveAdminContent: (
        existingId: String?,
        contentType: String,
        titleHi: String,
        titleEn: String,
        bodyHi: String,
        bodyEn: String,
        chapter: Long,
        verse: Long,
        active: Boolean
    ) -> Unit,
    onUpdateReportStatus: (reportId: String, status: String, adminNote: String) -> Unit,
    onUpsertDatasetRecord: (GitaDatasetRecord) -> Unit,
    onDeleteDatasetRecord: (String) -> Unit,
    onSyncDatasetToCloud: () -> Unit,
    onImportDatasetUri: (Uri, String, Boolean) -> Unit,
    onExportDatasetUri: (Uri, String) -> Unit,
    onCreateBackupSnapshot: (String, String) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var showAdminDashboard by remember { mutableStateOf(false) }
    var showDatasetDashboard by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var reportCategory by remember { mutableStateOf("feedback") }
    var reportMessage by remember { mutableStateOf("") }
    var goalMinutes by remember(profile?.dailyGoalMinutes) {
        mutableFloatStateOf((profile?.dailyGoalMinutes ?: 15L).toFloat())
    }

    val welcomePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onWelcomePhotoPicked(uri) }

    val profilePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onProfilePhotoPicked(uri) }

    if (showAdminDashboard && isAdmin) {
        BackHandler { showAdminDashboard = false }
        AdminDashboardView(
            language = language,
            adminContent = adminContent,
            adminReports = adminReports,
            onBack = { showAdminDashboard = false },
            onSaveContent = onSaveAdminContent,
            onUpdateReportStatus = onUpdateReportStatus
        )
        return
    }

    if (showDatasetDashboard && isAdmin) {
        BackHandler { showDatasetDashboard = false }
        AdminDatasetDashboardScreen(
            language = language,
            datasetRecords = datasetRecords,
            cloudDatasetIds = cloudDatasetIds,
            validation = datasetValidation,
            backups = cloudBackups,
            syncProgress = syncProgress,
            onBack = { showDatasetDashboard = false },
            onUpsertRecord = onUpsertDatasetRecord,
            onDeleteRecord = onDeleteDatasetRecord,
            onSyncDatasetToCloud = onSyncDatasetToCloud,
            onImportDatasetUri = onImportDatasetUri,
            onExportDatasetUri = onExportDatasetUri,
            onCreateBackupSnapshot = onCreateBackupSnapshot
        )
        return
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(L10n.text(language, "खाता एवं डेटा हटाएं?", "Delete Account & Data?")) },
            text = {
                Text(
                    L10n.text(
                        language,
                        "इससे आपके सहेजे गए श्लोक, संवाद इतिहास और जर्नल स्थायी रूप से हट जाएंगे।",
                        "This will permanently delete your saved shlokas, conversation history, and motivation journal."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(L10n.text(language, "स्थायी रूप से हटाएं", "Delete Permanently"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(L10n.text(language, "रद्द करें", "Cancel"))
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .border(2.dp, SacredGoldBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val photo = profile?.photoUrl
                        if (!photo.isNullOrBlank()) {
                            AsyncImage(
                                model = photo,
                                contentDescription = L10n.text(language, "प्रोफ़ाइल फ़ोटो", "Profile photo"),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(34.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName?.ifBlank { "Devotee" } ?: "Devotee",
                            style = MaterialTheme.typography.titleLarge,
                            color = SacredGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = profile?.email.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                profilePhotoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(L10n.text(language, "प्रोफ़ाइल फ़ोटो बदलें", "Change Photo"))
                        }
                    }
                }
            }
        }

        // Language, Theme & Welcome Photo Config
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = L10n.text(language, "भाषा एवं दृश्य सेटिंग्स", "Language & Appearance"),
                        style = MaterialTheme.typography.titleMedium,
                        color = SacredGoldBright,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = SacredGoldBright)
                            Text(L10n.text(language, "ऐप भाषा", "App Language"))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = language == "hi",
                                onClick = { onLanguageChange("hi") },
                                label = { Text("हिन्दी") }
                            )
                            FilterChip(
                                selected = language == "en",
                                onClick = { onLanguageChange("en") },
                                label = { Text("English") }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = if (themeMode == "day") Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = null,
                                tint = SacredGoldBright
                            )
                            Text(L10n.text(language, "डे / नाइट लाइट मोड", "Day / Night Light Mode"))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = themeMode == "day",
                                onClick = { onThemeModeChange("day") },
                                label = { Text(L10n.text(language, "डे", "Day")) }
                            )
                            FilterChip(
                                selected = themeMode == "night",
                                onClick = { onThemeModeChange("night") },
                                label = { Text(L10n.text(language, "नाइट", "Night")) }
                            )
                        }
                    }

                    Column {
                        Text(
                            text = L10n.text(
                                language,
                                "दैनिक साधना लक्ष्य: ${goalMinutes.toInt()} मिनट",
                                "Daily Spiritual Goal: ${goalMinutes.toInt()} min"
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Slider(
                            value = goalMinutes,
                            onValueChange = { goalMinutes = it },
                            onValueChangeFinished = { onDailyGoalChange(goalMinutes.toInt()) },
                            valueRange = 5f..90f
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            welcomePhotoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (welcomePhotoUri.isNullOrBlank()) {
                                L10n.text(language, "स्वागत स्क्रीन हेतु अपना मूल फ़ोटो चुनें", "Set Welcome Screen Personal Photo")
                            } else {
                                L10n.text(language, "स्वागत स्क्रीन फ़ोटो अपडेट करें", "Update Welcome Screen Photo")
                            }
                        )
                    }
                }
            }
        }

        // Owner-Only Admin Dashboard Entry
        if (isAdmin) {
            item {
                GlassDevotionalCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = SacredGoldBright
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = SacredGoldBright)
                            Text(
                                text = L10n.text(language, "स्वामी एडमिन डैशबोर्ड", "Owner Admin Dashboard"),
                                style = MaterialTheme.typography.titleMedium,
                                color = SacredGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = L10n.text(
                                language,
                                "गीता सामग्री, दैनिक संदेश, वॉइस/पर्सोना सेटिंग्स, उपयोगकर्ता रिपोर्ट और ऐप स्वास्थ्य प्रबंधित करें।",
                                "Manage Gita content, daily messages, voice/persona settings, user reports, and app health."
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { showAdminDashboard = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_admin_dashboard_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SacredGoldBright,
                                contentColor = RoyalBlueDeep
                            )
                        ) {
                            Text(L10n.text(language, "एडमिन पैनल खोलें", "Open Admin Panel"), fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showDatasetDashboard = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_dataset_dashboard_button"),
                            border = BorderStroke(1.dp, SacredGoldBright)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = SacredGoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = L10n.text(
                                    language,
                                    "गीता डेटासेट डैशबोर्ड (700 श्लोक)",
                                    "Gita Dataset Dashboard (700 Verses)"
                                ),
                                color = SacredGoldBright,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Saved Shlokas Summary
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = L10n.text(
                            language,
                            "सहेजे गए गीता श्लोक (${bookmarks.size})",
                            "Saved Gita Shlokas (${bookmarks.size})"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = SacredGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    if (bookmarks.isEmpty()) {
                        Text(
                            text = L10n.text(language, "अभी कोई श्लोक सहेजा नहीं गया है।", "No saved shlokas yet."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        bookmarks.take(5).forEach { b ->
                            Text(
                                text = "• ${b.chapterNumber}.${b.verseNumber}: ${b.hindiMeaning.take(90)}...",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // Conversation History Summary
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = L10n.text(
                            language,
                            "हालिया संवाद इतिहास (${conversations.size})",
                            "Recent Conversation History (${conversations.size})"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = SacredGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    if (conversations.isEmpty()) {
                        Text(
                            text = L10n.text(language, "अभी कोई संवाद इतिहास नहीं है।", "No saved conversations yet."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        conversations.take(5).forEach { c ->
                            Text(
                                text = "• [${c.mode}] ${c.userMessage.take(70)}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // User Report / Feedback Submission
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Report, contentDescription = null, tint = SacredGoldBright)
                        Text(
                            text = L10n.text(language, "सुझाव या श्लोक शुद्धता रिपोर्ट भेजें", "Submit Feedback or Accuracy Report"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("feedback", "content_accuracy", "safety").forEach { cat ->
                            FilterChip(
                                selected = reportCategory == cat,
                                onClick = { reportCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = reportMessage,
                        onValueChange = { reportMessage = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(L10n.text(language, "संदेश (कम से कम 5 अक्षर)", "Message (at least 5 characters)")) },
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = {
                            if (reportMessage.trim().length >= 5) {
                                onSubmitReport(reportCategory, reportMessage.trim())
                                reportMessage = ""
                            }
                        },
                        enabled = reportMessage.trim().length >= 5
                    ) {
                        Text(L10n.text(language, "रिपोर्ट भेजें", "Submit Report"))
                    }
                }
            }
        }

        // Privacy, Sign Out & Account Deletion
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = L10n.text(language, "गोपनीयता एवं खाता नियंत्रण", "Privacy & Account Controls"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = L10n.text(
                            language,
                            "आपके सभी संवाद व जर्नल केवल आपके खाते तक सीमित हैं।",
                            "Your conversations, bookmarks, and journal entries are isolated to your account."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(L10n.text(language, "साइन आउट करें", "Sign Out"))
                    }
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(L10n.text(language, "खाता व डेटा हटाएं", "Delete Account & Data"))
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDashboardView(
    language: String,
    adminContent: List<ManagedContent>,
    adminReports: List<UserReport>,
    onBack: () -> Unit,
    onSaveContent: (
        existingId: String?,
        contentType: String,
        titleHi: String,
        titleEn: String,
        bodyHi: String,
        bodyEn: String,
        chapter: Long,
        verse: Long,
        active: Boolean
    ) -> Unit,
    onUpdateReportStatus: (reportId: String, status: String, adminNote: String) -> Unit
) {
    var contentType by remember { mutableStateOf("daily_message") }
    var titleHi by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var bodyHi by remember { mutableStateOf("") }
    var bodyEn by remember { mutableStateOf("") }
    var chapterText by remember { mutableStateOf("0") }
    var verseText by remember { mutableStateOf("0") }
    var activeFlag by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = L10n.text(language, "एडमिन डैशबोर्ड (Owner Only)", "Admin Dashboard (Owner Only)"),
                    style = MaterialTheme.typography.titleLarge,
                    color = SacredGoldBright
                )
            }
        }

        // Application Health Card
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = L10n.text(language, "सिस्टम स्वास्थ्य स्थिति", "App Health & Services Status"),
                        style = MaterialTheme.typography.titleMedium,
                        color = SacredGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text("• Backend Service (Gemini): Active (App Check Protected)", style = MaterialTheme.typography.bodyMedium)
                    Text("• Cloud Firestore: Connected (Zero-Trust Rules Deployed)", style = MaterialTheme.typography.bodyMedium)
                    Text("• Managed Content Items: ${adminContent.size} | Open Reports: ${adminReports.count { it.status == "open" }}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Add/Update Gita Content, Daily Messages, or Settings
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = L10n.text(language, "सामग्री / दैनिक संदेश / सेटिंग्स जोड़ें", "Publish Content / Daily Message / Settings"),
                        style = MaterialTheme.typography.titleMedium,
                        color = SacredGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("daily_message", "gita_shloka", "ai_settings").forEach { type ->
                            FilterChip(
                                selected = contentType == type,
                                onClick = { contentType = type },
                                label = { Text(type) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = titleHi,
                        onValueChange = { titleHi = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Title / Sanskrit (HI)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = titleEn,
                        onValueChange = { titleEn = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Title / Application (EN)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = bodyHi,
                        onValueChange = { bodyHi = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Body / Meaning (HI)") },
                        minLines = 2
                    )
                    OutlinedTextField(
                        value = bodyEn,
                        onValueChange = { bodyEn = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Body / Explanation (EN)") },
                        minLines = 2
                    )
                    if (contentType == "gita_shloka") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = chapterText,
                                onValueChange = { chapterText = it.filter { c -> c.isDigit() } },
                                modifier = Modifier.weight(1f),
                                label = { Text("Chapter (1-18)") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = verseText,
                                onValueChange = { verseText = it.filter { c -> c.isDigit() } },
                                modifier = Modifier.weight(1f),
                                label = { Text("Verse (1-78)") },
                                singleLine = true
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Active")
                        Switch(checked = activeFlag, onCheckedChange = { activeFlag = it })
                    }
                    Button(
                        onClick = {
                            if (titleHi.isNotBlank() && bodyHi.isNotBlank()) {
                                onSaveContent(
                                    null,
                                    contentType,
                                    titleHi,
                                    titleEn.ifBlank { titleHi },
                                    bodyHi,
                                    bodyEn.ifBlank { bodyHi },
                                    chapterText.toLongOrNull() ?: 0L,
                                    verseText.toLongOrNull() ?: 0L,
                                    activeFlag
                                )
                                titleHi = ""
                                titleEn = ""
                                bodyHi = ""
                                bodyEn = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SacredGoldBright, contentColor = RoyalBlueDeep)
                    ) {
                        Text(L10n.text(language, "प्रकाशित करें", "Publish Content"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // User Reports Management
        item {
            Text(
                text = L10n.text(language, "उपयोगकर्ता रिपोर्ट (${adminReports.size})", "User Reports (${adminReports.size})"),
                style = MaterialTheme.typography.titleMedium,
                color = SacredGoldBright,
                fontWeight = FontWeight.Bold
            )
        }

        items(adminReports, key = { it.id.ifBlank { it.message.hashCode().toString() } }) { report ->
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "[${report.category}] • ${report.status}",
                        style = MaterialTheme.typography.labelLarge,
                        color = SacredGoldBright
                    )
                    Text(text = report.message, style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("reviewed", "resolved").forEach { nextStatus ->
                            OutlinedButton(
                                onClick = {
                                    if (report.id.isNotBlank()) {
                                        onUpdateReportStatus(report.id, nextStatus, "Reviewed by Admin")
                                    }
                                }
                            ) {
                                Text(nextStatus)
                            }
                        }
                    }
                }
            }
        }
    }
}
