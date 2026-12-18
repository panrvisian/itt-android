package com.bigbrother.mobile.domain

import com.bigbrother.mobile.data.EventEntity
import com.bigbrother.mobile.data.RecordEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.ZoneOffset

class StatsCalculatorTest {

    @Test
    fun mergeIntervalsTotalMillis_mergesOverlappingAndDisjointIntervals() {
        val intervals = listOf(
            100L to 300L,
            200L to 500L,
            600L to 700L,
            150L to 250L
        )
        // Merged: [100, 500] (400ms) + [600, 700] (100ms) = 500ms
        assertEquals(500L, StatsCalculator.mergeIntervalsTotalMillis(intervals))
    }

    @Test
    fun compute_clipsToRangeAndComputesSumVsUniqueCorrectly() {
        val e1 = EventEntity(id = "e1", groupId = "g1", name = "编程")
        val e2 = EventEntity(id = "e2", groupId = "g1", name = "听播客")

        val base = 1_700_000_000_000L
        val min = 60_000L
        // Range: [base, base + 120m]
        // r1: [base - 10m, base + 60m] -> clipped [0, 60m] = 60m
        // r2: [base + 30m, base + 90m] -> clipped [30m, 90m] = 60m (overlaps 30m with r1)
        val r1 = RecordEntity(
            id = "r1",
            eventId = "e1",
            eventNameSnapshot = "编程",
            groupIdSnapshot = "g1",
            groupNameSnapshot = "开发",
            groupColorArgbSnapshot = 0xFF00AAFF.toInt(),
            startTime = base - 10 * min,
            endTime = base + 60 * min
        )
        val r2 = RecordEntity(
            id = "r2",
            eventId = "e2",
            eventNameSnapshot = "听播客",
            groupIdSnapshot = "g1",
            groupNameSnapshot = "开发",
            groupColorArgbSnapshot = 0xFF00AAFF.toInt(),
            startTime = base + 30 * min,
            endTime = base + 90 * min
        )

        val result = StatsCalculator.compute(
            records = listOf(r1, r2),
            events = listOf(e1, e2),
            rangeStart = base,
            rangeEnd = base + 120 * min,
            zoneId = ZoneOffset.UTC
        )

        assertEquals(Duration.ofMinutes(120), result.sumTotal)
        assertEquals(Duration.ofMinutes(90), result.uniqueTotal)
        assertEquals(1, result.groups.size)
        assertEquals(2, result.items.size)
        assertEquals(1, result.activeDays)
    }
}
