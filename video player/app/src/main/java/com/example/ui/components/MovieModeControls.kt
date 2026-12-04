package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import com.example.ui.model.MOVIE_SKIP_MS
import com.example.ui.model.MovieFit
import com.example.ui.model.formatMovieTime
import com.example.ui.model.skipTarget
import com.example.ui.theme.Ds
import com.example.ui.theme.bouncyClickable
import com.example.ui.theme.rememberMotionEnabled
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** One "skip 10 seconds" the double tap just did, so the screen can flash it. [stamp] makes repeats distinct. */
internal data class SkipEvent(val forward: Boolean, val stamp: Long)

internal fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

// ---------------------------------------------------------------------------------------------------------------
// Look: the app's sunset gradient (orange, pink, violet) on frosted glass.
// ---------------------------------------------------------------------------------------------------------------

private val MovieSunset = Brush.linearGradient(listOf(Ds.Palette.Orange, Ds.Palette.Pink, Ds.Palette.Violet))
private val MovieGlassFill = Brush.verticalGradient(listOf(Color(0x8C000000), Color(0x52000000)))
private val MovieGlassRim = Brush.verticalGradient(listOf(Color(0x47FFFFFF), Color(0x0FFFFFFF)))
private val MovieGlassSolid = Color(0xE6101420)
private val MovieTabular = TextStyle(fontFeatureSettings = "tnum")
private val MovieTitleShadow = TextStyle(shadow = Shadow(Color(0x99000000), Offset(0f, 2f), 8f))

/**
 * A "show" switch for one group of controls. It starts hidden and flips on after the first frame, so the controls
 * play their entrance when movie mode opens, and glide away or back whenever the visibility changes after that.
 */
@Composable
private fun rememberMovieReveal(show: Boolean): MutableTransitionState<Boolean> {
    val state = remember { MutableTransitionState(false) }
    LaunchedEffect(show) { state.targetState = show }
    return state
}

/** A "+10 s" or "-10 s" badge on the side that was double tapped, with a soft ripple and a springy pop. */
@Composable
internal fun BoxScope.MovieSkipFlash(event: SkipEvent?) {
    var shown by remember { mutableStateOf(false) }
    var forward by remember { mutableStateOf(true) }
    val ripple = remember { Animatable(1f) }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(event) {
        if (event != null) {
            forward = event.forward
            shown = true
            // Every tap restarts the ripple and the pop, so quick repeats keep pulsing
            launch {
                ripple.snapTo(0f)
                ripple.animateTo(1f, tween(560, easing = FastOutSlowInEasing))
            }
            launch {
                pop.snapTo(0.78f)
                pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
            }
            delay(700L)
            shown = false
        }
    }
    AnimatedVisibility(
        visible = shown,
        enter = fadeIn(tween(90)) +
            scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow), initialScale = 0.6f),
        exit = fadeOut(tween(260)) + scaleOut(tween(260), targetScale = 0.92f),
        modifier = Modifier.align(if (forward) Alignment.CenterEnd else Alignment.CenterStart).padding(horizontal = 40.dp)
    ) {
        Box(
            modifier = Modifier
                .size(132.dp)
                .drawBehind {
                    val t = ripple.value
                    val r = size.minDimension / 2f
                    drawCircle(Color.White.copy(alpha = 0.20f * (1f - t)), radius = r * (0.55f + 0.45f * t))
                    drawCircle(
                        Ds.Palette.Pink.copy(alpha = 0.55f * (1f - t)),
                        radius = r * (0.60f + 0.40f * t),
                        style = Stroke(width = 2.dp.toPx())
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .size(88.dp)
                    .graphicsLayer {
                        scaleX = pop.value
                        scaleY = pop.value
                    }
                    .background(MovieGlassFill, CircleShape)
                    .border(1.5.dp, MovieSunset, CircleShape)
            ) {
                Icon(
                    imageVector = if (forward) Icons.Default.Forward10 else Icons.Default.Replay10,
                    contentDescription = if (forward) "Forward 10 seconds" else "Back 10 seconds",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    if (forward) "+10 s" else "-10 s",
                    color = Color.White,
                    fontSize = Ds.Type.Small,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Movie mode controls, drawn over the landscape video:
 * back and title, speed, fit, audio and subtitle choices and a lock along the top; back-10, play/pause and
 * forward-10 in the middle; a seek bar with the time and time left along the bottom.
 * Locked: everything else disappears and only the lock stays, so a pocket or a child cannot change anything.
 *
 * Motion: the lights come up when movie mode opens, the top bar drops in, the middle controls bloom and the seek bar
 * rises, one after the other. A tap that hides the controls reverses it. Leaving fades the controls first.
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

    val motion = rememberMotionEnabled()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    // Leaving: the controls glide away first, then movie mode ends
    var leaving by remember { mutableStateOf(false) }
    val showControls = controlsVisible && !leaving
    val leave: () -> Unit = {
        if (!leaving) {
            leaving = true
            scope.launch {
                delay(220L)
                onExit()
                leaving = false
            }
        }
    }

    // Lights up: a dark veil lifts over the first moments, which also softens the turn to landscape
    val curtain = remember { Animatable(if (motion) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (curtain.value > 0f) curtain.animateTo(0f, tween(700, easing = FastOutSlowInEasing))
    }

    val scrimState = rememberMovieReveal(showControls && !locked)
    val topState = rememberMovieReveal(showControls && !locked)
    val centerState = rememberMovieReveal(showControls && !locked)
    val bottomState = rememberMovieReveal(showControls && !locked)
    val lockState = rememberMovieReveal(showControls && locked)

    Box(modifier = modifier.fillMaxSize()) {
        // Soft fades so the text reads over any frame
        AnimatedVisibility(
            visibleState = scrimState,
            enter = fadeIn(tween(260)),
            exit = fadeOut(tween(220)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(120.dp).align(Alignment.TopCenter)
                        .background(Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent)))
                )
                Box(
                    modifier = Modifier.fillMaxWidth().height(170.dp).align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xD9000000))))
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
            // Top bar drops in from above
            AnimatedVisibility(
                visibleState = topState,
                enter = slideInVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)) { -it / 2 } +
                    fadeIn(tween(240)),
                exit = slideOutVertically(tween(200)) { -it / 3 } + fadeOut(tween(180)),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                MovieTopBar(
                    title = title, player = player, fit = fit, speed = speed,
                    onExit = leave,
                    onCycleSpeed = { onInteraction(); onCycleSpeed() },
                    onCycleFit = { onInteraction(); onCycleFit() },
                    onToggleLock = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleLock()
                    },
                    onInteraction = onInteraction
                )
            }

            // Skip, play and skip bloom open from the middle
            AnimatedVisibility(
                visibleState = centerState,
                enter = scaleIn(tween(340, delayMillis = 80, easing = FastOutSlowInEasing), initialScale = 0.78f) +
                    fadeIn(tween(240, delayMillis = 80)),
                exit = scaleOut(tween(180), targetScale = 0.9f) + fadeOut(tween(160)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MovieSkipButton(forward = false) {
                        onInteraction()
                        onSeekRatio(skipTarget(progressMsProvider(), -MOVIE_SKIP_MS, durationMs).toFloat() / durationMs.coerceAtLeast(1L))
                    }
                    MoviePlayOrb(isPlaying = isPlaying) {
                        onInteraction()
                        onTogglePlay()
                    }
                    MovieSkipButton(forward = true) {
                        onInteraction()
                        onSeekRatio(skipTarget(progressMsProvider(), MOVIE_SKIP_MS, durationMs).toFloat() / durationMs.coerceAtLeast(1L))
                    }
                }
            }

            // Seek bar rises from below
            AnimatedVisibility(
                visibleState = bottomState,
                enter = slideInVertically(tween(320, delayMillis = 120, easing = FastOutSlowInEasing)) { it / 2 } +
                    fadeIn(tween(260, delayMillis = 120)),
                exit = slideOutVertically(tween(200)) { it / 3 } + fadeOut(tween(180)),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                MovieSeekBar(
                    progressMsProvider = progressMsProvider,
                    durationMs = durationMs,
                    onSeekRatio = onSeekRatio,
                    onInteraction = onInteraction,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }

            // Locked: only the lock stays, and it pops in with a sunset rim
            AnimatedVisibility(
                visibleState = lockState,
                enter = fadeIn(tween(160)) +
                    scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow), initialScale = 0.5f),
                exit = fadeOut(tween(140)) + scaleOut(tween(140), targetScale = 0.8f),
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp)
            ) {
                MovieGlassButton(
                    icon = Icons.Default.Lock,
                    description = "Unlock controls",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleLock()
                    },
                    size = 56,
                    accent = true
                )
            }
        }

        // The veil that lifts when movie mode opens (drawn only, never touched, so taps pass straight through)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind { drawRect(Color.Black, alpha = 0.8f * curtain.value) }
        )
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
        MovieGlassButton(Icons.AutoMirrored.Filled.ArrowBack, "Leave movie mode", onExit, size = 44)
        Text(
            text = title,
            color = Color.White,
            fontSize = Ds.Type.Title,
            fontWeight = FontWeight.ExtraBold,
            style = MovieTitleShadow,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        MovieTracksButton(player = player, onInteraction = onInteraction)
        MoviePill(label = fit.label, onClick = onCycleFit)
        MoviePill(label = speedLabel(speed), onClick = onCycleSpeed, highlighted = speed != 1f)
        MovieGlassButton(Icons.Default.LockOpen, "Lock controls", onToggleLock, size = 44)
    }
}

private fun speedLabel(speed: Float): String =
    (if (speed % 1f == 0f) speed.toInt().toString() else speed.toString()) + "×"

/**
 * The seek bar: a sunset-gradient track that thickens under the finger, a glowing thumb, and a time bubble that
 * follows it while dragging. Tap anywhere on the track to jump there. After a drag it holds the new spot until the
 * video catches up, so the thumb never snaps back.
 */
@Composable
private fun MovieSeekBar(
    progressMsProvider: () -> Long,
    durationMs: Long,
    onSeekRatio: (Float) -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressMs = progressMsProvider()
    var dragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableFloatStateOf(0f) }
    var pending by remember { mutableStateOf<Float?>(null) }
    var trackWidthPx by remember { mutableIntStateOf(0) }

    val ratio = if (durationMs > 0) (progressMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val glide by animateFloatAsState(ratio, tween(320, easing = LinearEasing), label = "seek_glide")
    val grow by animateFloatAsState(
        targetValue = if (dragging) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "seek_grow"
    )
    val held = pending
    val shownRatio = when {
        dragging -> dragValue
        held != null -> held
        else -> glide
    }
    val shownMs = when {
        dragging -> (dragValue * durationMs).toLong()
        held != null -> (held * durationMs).toLong()
        else -> progressMs
    }

    // Let go of the held spot once the video has caught up (or after a moment, whichever comes first)
    LaunchedEffect(held) {
        if (held != null) {
            delay(900L)
            pending = null
        }
    }
    LaunchedEffect(ratio) {
        val p = pending
        if (p != null && abs(ratio - p) < 0.02f) pending = null
    }

    val latestSeek by rememberUpdatedState(onSeekRatio)
    val latestInteraction by rememberUpdatedState(onInteraction)

    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            formatMovieTime(shownMs),
            color = Color.White,
            fontSize = Ds.Type.Label,
            fontWeight = FontWeight.SemiBold,
            style = MovieTabular
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .onSizeChanged { trackWidthPx = it.width }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val pad = 10.dp.toPx()
                        val span = (size.width - 2 * pad).coerceAtLeast(1f)
                        val down = awaitFirstDown(requireUnconsumed = false)
                        dragging = true
                        dragValue = ((down.position.x - pad) / span).coerceIn(0f, 1f)
                        latestInteraction()
                        down.consume()
                        horizontalDrag(down.id) { change ->
                            dragValue = ((change.position.x - pad) / span).coerceIn(0f, 1f)
                            latestInteraction()
                            change.consume()
                        }
                        pending = dragValue
                        latestSeek(dragValue)
                        dragging = false
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pad = 10.dp.toPx()
                val left = pad
                val right = size.width - pad
                val span = (right - left).coerceAtLeast(1f)
                val cy = size.height / 2f
                val h = lerp(4.dp.toPx(), 8.dp.toPx(), grow)
                val corner = CornerRadius(h / 2f)
                val x = left + span * shownRatio

                drawRoundRect(
                    color = Color(0x33FFFFFF),
                    topLeft = Offset(left, cy - h / 2f),
                    size = Size(span, h),
                    cornerRadius = corner
                )
                val activeWidth = x - left
                if (activeWidth > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Ds.Palette.Orange, Ds.Palette.Pink, Ds.Palette.Violet),
                            startX = left,
                            endX = right
                        ),
                        topLeft = Offset(left, cy - h / 2f),
                        size = Size(activeWidth, h),
                        cornerRadius = corner
                    )
                }
                val r = lerp(5.dp.toPx(), 10.dp.toPx(), grow)
                val glowRadius = r * 2.4f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Ds.Palette.Pink.copy(alpha = 0.35f + 0.25f * grow.coerceIn(0f, 1f)),
                            Color.Transparent
                        ),
                        center = Offset(x, cy),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = Offset(x, cy)
                )
                drawCircle(Color.White, radius = r, center = Offset(x, cy))
            }

            // The time bubble follows the thumb while dragging.
            // Fully qualified on purpose: inside this Row a bare call picks RowScope.AnimatedVisibility, which Kotlin
            // refuses to call from the nested Box.
            androidx.compose.animation.AnimatedVisibility(
                visible = dragging,
                enter = fadeIn(tween(120)) +
                    scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium), initialScale = 0.7f),
                exit = fadeOut(tween(100)) + scaleOut(tween(100), targetScale = 0.8f),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset {
                        val pad = 10.dp.toPx()
                        IntOffset(
                            x = (pad + (trackWidthPx - 2 * pad) * shownRatio).roundToInt(),
                            y = -(34.dp.toPx()).roundToInt()
                        )
                    }
            ) {
                // A zero-width box centres the bubble exactly on the thumb
                Box(modifier = Modifier.width(0.dp), contentAlignment = Alignment.Center) {
                    Text(
                        formatMovieTime(shownMs),
                        color = Color.White,
                        fontSize = Ds.Type.Label,
                        fontWeight = FontWeight.Bold,
                        style = MovieTabular,
                        maxLines = 1,
                        modifier = Modifier
                            .wrapContentWidth(unbounded = true)
                            .background(MovieGlassSolid, RoundedCornerShape(Ds.Radius.Md))
                            .border(1.dp, MovieGlassRim, RoundedCornerShape(Ds.Radius.Md))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
        Text(
            "-" + formatMovieTime((durationMs - shownMs).coerceAtLeast(0L)),
            color = Color(0xCCFFFFFF),
            fontSize = Ds.Type.Label,
            style = MovieTabular
        )
    }
}

/** Audio and subtitle choices; only shown when the file has more than one audio track or any subtitles. */
@Composable
private fun MovieTracksButton(player: ExoPlayer, onInteraction: () -> Unit) {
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
    if (audio.size <= 1 && text.isEmpty()) return

    var menuOpen by remember { mutableStateOf(false) }
    Box {
        MovieGlassButton(Icons.Default.Subtitles, "Audio and subtitles", { onInteraction(); menuOpen = true }, size = 44)
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            if (audio.size > 1) {
                MovieMenuHeader("Audio")
                audio.forEachIndexed { i, group ->
                    DropdownMenuItem(
                        text = { MovieTrackLabel(group.label(i), group.isSelected) },
                        onClick = { selectTrack(player, group); menuOpen = false }
                    )
                }
            }
            if (text.isNotEmpty()) {
                MovieMenuHeader("Subtitles")
                DropdownMenuItem(
                    text = { MovieTrackLabel("Off", text.none { it.isSelected }) },
                    onClick = {
                        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).build()
                        menuOpen = false
                    }
                )
                text.forEachIndexed { i, group ->
                    DropdownMenuItem(
                        text = { MovieTrackLabel(group.label(i), group.isSelected) },
                        onClick = { selectTrack(player, group); menuOpen = false }
                    )
                }
            }
        }
    }
}

/** One audio or subtitle choice: the chosen one gets a pink tick and bold pink text. */
@Composable
private fun MovieTrackLabel(label: String, selected: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.width(22.dp)) {
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = "Selected", tint = Ds.Palette.Pink, modifier = Modifier.size(16.dp))
            }
        }
        Text(
            label,
            color = if (selected) Ds.Palette.Pink else Color.Unspecified,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun MovieMenuHeader(text: String) {
    Text(
        text.uppercase(), color = Ds.Palette.Muted, fontSize = Ds.Type.Caption, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
    )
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

/** Back 10 or forward 10. The arrow tilts the way it skips and springs back. */
@Composable
private fun MovieSkipButton(forward: Boolean, onClick: () -> Unit) {
    val tilt = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    MovieGlassButton(
        icon = if (forward) Icons.Default.Forward10 else Icons.Default.Replay10,
        description = if (forward) "Forward 10 seconds" else "Back 10 seconds",
        onClick = {
            scope.launch {
                tilt.snapTo(0f)
                tilt.animateTo(if (forward) 40f else -40f, tween(90))
                tilt.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
            }
            onClick()
        },
        size = 52,
        iconModifier = Modifier.graphicsLayer { rotationZ = tilt.value }
    )
}

/**
 * The big play/pause button: sunset gradient with a soft glow that breathes while paused. The icon morphs between
 * play and pause with a little bounce.
 */
@Composable
private fun MoviePlayOrb(isPlaying: Boolean, onClick: () -> Unit) {
    val motion = rememberMotionEnabled()
    val haptic = LocalHapticFeedback.current
    val breathe by rememberInfiniteTransition(label = "orb_breathe").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "orb_breathe_value"
    )
    val breathing = motion && !isPlaying

    Box(
        modifier = Modifier
            .size(112.dp)
            .drawBehind {
                val p = if (breathing) breathe else 0f
                val glow = size.minDimension * (0.42f + 0.08f * p)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Ds.Palette.Pink.copy(alpha = 0.38f + 0.22f * p), Color.Transparent),
                        center = center,
                        radius = glow
                    ),
                    radius = glow,
                    center = center
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .bouncyClickable(pressedScale = 0.9f) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
                .size(76.dp)
                .clip(CircleShape)
                .background(MovieSunset)
                .border(1.dp, Color(0x66FFFFFF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isPlaying,
                transitionSpec = {
                    (fadeIn(tween(140, delayMillis = 40)) +
                        scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium), initialScale = 0.4f)) togetherWith
                        (fadeOut(tween(90)) + scaleOut(tween(90), targetScale = 0.4f))
                },
                label = "play_pause_swap"
            ) { playing ->
                Icon(
                    imageVector = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (playing) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

/** Frosted-glass round button with springy press feedback. [accent] draws the sunset rim (used for the lock). */
@Composable
private fun MovieGlassButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Int = 48,
    iconSize: Int = 24,
    accent: Boolean = false,
    iconModifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .bouncyClickable(pressedScale = 0.88f, onClick = onClick)
            .size(size.dp)
            .clip(CircleShape)
            .background(MovieGlassFill)
            .border(if (accent) 1.5.dp else 1.dp, if (accent) MovieSunset else MovieGlassRim, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = Color.White, modifier = iconModifier.size(iconSize.dp))
    }
}

/** Frosted-glass pill with a label that rolls to the new value on every tap. [highlighted] fills it with the sunset. */
@Composable
private fun MoviePill(label: String, onClick: () -> Unit, highlighted: Boolean = false) {
    val accent by animateFloatAsState(if (highlighted) 1f else 0f, tween(220), label = "pill_accent")
    Box(
        modifier = Modifier
            .bouncyClickable(pressedScale = 0.92f, onClick = onClick)
            .height(44.dp)
            .clip(CircleShape)
            .background(MovieGlassFill)
            .border(1.dp, MovieGlassRim, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.matchParentSize().graphicsLayer { alpha = accent }.background(MovieSunset))
        AnimatedContent(
            targetState = label,
            modifier = Modifier.padding(horizontal = 14.dp),
            transitionSpec = {
                (slideInVertically(tween(180)) { it / 2 } + fadeIn(tween(180))) togetherWith
                    (slideOutVertically(tween(140)) { -it / 2 } + fadeOut(tween(100)))
            },
            label = "pill_label"
        ) { text ->
            Text(text, color = Color.White, fontSize = Ds.Type.Label, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}
