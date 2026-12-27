package com.littleredbigstudio.ui.components

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.littleredbigstudio.R
import com.littleredbigstudio.ui.theme.CrimsonBackground
import com.littleredbigstudio.ui.theme.CrimsonBorder
import com.littleredbigstudio.ui.theme.CrimsonCard
import com.littleredbigstudio.ui.theme.CrimsonEmber
import com.littleredbigstudio.ui.theme.CrimsonGold
import com.littleredbigstudio.ui.theme.CrimsonPrimary
import com.littleredbigstudio.ui.theme.CrimsonPrimaryDark
import com.littleredbigstudio.ui.theme.CrimsonPrimaryDeep
import com.littleredbigstudio.ui.theme.CrimsonSecondary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/** Animated obsidian crimson moon + rising ember atmosphere matching AnimatedBackground.tsx. */
@Composable
fun AnimatedCrimsonBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "crimson_bg")
    val moonPulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(4200), RepeatMode.Reverse),
        label = "moon_pulse",
    )
    val emberProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "ember_rise",
    )

    val embers = remember {
        listOf(
            0.12f to 0.0f,
            0.27f to 0.31f,
            0.41f to 0.62f,
            0.58f to 0.14f,
            0.72f to 0.48f,
            0.85f to 0.77f,
            0.19f to 0.84f,
            0.66f to 0.25f,
            0.91f to 0.54f,
            0.49f to 0.90f,
        )
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A0708),
                        CrimsonBackground,
                        Color(0xFF0E0505),
                    ),
                ),
            ),
    ) {
        val w = size.width
        val h = size.height

        // Ambient crimson moon glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    CrimsonPrimary.copy(alpha = 0.24f),
                    CrimsonPrimaryDark.copy(alpha = 0.10f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.82f, h * 0.14f),
                radius = w * 0.58f * moonPulse,
            ),
            radius = w * 0.58f * moonPulse,
            center = Offset(w * 0.82f, h * 0.14f),
        )

        // Lower warm horizon wash
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    CrimsonEmber.copy(alpha = 0.10f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.18f, h * 0.88f),
                radius = w * 0.65f,
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.18f, h * 0.88f),
        )

        // Subtle rising ember particles
        embers.forEachIndexed { idx, (xRatio, phase) ->
            val t = (emberProgress + phase) % 1f
            val y = h * (1.05f - t * 1.15f)
            val drift = sin((t * 2f * PI + idx).toDouble()).toFloat() * 18f
            val alpha = when {
                t < 0.15f -> t / 0.15f
                t > 0.8f -> (1f - t) / 0.2f
                else -> 1f
            } * 0.55f
            val color = if (idx % 3 == 0) CrimsonGold else CrimsonEmber
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = (2.5f + (idx % 3) * 1.4f),
                center = Offset(w * xRatio + drift, y),
            )
        }
    }
}

@Composable
fun StudioLogoImage(compact: Boolean = false, modifier: Modifier = Modifier) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_logo)
    } else {
        null
    }
    AsyncImage(
        model = R.drawable.img_studio_logo,
        contentDescription = stringResource(R.string.cd_studio_logo),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .width(if (compact) 112.dp else 164.dp)
            .aspectRatio(2.6f),
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CrimsonBorder,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CrimsonCard,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun CollapsibleStudioPanel(
    eyebrow: String?,
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(),
        label = "chevron_rotate",
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CrimsonCard,
        border = BorderStroke(1.dp, if (expanded) CrimsonPrimary.copy(alpha = 0.55f) else CrimsonBorder),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(listOf(CrimsonPrimary, CrimsonPrimaryDark)),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    if (!eyebrow.isNullOrBlank()) {
                        Text(
                            text = eyebrow.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                    tint = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(rotation),
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CrimsonBackground.copy(alpha = 0.35f))
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content,
                )
            }
        }
    }
}

@Composable
fun StudioPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CrimsonPrimary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = CrimsonPrimaryDeep.copy(alpha = 0.55f),
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun StudioGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (enabled) CrimsonBorder else CrimsonBorder.copy(alpha = 0.35f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CrimsonSecondary.copy(alpha = 0.45f),
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun StudioChip(text: String, highlighted: Boolean = false, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = if (highlighted) CrimsonPrimary.copy(alpha = 0.16f) else CrimsonSecondary.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, if (highlighted) CrimsonPrimary.copy(alpha = 0.45f) else CrimsonBorder),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun StudioReadout(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CrimsonBackground.copy(alpha = 0.6f))
            .border(1.dp, CrimsonBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun StudioNote(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CrimsonBackground.copy(alpha = 0.45f))
            .border(1.dp, CrimsonBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun StudioSliderControl(
    label: String,
    value: Float,
    valueDisplay: String,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valueDisplay, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = CrimsonPrimary,
                activeTrackColor = CrimsonPrimary,
                inactiveTrackColor = CrimsonSecondary,
            ),
        )
    }
}

/** Real Android MediaPlayer audio preview card with play/pause and live scrub bar. */
@Composable
fun AudioPlaybackCard(
    title: String,
    uriString: String,
    modifier: Modifier = Modifier,
) {
    val context: Context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var durationMs by remember { mutableIntStateOf(0) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val player = remember(uriString) { MediaPlayer() }

    DisposableEffect(uriString) {
        var prepared = false
        try {
            player.setDataSource(context, Uri.parse(uriString))
            player.setOnPreparedListener { mp ->
                prepared = true
                durationMs = mp.duration.coerceAtLeast(1)
            }
            player.setOnCompletionListener {
                isPlaying = false
                progress = 0f
            }
            player.prepareAsync()
        } catch (e: Exception) {
            errorText = "Unable to load audio preview."
        }
        onDispose {
            if (prepared) {
                runCatching { player.stop() }
            }
            runCatching { player.release() }
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            if (durationMs > 0) {
                progress = (player.currentPosition.toFloat() / durationMs).coerceIn(0f, 1f)
            }
            delay(200)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CrimsonBackground.copy(alpha = 0.65f))
            .border(1.dp, CrimsonBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(
            onClick = {
                if (errorText != null) return@IconButton
                runCatching {
                    if (player.isPlaying) {
                        player.pause()
                        isPlaying = false
                    } else {
                        player.start()
                        isPlaying = true
                    }
                }.onFailure { errorText = "Playback failed." }
            },
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = stringResource(R.string.cd_play_pause),
                tint = CrimsonPrimary,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (errorText != null) {
                Text(errorText.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            } else {
                Slider(
                    value = progress,
                    onValueChange = { fraction ->
                        progress = fraction
                        if (durationMs > 0) {
                            runCatching { player.seekTo((fraction * durationMs).toInt()) }
                        }
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = CrimsonPrimary,
                        activeTrackColor = CrimsonPrimary,
                        inactiveTrackColor = CrimsonSecondary,
                    ),
                    modifier = Modifier.height(24.dp),
                )
            }
        }
        Text(
            text = formatDuration(durationMs),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 6.dp),
        )
    }
}

private fun formatDuration(ms: Int): String {
    if (ms <= 0) return "--:--"
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%d:%02d".format(min, sec)
}
