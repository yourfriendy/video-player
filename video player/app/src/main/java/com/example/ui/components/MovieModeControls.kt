package com.example.ui.components

import kotlin.math.roundToInt
import com.example.ui.theme.bouncyClickable
import com.example.ui.theme.Motion
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.Canvas
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.AnimatedContent
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SubtitlesOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.widthIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import com.example.ui.model.MOVIE_SKIP_MS
import com.example.ui.model.MovieFit
import com.example.ui.model.formatMovieTime
import com.example.ui.model.skipTarget
import com.example.ui.theme.Ds
import com.example.ui.theme.GlassBorder
import kotlinx.coroutines.delay

/** One "skip 10 seconds" the double tap just did, so the screen can flash it. [stamp] makes repeats distinct. */
internal data class SkipEvent(val forward: Boolean, val stamp: Long)

internal fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

/** A quick "+10 s" or "-10 s" badge on the side that was double tapped. */
@Composable
internal fun BoxScope.MovieSkipFlash(event: SkipEvent?) {
    var shown by remember { mutableStateOf(false) }
    var forward by remember { mutableStateOf(true) }
    LaunchedEffect(event) {
        if (event != null) {
            forward = event.forward
            shown = true
            delay(650L)
            shown = false
        }
    }
    AnimatedVisibility(
        visible = shown,
        enter = fadeIn(tween(100)) + scaleIn(spring(dampingRatio = 0.5f, stiffness = 500f), initialScale = 0.55f),
        exit = fadeOut(tween(250)),
        modifier = Modifier.align(if (forward) Alignment.CenterEnd else Alignment.CenterStart).padding(horizontal = 56.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.size(92.dp).background(Color(0x66000000), CircleShape).padding(top = 18.dp)
        ) {
            Icon(
                imageVector = if (forward) Icons.Default.Forward10 else Icons.Default.Replay10,
                contentDescription = if (forward) "Forward 10 seconds" else "Back 10 seconds",
                tint = Color.White,
                modifier = Modifier.size(40.dp)
            )
            Text(if (forward) "+10 s" else "-10 s", color = Color.White, fontSize = Ds.Type.Small, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * Movie mode controls, drawn over the landscape video:
 * back and title, speed, fit, audio and subtitle choices and a lock along the top; back-10, play/pause and
 * forward-10 in the middle; a seek bar with the time and time left along the bottom.
 * Locked: everything else disappears and only the lock stays, so a pocket or a child cannot change anything.
 */
@Composable
internal fun MovieModeOverlay(
    title: String,
    player: ExoPlayer,
    isPlaying: Boolean,
    progressMsProvider: () -> Long,
    durationMs: Long,
    controlsVisible: Boolean,
    locked: Boolean,
    fit: MovieFit,
    speed: Float,
    onExit: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeekRatio: (Float) -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleFit: () -> Unit,
    onToggleLock: () -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Whatever audio or subtitle choice was made here is undone when movie mode ends
    DisposableEffect(player) {
        onDispose {
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
                .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .build()
        }
    }

    // Cinematic entrance: the picture fades up from black, and the title is shown big for two seconds
    val curtain = remember { Animatable(1f) }
    var showIntro by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        curtain.animateTo(0f, tween(Motion.Slow + 180, easing = Motion.Emphasized))
        delay(1_700L)
        showIntro = false
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Title card
        AnimatedVisibility(
            visible = showIntro && !locked,
            enter = fadeIn(tween(520)) + scaleIn(tween(700, easing = Motion.Emphasized), initialScale = 0.92f),
            exit = fadeOut(tween(650)) + scaleOut(tween(650), targetScale = 1.06f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "NOW SHOWING", color = Color(0xCCFFFFFF), fontSize = Ds.Type.Caption,
                    fontWeight = FontWeight.Bold, letterSpacing = 3.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    title, color = Color.White, fontSize = Ds.Type.Display, fontWeight = FontWeight.ExtraBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 2,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier.width(64.dp).height(3.dp).clip(CircleShape)
                        .background(Brush.horizontalGradient(Ds.Palette.let { listOf(it.Orange, it.Pink, it.Violet) }))
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top + WindowInsetsSides.Bottom)
                )
        ) {
            val show = controlsVisible && !locked

            // Locked: only the lock remains, and it pops in
            AnimatedVisibility(
                visible = locked && controlsVisible,
                enter = fadeIn(tween(Motion.Medium)) + scaleIn(spring(dampingRatio = 0.55f, stiffness = 420f), initialScale = 0.5f),
                exit = fadeOut(tween(Motion.Quick)) + scaleOut(tween(Motion.Quick), targetScale = 0.8f),
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp)
            ) {
                RoundGlassButton(
                    icon = Icons.Default.Lock, description = "Unlock controls",
                    onClick = { onToggleLock() }, size = 56
                )
            }

            // Soft fades so the text reads over any frame
            AnimatedVisibility(
                visible = show,
                enter = fadeIn(tween(Motion.Medium)),
                exit = fadeOut(tween(Motion.Medium)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(110.dp).align(Alignment.TopCenter)
                            .background(Brush.verticalGradient(listOf(Color(0xB3000000), Color.Transparent)))
                    )
                    Box(
                        modifier = Modifier.fillMaxWidth().height(150.dp).align(Alignment.BottomCenter)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
                    )
                }
            }

            // Top bar glides down
            AnimatedVisibility(
                visible = show,
                enter = slideInVertically(tween(Motion.Slow, easing = Motion.Emphasized)) { -it } + fadeIn(tween(Motion.Medium)),
                exit = slideOutVertically(tween(Motion.Medium)) { -it } + fadeOut(tween(Motion.Quick)),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                MovieTopBar(
                    title = title, player = player, fit = fit, speed = speed,
                    onExit = onExit, onCycleSpeed = { onInteraction(); onCycleSpeed() },
                    onCycleFit = { onInteraction(); onCycleFit() },
                    onToggleLock = onToggleLock, onInteraction = onInteraction
                )
            }

            // Transport buttons pop in with a spring
            AnimatedVisibility(
                visible = show,
                enter = scaleIn(spring(dampingRatio = 0.6f, stiffness = 380f), initialScale = 0.6f) + fadeIn(tween(Motion.Medium)),
                exit = scaleOut(tween(Motion.Quick), targetScale = 0.85f) + fadeOut(tween(Motion.Quick)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(36.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoundGlassButton(Icons.Default.Replay10, "Back 10 seconds", {
                        onInteraction()
                        onSeekRatio(skipTarget(progressMsProvider(), -MOVIE_SKIP_MS, durationMs).toFloat() / durationMs.coerceAtLeast(1L))
                    }, size = 52)
                    PlayPauseButton(isPlaying = isPlaying, onClick = { onInteraction(); onTogglePlay() })
                    RoundGlassButton(Icons.Default.Forward10, "Forward 10 seconds", {
                        onInteraction()
                        onSeekRatio(skipTarget(progressMsProvider(), MOVIE_SKIP_MS, durationMs).toFloat() / durationMs.coerceAtLeast(1L))
                    }, size = 52)
                }
            }

            // Seek bar glides up
            AnimatedVisibility(
                visible = show,
                enter = slideInVertically(tween(Motion.Slow, easing = Motion.Emphasized)) { it } + fadeIn(tween(Motion.Medium)),
                exit = slideOutVertically(tween(Motion.Medium)) { it } + fadeOut(tween(Motion.Quick)),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                CinemaSeekBar(
                    progressMsProvider = progressMsProvider,
                    durationMs = durationMs,
                    onSeekRatio = onSeekRatio,
                    onInteraction = onInteraction,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }
        }

        // The curtain: black at first, then lifts so the film appears
        if (curtain.value > 0.01f) {
            Box(modifier = Modifier.fillMaxSize().graphicsLayer { alpha = curtain.value }.background(Color.Black))
        }
    }
}

@Composable
private fun MovieTopBar(
    title: String,
    player: ExoPlayer,
    fit: MovieFit,
    speed: Float,
    onExit: () -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleFit: () -> Unit,
    onToggleLock: () -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RoundGlassButton(Icons.AutoMirrored.Filled.ArrowBack, "Leave movie mode", onExit, size = 44)
        Text(
            text = title,
            color = Color.White,
            fontSize = Ds.Type.Title,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        SubtitleToggleButton(player = player, onInteraction = onInteraction)
        TracksButton(player = player, onInteraction = onInteraction)
        PillButton(label = fit.label, onClick = onCycleFit)
        PillButton(label = speedLabel(speed), onClick = onCycleSpeed)
        RoundGlassButton(Icons.Default.LockOpen, "Lock controls", onToggleLock, size = 44)
    }
}

private fun speedLabel(speed: Float): String =
    (if (speed % 1f == 0f) speed.toInt().toString() else speed.toString()) + "×"

/**
 * A slim gradient seek bar. While you drag it grows, its thumb glows, and a time bubble follows your finger.
 * Tap anywhere on the bar to jump there.
 */
@Composable
private fun CinemaSeekBar(
    progressMsProvider: () -> Long,
    durationMs: Long,
    onSeekRatio: (Float) -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressMs = progressMsProvider()
    var dragging by remember { mutableStateOf(false) }
    var dragRatio by remember { mutableFloatStateOf(0f) }
    val ratio = if (durationMs > 0) (progressMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val shownRatio = if (dragging) dragRatio else ratio
    val shownMs = (shownRatio * durationMs).toLong()
    val thumbSize by animateDpAsState(if (dragging) 24.dp else 14.dp, spring(dampingRatio = 0.6f, stiffness = 500f), label = "seek_thumb")
    val trackHeight by animateDpAsState(if (dragging) 6.dp else 4.dp, tween(Motion.Quick), label = "seek_track")
    var widthPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(formatMovieTime(shownMs), color = Color.White, fontSize = Ds.Type.Label, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(60.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .onSizeChanged { widthPx = it.width }
                .pointerInput(durationMs) {
                    detectTapGestures { offset ->
                        onInteraction()
                        onSeekRatio((offset.x / size.width).coerceIn(0f, 1f))
                    }
                }
                .pointerInput(durationMs) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            dragging = true
                            dragRatio = (offset.x / size.width).coerceIn(0f, 1f)
                            onInteraction()
                        },
                        onDragEnd = {
                            onSeekRatio(dragRatio)
                            dragging = false
                        },
                        onDragCancel = { dragging = false },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            dragRatio = (change.position.x / size.width).coerceIn(0f, 1f)
                            onInteraction()
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val h = trackHeight.toPx()
                val cy = size.height / 2f
                drawRoundRect(
                    Color(0x40FFFFFF), topLeft = Offset(0f, cy - h / 2f),
                    size = Size(size.width, h), cornerRadius = CornerRadius(h / 2f)
                )
                val w = size.width * shownRatio
                if (w > 0f) {
                    drawRoundRect(
                        Brush.horizontalGradient(
                            listOf(Ds.Palette.Orange, Ds.Palette.Pink, Ds.Palette.Violet),
                            startX = 0f, endX = size.width
                        ),
                        topLeft = Offset(0f, cy - h / 2f), size = Size(w, h), cornerRadius = CornerRadius(h / 2f)
                    )
                }
                val r = thumbSize.toPx() / 2f
                drawCircle(Ds.Palette.Pink.copy(alpha = if (dragging) 0.45f else 0.28f), radius = r * 2f, center = Offset(w, cy))
                drawCircle(Color.White, radius = r, center = Offset(w, cy))
            }
            if (dragging) {
                val half = with(density) { 30.dp.roundToPx() }
                val x = (widthPx * shownRatio).roundToInt().minus(half).coerceIn(0, (widthPx - half * 2).coerceAtLeast(0))
                Text(
                    formatMovieTime(shownMs), color = Color.White, fontSize = Ds.Type.Label, fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier
                        .offset { IntOffset(x, -with(density) { 38.dp.roundToPx() }) }
                        .width(60.dp)
                        .background(Color(0xCC000000), RoundedCornerShape(Ds.Radius.Sm))
                        .padding(vertical = 5.dp)
                )
            }
        }
        Text(
            "-" + formatMovieTime((durationMs - shownMs).coerceAtLeast(0L)),
            color = Color(0xCCFFFFFF), fontSize = Ds.Type.Label,
            textAlign = androidx.compose.ui.text.style.TextAlign.End, modifier = Modifier.width(64.dp)
        )
    }
}

/** Turns the subtitles on or off with one tap. */
@Composable
private fun SubtitleToggleButton(player: ExoPlayer, onInteraction: () -> Unit) {
    var off by remember(player) {
        mutableStateOf(C.TRACK_TYPE_TEXT in player.trackSelectionParameters.disabledTrackTypes)
    }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onTrackSelectionParametersChanged(parameters: androidx.media3.common.TrackSelectionParameters) {
                off = C.TRACK_TYPE_TEXT in parameters.disabledTrackTypes
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
    RoundGlassButton(
        if (off) Icons.Default.SubtitlesOff else Icons.Default.Subtitles,
        if (off) "Turn subtitles on" else "Turn subtitles off",
        {
            onInteraction()
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !off).build()
        },
        size = 44,
        active = !off
    )
}

/** Language and subtitle picker: audio languages, subtitle tracks and adding a subtitle file. */
@Composable
private fun TracksButton(player: ExoPlayer, onInteraction: () -> Unit) {
    var tracks by remember(player) { mutableStateOf(player.currentTracks) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onTracksChanged(tracks2: Tracks) {
                tracks = tracks2
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
    val audio = tracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO && it.isSupported }
    val text = tracks.groups.filter { it.type == C.TRACK_TYPE_TEXT && it.isSupported }
    var open by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) addSubtitleFile(player, uri)
    }
    Box {
        RoundGlassButton(Icons.Default.Language, "Language and subtitles", { onInteraction(); open = true }, size = 44)
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = RoundedCornerShape(Ds.Radius.Xl),
            containerColor = Color(0xF2141420),
            tonalElevation = 0.dp,
            shadowElevation = 18.dp,
            border = BorderStroke(1.dp, Brush.verticalGradient(listOf(Color(0x40FFFFFF), Color(0x10FFFFFF)))),
            modifier = Modifier.widthIn(min = 220.dp)
        ) {
            if (audio.size > 1) {
                MenuHeader("Language", Icons.Default.Language)
                audio.forEachIndexed { i, group ->
                    TrackRow(group.label(i), group.isSelected) { selectTrack(player, group); open = false }
                }
            }
            if (audio.size > 1) MenuDivider()
            MenuHeader("Subtitles", Icons.Default.Subtitles)
            TrackRow("Off", text.none { it.isSelected }) {
                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).build()
                open = false
            }
            text.forEachIndexed { i, group ->
                TrackRow(group.label(i), group.isSelected) { selectTrack(player, group); open = false }
            }
            MenuDivider()
            DropdownMenuItem(
                leadingIcon = { Icon(Icons.Default.Add, null, tint = Ds.Palette.Cyan, modifier = Modifier.size(20.dp)) },
                text = { Text("Add subtitle file", color = Ds.Palette.Cyan, fontSize = Ds.Type.Body, fontWeight = FontWeight.SemiBold) },
                onClick = { open = false; picker.launch(arrayOf("*/*")) }
            )
        }
    }
}

/** One choice in the menu: the chosen one glows in the sunset colours with a check. */
@Composable
private fun TrackRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(Ds.Radius.Md))
            .then(
                if (selected) Modifier.background(Brush.horizontalGradient(listOf(Ds.Palette.Pink.copy(alpha = 0.28f), Ds.Palette.Violet.copy(alpha = 0.28f))))
                else Modifier
            )
            .bouncyClickable(pressedScale = 0.97f, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            label,
            color = if (selected) Color.White else Ds.Palette.SoftText,
            fontSize = Ds.Type.Body,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (selected) Icon(Icons.Default.Check, null, tint = Ds.Palette.PinkSoft, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun MenuDivider() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).height(1.dp).background(Color(0x1FFFFFFF)))
}

/** Adds an .srt/.vtt/.ass file to the playing item, keeps the position and turns it on. */
private fun addSubtitleFile(player: ExoPlayer, uri: android.net.Uri) {
    val item = player.currentMediaItem ?: return
    val name = uri.lastPathSegment?.lowercase().orEmpty()
    val mime = when {
        name.endsWith(".vtt") -> MimeTypes.TEXT_VTT
        name.endsWith(".ass") || name.endsWith(".ssa") -> MimeTypes.TEXT_SSA
        else -> MimeTypes.APPLICATION_SUBRIP
    }
    val sub = MediaItem.SubtitleConfiguration.Builder(uri)
        .setMimeType(mime)
        .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
        .setLabel(name.substringAfterLast('/').substringAfterLast(':').ifBlank { "Subtitles" })
        .build()
    val pos = player.currentPosition
    val index = player.currentMediaItemIndex
    player.replaceMediaItem(index, item.buildUpon().setSubtitleConfigurations(listOf(sub)).build())
    player.seekTo(index, pos)
    player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false).build()
}

@Composable
private fun MenuHeader(text: String, icon: ImageVector) {
    Row(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, null, tint = Ds.Palette.VioletSoft, modifier = Modifier.size(14.dp))
        Text(text.uppercase(), color = Ds.Palette.Muted, fontSize = Ds.Type.Caption, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}

private fun Tracks.Group.label(index: Int): String {
    val format = getTrackFormat(0)
    val language = format.language?.takeIf { it.isNotBlank() && it != "und" }
        ?.let { java.util.Locale.forLanguageTag(it).displayLanguage }
        ?.takeIf { it.isNotBlank() }
    return format.label ?: language ?: "Track ${index + 1}"
}

private fun selectTrack(player: ExoPlayer, group: Tracks.Group) {
    player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
        .setTrackTypeDisabled(group.type, false)
        .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, 0))
        .build()
}

@Composable
private fun RoundGlassButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Int = 48,
    iconSize: Int = 24,
    active: Boolean = false
) {
    val sunset = Brush.linearGradient(listOf(Ds.Palette.Pink.copy(alpha = 0.85f), Ds.Palette.Violet.copy(alpha = 0.85f)))
    Box(
        modifier = modifier
            .size(size.dp)
            .then(if (active) Modifier.shadow(10.dp, CircleShape, ambientColor = Ds.Palette.Pink, spotColor = Ds.Palette.Violet) else Modifier)
            .clip(CircleShape)
            .background(if (active) sunset else Brush.linearGradient(listOf(Color(0x59000000), Color(0x59000000))))
            .border(1.dp, Brush.verticalGradient(listOf(Color(0x66FFFFFF), Color(0x14FFFFFF))), CircleShape)
            .bouncyClickable(pressedScale = 0.88f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = icon,
            transitionSpec = { (fadeIn(tween(160)) + scaleIn(tween(160), 0.6f)) togetherWith (fadeOut(tween(100)) + scaleOut(tween(100), 0.6f)) },
            label = "glass_icon"
        ) { shown ->
            Icon(shown, contentDescription = description, tint = Color.White, modifier = Modifier.size(iconSize.dp))
        }
    }
}

/** The big play button: a glowing sunset disc whose icon morphs between play and pause. */
@Composable
private fun PlayPauseButton(isPlaying: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(76.dp)
            .shadow(18.dp, CircleShape, ambientColor = Ds.Palette.Pink, spotColor = Ds.Palette.Violet)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Ds.Palette.Pink.copy(alpha = 0.92f), Ds.Palette.Violet.copy(alpha = 0.92f))))
            .border(1.dp, Color(0x55FFFFFF), CircleShape)
            .bouncyClickable(pressedScale = 0.9f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = isPlaying,
            transitionSpec = {
                (scaleIn(spring(dampingRatio = 0.55f, stiffness = 500f), initialScale = 0.4f) + fadeIn(tween(120))) togetherWith
                    (scaleOut(tween(90), targetScale = 0.4f) + fadeOut(tween(90)))
            },
            label = "play_pause_icon"
        ) { playing ->
            Icon(
                imageVector = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (playing) "Pause" else "Play",
                tint = Color.White,
                modifier = Modifier.size(42.dp)
            )
        }
    }
}

@Composable
private fun PillButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(44.dp)
            .clip(CircleShape)
            .background(Color(0x59000000))
            .border(1.dp, Brush.verticalGradient(listOf(Color(0x66FFFFFF), Color(0x14FFFFFF))), CircleShape)
            .bouncyClickable(pressedScale = 0.92f, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = label,
            transitionSpec = {
                (fadeIn(tween(160)) + slideInVertically(tween(160)) { it / 2 }) togetherWith
                    (fadeOut(tween(100)) + slideOutVertically(tween(100)) { -it / 2 })
            },
            label = "pill_label"
        ) { text ->
            Text(text, color = Color.White, fontSize = Ds.Type.Label, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}
