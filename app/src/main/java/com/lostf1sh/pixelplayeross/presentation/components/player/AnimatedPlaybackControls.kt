package com.lostf1sh.pixelplayeross.presentation.components.player

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lostf1sh.pixelplayeross.R
import kotlinx.coroutines.delay

/**
 * Kanso Zen Deck playback controls: bare Prev / Next icons flanking a crisp outlined
 * circular Play/Pause ring. Keeps the full original signature for drop-in compatibility.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AnimatedPlaybackControls(
    isPlayingProvider: () -> Boolean,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 74.dp,
    baseWeight: Float = 1f,
    expansionWeight: Float = 1.1f,
    compressionWeight: Float = 0.65f,
    pressAnimationSpec: AnimationSpec<Float>,
    releaseDelay: Long = 220L,
    playPauseCornerPlaying: Dp = 60.dp,
    playPauseCornerPaused: Dp = 26.dp,
    colorOtherButtons: Color = Color.Transparent,
    colorPlayPause: Color = Color.Transparent,
    tintPlayPauseIcon: Color = MaterialTheme.colorScheme.onBackground,
    tintOtherIcons: Color = MaterialTheme.colorScheme.onBackground,
    colorPreviousButton: Color = colorOtherButtons,
    colorNextButton: Color = colorOtherButtons,
    tintPreviousIcon: Color = tintOtherIcons,
    tintNextIcon: Color = tintOtherIcons,
    playPauseIconSize: Dp = 30.dp,
    iconSize: Dp = 30.dp,
) {
    val isPlaying = isPlayingProvider()
    val latestIsPlayingProvider by rememberUpdatedState(newValue = isPlayingProvider)
    var playPauseVisualState by remember { mutableStateOf(isPlaying) }
    var playPauseTapCount by remember { mutableIntStateOf(0) }
    val hapticFeedback = LocalHapticFeedback.current

    LaunchedEffect(isPlaying) {
        playPauseVisualState = isPlaying
    }

    LaunchedEffect(playPauseTapCount) {
        if (playPauseTapCount == 0) return@LaunchedEffect
        delay(PLAY_PAUSE_CONFIRM_TIMEOUT_MS)
        playPauseVisualState = latestIsPlayingProvider()
    }

    val fg = MaterialTheme.colorScheme.onBackground
    val ringColor = fg.copy(alpha = 0.85f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height.coerceAtMost(78.dp)),
        horizontalArrangement = Arrangement.spacedBy(34.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onPrevious()
            },
            modifier = Modifier.size(52.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = stringResource(R.string.previous_track),
                tint = fg,
                modifier = Modifier.size(iconSize)
            )
        }

        Surface(
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(1.5.dp, ringColor),
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    playPauseVisualState = !playPauseVisualState
                    playPauseTapCount++
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPlayPause()
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                MorphingPlayPauseIcon(
                    isPlaying = playPauseVisualState,
                    tint = fg,
                    size = playPauseIconSize
                )
            }
        }

        IconButton(
            onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onNext()
            },
            modifier = Modifier.size(52.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = stringResource(R.string.next_track),
                tint = fg,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

private const val PLAY_PAUSE_CONFIRM_TIMEOUT_MS = 1_000L
