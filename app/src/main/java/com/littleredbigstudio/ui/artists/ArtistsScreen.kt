package com.littleredbigstudio.ui.artists

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.littleredbigstudio.R
import com.littleredbigstudio.ui.StudioUiState
import com.littleredbigstudio.ui.StudioViewModel
import com.littleredbigstudio.ui.components.CollapsibleStudioPanel
import com.littleredbigstudio.ui.components.StudioGhostButton
import com.littleredbigstudio.ui.components.StudioNote
import com.littleredbigstudio.ui.components.StudioPrimaryButton
import com.littleredbigstudio.ui.components.StudioReadout
import com.littleredbigstudio.ui.theme.CrimsonBackground
import com.littleredbigstudio.ui.theme.CrimsonBorder
import com.littleredbigstudio.ui.theme.CrimsonPrimary

@Composable
fun ArtistsScreen(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    onOpenAuth: () -> Unit,
    onOpenStation: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = uiState.studio.profile

    var spotlightExpanded by remember { mutableStateOf(false) }
    var profileExpanded by remember { mutableStateOf(true) }
    var stationExpanded by remember { mutableStateOf(true) }
    var accessExpanded by remember { mutableStateOf(false) }

    var displayName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var handle by remember(profile.handle) { mutableStateOf(profile.handle) }
    var stationName by remember(profile.stationName) { mutableStateOf(profile.stationName) }
    var bio by remember(profile.bio) { mutableStateOf(profile.bio) }
    var website by remember(profile.websiteUrl) { mutableStateOf(profile.websiteUrl) }
    var savedBanner by remember { mutableStateOf(false) }

    var releaseKind by remember { mutableStateOf("music") }
    var kindMenuOpen by remember { mutableStateOf(false) }
    var releaseTitle by remember { mutableStateOf("") }
    var releaseUrl by remember { mutableStateOf("") }
    var releaseDesc by remember { mutableStateOf("") }

    val kinds = listOf("music", "video", "artwork", "beat", "other")

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "spotlight_panel") {
                CollapsibleStudioPanel(
                    eyebrow = "Module 12",
                    title = "Artist Spotlight — Local",
                    icon = Icons.Filled.Favorite,
                    expanded = spotlightExpanded,
                    onToggle = { spotlightExpanded = !spotlightExpanded },
                ) {
                    StudioNote(
                        "Your creator feed is local-first. Finished work is saved on this device and can be published straight to your Official Station below.",
                    )
                }
            }

            item(key = "profile_panel") {
                CollapsibleStudioPanel(
                    eyebrow = "Module 13",
                    title = "Creator Profile",
                    icon = Icons.Filled.AccountCircle,
                    expanded = profileExpanded,
                    onToggle = { profileExpanded = !profileExpanded },
                ) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it; savedBanner = false },
                        label = { Text("Display name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonPrimary,
                            unfocusedBorderColor = CrimsonBorder,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("profile_display_name_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = handle,
                            onValueChange = { handle = it.replace(Regex("[^a-zA-Z0-9_-]"), ""); savedBanner = false },
                            label = { Text("Station handle") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CrimsonPrimary,
                                unfocusedBorderColor = CrimsonBorder,
                            ),
                            modifier = Modifier.weight(1f).testTag("profile_handle_input"),
                        )
                        OutlinedTextField(
                            value = website,
                            onValueChange = { website = it; savedBanner = false },
                            label = { Text("Website URL") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CrimsonPrimary,
                                unfocusedBorderColor = CrimsonBorder,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedTextField(
                        value = stationName,
                        onValueChange = { stationName = it; savedBanner = false },
                        label = { Text("Station name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonPrimary,
                            unfocusedBorderColor = CrimsonBorder,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it; savedBanner = false },
                        label = { Text("Bio") },
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonPrimary,
                            unfocusedBorderColor = CrimsonBorder,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    StudioPrimaryButton(
                        text = if (savedBanner) "Profile Saved" else "Save Profile & Station",
                        onClick = {
                            viewModel.updateProfile(displayName, handle, stationName, bio, website)
                            savedBanner = true
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_profile_button"),
                    )
                }
            }

            item(key = "station_panel") {
                CollapsibleStudioPanel(
                    eyebrow = "Creator Channel",
                    title = "Official Station",
                    icon = Icons.Filled.Radio,
                    expanded = stationExpanded,
                    onToggle = { stationExpanded = !stationExpanded },
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StudioReadout(
                            "Public route",
                            "/station/${profile.handle.ifBlank { "creator" }}",
                            modifier = Modifier.weight(1f),
                        )
                        StudioGhostButton(
                            text = "Preview",
                            icon = Icons.Filled.Visibility,
                            onClick = { onOpenStation(profile.handle.ifBlank { "littlered" }) },
                            modifier = Modifier.testTag("preview_station_button"),
                        )
                    }

                    Text(
                        text = "PUBLISH A FINISHED ARTIFACT",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrimsonPrimary,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Box {
                            Surface(
                                modifier = Modifier
                                    .clickable { kindMenuOpen = true }
                                    .height(56.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = CrimsonBackground.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, CrimsonBorder),
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                    Text(releaseKind.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            DropdownMenu(expanded = kindMenuOpen, onDismissRequest = { kindMenuOpen = false }) {
                                kinds.forEach { k ->
                                    DropdownMenuItem(
                                        text = { Text(k.replaceFirstChar { it.uppercase() }) },
                                        onClick = { releaseKind = k; kindMenuOpen = false },
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = releaseTitle,
                            onValueChange = { releaseTitle = it },
                            label = { Text("Release title") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CrimsonPrimary,
                                unfocusedBorderColor = CrimsonBorder,
                            ),
                            modifier = Modifier.weight(1f).testTag("station_release_title_input"),
                        )
                    }

                    OutlinedTextField(
                        value = releaseUrl,
                        onValueChange = { releaseUrl = it },
                        label = { Text("Artifact URL (https://...)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonPrimary,
                            unfocusedBorderColor = CrimsonBorder,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("station_release_url_input"),
                    )
                    OutlinedTextField(
                        value = releaseDesc,
                        onValueChange = { releaseDesc = it },
                        label = { Text("Short description (optional)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonPrimary,
                            unfocusedBorderColor = CrimsonBorder,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "Publishing requires a real playable or viewable artifact URL. Placeholder IDs are rejected.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (!uiState.stationError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                        ) {
                            Text(
                                text = uiState.stationError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }

                    StudioPrimaryButton(
                        text = "Publish to Official Station",
                        icon = Icons.Filled.Radio,
                        onClick = {
                            val beforeCount = uiState.studio.stationItems.size
                            viewModel.publishStationItem(releaseKind, releaseTitle, releaseUrl, releaseDesc)
                            if (releaseTitle.isNotBlank() && (releaseUrl.startsWith("https://") || releaseUrl.startsWith("http://") || releaseUrl.startsWith("content://"))) {
                                releaseTitle = ""
                                releaseUrl = ""
                                releaseDesc = ""
                            }
                            @Suppress("UNUSED_VARIABLE")
                            val ignored = beforeCount
                        },
                        modifier = Modifier.fillMaxWidth().testTag("publish_station_button"),
                    )

                    if (uiState.studio.stationItems.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        uiState.studio.stationItems.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CrimsonBackground.copy(alpha = 0.6f))
                                    .border(1.dp, CrimsonBorder, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${item.kind} · ${item.visibility}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { viewModel.openExternalUrl(item.assetUrl) }) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = stringResource(R.string.cd_open_external), tint = CrimsonPrimary)
                                }
                                IconButton(onClick = { viewModel.deleteStationItem(item.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_delete_item), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "access_panel") {
                CollapsibleStudioPanel(
                    eyebrow = "Account",
                    title = "Account & Privacy",
                    icon = Icons.Filled.Group,
                    expanded = accessExpanded,
                    onToggle = { accessExpanded = !accessExpanded },
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StudioReadout(
                            "Account",
                            if (uiState.studio.entitlement.signedIn) uiState.studio.entitlement.email ?: "Signed in" else "Local-first",
                            modifier = Modifier.weight(1f),
                        )
                        StudioReadout(
                            "Cloud sync",
                            if (viewModel.isSupabaseConfigured) "Configured" else "Optional",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    StudioReadout("AI API keys", "None required for free routes", modifier = Modifier.fillMaxWidth())
                    if (uiState.studio.entitlement.signedIn) {
                        StudioGhostButton(
                            text = "Sign out",
                            onClick = viewModel::signOut,
                            modifier = Modifier.fillMaxWidth().testTag("sign_out_button"),
                        )
                    } else {
                        StudioPrimaryButton(
                            text = "Sign In / Create Account",
                            onClick = onOpenAuth,
                            modifier = Modifier.fillMaxWidth().testTag("open_auth_button"),
                        )
                    }
                }
            }
        }
    }
}
