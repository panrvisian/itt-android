package com.bigbrother.mobile.data

import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

class FamilySyncTest {

    @Test
    fun syncNow_validToken_uploadsFullCsvAndRecordsSuccess() = runBlocking {
        val sampleCsv = CsvCodec.export(
            AppBundle(
                groups = listOf(GroupEntity(id = "g1", name = "学习", colorArgb = 0xFF3366FF.toInt())),
                events = listOf(EventEntity(id = "e1", groupId = "g1", name = "高数")),
                records = listOf(
                    RecordEntity(
                        id = "r1",
                        eventId = "e1",
                        eventNameSnapshot = "高数",
                        groupIdSnapshot = "g1",
                        groupNameSnapshot = "学习",
                        groupColorArgbSnapshot = 0xFF3366FF.toInt(),
                        startTime = 1_732_406_400_000L,
                        endTime = 1_732_410_000_000L
                    )
                )
            )
        )

        val capturedMethod = AtomicReference<String>()
        val capturedToken = AtomicReference<String>()
        val capturedContentType = AtomicReference<String>()
        val capturedUserAgent = AtomicReference<String>()
        val capturedBody = AtomicReference<String>()

        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/itt") { exchange ->
            capturedMethod.set(exchange.requestMethod)
            capturedToken.set(exchange.requestHeaders.getFirst("X-ITT-Token"))
            capturedContentType.set(exchange.requestHeaders.getFirst("Content-Type"))
            capturedUserAgent.set(exchange.requestHeaders.getFirst("User-Agent"))
            val body = exchange.requestBody.readBytes()
            capturedBody.set(String(body, Charsets.UTF_8))

            val response = """{"ok":true,"ts":1734500000,"bytes":${body.size}}""".toByteArray(Charsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.start()

        try {
            val port = server.address.port
            var config = FamilySyncConfig(autoSyncEnabled = true, token = "unit-test-token-value")
            val executor = FamilySyncExecutor(
                configProvider = { config },
                onRecordSuccess = { ts -> config = config.copy(lastSuccessAtMillis = ts) },
                csvExporter = { sampleCsv },
                uploader = HttpUrlConnectionFamilySyncUploader(endpointUrl = "http://127.0.0.1:$port/itt"),
                userAgentProvider = { "ITT-Android/2.25" },
                clock = { 1_734_500_000_123L }
            )

            val outcome = executor.syncNow()
            assertTrue(outcome is FamilySyncOutcome.Success)
            val success = outcome as FamilySyncOutcome.Success
            assertEquals(1_734_500_000_123L, success.syncedAtMillis)
            assertEquals(sampleCsv.toByteArray(Charsets.UTF_8).size.toLong(), success.uploadedBytes)
            assertEquals(1_734_500_000_123L, config.lastSuccessAtMillis)

            assertEquals("PUT", capturedMethod.get())
            assertEquals("unit-test-token-value", capturedToken.get())
            assertEquals("text/csv; charset=utf-8", capturedContentType.get())
            assertEquals("ITT-Android/2.25", capturedUserAgent.get())
            assertEquals(sampleCsv, capturedBody.get())
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun syncNow_wrongToken401_returnsFailureWithoutCrashOrTokenLeak() = runBlocking {
        val secretToken = "wrong-token-should-never-leak"
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/itt") { exchange ->
            exchange.requestBody.readBytes()
            val response = """{"ok":false,"error":"unauthorized"}""".toByteArray(Charsets.UTF_8)
            exchange.sendResponseHeaders(401, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.start()

        try {
            val port = server.address.port
            var config = FamilySyncConfig(autoSyncEnabled = true, token = secretToken)
            val executor = FamilySyncExecutor(
                configProvider = { config },
                onRecordSuccess = { ts -> config = config.copy(lastSuccessAtMillis = ts) },
                csvExporter = { "#BIGBROTHER_EXPORT_V1\n" },
                uploader = HttpUrlConnectionFamilySyncUploader(endpointUrl = "http://127.0.0.1:$port/itt"),
                userAgentProvider = { "ITT-Android/2.25" },
                clock = { 1_734_500_000_000L }
            )

            val outcome = executor.syncNow()
            assertTrue(outcome is FamilySyncOutcome.Failure)
            val failure = outcome as FamilySyncOutcome.Failure
            assertTrue(failure.reason.contains("401"))
            assertFalse(failure.reason.contains(secretToken))
            assertFalse(config.toString().contains(secretToken))
            assertNull(config.lastSuccessAtMillis)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun syncNow_timeout_returnsFailureCleanly() = runBlocking {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/itt") { exchange ->
            exchange.requestBody.readBytes()
            Thread.sleep(500)
            val response = """{"ok":true}""".toByteArray(Charsets.UTF_8)
            exchange.sendResponseHeaders(200, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.start()

        try {
            val port = server.address.port
            val config = FamilySyncConfig(autoSyncEnabled = true, token = "valid-token")
            val executor = FamilySyncExecutor(
                configProvider = { config },
                onRecordSuccess = {},
                csvExporter = { "#BIGBROTHER_EXPORT_V1\n" },
                uploader = HttpUrlConnectionFamilySyncUploader(
                    endpointUrl = "http://127.0.0.1:$port/itt",
                    timeoutMs = 150
                ),
                userAgentProvider = { "ITT-Android/2.25" }
            )

            val outcome = executor.syncNow()
            assertTrue(outcome is FamilySyncOutcome.Failure)
            assertTrue((outcome as FamilySyncOutcome.Failure).reason.contains("超时"))
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun syncNow_disabledOrBlankToken_neverSendsHttpRequest() = runBlocking {
        val requestCount = AtomicInteger(0)
        val fakeUploader = object : FamilySyncUploader {
            override suspend fun uploadCsv(csvText: String, token: String, userAgent: String): FamilySyncHttpResult {
                requestCount.incrementAndGet()
                return FamilySyncHttpResult.Success(csvText.length.toLong())
            }
        }

        val disabledExecutor = FamilySyncExecutor(
            configProvider = { FamilySyncConfig(autoSyncEnabled = false, token = "abc") },
            onRecordSuccess = {},
            csvExporter = { error("Should not export CSV when disabled") },
            uploader = fakeUploader,
            userAgentProvider = { "ITT-Android/2.25" }
        )
        assertTrue(disabledExecutor.syncNow() is FamilySyncOutcome.Skipped)
        assertTrue(disabledExecutor.syncIfBackgroundCatchUpDue() is FamilySyncOutcome.Skipped)

        val blankTokenExecutor = FamilySyncExecutor(
            configProvider = { FamilySyncConfig(autoSyncEnabled = true, token = "   ") },
            onRecordSuccess = {},
            csvExporter = { error("Should not export CSV when token is blank") },
            uploader = fakeUploader,
            userAgentProvider = { "ITT-Android/2.25" }
        )
        assertTrue(blankTokenExecutor.syncNow() is FamilySyncOutcome.Skipped)
        assertTrue(blankTokenExecutor.syncIfBackgroundCatchUpDue() is FamilySyncOutcome.Skipped)

        assertEquals(0, requestCount.get())
    }

    @Test
    fun backgroundCatchUpPolicy_checksOneHourThreshold() = runBlocking {
        val oneHourMs = FamilySyncPolicy.BACKGROUND_SYNC_INTERVAL_MS
        val baseTime = 2_000_000_000L

        assertFalse(
            FamilySyncPolicy.shouldTriggerBackgroundCatchUp(
                FamilySyncConfig(autoSyncEnabled = true, token = "tok", lastSuccessAtMillis = baseTime - oneHourMs + 1_000L),
                nowMillis = baseTime
            )
        )
        assertTrue(
            FamilySyncPolicy.shouldTriggerBackgroundCatchUp(
                FamilySyncConfig(autoSyncEnabled = true, token = "tok", lastSuccessAtMillis = baseTime - oneHourMs),
                nowMillis = baseTime
            )
        )
        assertTrue(
            FamilySyncPolicy.shouldTriggerBackgroundCatchUp(
                FamilySyncConfig(autoSyncEnabled = true, token = "tok", lastSuccessAtMillis = null),
                nowMillis = baseTime
            )
        )
    }
}
