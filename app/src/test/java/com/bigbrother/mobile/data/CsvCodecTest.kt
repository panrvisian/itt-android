package com.bigbrother.mobile.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class CsvCodecTest {

    @Test
    fun exportAndParse_preservesTasksSettingsRecordsAndNotes() {
        val group = GroupEntity(id = "g1", name = "学习", colorArgb = 0xFF3366FF.toInt(), isSystem = false)
        val systemGroup = GroupEntity(id = "g_sys", name = "未分组", colorArgb = 0xFF9E9E9E.toInt(), isSystem = true)
        val event = EventEntity(id = "e1", groupId = "g1", name = "高数", isFavorite = true, sortOrder = 1)
        val record = RecordEntity(
            id = "r1",
            eventId = "e1",
            eventNameSnapshot = "高数",
            groupIdSnapshot = "g1",
            groupNameSnapshot = "学习",
            groupColorArgbSnapshot = 0xFF3366FF.toInt(),
            startTime = 1_732_406_400_000L, // 2024-11-24 00:00:00 UTC
            endTime = 1_732_410_000_000L,
            isContinuation = false,
            noteText = "第3章, \"极限\"\n复习完成",
            taskId = "t1"
        )
        val image = NoteImageEntity(id = "img1", recordId = "r1", fileName = "photo.jpg", sortOrder = 0)
        val task = TaskEntity(
            id = "t1",
            title = "完成微积分作业",
            eventId = "e1",
            location = "图书馆,三楼",
            person = "小王",
            tag = "期末",
            isCompleted = false,
            createdTime = 1_732_400_000_000L,
            completedTime = null,
            priority = 2,
            taskType = TaskType.LongTerm,
            targetDateEpochDay = LocalDate.of(2026, 12, 1).toEpochDay()
        )
        val settings = AppSettings(
            themeMode = ThemeMode.Dark,
            uiStyle = UiStyle.Material,
            monetEnabled = false,
            accentColorArgb = 0xFF112233.toInt(),
            floatingBottomBarEnabled = false,
            liquidGlassBottomBarEnabled = false,
            fontScaleMode = FontScaleMode.ExtraLarge,
            weekStartDay = DayOfWeek.MONDAY,
            wallpaperMode = WallpaperMode.Solid,
            wallpaperSolidColorArgb = 0xFF121212.toInt(),
            componentAlpha = 0.75f,
            glassEffectEnabled = true,
            wallpaperBlurRadius = 18.5f,
            ongoingNotificationEnabled = false,
            inactivityReminderEnabled = false,
            tapToStartEvent = true
        )

        val bundle = AppBundle(
            settings = settings,
            groups = listOf(systemGroup, group),
            events = listOf(event),
            records = listOf(record),
            noteImages = listOf(image),
            tasks = listOf(task)
        )

        val csv = CsvCodec.export(bundle)
        val parsed = CsvCodec.parse(csv)

        assertEquals(2, parsed.groups.size)
        assertEquals(1, parsed.events.size)
        assertEquals(1, parsed.records.size)
        assertEquals("第3章, \"极限\"\n复习完成", parsed.records.first().noteText)
        assertEquals("t1", parsed.records.first().taskId)
        assertEquals(1, parsed.noteImages.size)
        assertEquals("photo.jpg", parsed.noteImages.first().fileName)

        assertEquals(1, parsed.tasks.size)
        val parsedTask = parsed.tasks.first()
        assertEquals("t1", parsedTask.id)
        assertEquals("完成微积分作业", parsedTask.title)
        assertEquals("e1", parsedTask.eventId)
        assertEquals("图书馆,三楼", parsedTask.location)
        assertEquals("小王", parsedTask.person)
        assertEquals("期末", parsedTask.tag)
        assertEquals(TaskType.LongTerm, parsedTask.taskType)
        assertEquals(LocalDate.of(2026, 12, 1).toEpochDay(), parsedTask.targetDateEpochDay)

        assertEquals(ThemeMode.Dark, parsed.settings.themeMode)
        assertEquals(UiStyle.Material, parsed.settings.uiStyle)
        assertEquals(FontScaleMode.ExtraLarge, parsed.settings.fontScaleMode)
        assertEquals(WallpaperMode.Solid, parsed.settings.wallpaperMode)
        assertEquals(0xFF121212.toInt(), parsed.settings.wallpaperSolidColorArgb)
        assertEquals(0.75f, parsed.settings.componentAlpha, 0.001f)
        assertTrue(parsed.settings.glassEffectEnabled)
        assertEquals(18.5f, parsed.settings.wallpaperBlurRadius, 0.001f)
        assertFalse(parsed.settings.ongoingNotificationEnabled)
        assertFalse(parsed.settings.inactivityReminderEnabled)
        assertTrue(parsed.settings.tapToStartEvent)
    }
}
