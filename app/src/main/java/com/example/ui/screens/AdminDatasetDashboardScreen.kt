package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.L10n
import com.example.data.BhagavadGitaRepository
import com.example.data.DatasetBackupMeta
import com.example.data.DatasetValidationReport
import com.example.data.GitaDatasetRecord
import com.example.ui.theme.GlassDevotionalCard
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.SacredGoldBright
import com.example.ui.theme.SaffronPrimary
import java.text.SimpleDateFormat
import java.util.Locale

private enum class DatasetStatusFilter(val labelHi: String, val labelEn: String) {
    ALL("सभी", "All"),
    MISSING_BHAVARTH("भावार्थ लंबित", "Missing Bhavarth"),
    INCOMPLETE("अपूर्ण", "Incomplete"),
    DUPLICATE("डुप्लिकेट", "Duplicates")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDatasetDashboardScreen(
    language: String,
    datasetRecords: List<GitaDatasetRecord>,
    cloudDatasetIds: Set<String>,
    validation: DatasetValidationReport,
    backups: List<DatasetBackupMeta>,
    syncProgress: Pair<Int, Int>?,
    onBack: () -> Unit,
    onUpsertRecord: (GitaDatasetRecord) -> Unit,
    onDeleteRecord: (String) -> Unit,
    onSyncDatasetToCloud: () -> Unit,
    onImportDatasetUri: (Uri, String, Boolean) -> Unit,
    onExportDatasetUri: (Uri, String) -> Unit,
    onCreateBackupSnapshot: (String, String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedChapterFilter by remember { mutableIntStateOf(0) } // 0 = All
    var statusFilter by remember { mutableStateOf(DatasetStatusFilter.ALL) }
    var editingRecord by remember { mutableStateOf<GitaDatasetRecord?>(null) }
    var isAddMode by remember { mutableStateOf(false) }

    // Double-confirmation delete state
    var pendingDeleteRecord by remember { mutableStateOf<GitaDatasetRecord?>(null) }
    var deleteStepTwo by remember { mutableStateOf(false) }
    var deleteConfirmText by remember { mutableStateOf("") }

    // Import confirmation dialog
    var pendingImport by remember { mutableStateOf<Pair<Uri, String>?>(null) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showSyncConfirmDialog by remember { mutableStateOf(false) }

    val duplicateSet = remember(validation.duplicateKeys) { validation.duplicateKeys.toSet() }

    val filteredRecords = remember(
        datasetRecords,
        searchQuery,
        selectedChapterFilter,
        statusFilter,
        duplicateSet
    ) {
        val q = searchQuery.trim().lowercase()
        datasetRecords.filter { rec ->
            val chMatch = selectedChapterFilter == 0 || rec.chapter_id.toInt() == selectedChapterFilter
            val statusMatch = when (statusFilter) {
                DatasetStatusFilter.ALL -> true
                DatasetStatusFilter.MISSING_BHAVARTH -> rec.hindi_bhavarth.isBlank()
                DatasetStatusFilter.INCOMPLETE ->
                    rec.sanskrit_text.isBlank() ||
                        rec.hindi_translation.isBlank() ||
                        rec.source_reference.isBlank()
                DatasetStatusFilter.DUPLICATE -> "${rec.chapter_id}.${rec.shloka_number}" in duplicateSet
            }
            val queryMatch = q.isBlank() ||
                "${rec.chapter_id}.${rec.shloka_number}".contains(q) ||
                rec.sanskrit_text.lowercase().contains(q) ||
                rec.hindi_translation.lowercase().contains(q) ||
                rec.hindi_bhavarth.lowercase().contains(q) ||
                rec.chapter_name.lowercase().contains(q)
            chMatch && statusMatch && queryMatch
        }
    }

    // SAF zero-permission file launchers
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val name = resolveDisplayName(context, uri)
            pendingImport = uri to name
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportDatasetUri(uri, "json")
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) onExportDatasetUri(uri, "csv")
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top header bar
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("dataset_dashboard_back_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = L10n.text(language, "वापस", "Back")
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = L10n.text(language, "गीता डेटासेट प्रबंधन", "Gita Dataset Dashboard"),
                        style = MaterialTheme.typography.titleLarge,
                        color = SacredGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = L10n.text(
                            language,
                            "केवल अधिकृत एडमिन • ${cloudDatasetIds.size} क्लाउड ओवरराइड",
                            "Owner-admin only • ${cloudDatasetIds.size} cloud overrides"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        isAddMode = true
                        editingRecord = GitaDatasetRecord(
                            chapter_id = if (selectedChapterFilter > 0) selectedChapterFilter.toLong() else 1L,
                            shloka_number = 1L,
                            source_reference = "Admin Verified Entry"
                        )
                    },
                    modifier = Modifier.testTag("dataset_add_button")
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = L10n.text(language, "नया श्लोक जोड़ें", "Add new shloka"),
                        tint = SacredGoldBright
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sync progress indicator if active
            if (syncProgress != null) {
                item {
                    val (done, total) = syncProgress
                    GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = L10n.text(
                                    language,
                                    "Firestore सिंक प्रगति: $done / $total",
                                    "Syncing to Firestore: $done / $total"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = SacredGoldBright
                            )
                            LinearProgressIndicator(
                                progress = {
                                    if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else 0f
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = SacredGoldBright
                            )
                        }
                    }
                }
            }

            // KPI validation summary card
            item {
                GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (validation.duplicateKeys.isEmpty() &&
                                    validation.missingSanskritCount == 0 &&
                                    validation.missingHindiCount == 0 &&
                                    validation.bhavarthPendingCount == 0
                                ) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = if (validation.missingSanskritCount == 0 &&
                                    validation.missingHindiCount == 0 &&
                                    validation.duplicateKeys.isEmpty()
                                ) PeacockTeal else SaffronPrimary
                            )
                            Text(
                                text = L10n.text(language, "सत्यापन रिपोर्ट", "Dataset Validation Report"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ValidationBadge(
                                label = L10n.text(language, "कुल श्लोक", "Total"),
                                value = "${validation.totalRecords} / ${validation.expectedTotal}",
                                isOk = validation.totalRecords == validation.expectedTotal
                            )
                            ValidationBadge(
                                label = L10n.text(language, "अध्याय", "Chapters"),
                                value = "${validation.completeChapters} / 18",
                                isOk = validation.completeChapters == 18
                            )
                            ValidationBadge(
                                label = L10n.text(language, "संस्कृत रिक्त", "No Sanskrit"),
                                value = "${validation.missingSanskritCount}",
                                isOk = validation.missingSanskritCount == 0
                            )
                            ValidationBadge(
                                label = L10n.text(language, "हिन्दी रिक्त", "No Hindi"),
                                value = "${validation.missingHindiCount}",
                                isOk = validation.missingHindiCount == 0
                            )
                            ValidationBadge(
                                label = L10n.text(language, "डुप्लिकेट", "Duplicates"),
                                value = "${validation.duplicateKeys.size}",
                                isOk = validation.duplicateKeys.isEmpty()
                            )
                            ValidationBadge(
                                label = L10n.text(language, "भावार्थ पूर्ण", "Bhavarth Filled"),
                                value = "${validation.bhavarthFilledCount} / ${validation.totalRecords}",
                                isOk = validation.bhavarthPendingCount == 0 && validation.totalRecords > 0
                            )
                        }

                        if (validation.bhavarthPendingCount > 0) {
                            Text(
                                text = L10n.text(
                                    language,
                                    "सटीकता सूचना: ${validation.bhavarthPendingCount} श्लोकों का 'hindi_bhavarth' अभी रिक्त है। इसे पूर्ण तभी माना जाएगा जब प्रामाणिक भावार्थ प्रविष्ट हो।",
                                    "Accuracy note: ${validation.bhavarthPendingCount} shlokas have blank 'hindi_bhavarth'. Kept honestly incomplete until verified commentary is entered."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = SaffronPrimary
                            )
                        }
                    }
                }
            }

            // Action toolbar: Add / Import / Export / Sync / Backup
            item {
                GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = L10n.text(language, "डेटासेट कार्य", "Dataset Operations"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    isAddMode = true
                                    editingRecord = GitaDatasetRecord(
                                        chapter_id = if (selectedChapterFilter > 0) selectedChapterFilter.toLong() else 1L,
                                        shloka_number = 1L,
                                        source_reference = "Admin Verified Entry"
                                    )
                                },
                                modifier = Modifier.testTag("dataset_add_action_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(L10n.text(language, "जोड़ें", "Add"))
                            }

                            OutlinedButton(
                                onClick = {
                                    importLauncher.launch(
                                        arrayOf(
                                            "application/json",
                                            "text/csv",
                                            "text/comma-separated-values",
                                            "text/plain",
                                            "application/pdf"
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("dataset_import_button")
                            ) {
                                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(L10n.text(language, "आयात (JSON/CSV/TXT/PDF)", "Import"))
                            }

                            OutlinedButton(
                                onClick = { exportJsonLauncher.launch("bhagavad_gita_dataset.json") },
                                modifier = Modifier.testTag("dataset_export_json_button")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("JSON")
                            }

                            OutlinedButton(
                                onClick = { exportCsvLauncher.launch("bhagavad_gita_dataset.csv") },
                                modifier = Modifier.testTag("dataset_export_csv_button")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("CSV")
                            }

                            OutlinedButton(
                                onClick = { showSyncConfirmDialog = true },
                                enabled = syncProgress == null && datasetRecords.isNotEmpty(),
                                modifier = Modifier.testTag("dataset_sync_cloud_button")
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(L10n.text(language, "क्लाउड सिंक", "Sync Cloud"))
                            }

                            OutlinedButton(
                                onClick = { showBackupDialog = true },
                                modifier = Modifier.testTag("dataset_create_backup_button")
                            ) {
                                Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(L10n.text(language, "बैकअप", "Snapshot"))
                            }
                        }
                    }
                }
            }

            // Recent cloud backup snapshots
            item {
                GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = L10n.text(
                                language,
                                "अपरिवर्तनीय क्लाउड बैकअप स्नैपशॉट (${backups.size})",
                                "Immutable Cloud Backups (${backups.size})"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (backups.isEmpty()) {
                            Text(
                                text = L10n.text(
                                    language,
                                    "अभी कोई बैकअप स्नैपशॉट नहीं बना है।",
                                    "No backup snapshots recorded yet."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            backups.take(5).forEach { meta ->
                                val dateStr = meta.createdAt?.toDate()?.let {
                                    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(it)
                                } ?: "—"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = meta.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${meta.record_count} rec • ${meta.chapters_complete}/18 ch • bhavarth ${meta.bhavarth_count} • $dateStr",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "SHA-256: ${meta.checksum.take(16)}…",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PeacockTeal
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            }
                        }
                    }
                }
            }

            // Search & Filter controls
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dataset_search_input"),
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        label = {
                            Text(
                                L10n.text(
                                    language,
                                    "श्लोक, अध्याय या शब्द खोजें",
                                    "Search chapter, verse, or text"
                                )
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(DatasetStatusFilter.entries) { filter ->
                            FilterChip(
                                selected = statusFilter == filter,
                                onClick = { statusFilter = filter },
                                label = {
                                    Text(if (language == "en") filter.labelEn else filter.labelHi)
                                },
                                modifier = Modifier.testTag("dataset_status_${filter.name.lowercase()}")
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedChapterFilter == 0,
                                onClick = { selectedChapterFilter = 0 },
                                label = { Text(L10n.text(language, "सभी", "All")) }
                            )
                        }
                        items((1..18).toList()) { ch ->
                            FilterChip(
                                selected = selectedChapterFilter == ch,
                                onClick = { selectedChapterFilter = ch },
                                label = { Text("$ch") }
                            )
                        }
                    }

                    Text(
                        text = L10n.text(
                            language,
                            "${filteredRecords.size} श्लोक प्रदर्शित",
                            "Showing ${filteredRecords.size} records"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(
                items = filteredRecords.take(150),
                key = { "admin_${it.docId}_${it.hashCode()}" }
            ) { record ->
                val isCloud = record.docId in cloudDatasetIds
                val isDup = "${record.chapter_id}.${record.shloka_number}" in duplicateSet

                GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${record.chapter_id}.${record.shloka_number} — ${record.chapter_name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SacredGoldBright,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isCloud) {
                                        MiniTag("Cloud", PeacockTeal)
                                    }
                                    if (!record.active) {
                                        MiniTag("Inactive", SaffronPrimary)
                                    }
                                    if (record.hindi_bhavarth.isBlank()) {
                                        MiniTag(
                                            L10n.text(language, "भावार्थ रिक्त", "No Bhavarth"),
                                            SaffronPrimary
                                        )
                                    }
                                    if (isDup) {
                                        MiniTag("Duplicate", MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        isAddMode = false
                                        editingRecord = record
                                    },
                                    modifier = Modifier.testTag("edit_record_${record.docId}")
                                ) {
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = L10n.text(language, "संपादित करें", "Edit record")
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pendingDeleteRecord = record
                                        deleteStepTwo = false
                                        deleteConfirmText = ""
                                    },
                                    modifier = Modifier.testTag("delete_record_${record.docId}")
                                ) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = L10n.text(language, "हटाएँ", "Delete record"),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        Text(
                            text = record.sanskrit_text,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = record.hindi_translation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (filteredRecords.size > 150) {
                item {
                    Text(
                        text = L10n.text(
                            language,
                            "पहले 150 रिकॉर्ड दिखाए गए हैं। अधिक सटीक खोज के लिए अध्याय फ़िल्टर चुनें।",
                            "Showing first 150 matching records. Filter by chapter to inspect others."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }

    // Add / Edit Shloka Dialog (includes all 8 required fields + English + Active flag)
    editingRecord?.let { rec ->
        EditDatasetRecordDialog(
            language = language,
            initial = rec,
            isNew = isAddMode,
            onDismiss = { editingRecord = null },
            onSave = { updated ->
                onUpsertRecord(updated)
                editingRecord = null
            }
        )
    }

    // Double-confirmation Delete Dialog
    pendingDeleteRecord?.let { target ->
        if (!deleteStepTwo) {
            AlertDialog(
                onDismissRequest = { pendingDeleteRecord = null },
                title = { Text(L10n.text(language, "रिकॉर्ड हटाने की पुष्टि", "Confirm Delete")) },
                text = {
                    Text(
                        L10n.text(
                            language,
                            "क्या आप वाकई क्लाउड डेटासेट से श्लोक ${target.chapter_id}.${target.shloka_number} हटाना चाहते हैं? (बंडल किया गया मूल पाठ सुरक्षित रहता है।)",
                            "Delete cloud record ${target.chapter_id}.${target.shloka_number}? Bundled verified baseline remains safe."
                        )
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = { deleteStepTwo = true },
                        modifier = Modifier.testTag("delete_step_one_confirm")
                    ) {
                        Text(
                            L10n.text(language, "आगे बढ़ें", "Continue"),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDeleteRecord = null }) {
                        Text(L10n.text(language, "रद्द करें", "Cancel"))
                    }
                }
            )
        } else {
            AlertDialog(
                onDismissRequest = { pendingDeleteRecord = null },
                title = {
                    Text(L10n.text(language, "अंतिम सुरक्षा पुष्टि", "Final Security Check"))
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            L10n.text(
                                language,
                                "अनधिकृत हटाने से बचाने हेतु नीचे DELETE लिखें:",
                                "Type DELETE below to permanently remove ${target.docId} from Firestore:"
                            )
                        )
                        OutlinedTextField(
                            value = deleteConfirmText,
                            onValueChange = { deleteConfirmText = it },
                            singleLine = true,
                            label = { Text("DELETE") },
                            modifier = Modifier.testTag("delete_confirm_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteRecord(target.docId)
                            pendingDeleteRecord = null
                            deleteStepTwo = false
                            deleteConfirmText = ""
                        },
                        enabled = deleteConfirmText.trim().equals("DELETE", ignoreCase = true),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("delete_step_two_confirm")
                    ) {
                        Text(L10n.text(language, "स्थायी रूप से हटाएँ", "Delete"))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDeleteRecord = null }) {
                        Text(L10n.text(language, "रद्द करें", "Cancel"))
                    }
                }
            )
        }
    }

    // Import confirmation dialog
    pendingImport?.let { (uri, name) ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text(L10n.text(language, "डेटासेट आयात करें", "Import Dataset File")) },
            text = {
                Text(
                    L10n.text(
                        language,
                        "चयनित फ़ाइल: $name\n\nक्या आप इसे केवल लोकल पूर्वावलोकन में लोड करना चाहते हैं या Firestore क्लाउड में भी सिंक करना चाहते हैं?",
                        "Selected file: $name\n\nLoad into local preview only, or also sync directly to Firestore?"
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    onImportDatasetUri(uri, name, true)
                    pendingImport = null
                }) {
                    Text(L10n.text(language, "आयात + सिंक", "Import & Sync"))
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        onImportDatasetUri(uri, name, false)
                        pendingImport = null
                    }) {
                        Text(L10n.text(language, "केवल लोड", "Preview Only"))
                    }
                    TextButton(onClick = { pendingImport = null }) {
                        Text(L10n.text(language, "रद्द करें", "Cancel"))
                    }
                }
            }
        )
    }

    // Sync confirmation dialog
    if (showSyncConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showSyncConfirmDialog = false },
            title = { Text(L10n.text(language, "Firestore में सिंक करें", "Sync to Cloud Firestore")) },
            text = {
                Text(
                    L10n.text(
                        language,
                        "सभी ${datasetRecords.size} सत्यापित श्लोक 'gita_dataset' संग्रह में बैच द्वारा अपलोड/अपडेट किए जाएँगे। मौजूदा डेटा सुरक्षित रहेगा।",
                        "All ${datasetRecords.size} verified records will be synced to the 'gita_dataset' collection in batches."
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    showSyncConfirmDialog = false
                    onSyncDatasetToCloud()
                }) {
                    Text(L10n.text(language, "सिंक शुरू करें", "Start Sync"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSyncConfirmDialog = false }) {
                    Text(L10n.text(language, "रद्द करें", "Cancel"))
                }
            }
        )
    }

    // Backup snapshot dialog
    if (showBackupDialog) {
        var label by remember { mutableStateOf("Gita Snapshot ${datasetRecords.size}v") }
        var notes by remember { mutableStateOf("Verified SHA-256 snapshot from Admin Dataset Dashboard") }
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            title = { Text(L10n.text(language, "क्लाउड बैकअप स्नैपशॉट", "Create Backup Snapshot")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text(L10n.text(language, "लेबल", "Label")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(L10n.text(language, "टिप्पणी", "Notes")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = L10n.text(
                            language,
                            "पूर्ण JSON फ़ाइल सुरक्षित रखने के लिए ऊपर 'JSON' निर्यात बटन भी उपयोग करें।",
                            "Use the JSON export button above to also download a full local archive file."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showBackupDialog = false
                    onCreateBackupSnapshot(label, notes)
                }) {
                    Text(L10n.text(language, "स्नैपशॉट सहेजें", "Save Snapshot"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackupDialog = false }) {
                    Text(L10n.text(language, "रद्द करें", "Cancel"))
                }
            }
        )
    }
}

@Composable
private fun ValidationBadge(label: String, value: String, isOk: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isOk) PeacockTeal.copy(alpha = 0.14f) else SaffronPrimary.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, if (isOk) PeacockTeal.copy(alpha = 0.4f) else SaffronPrimary.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                style = MaterialTheme.typography.titleSmall,
                color = if (isOk) PeacockTeal else SaffronPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun MiniTag(text: String, tint: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = tint.copy(alpha = 0.16f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun EditDatasetRecordDialog(
    language: String,
    initial: GitaDatasetRecord,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (GitaDatasetRecord) -> Unit
) {
    var chapterId by remember { mutableStateOf(initial.chapter_id.toString()) }
    var chapterName by remember {
        mutableStateOf(
            initial.chapter_name.ifBlank {
                BhagavadGitaRepository.chapters.firstOrNull { it.number == initial.chapter_id.toInt() }?.hindiName.orEmpty()
            }
        )
    }
    var shlokaNumber by remember { mutableStateOf(initial.shloka_number.toString()) }
    var sanskrit by remember { mutableStateOf(initial.sanskrit_text) }
    var hindi by remember { mutableStateOf(initial.hindi_translation) }
    var bhavarth by remember { mutableStateOf(initial.hindi_bhavarth) }
    var english by remember { mutableStateOf(initial.english_translation) }
    var summary by remember { mutableStateOf(initial.chapter_summary) }
    var source by remember { mutableStateOf(initial.source_reference) }
    var active by remember { mutableStateOf(initial.active) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isNew) L10n.text(language, "नया श्लोक जोड़ें", "Add Shloka Record")
                else L10n.text(
                    language,
                    "श्लोक ${initial.chapter_id}.${initial.shloka_number} संपादित करें",
                    "Edit Shloka ${initial.chapter_id}.${initial.shloka_number}"
                )
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chapterId,
                        onValueChange = { chapterId = it.filter(Char::isDigit) },
                        label = { Text("chapter_id (1–18)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = shlokaNumber,
                        onValueChange = { shlokaNumber = it.filter(Char::isDigit) },
                        label = { Text("shloka_number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = chapterName,
                    onValueChange = { chapterName = it },
                    label = { Text("chapter_name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sanskrit,
                    onValueChange = { sanskrit = it },
                    label = { Text("sanskrit_text") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hindi,
                    onValueChange = { hindi = it },
                    label = { Text("hindi_translation") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bhavarth,
                    onValueChange = { bhavarth = it },
                    label = { Text("hindi_bhavarth") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text("english_translation") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("chapter_summary") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text("source_reference") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { active = !active }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(L10n.text(language, "सार्वजनिक रूप से सक्रिय", "Active for readers"))
                    Switch(checked = active, onCheckedChange = { active = it })
                }
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ch = chapterId.toLongOrNull()
                    val v = shlokaNumber.toLongOrNull()
                    when {
                        ch == null || ch !in 1L..18L -> errorMsg = "chapter_id must be between 1 and 18."
                        v == null || v !in 1L..78L -> errorMsg = "shloka_number must be between 1 and 78."
                        sanskrit.isBlank() -> errorMsg = "sanskrit_text is required."
                        hindi.isBlank() -> errorMsg = "hindi_translation is required."
                        else -> {
                            onSave(
                                initial.copy(
                                    chapter_id = ch,
                                    chapter_name = chapterName.trim(),
                                    shloka_number = v,
                                    sanskrit_text = sanskrit.trim(),
                                    hindi_translation = hindi.trim(),
                                    hindi_bhavarth = bhavarth.trim(),
                                    english_translation = english.trim(),
                                    chapter_summary = summary.trim(),
                                    source_reference = source.trim().ifBlank { "Admin Verified Entry" },
                                    active = active
                                )
                            )
                        }
                    }
                },
                modifier = Modifier.testTag("save_dataset_record_button")
            ) {
                Text(L10n.text(language, "सहेजें", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(L10n.text(language, "रद्द करें", "Cancel"))
            }
        }
    )
}

private fun resolveDisplayName(context: Context, uri: Uri): String {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            } ?: uri.lastPathSegment ?: "import_file"
    } catch (_: Exception) {
        uri.lastPathSegment ?: "import_file"
    }
}
