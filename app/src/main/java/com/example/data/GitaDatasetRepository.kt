package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.security.MessageDigest
import java.util.Locale

private const val TAG = "GitaDatasetRepository"
private const val BUNDLED_ASSET_PATH = "bhagavad_gita_dataset.json"
private const val MAX_BATCH_OPS = 400

sealed class ImportParseResult {
    data class Success(val records: List<GitaDatasetRecord>, val summary: String) : ImportParseResult()
    data class Error(val message: String) : ImportParseResult()
}

class GitaDatasetRepository(
    private val context: Context,
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val datasetCollection = db.collection("gita_dataset")
    private val backupsCollection = db.collection("dataset_backups")

    private fun progressCollection(userId: String) =
        db.collection("users").document(userId).collection("reading_progress")

    suspend fun loadBundledDataset(): List<GitaDatasetRecord> = withContext(Dispatchers.IO) {
        try {
            val raw = context.assets.open(BUNDLED_ASSET_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
            parseJsonRecords(raw)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load bundled dataset asset", e)
            emptyList()
        }
    }

    fun observeCloudDataset(isAdmin: Boolean): Flow<List<GitaDatasetRecord>> = callbackFlow {
        val query: Query = if (isAdmin) {
            datasetCollection
        } else {
            datasetCollection.whereEqualTo("active", true)
        }
        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "observeCloudDataset error: ${error.message}")
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                doc.toGitaDatasetRecord()
            }?.sortedWith(compareBy({ it.chapter_id }, { it.shloka_number })).orEmpty()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    fun observeBackups(): Flow<List<DatasetBackupMeta>> = callbackFlow {
        val listener = backupsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "observeBackups error: ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toDatasetBackupMeta()
                }.orEmpty()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun observeReadingProgress(userId: String): Flow<Map<Int, ReadingProgress>> = callbackFlow {
        if (userId.isBlank()) {
            trySend(emptyMap())
            close()
            return@callbackFlow
        }
        val listener = progressCollection(userId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "observeReadingProgress error: ${error.message}")
                trySend(emptyMap())
                return@addSnapshotListener
            }
            val map = snapshot?.documents?.mapNotNull { doc ->
                doc.toReadingProgress()
            }?.associateBy { it.chapter_id.toInt() }.orEmpty()
            trySend(map)
        }
        awaitClose { listener.remove() }
    }

    fun mergeDataset(
        bundled: List<GitaDatasetRecord>,
        cloud: List<GitaDatasetRecord>,
        isAdmin: Boolean
    ): List<GitaDatasetRecord> {
        val byKey = LinkedHashMap<String, GitaDatasetRecord>(bundled.size + cloud.size)
        bundled.forEach { byKey[it.docId] = it }
        cloud.forEach { rec ->
            if (isAdmin || rec.active) {
                byKey[rec.docId] = rec
            } else {
                byKey.remove(rec.docId)
            }
        }
        return byKey.values.sortedWith(compareBy({ it.chapter_id }, { it.shloka_number }))
    }

    fun validateDataset(records: List<GitaDatasetRecord>): DatasetValidationReport {
        val chapterCounts = (1..18).associateWith { ch ->
            records.count { it.chapter_id.toInt() == ch }
        }
        val seenKeys = mutableSetOf<String>()
        val duplicateKeys = linkedSetOf<String>()
        records.forEach { rec ->
            val key = "${rec.chapter_id}.${rec.shloka_number}"
            if (!seenKeys.add(key)) duplicateKeys.add(key)
        }
        val completeChapters = EXPECTED_CHAPTER_COUNTS.count { (ch, expected) ->
            (chapterCounts[ch] ?: 0) >= expected
        }
        val missingChapters = EXPECTED_CHAPTER_COUNTS.filter { (ch, expected) ->
            (chapterCounts[ch] ?: 0) < expected
        }.keys.sorted()

        val missingSanskrit = records.count { it.sanskrit_text.isBlank() }
        val missingHindi = records.count { it.hindi_translation.isBlank() }
        val missingSource = records.count { it.source_reference.isBlank() }
        val bhavarthFilled = records.count { it.hindi_bhavarth.isNotBlank() }
        val englishFilled = records.count { it.english_translation.isNotBlank() }

        return DatasetValidationReport(
            totalRecords = records.size,
            expectedTotal = TOTAL_EXPECTED_SHLOKAS,
            completeChapters = completeChapters,
            chapterCounts = chapterCounts,
            missingChapters = missingChapters,
            duplicateKeys = duplicateKeys.toList(),
            missingSanskritCount = missingSanskrit,
            missingHindiCount = missingHindi,
            missingSourceCount = missingSource,
            bhavarthFilledCount = bhavarthFilled,
            bhavarthPendingCount = (records.size - bhavarthFilled).coerceAtLeast(0),
            englishFilledCount = englishFilled
        )
    }

    suspend fun upsertDatasetRecord(
        record: GitaDatasetRecord,
        isExistingInCloud: Boolean
    ): Result<String> = withContext(Dispatchers.IO) {
        val uid = auth.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Admin sign-in required"))
        val docRef = datasetCollection.document(record.docId)
        try {
            if (isExistingInCloud) {
                docRef.update(record.toUpdateMap(uid)).await()
            } else {
                val exists = docRef.get().await().exists()
                if (exists) {
                    docRef.update(record.toUpdateMap(uid)).await()
                } else {
                    docRef.set(record.toCreateMap(uid)).await()
                }
            }
            Result.success(record.docId)
        } catch (e: Exception) {
            Log.e(TAG, "upsertDatasetRecord failed for ${record.docId}", e)
            Result.failure(e)
        }
    }

    suspend fun deleteDatasetRecord(docId: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (auth.currentUser == null) {
            return@withContext Result.failure(IllegalStateException("Admin sign-in required"))
        }
        try {
            datasetCollection.document(docId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "deleteDatasetRecord failed for $docId", e)
            Result.failure(e)
        }
    }

    suspend fun syncRecordsToFirestore(
        records: List<GitaDatasetRecord>,
        onProgress: (done: Int, total: Int) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        val uid = auth.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Admin sign-in required"))
        if (records.isEmpty()) return@withContext Result.success(0)

        try {
            val existingIds = datasetCollection.get().await().documents.map { it.id }.toSet()
            var written = 0
            onProgress(0, records.size)
            records.chunked(MAX_BATCH_OPS).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { rec ->
                    val ref = datasetCollection.document(rec.docId)
                    if (existingIds.contains(rec.docId)) {
                        batch.update(ref, rec.toUpdateMap(uid))
                    } else {
                        batch.set(ref, rec.toCreateMap(uid))
                    }
                }
                batch.commit().await()
                written += chunk.size
                onProgress(written, records.size)
            }
            Result.success(written)
        } catch (e: Exception) {
            Log.e(TAG, "syncRecordsToFirestore failed", e)
            Result.failure(e)
        }
    }

    suspend fun createBackupSnapshot(
        label: String,
        notes: String,
        records: List<GitaDatasetRecord>
    ): Result<DatasetBackupMeta> = withContext(Dispatchers.IO) {
        val uid = auth.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Admin sign-in required"))
        try {
            val report = validateDataset(records)
            val json = exportToJson(records)
            val checksum = sha256Hex(json)
            val meta = DatasetBackupMeta(
                label = label.trim().ifBlank { "Gita Dataset Snapshot" },
                record_count = records.size.toLong(),
                chapters_complete = report.completeChapters.toLong(),
                bhavarth_count = report.bhavarthFilledCount.toLong(),
                createdBy = uid,
                checksum = checksum,
                notes = notes.trim()
            )
            val docRef = backupsCollection.document()
            docRef.set(meta.toCreateMap(uid)).await()
            Result.success(meta.copy(id = docRef.id))
        } catch (e: Exception) {
            Log.e(TAG, "createBackupSnapshot failed", e)
            Result.failure(e)
        }
    }

    suspend fun saveReadingProgress(
        userId: String,
        chapterId: Int,
        lastShlokaNumber: Int,
        totalInChapter: Int,
        existingProgress: ReadingProgress?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (userId.isBlank()) return@withContext Result.success(Unit)
        val safeTotal = totalInChapter.coerceAtLeast(1)
        val safeLast = lastShlokaNumber.coerceIn(1, safeTotal)
        val completed = maxOf(existingProgress?.completed_shlokas?.toInt() ?: 0, safeLast).coerceIn(1, safeTotal)
        val percent = ((completed * 100f) / safeTotal).toInt().coerceIn(0, 100)
        val docId = "ch_%02d".format(Locale.US, chapterId)
        val ref = progressCollection(userId).document(docId)
        try {
            val progress = ReadingProgress(
                id = docId,
                userId = userId,
                chapter_id = chapterId.toLong(),
                last_shloka_number = safeLast.toLong(),
                completed_shlokas = completed.toLong(),
                percent_complete = percent.toLong()
            )
            if (existingProgress != null) {
                ref.update(progress.toUpdateMap()).await()
            } else {
                val snap = ref.get().await()
                if (snap.exists()) {
                    ref.update(progress.toUpdateMap()).await()
                } else {
                    ref.set(progress.toCreateMap(), SetOptions.merge()).await()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "saveReadingProgress failed for ch $chapterId", e)
            Result.failure(e)
        }
    }

    fun exportToJson(records: List<GitaDatasetRecord>): String {
        val arr = JSONArray()
        records.sortedWith(compareBy({ it.chapter_id }, { it.shloka_number })).forEach { r ->
            val obj = JSONObject().apply {
                put("chapter_id", r.chapter_id)
                put("chapter_name", r.chapter_name)
                put("shloka_number", r.shloka_number)
                put("sanskrit_text", r.sanskrit_text)
                put("hindi_translation", r.hindi_translation)
                put("hindi_bhavarth", r.hindi_bhavarth)
                put("english_translation", r.english_translation)
                put("chapter_summary", r.chapter_summary)
                put("source_reference", r.source_reference)
            }
            arr.put(obj)
        }
        return arr.toString(2)
    }

    fun exportToCsv(records: List<GitaDatasetRecord>): String {
        val sb = StringBuilder()
        sb.appendLine(
            "chapter_id,chapter_name,shloka_number,sanskrit_text,hindi_translation,hindi_bhavarth,english_translation,chapter_summary,source_reference"
        )
        records.sortedWith(compareBy({ it.chapter_id }, { it.shloka_number })).forEach { r ->
            val cols = listOf(
                r.chapter_id.toString(),
                r.chapter_name,
                r.shloka_number.toString(),
                r.sanskrit_text,
                r.hindi_translation,
                r.hindi_bhavarth,
                r.english_translation,
                r.chapter_summary,
                r.source_reference
            )
            sb.appendLine(cols.joinToString(",") { escapeCsv(it) })
        }
        return sb.toString()
    }

    suspend fun writeTextToUri(uri: Uri, text: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val out = context.contentResolver.openOutputStream(uri, "wt")
                ?: return@withContext Result.failure(IllegalStateException("Unable to open destination file"))
            out.bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write(text)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "writeTextToUri failed", e)
            Result.failure(e)
        }
    }

    suspend fun parseImportFile(uri: Uri, displayName: String): ImportParseResult =
        withContext(Dispatchers.IO) {
            try {
                val lowerName = displayName.lowercase(Locale.ROOT)
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext ImportParseResult.Error("Could not read selected file.")

                if (lowerName.endsWith(".pdf") ||
                    (bytes.size >= 5 && String(bytes, 0, 5, Charsets.ISO_8859_1) == "%PDF-")
                ) {
                    return@withContext ImportParseResult.Error(
                        "PDF detected (${bytes.size / 1024} KB). Direct on-device PDF extraction is disabled to prevent Devanagari script corruption. Please convert your PDF to UTF-8 JSON or CSV using the verified schema and import it here."
                    )
                }

                val content = String(bytes, Charsets.UTF_8).removePrefix("\uFEFF")
                val records = when {
                    lowerName.endsWith(".json") || content.trimStart().startsWith("[") || content.trimStart().startsWith("{") ->
                        parseJsonRecords(content)
                    lowerName.endsWith(".csv") -> parseCsvRecords(content)
                    lowerName.endsWith(".txt") -> parseTxtRecords(content)
                    else -> {
                        if (content.contains("chapter_id") && content.contains(",")) {
                            parseCsvRecords(content)
                        } else {
                            parseTxtRecords(content)
                        }
                    }
                }

                if (records.isEmpty()) {
                    ImportParseResult.Error("No valid shloka records found in $displayName.")
                } else {
                    ImportParseResult.Success(
                        records = records,
                        summary = "Parsed ${records.size} records from $displayName."
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "parseImportFile failed for $displayName", e)
                ImportParseResult.Error("Import failed: ${e.message ?: "Invalid file format"}")
            }
        }

    private fun parseJsonRecords(raw: String): List<GitaDatasetRecord> {
        val trimmed = raw.trim()
        val array = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                root.optJSONArray("records") ?: root.optJSONArray("shlokas") ?: JSONArray().put(root)
            }
            else -> return emptyList()
        }
        val list = ArrayList<GitaDatasetRecord>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val ch = obj.optLong("chapter_id", obj.optLong("chapter", 0L))
            val verse = obj.optLong("shloka_number", obj.optLong("verse", 0L))
            if (ch !in 1L..18L || verse < 1L) continue
            list.add(
                GitaDatasetRecord(
                    chapter_id = ch,
                    chapter_name = obj.optString("chapter_name", "").trim(),
                    shloka_number = verse,
                    sanskrit_text = obj.optString("sanskrit_text", "").trim(),
                    hindi_translation = obj.optString("hindi_translation", "").trim(),
                    hindi_bhavarth = obj.optString("hindi_bhavarth", "").trim(),
                    english_translation = obj.optString("english_translation", "").trim(),
                    chapter_summary = obj.optString("chapter_summary", "").trim(),
                    source_reference = obj.optString("source_reference", "").trim(),
                    active = obj.optBoolean("active", true)
                )
            )
        }
        return list
    }

    private fun parseCsvRecords(content: String): List<GitaDatasetRecord> {
        val rows = parseRfc4180Csv(content)
        if (rows.size < 2) return emptyList()
        val headers = rows.first().map { it.trim().lowercase(Locale.ROOT) }
        fun idx(vararg names: String): Int = names.firstNotNullOfOrNull { n ->
            headers.indexOf(n).takeIf { it >= 0 }
        } ?: -1

        val chIdx = idx("chapter_id", "chapter")
        val nameIdx = idx("chapter_name")
        val verseIdx = idx("shloka_number", "verse")
        val skIdx = idx("sanskrit_text", "sanskrit")
        val hiIdx = idx("hindi_translation", "hindi")
        val bhIdx = idx("hindi_bhavarth", "bhavarth")
        val enIdx = idx("english_translation", "english")
        val sumIdx = idx("chapter_summary", "summary")
        val srcIdx = idx("source_reference", "source")

        if (chIdx < 0 || verseIdx < 0) return emptyList()

        val list = ArrayList<GitaDatasetRecord>(rows.size - 1)
        for (i in 1 until rows.size) {
            val row = rows[i]
            fun cell(col: Int): String = if (col in row.indices) row[col].trim() else ""
            val ch = cell(chIdx).toLongOrNull() ?: continue
            val verse = cell(verseIdx).toLongOrNull() ?: continue
            if (ch !in 1L..18L || verse < 1L) continue
            list.add(
                GitaDatasetRecord(
                    chapter_id = ch,
                    chapter_name = cell(nameIdx),
                    shloka_number = verse,
                    sanskrit_text = cell(skIdx),
                    hindi_translation = cell(hiIdx),
                    hindi_bhavarth = cell(bhIdx),
                    english_translation = cell(enIdx),
                    chapter_summary = cell(sumIdx),
                    source_reference = cell(srcIdx),
                    active = true
                )
            )
        }
        return list
    }

    /**
     * Parses pipe-delimited TXT rows:
     * chapter_id|shloka_number|sanskrit_text|hindi_translation|hindi_bhavarth|source_reference
     * Optional trailing columns: |english_translation|chapter_name|chapter_summary
     */
    private fun parseTxtRecords(content: String): List<GitaDatasetRecord> {
        val list = mutableListOf<GitaDatasetRecord>()
        BufferedReader(content.reader()).useLines { lines ->
            lines.forEach { rawLine ->
                val line = rawLine.trim()
                if (line.isBlank() || line.startsWith("#")) return@forEach
                val parts = line.split("|").map { it.trim() }
                if (parts.size < 4) return@forEach
                val ch = parts[0].toLongOrNull() ?: return@forEach
                val verse = parts[1].toLongOrNull() ?: return@forEach
                if (ch !in 1L..18L || verse < 1L) return@forEach
                list.add(
                    GitaDatasetRecord(
                        chapter_id = ch,
                        shloka_number = verse,
                        sanskrit_text = parts.getOrElse(2) { "" },
                        hindi_translation = parts.getOrElse(3) { "" },
                        hindi_bhavarth = parts.getOrElse(4) { "" },
                        source_reference = parts.getOrElse(5) { "" },
                        english_translation = parts.getOrElse(6) { "" },
                        chapter_name = parts.getOrElse(7) { "" },
                        chapter_summary = parts.getOrElse(8) { "" },
                        active = true
                    )
                )
            }
        }
        return list
    }

    private fun parseRfc4180Csv(input: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var currentRow = mutableListOf<String>()
        val currentField = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                inQuotes -> {
                    if (c == '"') {
                        if (i + 1 < input.length && input[i + 1] == '"') {
                            currentField.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        currentField.append(c)
                    }
                }
                c == '"' -> inQuotes = true
                c == ',' -> {
                    currentRow.add(currentField.toString())
                    currentField.clear()
                }
                c == '\r' || c == '\n' -> {
                    if (c == '\r' && i + 1 < input.length && input[i + 1] == '\n') i++
                    currentRow.add(currentField.toString())
                    currentField.clear()
                    if (currentRow.any { it.isNotBlank() }) rows.add(currentRow)
                    currentRow = mutableListOf()
                }
                else -> currentField.append(c)
            }
            i++
        }
        if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentField.toString())
            if (currentRow.any { it.isNotBlank() }) rows.add(currentRow)
        }
        return rows
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) "\"${value.replace("\"", "\"\"")}\"" else value
    }

    private fun sha256Hex(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun DocumentSnapshot.toGitaDatasetRecord(): GitaDatasetRecord? {
        return try {
            val ch = getLong("chapter_id") ?: return null
            val verse = getLong("shloka_number") ?: return null
            GitaDatasetRecord(
                id = id,
                chapter_id = ch,
                chapter_name = getString("chapter_name").orEmpty(),
                shloka_number = verse,
                sanskrit_text = getString("sanskrit_text").orEmpty(),
                hindi_translation = getString("hindi_translation").orEmpty(),
                hindi_bhavarth = getString("hindi_bhavarth").orEmpty(),
                english_translation = getString("english_translation").orEmpty(),
                chapter_summary = getString("chapter_summary").orEmpty(),
                source_reference = getString("source_reference").orEmpty(),
                active = getBoolean("active") ?: true,
                updatedBy = getString("updatedBy").orEmpty(),
                createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        } catch (e: Exception) {
            Log.w(TAG, "Malformed gita_dataset doc $id", e)
            null
        }
    }

    private fun DocumentSnapshot.toDatasetBackupMeta(): DatasetBackupMeta? {
        return try {
            DatasetBackupMeta(
                id = id,
                label = getString("label").orEmpty(),
                record_count = getLong("record_count") ?: 0L,
                chapters_complete = getLong("chapters_complete") ?: 0L,
                bhavarth_count = getLong("bhavarth_count") ?: 0L,
                createdBy = getString("createdBy").orEmpty(),
                checksum = getString("checksum").orEmpty(),
                notes = getString("notes").orEmpty(),
                createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        } catch (e: Exception) {
            Log.w(TAG, "Malformed dataset_backups doc $id", e)
            null
        }
    }

    private fun DocumentSnapshot.toReadingProgress(): ReadingProgress? {
        return try {
            ReadingProgress(
                id = id,
                userId = getString("userId").orEmpty(),
                chapter_id = getLong("chapter_id") ?: return null,
                last_shloka_number = getLong("last_shloka_number") ?: 1L,
                completed_shlokas = getLong("completed_shlokas") ?: 0L,
                percent_complete = getLong("percent_complete") ?: 0L,
                createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        } catch (e: Exception) {
            Log.w(TAG, "Malformed reading_progress doc $id", e)
            null
        }
    }

    companion object {
        const val TOTAL_EXPECTED_SHLOKAS = 700
        val EXPECTED_CHAPTER_COUNTS: Map<Int, Int> = mapOf(
            1 to 47, 2 to 72, 3 to 43, 4 to 42, 5 to 29, 6 to 47,
            7 to 30, 8 to 28, 9 to 34, 10 to 42, 11 to 55, 12 to 20,
            13 to 34, 14 to 27, 15 to 20, 16 to 24, 17 to 28, 18 to 78
        )
    }
}
