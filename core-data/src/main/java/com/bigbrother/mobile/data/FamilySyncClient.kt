package com.bigbrother.mobile.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.SSLException

sealed interface FamilySyncHttpResult {
    data class Success(val uploadedBytes: Long) : FamilySyncHttpResult
    data class Failure(val reason: String, val statusCode: Int? = null) : FamilySyncHttpResult
}

interface FamilySyncUploader {
    suspend fun uploadCsv(csvText: String, token: String, userAgent: String): FamilySyncHttpResult
}

/**
 * 基于标准库 [HttpURLConnection] 的轻量全量 CSV 上传客户端。
 * 固定设置非库默认 User-Agent 以避免被 Cloudflare 1010 规则拦截，并禁止自动重定向防止令牌外泄。
 */
class HttpUrlConnectionFamilySyncUploader(
    private val endpointUrl: String = ENDPOINT_URL,
    private val timeoutMs: Int = DEFAULT_TIMEOUT_MS
) : FamilySyncUploader {

    override suspend fun uploadCsv(
        csvText: String,
        token: String,
        userAgent: String
    ): FamilySyncHttpResult = withContext(Dispatchers.IO) {
        val trimmedToken = token.trim()
        require(trimmedToken.isNotBlank()) { "同步令牌不能为空" }

        val effectiveUa = userAgent.trim().ifBlank { DEFAULT_USER_AGENT }
        val payloadBytes = csvText.toByteArray(Charsets.UTF_8)

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(endpointUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                instanceFollowRedirects = false
                useCaches = false
                doInput = true
                doOutput = true
                setRequestProperty("X-ITT-Token", trimmedToken)
                setRequestProperty("Content-Type", "text/csv; charset=utf-8")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", effectiveUa)
                setFixedLengthStreamingMode(payloadBytes.size)
            }

            connection.outputStream.use { out ->
                out.write(payloadBytes)
                out.flush()
            }

            val statusCode = connection.responseCode
            val responseText = readBoundedBody(
                if (statusCode in 200..299) connection.inputStream else connection.errorStream
            )

            parseResponse(statusCode, responseText, payloadBytes.size.toLong())
        } catch (e: CancellationException) {
            throw e
        } catch (_: SocketTimeoutException) {
            FamilySyncHttpResult.Failure("请求超时（15 秒）")
        } catch (_: UnknownHostException) {
            FamilySyncHttpResult.Failure("无法解析服务器地址，请检查网络")
        } catch (_: SSLException) {
            FamilySyncHttpResult.Failure("TLS 安全连接失败")
        } catch (_: IOException) {
            FamilySyncHttpResult.Failure("网络连接异常")
        } catch (_: Exception) {
            FamilySyncHttpResult.Failure("同步请求异常")
        } finally {
            connection?.disconnect()
        }
    }

    internal fun parseResponse(
        statusCode: Int,
        responseBody: String,
        sentByteCount: Long
    ): FamilySyncHttpResult {
        return when (statusCode) {
            200 -> {
                if (FALSE_OK_REGEX.containsMatchIn(responseBody)) {
                    FamilySyncHttpResult.Failure("服务端返回失败状态 (HTTP 200)", statusCode = 200)
                } else {
                    val serverBytes = BYTES_REGEX.find(responseBody)?.groupValues?.getOrNull(1)?.toLongOrNull()
                    FamilySyncHttpResult.Success(uploadedBytes = serverBytes ?: sentByteCount)
                }
            }
            401 -> FamilySyncHttpResult.Failure("令牌无效或未授权 (HTTP 401)", statusCode = 401)
            403 -> FamilySyncHttpResult.Failure("请求被拒绝 (HTTP 403)", statusCode = 403)
            413 -> FamilySyncHttpResult.Failure("数据体积过大 (HTTP 413)", statusCode = 413)
            429 -> FamilySyncHttpResult.Failure("请求过于频繁 (HTTP 429)", statusCode = 429)
            in 500..599 -> FamilySyncHttpResult.Failure("服务端异常 (HTTP $statusCode)", statusCode = statusCode)
            else -> FamilySyncHttpResult.Failure("上传失败 (HTTP $statusCode)", statusCode = statusCode)
        }
    }

    private fun readBoundedBody(stream: InputStream?): String {
        if (stream == null) return ""
        return stream.use { input ->
            val buffer = ByteArray(MAX_RESPONSE_BYTES)
            var total = 0
            while (total < buffer.size) {
                val read = input.read(buffer, total, buffer.size - total)
                if (read <= 0) break
                total += read
            }
            String(buffer, 0, total, Charsets.UTF_8)
        }
    }

    companion object {
        const val ENDPOINT_URL = "https://family-dashboard-comments.panrvisian.workers.dev/itt"
        const val DEFAULT_TIMEOUT_MS = 15_000
        private const val DEFAULT_USER_AGENT = "ITT-Android/1.0"
        private const val MAX_RESPONSE_BYTES = 4096
        private val FALSE_OK_REGEX = Regex(""""ok"\s*:\s*false\b""")
        private val BYTES_REGEX = Regex(""""bytes"\s*:\s*(\d+)""")
    }
}
