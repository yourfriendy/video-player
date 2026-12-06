package com.example.ui.components

import com.example.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WatchLater
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LocalVideo
import com.example.ui.model.VideoDisplayMode
import com.example.ui.theme.GlassBackground
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.Slate950
import com.example.ui.theme.Ds
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoOptionsSheet(
    video: LocalVideo,
    playbackSpeed: Float,
    displayMode: VideoDisplayMode,
    onSelectSpeed: (Float) -> Unit,
    onSelectDisplayMode: (VideoDisplayMode) -> Unit,
    onOpenInfo: () -> Unit,
    onDelete: () -> Unit,
    onEnterPiP: () -> Unit,
    onDismiss: () -> Unit,
    isWatchLater: Boolean = false,
    onToggleWatchLater: () -> Unit = {},
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val speeds = listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f)
    val displayModes = listOf(VideoDisplayMode.CROP, VideoDisplayMode.FIT, VideoDisplayMode.STRETCH)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Slate950,
        contentColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color(0x66FFFFFF), CircleShape)
            )
        },
        modifier = Modifier.testTag("video_options_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .sheetGlow()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            SheetHeader(
                title = stringResource(R.string.player_controls),
                subtitle = null,
                onClose = onDismiss,
                closeTag = "close_options_sheet_button"
            )

            SheetGap(20)

            // Playback speed
            SheetSection(Icons.Default.Speed, stringResource(R.string.playback_speed), Ds.Palette.VioletSoft)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                speeds.forEach { speed ->
                    ChoiceChip(
                        label = "${speed}x",
                        selected = kotlin.math.abs(speed - playbackSpeed) < 0.01f,
                        tint = Ds.Palette.Violet,
                        onClick = { onSelectSpeed(speed) },
                        modifier = Modifier.weight(1f),
                        hPad = 2
                    )
                }
            }

            SheetGap()

            // Fit to screen
            SheetSection(Icons.Default.AspectRatio, stringResource(R.string.aspect_fit_mode), Color(0xFF38BDF8))
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                displayModes.forEach { mode ->
                    ChoiceChip(
                        label = mode.label,
                        selected = mode == displayMode,
                        tint = Color(0xFF0EA5E9),
                        onClick = { onSelectDisplayMode(mode) },
                        modifier = Modifier.weight(1f),
                        hPad = 4
                    )
                }
            }

            SheetGap()

            // Actions
            SheetActionCard(
                icon = Icons.Default.PictureInPictureAlt,
                title = stringResource(R.string.system_pop_up_player_pip),
                subtitle = stringResource(R.string.float_video_on_home_screen_and),
                tint = Ds.Palette.Violet,
                hero = true,
                onClick = { onDismiss(); onEnterPiP() },
                modifier = Modifier.testTag("options_pip_button")
            )
            Spacer(modifier = Modifier.height(10.dp))
            SheetActionCard(
                icon = Icons.Default.WatchLater,
                title = if (isWatchLater) "Remove from Watch Later" else "Save to Watch Later",
                subtitle = if (isWatchLater) "It is on your Watch Later list" else "Keep it for a quiet moment",
                tint = Ds.Palette.Warn,
                onClick = { onToggleWatchLater(); onDismiss() },
                modifier = Modifier.testTag("options_watch_later_button")
            )
            Spacer(modifier = Modifier.height(10.dp))
            SheetActionCard(
                icon = Icons.Default.Info,
                title = stringResource(R.string.video_details_specs),
                subtitle = stringResource(R.string.resolution_codec_bitrate_audio_and_path),
                tint = Color(0xFF38BDF8),
                onClick = { onDismiss(); onOpenInfo() },
                modifier = Modifier.testTag("options_info_button")
            )
            Spacer(modifier = Modifier.height(10.dp))
            SheetActionCard(
                icon = Icons.Default.Delete,
                title = stringResource(R.string.delete_clip),
                subtitle = stringResource(R.string.remove_from_device_or_local_feed),
                tint = Ds.Palette.Bad,
                titleColor = Ds.Palette.Bad,
                subtitleColor = Color(0xFFFDA4AF),
                onClick = { onDismiss(); onDelete() },
                modifier = Modifier.testTag("options_delete_button")
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
