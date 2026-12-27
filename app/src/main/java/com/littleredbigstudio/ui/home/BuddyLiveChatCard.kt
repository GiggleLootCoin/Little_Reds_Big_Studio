package com.littleredbigstudio.ui.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil3.compose.AsyncImage
import com.littleredbigstudio.R
import com.littleredbigstudio.model.ChatAttachment
import com.littleredbigstudio.ui.StudioUiState
import com.littleredbigstudio.ui.StudioViewModel
import com.littleredbigstudio.ui.components.GlassCard
import com.littleredbigstudio.ui.components.StudioGhostButton
import com.littleredbigstudio.ui.components.StudioPrimaryButton
import com.littleredbigstudio.ui.theme.CrimsonBackground
import com.littleredbigstudio.ui.theme.CrimsonBorder
import com.littleredbigstudio.ui.theme.CrimsonGold
import com.littleredbigstudio.ui.theme.CrimsonPrimary
import com.littleredbigstudio.ui.theme.CrimsonSecondary
import com.littleredbigstudio.ui.theme.CrimsonSuccess
import java.util.UUID

@Composable
fun BuddyLiveChatCard(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var isLiveCall by remember { mutableStateOf(false) }
    var showVoiceLab by remember { mutableStateOf(false) }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED,
        )
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    DisposableEffect(Unit) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isRecording = true
                viewModel.setBuddyListening(true)
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isRecording = false
            }
            override fun onError(error: Int) {
                isRecording = false
                isLiveCall = false
                viewModel.setBuddyListening(false, "Didn't catch that. Tap to try speaking again.")
            }
            override fun onResults(results: Bundle?) {
                isRecording = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim()
                if (!spoken.isNullOrEmpty()) {
                    viewModel.setTranscript(spoken)
                    viewModel.sendChatMessage(spoken, fromSpeech = true)
                } else {
                    viewModel.setBuddyListening(false, "I didn't catch that. Try again.")
                }
                isLiveCall = false
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) viewModel.setTranscript(partial)
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    fun startSpeechCapture() {
        val recognizer = speechRecognizer ?: run {
            viewModel.setBuddyListening(false, "Device speech recognition is unavailable. Type your message instead.")
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        runCatching {
            recognizer.startListening(intent)
        }.onFailure {
            viewModel.setBuddyListening(false, "Could not start microphone listening.")
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            viewModel.setBuddyListening(false, "Microphone ready.")
            if (isLiveCall || isRecording) startSpeechCapture()
        } else {
            isLiveCall = false
            isRecording = false
            viewModel.setBuddyListening(false, "Microphone permission denied. Type to chat with Buddy.")
        }
    }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.addAttachment(
                ChatAttachment(
                    id = UUID.randomUUID().toString(),
                    name = "camera-frame-${System.currentTimeMillis() % 10000}.jpg",
                    mimeType = "image/jpeg",
                    uriString = "memory:camera",
                ),
            )
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) cameraPreviewLauncher.launch(null)
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val name = queryDisplayName(context, uri) ?: "attachment"
            val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
            viewModel.addAttachment(
                ChatAttachment(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    mimeType = mime,
                    uriString = uri.toString(),
                ),
            )
        }
    }

    GlassCard(
        borderColor = CrimsonPrimary.copy(alpha = 0.35f),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            CrimsonPrimary.copy(alpha = 0.14f),
                            CrimsonBackground.copy(alpha = 0.45f),
                            CrimsonPrimary.copy(alpha = 0.05f),
                        ),
                    ),
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header row with Buddy portrait + controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val avatarPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_buddy_avatar) else null
                AsyncImage(
                    model = R.drawable.img_buddy_avatar,
                    contentDescription = stringResource(R.string.cd_buddy_avatar),
                    placeholder = avatarPreview,
                    error = avatarPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, CrimsonPrimary.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(16.dp))
                        Text("Buddy", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text(
                        "Talk, type, attach, and switch modes whenever you want.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { viewModel.toggleMute() },
                    modifier = Modifier.testTag("buddy_mute_button"),
                ) {
                    Icon(
                        imageVector = if (uiState.muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                        contentDescription = stringResource(R.string.cd_mute_buddy),
                        tint = if (uiState.muted) MaterialTheme.colorScheme.onSurfaceVariant else CrimsonPrimary,
                    )
                }
            }

            // Toggleable Voice Lab + Awareness strip
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StudioGhostButton(
                    text = if (showVoiceLab) "Hide Voice Lab" else "Voice Lab",
                    icon = Icons.Filled.VolumeUp,
                    onClick = { showVoiceLab = !showVoiceLab },
                    modifier = Modifier.weight(1f).testTag("toggle_voice_lab_button"),
                )
                StudioGhostButton(
                    text = "Camera Frame",
                    icon = Icons.Filled.CameraAlt,
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        if (granted) cameraPreviewLauncher.launch(null)
                        else cameraPermLauncher.launch(Manifest.permission.CAMERA)
                    },
                    modifier = Modifier.weight(1f).testTag("buddy_camera_button"),
                )
            }

            if (showVoiceLab) {
                BuddyVoiceLabSection(
                    voiceProfile = uiState.studio.voiceProfile,
                    onUpdateVoice = viewModel::updateVoiceProfile,
                    onPreviewVoice = viewModel::previewBuddyVoice,
                    onClearClone = viewModel::clearVoiceClone,
                    onOpenCloneRunner = viewModel::openExternalUrl,
                )
            }

            // Live Buddy & Tap to Talk controls
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StudioPrimaryButton(
                    text = if (isLiveCall) "End Buddy" else "Live Buddy",
                    icon = Icons.Filled.Phone,
                    onClick = {
                        if (isLiveCall) {
                            isLiveCall = false
                            isRecording = false
                            runCatching { speechRecognizer?.stopListening() }
                            viewModel.setBuddyListening(false, "Buddy call ended.")
                        } else {
                            isLiveCall = true
                            if (hasMicPermission) startSpeechCapture()
                            else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("live_buddy_button"),
                )
                StudioGhostButton(
                    text = if (isRecording) "Stop" else "Tap to Talk",
                    icon = if (isRecording) Icons.Filled.MicOff else Icons.Filled.Mic,
                    onClick = {
                        if (isRecording) {
                            isRecording = false
                            runCatching { speechRecognizer?.stopListening() }
                        } else {
                            if (hasMicPermission) startSpeechCapture()
                            else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("tap_to_talk_button"),
                )
            }

            // Live status indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isRecording -> CrimsonPrimary
                                uiState.chatBusy -> CrimsonGold
                                else -> CrimsonSuccess
                            },
                        ),
                )
                Text(
                    text = uiState.chatStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (uiState.studio.chatMessages.isNotEmpty()) {
                    IconButton(onClick = viewModel::clearChatHistory) {
                        Icon(
                            Icons.Filled.DeleteSweep,
                            contentDescription = "Clear chat history",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Chat thread
            if (uiState.studio.chatMessages.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.studio.chatMessages.takeLast(8).forEach { msg ->
                        val bg = if (msg.isUser) CrimsonPrimary.copy(alpha = 0.16f) else CrimsonSecondary.copy(alpha = 0.72f)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = if (msg.isUser) 28.dp else 0.dp,
                                    end = if (msg.isUser) 0.dp else 28.dp,
                                ),
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = BorderStroke(1.dp, if (msg.isUser) CrimsonPrimary.copy(alpha = 0.35f) else CrimsonBorder),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (msg.isUser) "YOU" else "BUDDY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.lastTranscript.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CrimsonPrimary.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.25f)),
                ) {
                    Text(
                        text = "You said: ${uiState.lastTranscript}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            // Pending attachments
            if (uiState.pendingAttachments.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    uiState.pendingAttachments.forEach { att ->
                        Surface(
                            shape = CircleShape,
                            color = CrimsonSecondary,
                            border = BorderStroke(1.dp, CrimsonBorder),
                            modifier = Modifier.clickable { viewModel.removeAttachment(att.id) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(att.name, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Icon(Icons.Filled.Close, contentDescription = "Remove ${att.name}", modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }

            // Input bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CrimsonBackground.copy(alpha = 0.72f))
                    .border(1.dp, CrimsonBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { filePicker.launch(arrayOf("image/*", "audio/*", "text/*")) },
                    modifier = Modifier.testTag("buddy_attach_button"),
                ) {
                    Icon(
                        Icons.Filled.AttachFile,
                        contentDescription = stringResource(R.string.cd_attach_file),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Talk to Buddy…", style = MaterialTheme.typography.bodyMedium) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                        unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("buddy_chat_input"),
                )
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            val txt = input
                            input = ""
                            viewModel.sendChatMessage(txt)
                        }
                    },
                    enabled = input.isNotBlank() && !uiState.chatBusy,
                    modifier = Modifier
                        .padding(end = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (input.isNotBlank()) CrimsonPrimary else CrimsonSecondary)
                        .testTag("buddy_send_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.cd_send_message),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}
