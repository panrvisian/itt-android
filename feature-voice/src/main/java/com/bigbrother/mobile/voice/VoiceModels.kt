package com.bigbrother.mobile.voice

enum class VoiceEngineKind {
    SystemSpeechRecognizer,
    LocalOfflinePack
}

sealed interface VoiceRecognitionState {
    data object Idle : VoiceRecognitionState
    data class Listening(val partialText: String = "", val rmsDb: Float = 0f) : VoiceRecognitionState
    data class Result(val text: String) : VoiceRecognitionState
    data class Error(val message: String, val canRetry: Boolean = true) : VoiceRecognitionState
}
