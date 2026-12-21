package com.lostf1sh.pixelplayeross.presentation.components.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.lostf1sh.pixelplayeross.R

/**
 * Kanso Zen Deck bottom toggle row: quiet hairline divider + 3 bare icons
 * (Shuffle, Repeat, Favorite) without bulky pill capsules.
 */
@Composable
fun BottomToggleRow(
    modifier: Modifier,
    isShuffleEnabled: Boolean,
    repeatMode: Int,
    isFavoriteProvider: () -> Boolean,
    onShuffleToggle: () -> Unit,
    onRepeatToggle: () -> Unit,
    onFavoriteToggle: () -> Unit,
    isShuffleTransitionInProgress: Boolean = false,
    activeColorMain: Color = MaterialTheme.colorScheme.primary,
    activeColorSecondary: Color = MaterialTheme.colorScheme.primary,
    activeColorTertiary: Color = MaterialTheme.colorScheme.primary,
    onActiveColorMain: Color = MaterialTheme.colorScheme.onPrimary,
    onActiveColorSecondary: Color = MaterialTheme.colorScheme.onPrimary,
    onActiveColorTertiary: Color = MaterialTheme.colorScheme.onPrimary,
    inactiveColor: Color = Color.Transparent,
    inactiveContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    containerColor: Color = Color.Transparent
) {
    val isFavorite = isFavoriteProvider()
    val activeTint = MaterialTheme.colorScheme.onBackground
    val mutedTint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    val repeatActive = repeatMode != Player.REPEAT_MODE_OFF
    val repeatIcon = if (repeatMode == Player.REPEAT_MODE_ONE) {
        R.drawable.rounded_repeat_one_24
    } else {
        R.drawable.rounded_repeat_24
    }

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onShuffleToggle) {
                Icon(
                    painter = painterResource(R.drawable.rounded_shuffle_24),
                    contentDescription = stringResource(R.string.cd_shuffle),
                    tint = if (isShuffleEnabled) activeTint else mutedTint,
                    modifier = Modifier.size(21.dp)
                )
            }
            IconButton(onClick = onFavoriteToggle) {
                Icon(
                    painter = painterResource(
                        if (isFavorite) R.drawable.round_favorite_24 else R.drawable.rounded_favorite_24
                    ),
                    contentDescription = stringResource(R.string.cd_favorite),
                    tint = if (isFavorite) activeTint else mutedTint,
                    modifier = Modifier.size(21.dp)
                )
            }
            IconButton(onClick = onRepeatToggle) {
                Icon(
                    painter = painterResource(repeatIcon),
                    contentDescription = stringResource(R.string.cd_repeat),
                    tint = if (repeatActive) activeTint else mutedTint,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}
