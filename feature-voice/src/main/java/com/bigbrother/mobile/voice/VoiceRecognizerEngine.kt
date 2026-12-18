package com.bigbrother.mobile.voice

import android.content.Context
import kotlinx.coroutines.flow.StateFlow

interface VoiceRecognizerEngine {
    val kind: VoiceEngineKind
    val isAvailable: Boolean
    val state: StateFlow<VoiceRecognitionState>

    fun startListening(languageTag: String = "zh-CN")
    fun stopListening()
    fun cancel()
    fun release()
}

object VoiceEngineFactory {
    fun createDefault(context: Context): VoiceRecognizerEngine =
        AndroidSpeechRecognizerEngine(context.applicationContext)
}
