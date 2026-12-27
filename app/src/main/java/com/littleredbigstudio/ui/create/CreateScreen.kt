package com.littleredbigstudio.ui.create

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.littleredbigstudio.R
import com.littleredbigstudio.model.BuddyCatalog
import com.littleredbigstudio.model.FreeRunnersCatalog
import com.littleredbigstudio.ui.StudioUiState
import com.littleredbigstudio.ui.StudioViewModel
import com.littleredbigstudio.ui.components.CollapsibleStudioPanel
import com.littleredbigstudio.ui.components.StudioGhostButton
import com.littleredbigstudio.ui.components.StudioNote
import com.littleredbigstudio.ui.components.StudioPrimaryButton
import com.littleredbigstudio.ui.components.StudioReadout
import com.littleredbigstudio.ui.home.queryDisplayName
import com.littleredbigstudio.ui.theme.CrimsonBackground
import com.littleredbigstudio.ui.theme.CrimsonBorder
import com.littleredbigstudio.ui.theme.CrimsonPrimary

@Composable
fun CreateScreen(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var createExpanded by remember { mutableStateOf(true) }
    var catalogExpanded by remember { mutableStateOf(false) }

    val sourceAudioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val name = queryDisplayName(context, uri) ?: "source-song.wav"
            viewModel.setSourceAudio(name, uri.toString())
        }
    }

    val refVoicePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val name = queryDisplayName(context, uri) ?: "reference-voice.wav"
            viewModel.setRefVoice(name, uri.toString())
        }
    }

    val requestedDuration = remember(uiState.studio.brief) {
        BuddyCatalog.parseExplicitDurationSeconds(uiState.studio.brief)
    }

    androidx.compose.foundation.layout.Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "free_create_panel") {
                CollapsibleStudioPanel(
                    eyebrow = "Free Core",
                    title = "Create — Buddy runs the machinery",
                    icon = Icons.Filled.MusicNote,
                    expanded = createExpanded,
                    onToggle = { createExpanded = !createExpanded },
                ) {
                    Text(
                        text = "Draft lyrics locally, pick your audio references, and launch compatible free/open engines with one tap.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    OutlinedTextField(
                        value = uiState.studio.brief,
                        onValueChange = viewModel::updateBrief,
                        label = { Text("Song, artwork or video brief") },
                        placeholder = { Text("Genre, mood, tempo, instruments, visual world…") },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonPrimary,
                            unfocusedBorderColor = CrimsonBorder,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_brief_input"),
                    )

                    OutlinedTextField(
                        value = uiState.studio.lyrics,
                        onValueChange = viewModel::updateLyrics,
                        label = { Text("Lyrics") },
                        placeholder = { Text("Paste lyrics here, or tap Generate Lyrics to draft locally.") },
                        minLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonPrimary,
                            unfocusedBorderColor = CrimsonBorder,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_lyrics_input"),
                    )

                    val durationCopy = if (requestedDuration != null) {
                        val formatted = if (requestedDuration >= 60) {
                            "${"%.1f".format(requestedDuration / 60.0)} min"
                        } else {
                            "$requestedDuration sec"
                        }
                        "Natural track length. Explicit request detected: about $formatted."
                    } else {
                        "Natural track length. Buddy lets the music engine decide the length unless you mention a duration in your brief."
                    }
                    StudioNote(durationCopy)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PickerCard(
                            icon = Icons.Filled.Upload,
                            title = "Source audio",
                            subtitle = uiState.studio.sourceAudioName ?: "Pick song for stems/cover",
                            modifier = Modifier.weight(1f).testTag("pick_source_audio_button"),
                            onClick = { sourceAudioPicker.launch(arrayOf("audio/*")) },
                        )
                        PickerCard(
                            icon = Icons.Filled.Mic,
                            title = "Reference voice",
                            subtitle = uiState.studio.refVoiceName ?: "Pick voice sample",
                            modifier = Modifier.weight(1f).testTag("pick_ref_voice_button"),
                            onClick = { refVoicePicker.launch(arrayOf("audio/*")) },
                        )
                    }

                    // Red Cover featured card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CrimsonPrimary.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.35f)),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Filled.MusicNote, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(20.dp))
                                Column {
                                    Text("Make a complete Red cover", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "Two-stage free workflow: separate stems with Demucs, then convert the isolated vocal with Applio RVC/SVC or Seed-VC.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            StudioPrimaryButton(
                                text = "Launch Red Cover Pipeline",
                                icon = Icons.AutoMirrored.Filled.OpenInNew,
                                enabled = !uiState.studio.sourceAudioUri.isNullOrBlank(),
                                onClick = {
                                    viewModel.setCreateStatus("Opening Demucs Stem Separation first — isolate vocals, then run Applio RVC/SVC.")
                                    FreeRunnersCatalog.byId("hf-demucs")?.url?.let(viewModel::openExternalUrl)
                                },
                                modifier = Modifier.fillMaxWidth().testTag("red_cover_button"),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StudioPrimaryButton(
                            text = "Generate Music",
                            icon = Icons.Filled.MusicNote,
                            onClick = {
                                viewModel.setCreateStatus("Opening MiniMax Music 3 ZeroGPU route with your brief ready.")
                                FreeRunnersCatalog.byId("hf-minimax-music3-upsampler")?.url?.let(viewModel::openExternalUrl)
                            },
                            modifier = Modifier.weight(1f).testTag("generate_music_button"),
                        )
                        StudioGhostButton(
                            text = "Draft Lyrics",
                            icon = Icons.Filled.Edit,
                            onClick = viewModel::draftLyricsLocally,
                            modifier = Modifier.weight(1f).testTag("draft_lyrics_button"),
                        )
                    }

                    // 6 engine action cards
                    val engines = listOf(
                        Triple(Icons.Filled.Mic, "Singing Voice Swap", "hf-seed-vc"),
                        Triple(Icons.Filled.Mic, "Voice / RVC", "hf-applio"),
                        Triple(Icons.Filled.Image, "Artwork", "hf-zimage-turbo"),
                        Triple(Icons.Filled.Movie, "Video", "hf-wan22-fast-preview"),
                        Triple(Icons.Filled.ContentCut, "Split stems", "hf-demucs"),
                        Triple(Icons.Filled.AutoAwesome, "Qwen3 Chat", "hf-qwen3-chat"),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        engines.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                pair.forEach { (icon, title, runnerId) ->
                                    val runner = FreeRunnersCatalog.byId(runnerId)
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                runner?.let {
                                                    viewModel.setCreateStatus("Opening ${it.name} in browser.")
                                                    viewModel.openExternalUrl(it.url)
                                                }
                                            }
                                            .testTag("engine_btn_$runnerId"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = CrimsonBackground.copy(alpha = 0.6f),
                                        border = BorderStroke(1.dp, CrimsonBorder),
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Icon(icon, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.height(6.dp))
                                            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("Free route", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    StudioNote(uiState.createStatus)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StudioReadout("Routing", "Automatic free", modifier = Modifier.weight(1f))
                        StudioReadout("Cost target", "Free / open", modifier = Modifier.weight(1f))
                    }
                }
            }

            if (uiState.studio.artifacts.isNotEmpty()) {
                item(key = "artifacts_header") {
                    Text(
                        text = "SAVED LOCAL ARTIFACTS",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrimsonPrimary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                uiState.studio.artifacts.forEach { artifact ->
                    item(key = "artifact_${artifact.id}") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = CrimsonBackground.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, CrimsonBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(artifact.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${artifact.kind.uppercase()} · ${artifact.provider}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                if (!artifact.contentText.isNullOrBlank()) {
                                    IconButton(onClick = { viewModel.shareText(artifact.title, artifact.contentText) }) {
                                        Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.cd_share_artifact), tint = CrimsonPrimary)
                                    }
                                }
                                IconButton(onClick = { viewModel.removeArtifact(artifact.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_delete_item), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "free_catalog_panel") {
                CollapsibleStudioPanel(
                    eyebrow = "Open Models",
                    title = "No-API Model Catalog (${FreeRunnersCatalog.ALL.size})",
                    icon = Icons.Filled.Power,
                    expanded = catalogExpanded,
                    onToggle = { catalogExpanded = !catalogExpanded },
                ) {
                    Text(
                        text = "Diagnostic catalog of all free/open routes configured for Little Red's Big Studio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FreeRunnersCatalog.ALL.forEach { runner ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = CrimsonBackground.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, CrimsonBorder),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(runner.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text(
                                            "${runner.capabilities.joinToString(" · ")} (${runner.kind})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrimsonPrimary,
                                        )
                                    }
                                    IconButton(onClick = { viewModel.openExternalUrl(runner.url) }) {
                                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = stringResource(R.string.cd_open_external), tint = CrimsonPrimary)
                                    }
                                }
                                Text(runner.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = CrimsonBackground.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, CrimsonBorder),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(icon, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(2.dp))
        }
    }
}
