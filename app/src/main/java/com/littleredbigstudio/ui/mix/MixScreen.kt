package com.littleredbigstudio.ui.mix

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.littleredbigstudio.R
import com.littleredbigstudio.model.FreeRunnersCatalog
import com.littleredbigstudio.model.StudioMediaItem
import com.littleredbigstudio.ui.StudioUiState
import com.littleredbigstudio.ui.StudioViewModel
import com.littleredbigstudio.ui.components.AudioPlaybackCard
import com.littleredbigstudio.ui.components.CollapsibleStudioPanel
import com.littleredbigstudio.ui.components.StudioChip
import com.littleredbigstudio.ui.components.StudioGhostButton
import com.littleredbigstudio.ui.components.StudioNote
import com.littleredbigstudio.ui.components.StudioPrimaryButton
import com.littleredbigstudio.ui.components.StudioReadout
import com.littleredbigstudio.ui.components.StudioSliderControl
import com.littleredbigstudio.ui.home.queryDisplayName
import com.littleredbigstudio.ui.theme.CrimsonBackground
import com.littleredbigstudio.ui.theme.CrimsonBorder
import com.littleredbigstudio.ui.theme.CrimsonPrimary
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MixScreen(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var uploadExpanded by remember { mutableStateOf(true) }
    var qRangeExpanded by remember { mutableStateOf(true) }
    var labExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.openPanelRequest) {
        when (uiState.openPanelRequest) {
            "audio-voice-file-uploads" -> {
                uploadExpanded = true
                viewModel.clearOpenPanelRequest()
            }
            "red-qrange" -> {
                qRangeExpanded = true
                viewModel.clearOpenPanelRequest()
            }
            "stem-studio" -> {
                labExpanded = true
                viewModel.clearOpenPanelRequest()
            }
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val name = queryDisplayName(context, uri) ?: "track.wav"
            viewModel.addUploadedFile(StudioMediaItem(UUID.randomUUID().toString(), name, uri.toString(), "audio"))
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val name = queryDisplayName(context, uri) ?: "reference-image.jpg"
            viewModel.addUploadedFile(StudioMediaItem(UUID.randomUUID().toString(), name, uri.toString(), "image"))
        }
    }

    val q = uiState.studio.qRange
    val stems = uiState.studio.stemLevels

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // UploadPanel
            item(key = "upload_panel") {
                CollapsibleStudioPanel(
                    eyebrow = "Local files",
                    title = "Audio, Voice & File Uploads",
                    icon = Icons.Filled.CloudUpload,
                    expanded = uploadExpanded,
                    onToggle = { uploadExpanded = !uploadExpanded },
                ) {
                    Text(
                        text = "Load audio tracks via Storage Access Framework or reference images via Android Photo Picker — zero broad storage permissions required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StudioPrimaryButton(
                            text = "Pick Audio",
                            icon = Icons.Filled.MusicNote,
                            onClick = { audioPicker.launch(arrayOf("audio/*")) },
                            modifier = Modifier.weight(1f).testTag("mix_pick_audio_button"),
                        )
                        StudioGhostButton(
                            text = "Pick Image",
                            icon = Icons.Filled.Image,
                            onClick = {
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).testTag("mix_pick_image_button"),
                        )
                    }

                    if (uiState.studio.uploadedFiles.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.studio.uploadedFiles.forEach { file ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(CrimsonBackground.copy(alpha = 0.55f))
                                        .border(1.dp, CrimsonBorder, RoundedCornerShape(14.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = file.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        IconButton(onClick = { viewModel.removeUploadedFile(file.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_delete_item), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    if (file.kind == "audio") {
                                        AudioPlaybackCard(title = file.name, uriString = file.uriString)
                                    } else {
                                        AsyncImage(
                                            model = file.uriString,
                                            contentDescription = file.name,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(16f / 9f)
                                                .clip(RoundedCornerShape(10.dp)),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StudioReadout("Storage", "On-device", modifier = Modifier.weight(1f))
                        StudioReadout("API key", "None", modifier = Modifier.weight(1f))
                        StudioReadout("Account", "Optional", modifier = Modifier.weight(1f))
                    }
                }
            }

            // QRangePanel
            item(key = "qrange_panel") {
                CollapsibleStudioPanel(
                    eyebrow = "Mix core",
                    title = "Red's QRange",
                    icon = Icons.Filled.Tune,
                    expanded = qRangeExpanded,
                    onToggle = { qRangeExpanded = !qRangeExpanded },
                ) {
                    Text(
                        text = "Lightweight session controls stored locally on this device. No account or API key required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    StudioSliderControl(
                        label = "Q range",
                        value = q.range,
                        valueDisplay = "${q.range.toInt()}",
                        onValueChange = { v -> viewModel.updateQRange { it.copy(range = v) } },
                    )
                    StudioSliderControl(
                        label = "Harmonic warmth",
                        value = q.warmth,
                        valueDisplay = "${q.warmth.toInt()}",
                        onValueChange = { v -> viewModel.updateQRange { it.copy(warmth = v) } },
                    )
                    StudioSliderControl(
                        label = "Bus glue",
                        value = q.glue,
                        valueDisplay = "${q.glue.toInt()}",
                        onValueChange = { v -> viewModel.updateQRange { it.copy(glue = v) } },
                    )
                    StudioSliderControl(
                        label = "True-peak ceiling",
                        value = q.ceilingDb,
                        valueDisplay = "${"%.1f".format(q.ceilingDb)} dB",
                        valueRange = -3.0f..0.0f,
                        onValueChange = { v -> viewModel.updateQRange { it.copy(ceilingDb = v) } },
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StudioChip("Radio-ready")
                        StudioChip("Local session")
                        StudioChip("No API")
                    }
                    StudioPrimaryButton(
                        text = if (uiState.qRangeApplied) "Applied" else "Apply QRange",
                        icon = if (uiState.qRangeApplied) Icons.Filled.Check else Icons.Filled.Tune,
                        onClick = viewModel::applyQRange,
                        modifier = Modifier.fillMaxWidth().testTag("apply_qrange_button"),
                    )
                }
            }

            // LabPanel
            item(key = "stem_studio_panel") {
                CollapsibleStudioPanel(
                    eyebrow = "Audio lab",
                    title = "Red'sLab Stem Studio",
                    icon = Icons.Filled.ContentCut,
                    expanded = labExpanded,
                    onToggle = { labExpanded = !labExpanded },
                ) {
                    Text(
                        text = "Local stem faders plus the free/open Demucs stem separator.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val audioUri = uiState.studio.audioUri
                    if (!audioUri.isNullOrBlank()) {
                        AudioPlaybackCard(
                            title = uiState.studio.audioName ?: "Loaded Track",
                            uriString = audioUri,
                        )
                    } else {
                        StudioNote("Pick a track in Audio, Voice & File Uploads above first.")
                    }

                    StemFaderCard("Vocals", stems.vocals, seed = 1) { v -> viewModel.updateStemLevels { it.copy(vocals = v) } }
                    StemFaderCard("Drums", stems.drums, seed = 2) { v -> viewModel.updateStemLevels { it.copy(drums = v) } }
                    StemFaderCard("Bass", stems.bass, seed = 3) { v -> viewModel.updateStemLevels { it.copy(bass = v) } }
                    StemFaderCard("Other", stems.other, seed = 4) { v -> viewModel.updateStemLevels { it.copy(other = v) } }

                    StudioPrimaryButton(
                        text = "Open Demucs Stem Separator",
                        icon = Icons.AutoMirrored.Filled.OpenInNew,
                        onClick = {
                            FreeRunnersCatalog.byId("hf-demucs")?.url?.let(viewModel::openExternalUrl)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("open_demucs_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun StemFaderCard(
    name: String,
    level: Float,
    seed: Int,
    onChange: (Float) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CrimsonBackground.copy(alpha = 0.55f))
            .border(1.dp, CrimsonBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text("${level.toInt()}%", style = MaterialTheme.typography.bodySmall, color = CrimsonPrimary)
        }
        // Stylized waveform bars scaled by stem level
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CrimsonPrimary.copy(alpha = 0.1f))
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val scale = (level / 100f).coerceIn(0.15f, 1f)
            repeat(24) { idx ->
                val rawH = 0.25f + (((idx * 17 + seed * 23) % 75) / 100f)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height((26f * rawH * scale).dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(CrimsonPrimary.copy(alpha = 0.72f)),
                )
            }
        }
        StudioSliderControl(
            label = "Level",
            value = level,
            valueDisplay = "${level.toInt()}%",
            onValueChange = onChange,
        )
    }
}
