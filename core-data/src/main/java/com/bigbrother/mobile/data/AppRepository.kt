package com.bigbrother.mobile.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import com.bigbrother.mobile.domain.TimeUtils
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDate
import java.time.ZoneId
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.math.abs

data class NoteEditorState(val text: String, val imageNames: List<String>)
data class NoteViewState(val text: String, val imageNames: List<String>)

sealed interface RecordActionResult {
    data class BackfillCreated(val eventName: String, val startTime: Long, val endTime: Long) : RecordActionResult
    data class BackfillMerged(val eventName: String, val newEndTime: Long) : RecordActionResult
    data class CloneCreated(val eventName: String, val startTime: Long, val endTime: Long) : RecordActionResult
    data class CloneMerged(val eventName: String, val newEndTime: Long) : RecordActionResult
    data class IgnoredShortRecord(val eventName: String) : RecordActionResult
}

class AppRepository(
    private val context: Context,
    private val database: AppDatabase,
    private val settingsStore: SettingsStore,
    private val onDataChanged: () -> Unit = {}
) {
    private val groupsDao = database.groups()
    private val eventsDao = database.events()
    private val recordsDao = database.records()
    private val noteImagesDao = database.noteImages()
    private val tasksDao = database.tasks()
    private val noteDraftStore = NoteDraftStore(context)
    private val zone: ZoneId = ZoneId.systemDefault()

    val groups: Flow<List<GroupEntity>> = groupsDao.observeAll()
    val events: Flow<List<EventEntity>> = eventsDao.observeAll()
    val records: Flow<List<RecordEntity>> = recordsDao.observeAll()
    val noteImages: Flow<List<NoteImageEntity>> = noteImagesDao.observeAll()
    val tasks: Flow<List<TaskEntity>> = tasksDao.observeAll()
    val settings: Flow<AppSettings> = settingsStore.flow
    val onboardingCompleted: Flow<Boolean?> = settingsStore.onboardingCompleted

    suspend fun initialize() {
        ensureSystemGroup()
        normalizeRunningOvernight()
        cleanupNoteDrafts()
    }

    /**
     * Completed records are normalized when they are written. At startup only running records can
     * have crossed a new midnight, so avoid reading and sorting the entire history on the hot path.
     */
    private suspend fun normalizeRunningOvernight(now: Long = System.currentTimeMillis()) = database.withTransaction {
        normalizeOvernightInTransaction(now, recordsDao.getRunningOnce())
    }

    suspend fun ensureSystemGroup() = database.withTransaction {
        ensureSystemGroupInTransaction()
    }

    private suspend fun ensureSystemGroupInTransaction() {
        if (groupsDao.getAllOnce().none { it.isSystem }) {
            groupsDao.insert(GroupEntity(name = "未分组", colorArgb = 0xFF9E9E9E.toInt(), isSystem = true, isDeleted = false, sortOrder = 0))
        }
    }

    suspend fun addGroup(name: String, colorArgb: Int): String = database.withTransaction {
        val nextOrder = (groupsDao.getAllOnce().maxOfOrNull { it.sortOrder } ?: 0) + 1
        val group = GroupEntity(name = name, colorArgb = colorArgb, sortOrder = nextOrder)
        groupsDao.insert(group)
        group.id
    }

    suspend fun renameGroup(groupId: String, name: String) = database.withTransaction {
        groupsDao.rename(groupId, name)
        recordsDao.syncGroupName(groupId, name)
    }.also { requestWidgetRefresh() }

    suspend fun changeGroupColor(groupId: String, colorArgb: Int) = database.withTransaction {
        groupsDao.updateColor(groupId, colorArgb)
        recordsDao.syncGroupColor(groupId, colorArgb)
    }.also { requestWidgetRefresh() }

    suspend fun moveGroup(groupId: String, direction: Int) = database.withTransaction {
        val visible = groupsDao.getAllOnce()
            .filter { !it.isDeleted && !it.isSystem }
            .sortedWith(compareBy<GroupEntity> { it.sortOrder }.thenBy { it.name })
            .toMutableList()
        val index = visible.indexOfFirst { it.id == groupId }
        if (index < 0) return@withTransaction
        val target = (index + direction.coerceIn(-1, 1)).coerceIn(0, visible.lastIndex)
        if (target == index) return@withTransaction
        val item = visible.removeAt(index)
        visible.add(target, item)
        visible.forEachIndexed { order, group -> groupsDao.updateSortOrder(group.id, order + 1) }
    }

    suspend fun deleteGroup(groupId: String): Boolean = database.withTransaction {
        val group = groupsDao.getById(groupId) ?: return@withTransaction false
        if (group.isSystem) return@withTransaction false
        if (recordsDao.countRunningByGroup(groupId) > 0) return@withTransaction false
        if (eventsDao.getAllOnce().any { it.groupId == groupId && !it.isDeleted }) return@withTransaction false
        groupsDao.setDeleted(groupId, true)
        true
    }.also { requestWidgetRefresh() }

    suspend fun addEvent(groupId: String, name: String): String = database.withTransaction {
        val nextOrder = (eventsDao.getAllOnce().maxOfOrNull { it.sortOrder } ?: 0) + 1
        val event = EventEntity(groupId = groupId, name = name, sortOrder = nextOrder)
        eventsDao.insert(event)
        event.id
    }

    suspend fun renameEvent(eventId: String, name: String) = database.withTransaction {
        eventsDao.rename(eventId, name)
        recordsDao.syncEventName(eventId, name)
    }.also { requestWidgetRefresh() }

    suspend fun moveEvent(eventId: String, groupId: String) = database.withTransaction {
        eventsDao.move(eventId, groupId)
        val event = eventsDao.getById(eventId) ?: return@withTransaction
        val group = groupsDao.getById(groupId) ?: return@withTransaction
        recordsDao.syncEventGroup(event.id, group.id, group.name, group.colorArgb)
    }.also { requestWidgetRefresh() }

    suspend fun toggleFavorite(eventId: String, favorite: Boolean) = database.withTransaction {
        eventsDao.setFavorite(eventId, favorite)
    }

    suspend fun deleteEvent(eventId: String): Boolean = database.withTransaction {
        if (recordsDao.countRunningByEvent(eventId) > 0) return@withTransaction false
        eventsDao.setDeleted(eventId, true)
        true
    }.also { requestWidgetRefresh() }

    suspend fun startEvent(eventId: String, taskId: String? = null): String = database.withTransaction {
        val event = eventsDao.getById(eventId) ?: error("event not found")
        val group = groupsDao.getById(event.groupId) ?: error("group not found")
        val record = RecordEntity(
            eventId = event.id,
            eventNameSnapshot = event.name,
            groupIdSnapshot = group.id,
            groupNameSnapshot = group.name,
            groupColorArgbSnapshot = group.colorArgb,
            startTime = System.currentTimeMillis(),
            taskId = taskId
        )
        recordsDao.insert(record)
        record.id
    }.also { requestWidgetRefresh() }

    /** Toggles the selected event for the desktop widget as one database transaction. */
    suspend fun toggleEvent(eventId: String): Boolean = database.withTransaction {
        val running = recordsDao.getAllOnce()
            .filter { it.eventId == eventId && it.endTime == null }
            .maxByOrNull { it.startTime }
        if (running != null) {
            val now = System.currentTimeMillis()
            val durationMs = now - running.startTime
            if (durationMs < 60_000L) {
                recordsDao.deleteById(running.id)
            } else {
                recordsDao.end(running.id, now)
                normalizeOvernightInTransaction()
            }
            false
        } else {
            val event = eventsDao.getById(eventId) ?: return@withTransaction false
            if (event.isDeleted) return@withTransaction false
            val group = groupsDao.getById(event.groupId) ?: return@withTransaction false
            recordsDao.insert(
                RecordEntity(
                    eventId = event.id,
                    eventNameSnapshot = event.name,
                    groupIdSnapshot = group.id,
                    groupNameSnapshot = group.name,
                    groupColorArgbSnapshot = group.colorArgb,
                    startTime = System.currentTimeMillis()
                )
            )
            true
        }
    }

    private suspend fun mergeOrInsertRecord(
        eventId: String,
        startTime: Long,
        endTime: Long,
        isClone: Boolean
    ): RecordActionResult = database.withTransaction {
        val event = eventsDao.getById(eventId) ?: error("event not found")
        val group = groupsDao.getById(event.groupId) ?: error("group not found")

        val contiguousSameEvent = recordsDao.getAllOnce()
            .filter { it.eventId == eventId && it.endTime != null }
            .firstOrNull { existing ->
                val existingEnd = existing.endTime!!
                val existingStart = existing.startTime
                (startTime >= existingStart && startTime <= existingEnd + 60_000L) ||
                (endTime >= existingStart - 60_000L && endTime <= existingEnd) ||
                (startTime <= existingStart && endTime >= existingEnd)
            }

        if (contiguousSameEvent != null) {
            val mergedStart = minOf(contiguousSameEvent.startTime, startTime)
            val mergedEnd = maxOf(contiguousSameEvent.endTime!!, endTime)
            val updated = contiguousSameEvent.copy(
                startTime = mergedStart,
                endTime = mergedEnd
            )
            recordsDao.insert(updated)
            normalizeOvernightInTransaction()

            if (isClone) {
                RecordActionResult.CloneMerged(event.name, mergedEnd)
            } else {
                RecordActionResult.BackfillMerged(event.name, mergedEnd)
            }
        } else {
            val record = RecordEntity(
                eventId = event.id,
                eventNameSnapshot = event.name,
                groupIdSnapshot = group.id,
                groupNameSnapshot = group.name,
                groupColorArgbSnapshot = group.colorArgb,
                startTime = startTime,
                endTime = endTime
            )
            recordsDao.insert(record)
            normalizeOvernightInTransaction()

            if (isClone) {
                RecordActionResult.CloneCreated(event.name, startTime, endTime)
            } else {
                RecordActionResult.BackfillCreated(event.name, startTime, endTime)
            }
        }
    }

    suspend fun addBackfillRecord(eventId: String, startTime: Long, endTime: Long): RecordActionResult = database.withTransaction {
        mergeOrInsertRecord(eventId, startTime, endTime, isClone = false)
    }.also { requestWidgetRefresh() }

    suspend fun addCloneRecord(eventId: String): RecordActionResult? = database.withTransaction {
        val lastCompleted = recordsDao.getAllOnce()
            .filter { it.endTime != null }
            .maxByOrNull { it.endTime!! } ?: return@withTransaction null

        val lastEndTime = lastCompleted.endTime!!
        val duration = lastEndTime - lastCompleted.startTime

        val startTime = lastCompleted.startTime
        val endTime = if (lastCompleted.eventId == eventId) {
            lastEndTime + duration
        } else {
            lastEndTime
        }

        mergeOrInsertRecord(eventId, startTime, endTime, isClone = true)
    }?.also { requestWidgetRefresh() }

    suspend fun addManualRecord(eventId: String, startTime: Long, endTime: Long): String = database.withTransaction {
        val event = eventsDao.getById(eventId) ?: error("event not found")
        val group = groupsDao.getById(event.groupId) ?: error("group not found")
        val record = RecordEntity(
            eventId = event.id,
            eventNameSnapshot = event.name,
            groupIdSnapshot = group.id,
            groupNameSnapshot = group.name,
            groupColorArgbSnapshot = group.colorArgb,
            startTime = startTime,
            endTime = endTime
        )
        recordsDao.insert(record)
        normalizeOvernightInTransaction()
        record.id
    }.also { requestWidgetRefresh() }

    suspend fun cloneRecord(recordId: String, eventId: String): String? = database.withTransaction {
        val source = recordsDao.getById(recordId) ?: return@withTransaction null
        val event = eventsDao.getById(eventId) ?: return@withTransaction null
        if (event.isDeleted) return@withTransaction null
        val group = groupsDao.getById(event.groupId) ?: return@withTransaction null

        val cloned = RecordEntity(
            eventId = event.id,
            eventNameSnapshot = event.name,
            groupIdSnapshot = group.id,
            groupNameSnapshot = group.name,
            groupColorArgbSnapshot = group.colorArgb,
            startTime = source.startTime,
            endTime = source.endTime
        )
        recordsDao.insert(cloned)

        // 已结束记录保持现有跨天拆分规则；进行中记录保留相同开始时间和空结束时间。
        if (cloned.endTime != null) {
            normalizeOvernightInTransaction()
        }
        cloned.id
    }.also { requestWidgetRefresh() }

    suspend fun endRecord(recordId: String): RecordActionResult? = database.withTransaction {
        val record = recordsDao.getById(recordId) ?: return@withTransaction null
        if (record.endTime != null) return@withTransaction null

        val now = System.currentTimeMillis()
        val durationMs = now - record.startTime
        if (durationMs < 60_000L) {
            recordsDao.deleteById(recordId)
            RecordActionResult.IgnoredShortRecord(record.eventNameSnapshot)
        } else {
            recordsDao.end(recordId, now)
            normalizeOvernightInTransaction()
            null
        }
    }.also { requestWidgetRefresh() }

    suspend fun endAllRunningRecords(): RecordActionResult? = database.withTransaction {
        val running = recordsDao.getRunningOnce()
        if (running.isEmpty()) return@withTransaction null

        val now = System.currentTimeMillis()
        val (shortRecords, validRecords) = running.partition { now - it.startTime < 60_000L }

        shortRecords.forEach { recordsDao.deleteById(it.id) }
        validRecords.forEach { recordsDao.end(it.id, now) }

        if (validRecords.isNotEmpty()) {
            normalizeOvernightInTransaction(
                now = now,
                sourceRecords = validRecords.map { it.copy(endTime = now) }
            )
        }

        if (shortRecords.isNotEmpty()) {
            val name = if (shortRecords.size == 1) shortRecords.first().eventNameSnapshot else "短耗时"
            RecordActionResult.IgnoredShortRecord(name)
        } else {
            null
        }
    }.also { requestWidgetRefresh() }

    suspend fun deleteRunningRecord(recordId: String): Boolean = database.withTransaction {
        val record = recordsDao.getById(recordId) ?: return@withTransaction false
        if (record.endTime != null) return@withTransaction false
        recordsDao.deleteById(recordId)
        deleteNoteData(recordId)
        true
    }.also { requestWidgetRefresh() }

    suspend fun updateRecord(recordId: String, eventId: String, startTime: Long, endTime: Long?) = database.withTransaction {
        val event = eventsDao.getById(eventId) ?: return@withTransaction
        val group = groupsDao.getById(event.groupId) ?: return@withTransaction
        val existing = recordsDao.getById(recordId)
        recordsDao.deleteById(recordId)
        recordsDao.insert(
            RecordEntity(
                id = recordId,
                eventId = event.id,
                eventNameSnapshot = event.name,
                groupIdSnapshot = group.id,
                groupNameSnapshot = group.name,
                groupColorArgbSnapshot = group.colorArgb,
                startTime = startTime,
                endTime = endTime,
                isContinuation = false,
                noteText = existing?.noteText ?: "",
                taskId = existing?.taskId
            )
        )
        normalizeOvernightInTransaction()
    }.also { requestWidgetRefresh() }

    suspend fun deleteHistoryRecord(recordId: String) = database.withTransaction {
        recordsDao.deleteById(recordId)
        deleteNoteData(recordId)
    }.also { requestWidgetRefresh() }

    suspend fun normalizeOvernight(now: Long = System.currentTimeMillis()) = database.withTransaction {
        normalizeOvernightInTransaction(now)
    }.also { requestWidgetRefresh() }

    private suspend fun normalizeOvernightInTransaction(
        now: Long = System.currentTimeMillis(),
        sourceRecords: List<RecordEntity>? = null
    ) {
        val all = sourceRecords ?: recordsDao.getAllOnce().sortedBy { it.startTime }
        for (record in all) {
            val actualEnd = record.endTime ?: now
            if (actualEnd <= record.startTime) continue
            val startDate = TimeUtils.toLocalDate(record.startTime)
            val endDate = TimeUtils.toLocalDate(actualEnd)
            if (startDate == endDate) continue
            val noteImages = noteImagesDao.getByRecord(record.id)
            recordsDao.deleteById(record.id)
            var firstSegmentId: String? = null
            var segmentStart = record.startTime
            var day = startDate
            while (true) {
                val nextMidnight = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
                val isLastDay = day == endDate
                val segmentEnd = if (record.endTime == null && isLastDay) null else minOf(actualEnd, nextMidnight)
                val segmentId = newId()
                if (firstSegmentId == null) firstSegmentId = segmentId
                recordsDao.insert(
                    record.copy(
                        id = segmentId,
                        startTime = segmentStart,
                        endTime = segmentEnd,
                        isContinuation = record.isContinuation || day != startDate
                    )
                )
                if (segmentEnd == null || segmentEnd >= actualEnd) break
                segmentStart = nextMidnight
                day = day.plusDays(1)
            }
            if (noteImages.isNotEmpty() && firstSegmentId != null) {
                reassignNoteImages(record.id, firstSegmentId, noteImages)
            }
        }
    }

    suspend fun exportBundle(): AppBundle = AppBundle(
        settings = settings.first(),
        groups = groupsDao.getAllOnce(),
        events = eventsDao.getAllOnce(),
        records = recordsDao.getAllOnce().sortedBy { it.startTime },
        noteImages = noteImagesDao.getAllOnce(),
        tasks = tasksDao.getAllOnce()
    )

    suspend fun buildRangeBundle(startDate: LocalDate, endDate: LocalDate): AppBundle = withContext(Dispatchers.IO) {
        val allGroups = groupsDao.getAllOnce()
        val allEvents = eventsDao.getAllOnce()
        val allTasks = tasksDao.getAllOnce()
        val rangeRecords = recordsDao.getAllOnce()
            .filter {
                val d = TimeUtils.toLocalDate(it.startTime)
                !d.isBefore(startDate) && !d.isAfter(endDate)
            }
            .sortedBy { it.startTime }
        val recordIds = rangeRecords.mapTo(mutableSetOf()) { it.id }
        val rangeImages = noteImagesDao.getAllOnce()
            .filter { it.recordId in recordIds }

        AppBundle(
            settings = settings.first(),
            groups = allGroups,
            events = allEvents,
            records = rangeRecords,
            noteImages = rangeImages,
            tasks = allTasks
        )
    }

    suspend fun exportRangeCsv(startDate: LocalDate, endDate: LocalDate, uri: Uri) = withContext(Dispatchers.IO) {
        val bundle = buildRangeBundle(startDate, endDate)
        val csvText = CsvCodec.export(bundle)
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(csvText.toByteArray(Charsets.UTF_8))
        }
    }

    suspend fun exportRangeZip(startDate: LocalDate, endDate: LocalDate, uri: Uri) = withContext(Dispatchers.IO) {
        val bundle = buildRangeBundle(startDate, endDate)
        context.contentResolver.openOutputStream(uri)?.use { output ->
            writeZipToStream(bundle, output)
        }
    }

    suspend fun exportCsvText(): String = CsvCodec.export(exportBundle())

    suspend fun exportCsv(uri: Uri) = withContext(Dispatchers.IO) {
        val bundle = exportBundle()
        context.contentResolver.openOutputStream(uri)?.use { output ->
            writeZipToStream(bundle, output)
        }
    }

    suspend fun importCsv(uri: Uri, merge: Boolean) = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { input ->
            importFromStream(input, merge)
        }
    }

    suspend fun importZipData(bytes: ByteArray, merge: Boolean) = withContext(Dispatchers.IO) {
        ByteArrayInputStream(bytes).use { input ->
            importFromStream(input, merge)
        }
    }

    suspend fun importFromStream(inputStream: InputStream, merge: Boolean) = withContext(Dispatchers.IO) {
        val buffered = BufferedInputStream(inputStream)
        buffered.mark(4)
        val header = ByteArray(4)
        val readCount = buffered.read(header)
        buffered.reset()

        val isZipStream = readCount >= 4 && header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()
        if (!merge) {
            clearAllNoteFiles()
            noteDraftStore.clearAll()
        }

        val csvText = if (isZipStream) {
            extractZipStream(buffered)
        } else {
            buffered.bufferedReader(Charsets.UTF_8).readText()
        }

        val imported = CsvCodec.parse(csvText.removePrefix("\uFEFF"))
        val validImages = imported.noteImages.filter { noteImageFile(it.recordId, it.fileName).exists() }
        val bundle = imported.copy(noteImages = validImages)
        if (!merge) replaceAll(bundle) else mergeIntoCurrent(bundle)
    }

    suspend fun replaceAll(bundle: AppBundle) = database.withTransaction {
        recordsDao.deleteAll()
        eventsDao.deleteAll()
        groupsDao.deleteAll()
        noteImagesDao.deleteAll()
        tasksDao.deleteAll()
        bundle.groups.forEach { groupsDao.insert(it) }
        bundle.events.forEach { eventsDao.insert(it) }
        bundle.records.forEach { recordsDao.insert(it) }
        bundle.noteImages.forEach { noteImagesDao.insert(it) }
        if (bundle.tasks.isNotEmpty()) {
            tasksDao.insertAll(bundle.tasks)
        }
        settingsStore.set(bundle.settings)
        ensureSystemGroupInTransaction()
        normalizeOvernightInTransaction()
    }.also { requestWidgetRefresh() }

    suspend fun mergeIntoCurrent(bundle: AppBundle) = database.withTransaction {
        val currentGroups = groupsDao.getAllOnce()
        val currentEvents = eventsDao.getAllOnce()
        val groupMap = mutableMapOf<String, String>()
        bundle.groups.forEach { imported ->
            val existing = currentGroups.firstOrNull { it.name == imported.name }
            val targetId = existing?.id ?: imported.id
            groupMap[imported.id] = targetId
            if (existing == null) groupsDao.insert(imported.copy(id = targetId))
        }
        val eventMap = mutableMapOf<String, String>()
        val systemGroupId = groupsDao.getAllOnce().firstOrNull { it.isSystem }?.id.orEmpty()
        bundle.events.forEach { imported ->
            val targetGroupId = groupMap[imported.groupId] ?: systemGroupId
            val existing = currentEvents.firstOrNull { it.name == imported.name && it.groupId == targetGroupId }
            val targetId = existing?.id ?: imported.id
            eventMap[imported.id] = targetId
            if (existing == null) eventsDao.insert(imported.copy(id = targetId, groupId = targetGroupId))
        }
        bundle.records.forEach { imported ->
            val targetEventId = eventMap[imported.eventId] ?: return@forEach
            val event = eventsDao.getById(targetEventId) ?: return@forEach
            val group = groupsDao.getById(event.groupId) ?: return@forEach
            recordsDao.insert(
                imported.copy(
                    id = imported.id,
                    eventId = targetEventId,
                    eventNameSnapshot = event.name,
                    groupIdSnapshot = group.id,
                    groupNameSnapshot = group.name,
                    groupColorArgbSnapshot = group.colorArgb
                )
            )
        }
        bundle.noteImages.forEach { image ->
            if (recordsDao.getById(image.recordId) != null) {
                noteImagesDao.insert(image.copy(id = newId()))
            }
        }
        if (bundle.tasks.isNotEmpty()) {
            val existingTaskIds = tasksDao.getAllOnce().mapTo(mutableSetOf()) { it.id }
            bundle.tasks.forEach { imported ->
                if (imported.id !in existingTaskIds) {
                    val mappedEventId = imported.eventId?.let { eventMap[it] ?: it }
                    val mappedGroupId = imported.groupId?.let { groupMap[it] ?: it }
                    tasksDao.insert(imported.copy(eventId = mappedEventId, groupId = mappedGroupId))
                    existingTaskIds += imported.id
                }
            }
        }
    }.also { requestWidgetRefresh() }

    // ---------- Notes ----------

    private suspend fun getOvernightChainRecords(record: RecordEntity): List<RecordEntity> {
        val allRecords = recordsDao.getAllOnce()
            .filter { it.eventId == record.eventId && it.groupIdSnapshot == record.groupIdSnapshot }
            .sortedBy { it.startTime }

        val targetIndex = allRecords.indexOfFirst { it.id == record.id }
        if (targetIndex < 0) return listOf(record)

        var startIdx = targetIndex
        while (startIdx > 0) {
            val prev = allRecords[startIdx - 1]
            val curr = allRecords[startIdx]
            if (curr.isContinuation && prev.endTime != null && abs(prev.endTime - curr.startTime) <= 60_000L) {
                startIdx--
            } else {
                break
            }
        }

        var endIdx = targetIndex
        while (endIdx < allRecords.lastIndex) {
            val curr = allRecords[endIdx]
            val next = allRecords[endIdx + 1]
            if (next.isContinuation && curr.endTime != null && abs(curr.endTime - next.startTime) <= 60_000L) {
                endIdx++
            } else {
                break
            }
        }

        return allRecords.subList(startIdx, endIdx + 1)
    }

    suspend fun loadNoteView(recordId: String): NoteViewState {
        val record = recordsDao.getById(recordId) ?: return NoteViewState("", emptyList())
        val chain = getOvernightChainRecords(record)
        val rootSegment = chain.first()
        val images = noteImagesDao.getByRecord(rootSegment.id).map { it.fileName }
        return NoteViewState(text = record.noteText, imageNames = images)
    }

    suspend fun loadNoteEditor(recordId: String): NoteEditorState {
        if (noteDraftStore.hasDraft(recordId)) {
            return NoteEditorState(
                text = noteDraftStore.loadText(recordId),
                imageNames = noteDraftStore.loadImages(recordId)
            )
        }
        val record = recordsDao.getById(recordId) ?: return NoteEditorState("", emptyList())
        val chain = getOvernightChainRecords(record)
        val rootSegment = chain.first()
        val savedImages = noteImagesDao.getByRecord(rootSegment.id)
        val draftDir = draftDirFor(recordId)
        draftDir.mkdirs()
        savedImages.forEach { image ->
            val src = noteImageFile(rootSegment.id, image.fileName)
            val dst = File(draftDir, image.fileName)
            if (src.exists() && !dst.exists()) {
                runCatching { src.copyTo(dst, overwrite = true) }
            }
        }
        val names = savedImages.map { it.fileName }
        val text = record.noteText
        noteDraftStore.save(recordId, text, names)
        return NoteEditorState(text = text, imageNames = names)
    }

    suspend fun copyImageToDraft(recordId: String, uri: Uri): String? = withContext(Dispatchers.IO) {
        val name = newId() + guessImageExtension(uri)
        val dir = draftDirFor(recordId).apply { mkdirs() }
        val target = File(dir, name)
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
        if (target.exists() && target.length() > 0) name else null
    }

    suspend fun removeDraftImageFile(recordId: String, fileName: String) {
        withContext(Dispatchers.IO) {
            runCatching { File(draftDirFor(recordId), fileName).delete() }
        }
    }

    suspend fun saveNoteDraft(recordId: String, text: String, imageNames: List<String>) {
        noteDraftStore.save(recordId, text, imageNames)
    }

    suspend fun saveNote(recordId: String, text: String, imageNames: List<String>) = database.withTransaction {
        val targetRecord = recordsDao.getById(recordId) ?: return@withTransaction
        val chain = getOvernightChainRecords(targetRecord)

        chain.forEach { segment ->
            recordsDao.updateNoteText(segment.id, text)
        }

        val rootSegment = chain.first()
        val notesDir = notesDirFor(rootSegment.id)
        runCatching { notesDir.deleteRecursively() }
        notesDir.mkdirs()
        noteImagesDao.deleteByRecord(rootSegment.id)

        chain.drop(1).forEach { seg ->
            noteImagesDao.deleteByRecord(seg.id)
            runCatching { notesDirFor(seg.id).deleteRecursively() }
        }

        val draftDir = draftDirFor(recordId)
        imageNames.forEachIndexed { index, name ->
            val src = File(draftDir, name)
            val dst = File(notesDir, name)
            if (src.exists()) runCatching { src.copyTo(dst, overwrite = true) }
            noteImagesDao.insert(NoteImageEntity(recordId = rootSegment.id, fileName = name, sortOrder = index))
        }
        noteDraftStore.clear(recordId)
        runCatching { draftDir.deleteRecursively() }
    }.also { requestWidgetRefresh() }

    suspend fun cleanupNoteDrafts(now: Long = System.currentTimeMillis()) {
        val oneDay = 24L * 60L * 60L * 1000L
        val records = recordsDao.getAllOnce()
        noteDraftStore.allDraftRecordIds().forEach { recordId ->
            val record = records.firstOrNull { it.id == recordId }
            val shouldDelete = when {
                record == null -> true
                record.endTime == null -> false
                else -> record.endTime < now - oneDay
            }
            if (shouldDelete) {
                noteDraftStore.clear(recordId)
                withContext(Dispatchers.IO) {
                    runCatching { draftDirFor(recordId).deleteRecursively() }
                }
            }
        }
    }

    fun noteImageFile(recordId: String, fileName: String): File = File(notesDirFor(recordId), fileName)

    fun draftImageFile(recordId: String, fileName: String): File = File(draftDirFor(recordId), fileName)

    private fun notesDirFor(recordId: String): File = File(File(context.filesDir, "notes"), recordId)

    private fun draftDirFor(recordId: String): File = File(File(context.filesDir, "notes_draft"), recordId)

    private fun notesRootDir(): File = File(context.filesDir, "notes")

    private fun draftsRootDir(): File = File(context.filesDir, "notes_draft")

    private suspend fun deleteNoteData(recordId: String) {
        noteImagesDao.deleteByRecord(recordId)
        noteDraftStore.clear(recordId)
        runCatching { notesDirFor(recordId).deleteRecursively() }
        runCatching { draftDirFor(recordId).deleteRecursively() }
    }

    private suspend fun reassignNoteImages(oldRecordId: String, newRecordId: String, images: List<NoteImageEntity>) {
        noteImagesDao.deleteByRecord(oldRecordId)
        images.forEachIndexed { index, image ->
            noteImagesDao.insert(image.copy(id = newId(), recordId = newRecordId, sortOrder = index))
        }
        runCatching {
            val oldDir = notesDirFor(oldRecordId)
            val newDir = notesDirFor(newRecordId)
            if (oldDir.exists()) {
                newDir.parentFile?.mkdirs()
                oldDir.renameTo(newDir)
            }
        }
    }

    private fun guessImageExtension(uri: Uri): String {
        val mime = context.contentResolver.getType(uri)?.lowercase()
        val fromMime = when {
            mime == "image/png" -> ".png"
            mime == "image/webp" -> ".webp"
            mime == "image/gif" -> ".gif"
            mime == "image/jpeg" || mime == "image/jpg" -> ".jpg"
            else -> null
        }
        if (fromMime != null) return fromMime
        val name = uri.lastPathSegment?.substringAfterLast('.', "")?.lowercase().orEmpty()
        return when (name) {
            "png" -> ".png"
            "webp" -> ".webp"
            "gif" -> ".gif"
            else -> ".jpg"
        }
    }

    suspend fun writeZipToStream(bundle: AppBundle, outputStream: OutputStream) = withContext(Dispatchers.IO) {
        ZipOutputStream(BufferedOutputStream(outputStream)).use { zip ->
            zip.putNextEntry(ZipEntry("big_brother_mobile.csv"))
            zip.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
            zip.write(CsvCodec.export(bundle).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            bundle.noteImages.forEach { image ->
                val file = noteImageFile(image.recordId, image.fileName)
                if (file.exists()) {
                    zip.putNextEntry(ZipEntry("notes/${image.recordId}/${image.fileName}"))
                    file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
    }

    suspend fun buildZip(bundle: AppBundle): ByteArray = withContext(Dispatchers.IO) {
        val bos = ByteArrayOutputStream()
        writeZipToStream(bundle, bos)
        bos.toByteArray()
    }

    private fun extractZipStream(inputStream: InputStream): String {
        var csv = ""
        ZipInputStream(inputStream).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    when {
                        entry.name.endsWith(".csv", ignoreCase = true) -> {
                            csv = zip.readBytes().toString(Charsets.UTF_8)
                        }
                        entry.name.startsWith("notes/") -> {
                            writeNoteImageStream(entry.name, zip)
                        }
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        return csv
    }

    private fun writeNoteImageStream(relPath: String, source: InputStream) {
        runCatching {
            val root = context.filesDir.canonicalFile
            val target = File(root, relPath).canonicalFile
            if (!target.path.startsWith(root.path + File.separator)) return@runCatching
            target.parentFile?.mkdirs()
            target.outputStream().use { out -> source.copyTo(out) }
        }
    }

    private suspend fun clearAllNoteFiles() {
        withContext(Dispatchers.IO) {
            runCatching { notesRootDir().deleteRecursively() }
            runCatching { draftsRootDir().deleteRecursively() }
        }
    }

    suspend fun setSettings(update: (AppSettings) -> AppSettings) {
        settingsStore.update(update)
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        settingsStore.setOnboardingCompleted(completed)
    }



    // ---------- Tasks ----------

    suspend fun addTask(
        title: String,
        eventId: String? = null,
        location: String? = null,
        person: String? = null,
        tag: String? = null,
        taskType: TaskType = TaskType.Normal,
        targetDateEpochDay: Long? = null,
        priority: Int = 0
    ): String = database.withTransaction {
        val task = TaskEntity(
            title = title.trim(),
            eventId = eventId,
            location = location?.trim()?.ifBlank { null },
            person = person?.trim()?.ifBlank { null },
            tag = tag?.trim()?.ifBlank { null },
            taskType = taskType,
            targetDateEpochDay = targetDateEpochDay,
            priority = priority
        )
        tasksDao.insert(task)
        task.id
    }

    suspend fun updateTask(
        taskId: String,
        title: String,
        eventId: String?,
        location: String?,
        person: String?,
        tag: String?,
        taskType: TaskType,
        targetDateEpochDay: Long?
    ) = database.withTransaction {
        val existing = tasksDao.getById(taskId) ?: return@withTransaction
        val updated = existing.copy(
            title = title.trim(),
            eventId = eventId,
            location = location?.trim()?.ifBlank { null },
            person = person?.trim()?.ifBlank { null },
            tag = tag?.trim()?.ifBlank { null },
            taskType = taskType,
            targetDateEpochDay = targetDateEpochDay
        )
        tasksDao.insert(updated)
    }

    suspend fun toggleTaskCompleted(taskId: String) = database.withTransaction {
        val task = tasksDao.getById(taskId) ?: return@withTransaction
        val newCompleted = !task.isCompleted
        val completedTime = if (newCompleted) System.currentTimeMillis() else null
        tasksDao.setCompleted(taskId, newCompleted, completedTime)
    }

    suspend fun deleteTask(taskId: String) = database.withTransaction {
        tasksDao.deleteById(taskId)
    }

    suspend fun startTaskAsEvent(taskId: String, customEventId: String? = null): String = database.withTransaction {
        val task = tasksDao.getById(taskId) ?: error("task not found")
        val allEvents = eventsDao.getAllOnce().filter { !it.isDeleted }
        val targetEventId = customEventId ?: task.eventId
        val targetEvent = (targetEventId?.let { id -> allEvents.firstOrNull { it.id == id } })
            ?: allEvents.firstOrNull { it.isFavorite }
            ?: allEvents.firstOrNull()
            ?: error("no available event found")

        val noteParts = mutableListOf<String>()
        noteParts += task.title
        if (!task.location.isNullOrBlank()) noteParts += "[地点: ${task.location}]"
        if (!task.person.isNullOrBlank()) noteParts += "[人物: ${task.person}]"
        if (!task.tag.isNullOrBlank()) noteParts += "[标签: ${task.tag}]"
        val formattedNote = noteParts.joinToString(" ")

        val recordId = startEvent(targetEvent.id, taskId = task.id)
        recordsDao.updateNoteText(recordId, formattedNote)
        recordId
    }.also { requestWidgetRefresh() }

    suspend fun triggerAutoSnapshot() {
        AutoBackupStore.createAutoSnapshot(context, this)
    }

    suspend fun restoreAutoSnapshot(): Boolean {
        return AutoBackupStore.restoreLatestSnapshot(context, this).also {
            if (it) requestWidgetRefresh()
        }
    }

    suspend fun appendNoteToLatestRunning(text: String): String? = database.withTransaction {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return@withTransaction null
        val latestRunning = recordsDao.getRunningOnce().maxByOrNull { it.startTime } ?: return@withTransaction null
        val chain = getOvernightChainRecords(latestRunning)
        val mergedNote = if (latestRunning.noteText.isBlank()) {
            cleaned
        } else {
            "${latestRunning.noteText.trimEnd()}\n$cleaned"
        }
        chain.forEach { segment ->
            recordsDao.updateNoteText(segment.id, mergedNote)
        }
        latestRunning.eventNameSnapshot
    }?.also { requestWidgetRefresh() }

    private fun requestWidgetRefresh() {
        onDataChanged()
    }

    suspend fun currentSettings(): AppSettings = settings.first()
}


