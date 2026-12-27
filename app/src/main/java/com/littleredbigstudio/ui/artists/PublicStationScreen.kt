package com.littleredbigstudio.ui.artists

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.littleredbigstudio.R
import com.littleredbigstudio.ui.StudioUiState
import com.littleredbigstudio.ui.StudioViewModel
import com.littleredbigstudio.ui.components.GlassCard
import com.littleredbigstudio.ui.components.StudioChip
import com.littleredbigstudio.ui.components.StudioGhostButton
import com.littleredbigstudio.ui.components.StudioLogoImage
import com.littleredbigstudio.ui.components.StudioNote
import com.littleredbigstudio.ui.theme.CrimsonBackground
import com.littleredbigstudio.ui.theme.CrimsonBorder
import com.littleredbigstudio.ui.theme.CrimsonPrimary
import com.littleredbigstudio.ui.theme.CrimsonSecondary

@Composable
fun PublicStationScreen(
    handle: String,
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(handle) {
        viewModel.loadPublicStation(handle)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CrimsonBackground.copy(alpha = 0.85f))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("station_back_button")) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_navigate_back),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                StudioLogoImage(compact = true)
            }
            StudioChip("Official Station", highlighted = true, modifier = Modifier.padding(end = 8.dp))
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (uiState.publicStationLoading) {
                CircularProgressIndicator(
                    color = CrimsonPrimary,
                    modifier = Modifier.padding(top = 64.dp),
                )
            } else if (uiState.publicStationProfile == null) {
                Box(modifier = Modifier.padding(16.dp).widthIn(max = 560.dp)) {
                    GlassCard {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Filled.Radio, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(36.dp))
                            Text("Station not found", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "This creator Station (@$handle) is private, unavailable, or hasn't synced yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                val profile = uiState.publicStationProfile
                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item(key = "header") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = CrimsonBackground.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, CrimsonBorder),
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    CrimsonPrimary.copy(alpha = 0.35f),
                                                    CrimsonBackground,
                                                    CrimsonSecondary,
                                                ),
                                            ),
                                        ),
                                )
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text("OFFICIAL STATION", style = MaterialTheme.typography.labelMedium, color = CrimsonPrimary)
                                    Text(profile.stationName, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text("@${profile.handle}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (profile.bio.isNotBlank()) {
                                        Text(profile.bio, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
                                    }
                                    if (profile.websiteUrl.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        StudioGhostButton(
                                            text = "Website",
                                            icon = Icons.AutoMirrored.Filled.OpenInNew,
                                            onClick = { viewModel.openExternalUrl(profile.websiteUrl) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "releases_heading") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Column {
                                Text("PUBLISHED", style = MaterialTheme.typography.labelMedium, color = CrimsonPrimary)
                                Text("Creator work", style = MaterialTheme.typography.titleLarge)
                            }
                            Text(
                                "${uiState.publicStationItems.size} release${if (uiState.publicStationItems.size == 1) "" else "s"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (uiState.publicStationItems.isEmpty()) {
                        item(key = "empty") {
                            GlassCard {
                                StudioNote("This Station has not published anything yet.")
                            }
                        }
                    } else {
                        items(uiState.publicStationItems, key = { it.id }) { item ->
                            GlassCard {
                                Text(item.kind.uppercase(), style = MaterialTheme.typography.labelMedium, color = CrimsonPrimary)
                                Spacer(Modifier.height(4.dp))
                                Text(item.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                                if (item.description.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.height(10.dp))
                                StudioGhostButton(
                                    text = "Open Release",
                                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                                    onClick = { viewModel.openExternalUrl(item.assetUrl) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
