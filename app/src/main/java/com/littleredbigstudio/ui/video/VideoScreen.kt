package com.littleredbigstudio.ui.video

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.littleredbigstudio.model.FreeRunnersCatalog
import com.littleredbigstudio.ui.StudioUiState
import com.littleredbigstudio.ui.StudioViewModel
import com.littleredbigstudio.ui.components.CollapsibleStudioPanel
import com.littleredbigstudio.ui.components.StudioGhostButton
import com.littleredbigstudio.ui.components.StudioNote
import com.littleredbigstudio.ui.components.StudioPrimaryButton
import com.littleredbigstudio.ui.components.StudioReadout
import com.littleredbigstudio.ui.components.StudioSliderControl
import com.littleredbigstudio.ui.theme.CrimsonBackground
import com.littleredbigstudio.ui.theme.CrimsonBorder
import com.littleredbigstudio.ui.theme.CrimsonPrimary

@Composable
fun VideoScreen(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier,
) {
    var storyboardExpanded by remember { mutableStateOf(true) }
    var videoExpanded by remember { mutableStateOf(true) }
    var seoExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.openPanelRequest) {
        when (uiState.openPanelRequest) {
            "automated-storyboarding" -> {
                storyboardExpanded = true
                viewModel.clearOpenPanelRequest()
            }
            "full-music-video" -> {
                videoExpanded = true
                viewModel.clearOpenPanelRequest()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "storyboard_panel") {
                CollapsibleStudioPanel(
                    eyebrow = "Video prep",
                    title = "Automated Storyboarding",
                    icon = Icons.Filled.MovieCreation,
                    expanded = storyboardExpanded,
                    onToggle = { storyboardExpanded = !storyboardExpanded },
                ) {
                    Text(
                        text = "Build a complete scene-by-scene shot list locally, then carry it straight into your video renderer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = uiState.studio.title,
                        onValueChange = viewModel::updateTitle,
                        label = { Text("Track title") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonPrimary,
                            unfocusedBorderColor = CrimsonBorder,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("video_title_input"),
                    )
                    OutlinedTextField(
                        value = uiState.studio.direction,
                        onValueChange = viewModel::updateDirection,
                        label = { Text("Visual direction") },
                        placeholder = { Text("Cinematic performance with crimson moonlight…") },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonPrimary,
                            unfocusedBorderColor = CrimsonBorder,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("video_direction_input"),
                    )
                    StudioSliderControl(
                        label = "Scenes",
                        value = uiState.studio.sceneCount.toFloat(),
                        valueDisplay = "${uiState.studio.sceneCount}",
                        valueRange = 3f..24f,
                        onValueChange = { viewModel.updateSceneCount(it.toInt()) },
                    )
                    StudioPrimaryButton(
                        text = "Build Storyboard Locally",
                        icon = Icons.Filled.MovieCreation,
                        onClick = viewModel::buildStoryboard,
                        modifier = Modifier.fillMaxWidth().testTag("build_storyboard_button"),
                    )
                    if (uiState.studio.storyboard.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CrimsonBackground.copy(alpha = 0.65f))
                                .border(1.dp, CrimsonBorder, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = uiState.studio.storyboard,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            StudioGhostButton(
                                text = "Share Storyboard",
                                icon = Icons.Filled.Share,
                                onClick = {
                                    viewModel.shareText(
                                        uiState.studio.title.ifBlank { "Studio Storyboard" },
                                        uiState.studio.storyboard,
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            item(key = "video_generator_panel") {
                CollapsibleStudioPanel(
                    eyebrow = "Video",
                    title = "Full Music Video Generator",
                    icon = Icons.Filled.Movie,
                    expanded = videoExpanded,
                    onToggle = { videoExpanded = !videoExpanded },
                ) {
                    Text(
                        text = "Pair your finished track, reference artwork, and shot list with free/open video generation routes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StudioReadout(
                            "Song",
                            uiState.studio.audioName ?: "Not loaded",
                            modifier = Modifier.weight(1f),
                        )
                        StudioReadout(
                            "Visual ref",
                            if (uiState.studio.referenceImageUri != null) "Loaded" else "Optional",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StudioReadout(
                            "Scenes",
                            if (uiState.studio.storyboard.isNotBlank()) "${uiState.studio.sceneCount} mapped" else "None yet",
                            modifier = Modifier.weight(1f),
                        )
                        StudioReadout(
                            "Cost",
                            "Free / open",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    StudioPrimaryButton(
                        text = "Open Wan 2.2 Video Engine",
                        icon = Icons.AutoMirrored.Filled.OpenInNew,
                        onClick = {
                            FreeRunnersCatalog.byId("hf-wan22-fast-preview")?.url?.let(viewModel::openExternalUrl)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("open_wan_video_button"),
                    )
                    StudioGhostButton(
                        text = "Generate Cover Artwork (Z-Image)",
                        icon = Icons.AutoMirrored.Filled.OpenInNew,
                        onClick = {
                            FreeRunnersCatalog.byId("hf-zimage-turbo")?.url?.let(viewModel::openExternalUrl)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("open_zimage_button"),
                    )
                }
            }

            item(key = "seo_panel") {
                CollapsibleStudioPanel(
                    eyebrow = "Module 15",
                    title = "YouTube SEO Workspace",
                    icon = Icons.Filled.Power,
                    expanded = seoExpanded,
                    onToggle = { seoExpanded = !seoExpanded },
                ) {
                    StudioNote(
                        "SEO generation stays inside Buddy's orchestration layer rather than exposing provider machinery. Ask Buddy in the Home tab for titles, descriptions, and tag clusters matched to your song brief.",
                    )
                    StudioGhostButton(
                        text = "Ask Buddy for YouTube SEO",
                        onClick = {
                            val title = uiState.studio.title.ifBlank { uiState.studio.brief.ifBlank { "my new song" } }
                            viewModel.sendChatMessage("Write YouTube SEO titles, description, and hashtags for $title.")
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
