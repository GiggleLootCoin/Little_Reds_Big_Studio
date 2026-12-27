package com.littleredbigstudio.ui.home

import android.net.Uri
import android.provider.OpenableColumns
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.littleredbigstudio.model.BuddyCatalog
import com.littleredbigstudio.model.BuddyVoiceProfile
import com.littleredbigstudio.model.FreeRunnersCatalog
import com.littleredbigstudio.ui.components.StudioGhostButton
import com.littleredbigstudio.ui.components.StudioNote
import com.littleredbigstudio.ui.components.StudioPrimaryButton
import com.littleredbigstudio.ui.theme.CrimsonBackground
import com.littleredbigstudio.ui.theme.CrimsonBorder
import com.littleredbigstudio.ui.theme.CrimsonPrimary
import com.littleredbigstudio.ui.theme.CrimsonSecondary

@Composable
fun BuddyVoiceLabSection(
    voiceProfile: BuddyVoiceProfile,
    onUpdateVoice: ((BuddyVoiceProfile) -> BuddyVoiceProfile) -> Unit,
    onPreviewVoice: () -> Unit,
    onClearClone: () -> Unit,
    onOpenCloneRunner: (String) -> Unit,
) {
    val context = LocalContext.current
    var speakerMenuOpen by remember { mutableStateOf(false) }
    var languageMenuOpen by remember { mutableStateOf(false) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val fileName = queryDisplayName(context, uri) ?: "voice-sample.wav"
            onUpdateVoice {
                it.copy(
                    mode = "clone",
                    referenceName = fileName,
                    referenceUri = uri.toString(),
                    referenceTranscript = it.referenceTranscript.ifBlank {
                        BuddyCatalog.CLONE_REFERENCE_SENTENCE
                    },
                    cloneVerified = false,
                )
            }
        }
    }

    val selectedPreset = BuddyCatalog.VOICE_PRESETS.find { it.id == voiceProfile.speakerId }
        ?: BuddyCatalog.VOICE_PRESETS.first()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CrimsonBackground.copy(alpha = 0.55f))
            .border(1.dp, CrimsonBorder, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(CrimsonPrimary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
            }
            Column {
                Text("Buddy Voice Lab", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text("Local-first voice selection & cloning setup", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ModeTile(
                title = "Preset Voices",
                subtitle = "Red & 9 studio styles",
                selected = voiceProfile.mode == "preset",
                icon = Icons.Filled.PlayArrow,
                modifier = Modifier
                    .weight(1f)
                    .testTag("voice_mode_preset"),
                onClick = { onUpdateVoice { it.copy(mode = "preset") } },
            )
            ModeTile(
                title = "Clone a Voice",
                subtitle = "Load your reference",
                selected = voiceProfile.mode == "clone",
                icon = Icons.Filled.Mic,
                modifier = Modifier
                    .weight(1f)
                    .testTag("voice_mode_clone"),
                onClick = { onUpdateVoice { it.copy(mode = "clone") } },
            )
        }

        if (voiceProfile.mode == "preset") {
            Box {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { speakerMenuOpen = true }
                        .testTag("voice_preset_dropdown"),
                    shape = RoundedCornerShape(12.dp),
                    color = CrimsonSecondary.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, CrimsonBorder),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "${selectedPreset.label} — ${selectedPreset.note}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            selectedPreset.character,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                DropdownMenu(
                    expanded = speakerMenuOpen,
                    onDismissRequest = { speakerMenuOpen = false },
                ) {
                    BuddyCatalog.VOICE_PRESETS.forEach { preset ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(preset.label, style = MaterialTheme.typography.titleSmall)
                                    Text(preset.note, style = MaterialTheme.typography.bodySmall)
                                }
                            },
                            onClick = {
                                onUpdateVoice { it.copy(mode = "preset", speakerId = preset.id) }
                                speakerMenuOpen = false
                            },
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { languageMenuOpen = true },
                        shape = RoundedCornerShape(12.dp),
                        color = CrimsonSecondary.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, CrimsonBorder),
                    ) {
                        Text(
                            "Language: ${voiceProfile.language}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    DropdownMenu(
                        expanded = languageMenuOpen,
                        onDismissRequest = { languageMenuOpen = false },
                    ) {
                        BuddyCatalog.LANGUAGES.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang) },
                                onClick = {
                                    onUpdateVoice { it.copy(language = lang) }
                                    languageMenuOpen = false
                                },
                            )
                        }
                    }
                }
                StudioPrimaryButton(
                    text = "Preview",
                    icon = Icons.Filled.VolumeUp,
                    onClick = onPreviewVoice,
                    modifier = Modifier.testTag("preview_voice_button"),
                )
            }

            Text("Mood", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BuddyCatalog.MOODS.forEach { mood ->
                    FilterChip(
                        selected = voiceProfile.mood == mood.id,
                        onClick = { onUpdateVoice { it.copy(mood = mood.id) } },
                        label = { Text(mood.label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonPrimary.copy(alpha = 0.25f),
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }
        } else {
            StudioNote(
                text = if (voiceProfile.referenceName != null) {
                    "Sample loaded: ${voiceProfile.referenceName}. Confirm the spoken transcript below before launching Qwen3-TTS or Chatterbox."
                } else {
                    "Upload a clear 30–60 second voice sample you own or have permission to clone. Reference sentence: \"${BuddyCatalog.CLONE_REFERENCE_SENTENCE}\""
                },
            )
            OutlinedTextField(
                value = voiceProfile.referenceTranscript,
                onValueChange = { txt -> onUpdateVoice { it.copy(referenceTranscript = txt) } },
                label = { Text("Reference transcript") },
                minLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CrimsonPrimary,
                    unfocusedBorderColor = CrimsonBorder,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioGhostButton(
                    text = if (voiceProfile.referenceName != null) "Replace" else "Pick Audio",
                    icon = Icons.Filled.Upload,
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    modifier = Modifier.weight(1f).testTag("pick_voice_sample_button"),
                )
                StudioPrimaryButton(
                    text = "Open Clone",
                    icon = Icons.Filled.CheckCircle,
                    onClick = {
                        val url = FreeRunnersCatalog.byId("hf-qwen3-tts")?.url
                            ?: "https://huggingface.co/spaces/Qwen/Qwen3-TTS"
                        onOpenCloneRunner(url)
                    },
                    modifier = Modifier.weight(1f).testTag("open_clone_runner_button"),
                )
            }
            if (voiceProfile.referenceName != null) {
                TextButton(onClick = onClearClone) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(4.dp))
                    Text("Remove saved voice sample", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun ModeTile(
    title: String,
    subtitle: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) CrimsonPrimary.copy(alpha = 0.16f) else CrimsonSecondary.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, if (selected) CrimsonPrimary else CrimsonBorder),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Icon(icon, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(4.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

fun queryDisplayName(context: android.content.Context, uri: Uri): String? =
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull()
