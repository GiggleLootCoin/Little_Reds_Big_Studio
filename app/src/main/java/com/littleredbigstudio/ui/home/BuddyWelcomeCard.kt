package com.littleredbigstudio.ui.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.littleredbigstudio.R
import com.littleredbigstudio.model.BuddyStatus
import com.littleredbigstudio.model.BuddyTask
import com.littleredbigstudio.ui.components.StudioChip
import com.littleredbigstudio.ui.components.StudioLogoImage
import com.littleredbigstudio.ui.theme.CrimsonBackground
import com.littleredbigstudio.ui.theme.CrimsonPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuddyWelcomeCard(
    status: BuddyStatus,
    statusMessage: String,
    onChooseTask: (BuddyTask) -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "buddy_float")
    val floatY by transition.animateFloat(
        initialValue = 2f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Reverse),
        label = "float_y",
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.Black,
        border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.4f)),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Hero background photo
            val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_lobby_hero) else null
            AsyncImage(
                model = R.drawable.img_lobby_hero,
                contentDescription = stringResource(R.string.cd_hero_bg),
                placeholder = heroPreview,
                error = heroPreview,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.40f),
            )
            // Crimson gradient scrim
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                CrimsonBackground.copy(alpha = 0.96f),
                                CrimsonBackground.copy(alpha = 0.78f),
                                CrimsonPrimary.copy(alpha = 0.22f),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black.copy(alpha = 0.55f))
                                    .border(1.dp, CrimsonPrimary.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "BUDDY IS READY",
                                style = MaterialTheme.typography.labelMedium,
                                color = CrimsonPrimary,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.hero_headline),
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                        )
                        Text(
                            text = stringResource(R.string.hero_headline_accent),
                            style = MaterialTheme.typography.headlineMedium,
                            color = CrimsonPrimary,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.hero_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.76f),
                        )
                    }
                }

                // Presence strip with animated floating Buddy character
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.48f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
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
                                .size(58.dp)
                                .offset(y = floatY.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, CrimsonPrimary.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = status.label.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = CrimsonPrimary,
                            )
                            Text(
                                text = statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                        }
                        StudioLogoImage(compact = true, modifier = Modifier.width(82.dp))
                    }
                }

                // 6 quick-action task cards (2 columns)
                val tasks = BuddyTask.entries
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    tasks.chunked(2).forEach { pair ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            pair.forEach { task ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onChooseTask(task) }
                                        .testTag("buddy_task_${task.name.lowercase()}"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.Black.copy(alpha = 0.5f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = task.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Icon(
                                                Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                tint = CrimsonPrimary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = task.copy,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.65f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Badges row
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StudioChip("Buddy chooses automatically", highlighted = true)
                    StudioChip("Free-first")
                    StudioChip("Android native")
                    StudioChip("No model setup")
                }
            }
        }
    }
}
