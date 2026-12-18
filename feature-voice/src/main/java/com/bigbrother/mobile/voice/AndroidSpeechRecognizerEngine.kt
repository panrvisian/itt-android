package com.bigbrother.mobile.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class AndroidSpeechRecognizerEngine(
    context: Context
) : VoiceRecognizerEngine {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var lastPartialText: String = ""

    override val kind: VoiceEngineKind = VoiceEngineKind.SystemSpeechRecognizer
    override val isAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(appContext)

    private val _state = MutableStateFlow<VoiceRecognitionState>(VoiceRecognitionState.Idle)
    override val state: StateFlow<VoiceRecognitionState> = _state.asStateFlow()

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private fun ensureRecognizer(): SpeechRecognizer {
        val current = recognizer
        if (current != null) return current
        return SpeechRecognizer.createSpeechRecognizer(appContext).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    lastPartialText = ""
                    _state.value = VoiceRecognitionState.Listening(partialText = "", rmsDb = 0f)
                }

                override fun onBeginningOfSpeech() = Unit

                override fun onRmsChanged(rmsdB: Float) {
                    val cur = _state.value
                    if (cur is VoiceRecognitionState.Listening) {
                        _state.value = cur.copy(rmsDb = rmsdB)
                    }
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() = Unit

                override fun onError(error: Int) {
                    if (error == SpeechRecognizer.ERROR_NO_MATCH && lastPartialText.isNotBlank()) {
                        _state.value = VoiceRecognitionState.Result(lastPartialText.trim())
                        return
                    }
                    _state.value = VoiceRecognitionState.Error(
                        message = mapErrorMessage(error),
                        canRetry = error != SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS
                    )
                }

                override fun onResults(results: Bundle?) {
                    val text = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()
                    val finalText = text.ifBlank { lastPartialText.trim() }
                    _state.value = if (finalText.isNotBlank()) {
                        VoiceRecognitionState.Result(finalText)
                    } else {
                        VoiceRecognitionState.Error("未识别到有效语音，请重试")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        lastPartialText = partial
                        val cur = _state.value
                        val rms = if (cur is VoiceRecognitionState.Listening) cur.rmsDb else 0f
                        _state.value = VoiceRecognitionState.Listening(partialText = partial, rmsDb = rms)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
            recognizer = this
        }
    }

    override fun startListening(languageTag: String) {
        runOnMain {
            if (!isAvailable) {
                _state.value = VoiceRecognitionState.Error(
                    message = "当前系统未检测到内置语音服务，可直接在下方输入框使用输入法语音输入",
                    canRetry = false
                )
                return@runOnMain
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            lastPartialText = ""
            _state.value = VoiceRecognitionState.Listening(partialText = "", rmsDb = 0f)
            runCatching {
                ensureRecognizer().startListening(intent)
            }.onFailure { err ->
                _state.value = VoiceRecognitionState.Error(
                    message = err.message ?: "启动语音识别失败",
                    canRetry = true
                )
            }
        }
    }

    override fun stopListening() {
        runOnMain {
            runCatching { recognizer?.stopListening() }
        }
    }

    override fun cancel() {
        runOnMain {
            runCatching { recognizer?.cancel() }
            _state.value = VoiceRecognitionState.Idle
        }
    }

    override fun release() {
        runOnMain {
            runCatching {
                recognizer?.cancel()
                recognizer?.destroy()
            }
            recognizer = null
            _state.value = VoiceRecognitionState.Idle
        }
    }

    private fun mapErrorMessage(code: Int): String = when (code) {
        SpeechRecognizer.ERROR_AUDIO -> "录音失败，请检查麦克风占用情况"
        SpeechRecognizer.ERROR_CLIENT -> "语音识别已取消"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "缺少录音权限，请在系统设置中授权麦克风"
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "系统语音服务网络超时，可检查网络或使用输入法语音输入"
        SpeechRecognizer.ERROR_NO_MATCH -> "未听清内容，请再试一次"
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "语音服务正忙，请稍后再试"
        SpeechRecognizer.ERROR_SERVER -> "系统语音识别服务异常"
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "未检测到说话，请点击麦克风重新开始"
        else -> "语音识别不可用（错误码 $code）"
    }
}
