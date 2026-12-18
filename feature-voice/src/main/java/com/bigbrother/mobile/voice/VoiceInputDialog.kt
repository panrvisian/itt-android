package com.bigbrother.mobile.voice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun VoiceInputDialog(
    hasRunningRecord: Boolean,
    runningEventName: String?,
    onDismiss: () -> Unit,
    onCreateTask: (String) -> Unit,
    onAppendToRunningNote: (String) -> Unit
) {
    val context = LocalContext.current
    val engine = remember(context) { VoiceEngineFactory.createDefault(context) }
    val recognitionState by engine.state.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf("") }
    var permissionDeniedHint by remember { mutableStateOf(false) }

    DisposableEffect(engine) {
        onDispose { engine.release() }
    }

    LaunchedEffect(recognitionState) {
        when (val st = recognitionState) {
            is VoiceRecognitionState.Listening -> {
                if (st.partialText.isNotBlank()) text = st.partialText
            }
            is VoiceRecognitionState.Result -> {
                if (st.text.isNotBlank()) text = st.text
            }
            else -> Unit
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedHint = false
            engine.startListening()
        } else {
            permissionDeniedHint = true
        }
    }

    val isListening = recognitionState is VoiceRecognitionState.Listening
    val rmsDb = (recognitionState as? VoiceRecognitionState.Listening)?.rmsDb ?: 0f
    val pulseScale by animateFloatAsState(
        targetValue = if (isListening) 1f + ((rmsDb.coerceIn(0f, 12f)) / 12f) * 0.18f else 1f,
        label = "voiceMicPulse"
    )

    fun toggleRecording() {
        if (isListening) {
            engine.stopListening()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            permissionDeniedHint = false
            engine.startListening()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Dialog(onDismissRequest = {
        engine.cancel()
        onDismiss()
    }) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "语音速记",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = if (engine.kind == VoiceEngineKind.SystemSpeechRecognizer) "系统语音识别" else "离线语音包",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    onClick = ::toggleRecording,
                    shape = CircleShape,
                    color = if (isListening) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .size(76.dp)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isListening) "停止识别" else "开始语音识别",
                            tint = if (isListening) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                val statusText = when {
                    permissionDeniedHint -> "未授予麦克风权限，你仍可使用下方输入框或输入法听写"
                    recognitionState is VoiceRecognitionState.Listening -> "正在聆听，再次点击停止…"
                    recognitionState is VoiceRecognitionState.Error -> (recognitionState as VoiceRecognitionState.Error).message
                    recognitionState is VoiceRecognitionState.Result -> "识别完成，可继续修改后保存"
                    else -> "点击麦克风说话，或直接输入文本"
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (recognitionState is VoiceRecognitionState.Error || permissionDeniedHint) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("识别内容") },
                    placeholder = { Text("例如：去图书馆写高数作业") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                val trimmed = text.trim()
                if (trimmed.isNotEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                engine.cancel()
                                onCreateTask(trimmed)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("创建为待办")
                        }
                        if (hasRunningRecord) {
                            OutlinedButton(
                                onClick = {
                                    engine.cancel()
                                    onAppendToRunningNote(trimmed)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("写入「${runningEventName.orEmpty()}」备注")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            engine.cancel()
                            onDismiss()
                        }
                    ) {
                        Text("关闭")
                    }
                }
            }
        }
    }
}
