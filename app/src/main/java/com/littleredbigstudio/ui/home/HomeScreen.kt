package com.littleredbigstudio.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Support
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.littleredbigstudio.R
import com.littleredbigstudio.model.StudioTab
import com.littleredbigstudio.ui.StudioUiState
import com.littleredbigstudio.ui.StudioViewModel
import com.littleredbigstudio.ui.components.CollapsibleStudioPanel
import com.littleredbigstudio.ui.components.GlassCard
import com.littleredbigstudio.ui.components.StudioChip
import com.littleredbigstudio.ui.components.StudioNote
import com.littleredbigstudio.ui.theme.CrimsonBackground
import com.littleredbigstudio.ui.theme.CrimsonBorder
import com.littleredbigstudio.ui.theme.CrimsonPrimary
import com.littleredbigstudio.ui.theme.CrimsonPrimaryDark
import com.littleredbigstudio.ui.theme.CrimsonSecondary

private data class DeckItem(
    val id: String,
    val icon: ImageVector,
    val label: String,
    val note: String,
)

private val DECK_ITEMS = listOf(
    DeckItem("hf-minimax-music3-upsampler", Icons.Filled.MusicNote, "Make a song", "Verified free music generation route."),
    DeckItem("hf-applio", Icons.Filled.Mic, "Voice conversion", "Authorized speaking & singing voice swap."),
    DeckItem("hf-zimage-turbo", Icons.Filled.Image, "Make artwork", "Fast open artwork route with fallback."),
    DeckItem("hf-wan22-fast-preview", Icons.Filled.Movie, "Make video", "Open video generation route."),
    DeckItem("hf-demucs", Icons.Filled.GraphicEq, "Split stems", "Separate vocals & instruments cleanly."),
    DeckItem("hf-qwen3-chat", Icons.Filled.AutoAwesome, "Buddy writing", "Free online writing & lyric fallback."),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    onOpenAuth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var supportExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "buddy_chat") {
                BuddyLiveChatCard(uiState = uiState, viewModel = viewModel)
            }

            if (uiState.studio.entitlement.signedIn) {
                item(key = "entitlement") {
                    val ent = uiState.studio.entitlement
                    GlassCard(borderColor = CrimsonPrimary.copy(alpha = 0.4f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
                            Text(
                                text = when {
                                    ent.unlimited -> "Paid — Studio Unlimited"
                                    ent.trialActive -> "FREE — 7 days unlimited"
                                    else -> "Local-first Studio"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = ent.email.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            item(key = "welcome") {
                BuddyWelcomeCard(
                    status = uiState.buddyStatus,
                    statusMessage = uiState.buddyMessage,
                    onChooseTask = viewModel::chooseBuddyTask,
                )
            }

            item(key = "engine_deck") {
                GlassCard(borderColor = CrimsonPrimary.copy(alpha = 0.35f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(16.dp))
                        Text(
                            text = stringResource(R.string.free_engine_deck_eyebrow).uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = CrimsonPrimary,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.free_engine_deck_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pick what you want to make. Buddy chooses a live compatible free/open route.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DECK_ITEMS.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                pair.forEach { item ->
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { viewModel.selectTab(StudioTab.CREATE) }
                                            .testTag("deck_${item.id}"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = CrimsonBackground.copy(alpha = 0.6f),
                                        border = BorderStroke(1.dp, CrimsonBorder),
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Icon(item.icon, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.height(8.dp))
                                            Text(item.label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                            Spacer(Modifier.height(2.dp))
                                            Text(item.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "your_project") {
                GlassCard {
                    Text(
                        text = stringResource(R.string.your_project_title).uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.your_project_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StudioChip("Android-first")
                        StudioChip("Free/open")
                        StudioChip("Buddy-led")
                    }
                }
            }

            item(key = "next_moves") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.next_move_title).uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.next_move_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (!uiState.studio.entitlement.signedIn) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenAuth)
                                .testTag("home_sign_in_banner"),
                            shape = RoundedCornerShape(14.dp),
                            color = CrimsonPrimary.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.4f)),
                        ) {
                            Text(
                                text = "Sign in to sync your Creator Profile & Official Station. Free/local tools work right away with no API key.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    NextMoveRow(
                        index = 1,
                        title = "Bring in your track",
                        subtitle = "Pick an audio file or reference image to open a session.",
                        icon = Icons.Filled.CloudUpload,
                        done = !uiState.studio.audioUri.isNullOrBlank(),
                        onClick = { viewModel.jumpToPanel("audio-voice-file-uploads") },
                    )
                    NextMoveRow(
                        index = 2,
                        title = "Write or refine the words",
                        subtitle = "Draft lyrics locally and polish them in Create.",
                        icon = Icons.Filled.Mic,
                        done = uiState.studio.lyrics.isNotBlank(),
                        onClick = { viewModel.jumpToPanel("elite-lyrics-voice-cloning") },
                    )
                    NextMoveRow(
                        index = 3,
                        title = "Get the honest critique",
                        subtitle = "Ask Buddy for a ranked upgrade plan and mix targets.",
                        icon = Icons.Filled.Psychology,
                        done = uiState.studio.chatMessages.size >= 2,
                        onClick = { viewModel.sendChatMessage("Give me an honest critique and upgrade plan for my current track.") },
                    )
                    NextMoveRow(
                        index = 4,
                        title = "Storyboard the video",
                        subtitle = "Map scene-by-scene shots to your song timeline.",
                        icon = Icons.Filled.MovieCreation,
                        done = uiState.studio.storyboard.isNotBlank(),
                        onClick = { viewModel.jumpToPanel("automated-storyboarding") },
                    )
                }
            }

            item(key = "support") {
                CollapsibleStudioPanel(
                    eyebrow = "Free by design",
                    title = "Studio Support",
                    icon = Icons.Filled.Support,
                    expanded = supportExpanded,
                    onToggle = { supportExpanded = !supportExpanded },
                ) {
                    StudioNote(stringResource(R.string.support_note))
                }
            }

            item(key = "footer") {
                Text(
                    text = stringResource(R.string.edition_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun NextMoveRow(
    index: Int,
    title: String,
    subtitle: String,
    icon: ImageVector,
    done: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("next_move_$index"),
        shape = RoundedCornerShape(14.dp),
        color = if (done) CrimsonPrimary.copy(alpha = 0.14f) else CrimsonBackground.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, if (done) CrimsonPrimary.copy(alpha = 0.45f) else CrimsonBorder),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (done) Brush.linearGradient(listOf(CrimsonPrimary, CrimsonPrimaryDark))
                        else Brush.linearGradient(listOf(CrimsonSecondary, CrimsonSecondary)),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (done) Icons.Filled.CheckCircle else icon,
                    contentDescription = null,
                    tint = if (done) MaterialTheme.colorScheme.onPrimary else CrimsonPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$index. $title",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
