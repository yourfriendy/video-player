package com.example.ui.components

import android.view.LayoutInflater
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import com.example.R
import com.example.data.cleanup.CleanupRepository
import com.example.ui.model.CleanupFolderCard
import com.example.ui.model.CleanupMark
import com.example.ui.model.CleanupMedia
import com.example.ui.model.CleanupScope
import com.example.ui.model.MarkSort
import com.example.ui.model.sortMarks
import com.example.ui.model.formatRemaining
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Ds
import com.example.ui.viewmodel.CleanupViewModel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

private val Ink = Color(0xFF05070D)
private val GlassFill = Color.Black.copy(alpha = 0.42f)
private val GlassRim = Color.White.copy(alpha = 0.16f)
private const val SWIPE_FRACTION = 0.28f
private const val FLING_VELOCITY = 1400f

/**
 * Cleanup mode: its own full-screen page, separate from the video feed.
 * Photos and videos fill the whole screen (videos play by themselves). Swipe left or right to mark one for deletion,
 * scroll up for the next, tap Undo to take the last swipe back. Marked files are deleted after 12 hours and can be
 * cancelled until then.
 */
@Composable
fun CleanupScreen(onBack: () -> Unit, modifier: Modifier = Modifier, vm: CleanupViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var showPending by remember { mutableStateOf(false) }
    var showFolders by remember { mutableStateOf(false) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var muted by remember { mutableStateOf(true) }
    var hintVisible by remember { mutableStateOf(true) }
    val sheetOpen = showPending || showFolders

    ImmersiveBars()

    val queue = remember(state.all, state.marks, state.scope) { state.queue }
    // The pager is created already standing on the file you stopped at (once the files are loaded), never moved there
    // afterwards. It is rebuilt when you switch folder, so each folder keeps its own spot.
    val ready = state.hasAccess && !state.loading
    val pager = key(ready, state.scope) {
        val start = remember { if (ready) vm.startIndex(queue, state.scope) else 0 }
        rememberPagerState(initialPage = start) { queue.size }
    }
    val current = queue.getOrNull(pager.currentPage)
    val latestQueue by rememberUpdatedState(queue)

    // Save the file on screen every time the page changes. The first value is the start page itself, so nothing
    // can overwrite your spot with the first photo.
    LaunchedEffect(ready, state.scope) {
        if (!ready) return@LaunchedEffect
        snapshotFlow { pager.currentPage }.collect { page ->
            latestQueue.getOrNull(page)?.let { vm.saveResume(state.scope, it) }
        }
    }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    // One player for the whole screen: it follows whichever video is on screen and starts by itself
    val player = remember {
        ExoPlayer.Builder(context).build().apply { repeatMode = Player.REPEAT_MODE_ONE; volume = 0f }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    var userPaused by remember { mutableStateOf(false) }
    LaunchedEffect(current?.uri) {
        userPaused = false
        val c = current
        if (c != null && c.isVideo) {
            player.setMediaItem(MediaItem.fromUri(c.uri))
            player.prepare()
            player.playWhenReady = !sheetOpen
        } else {
            player.playWhenReady = false
            player.clearMediaItems()
        }
    }
    LaunchedEffect(sheetOpen, userPaused) { if (current?.isVideo == true) player.playWhenReady = !sheetOpen && !userPaused }
    LaunchedEffect(muted) { player.volume = if (muted) 0f else 1f }

    // Back from system settings: re-check the permission. Leaving the app: pause the video.
    DisposableEffect(owner) {
        var first = true
        val obs = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_RESUME -> { if (first) { first = false } else { vm.refresh() } }
                Lifecycle.Event.ON_PAUSE -> { player.playWhenReady = false }
                else -> {}
            }
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    LaunchedEffect(Unit) { while (true) { nowMs = System.currentTimeMillis(); delay(30_000) } }

    // Undo brings a file back: glide to it
    LaunchedEffect(state.restoredUri, queue) {
        val uri = state.restoredUri ?: return@LaunchedEffect
        val index = queue.indexOfFirst { it.uri == uri }
        if (index >= 0) {
            pager.animateScrollToPage(index)
            vm.consumeRestored()
        }
    }

    Box(modifier.fillMaxSize().background(Ink)) {
        when {
            !state.hasAccess -> AccessPage(onAllow = { context.startActivity(CleanupRepository(context).allFilesAccessIntent()) })
            state.loading -> CircularProgressIndicator(color = Ds.Palette.Cyan, modifier = Modifier.align(Alignment.Center))
            queue.isEmpty() -> EmptyPage(
                waiting = state.marks.size,
                onPickFolder = { showFolders = true },
                onShowWaiting = { showPending = true }
            )
            else -> VerticalPager(
                state = pager,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
                flingBehavior = PagerDefaults.flingBehavior(pager, pagerSnapDistance = PagerSnapDistance.atMost(1)),
                key = { queue[it].uri }
            ) { page ->
                val item = queue[page]
                CleanupPage(
                    item = item,
                    active = pager.currentPage == page,
                    player = player,
                    paused = userPaused,
                    muted = muted,
                    onTogglePause = { userPaused = !userPaused },
                    onMark = {
                        hintVisible = false
                        vm.mark(item)
                    },
                    onArmed = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
                )
            }
        }

        // Soft shades so the buttons stay readable on any picture
        if (state.hasAccess && !state.loading && queue.isNotEmpty()) {
            Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(150.dp).background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.62f), Color.Transparent))))
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(190.dp).background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.70f)))))
        }

        TopBar(
            scopeName = (state.scope as? CleanupScope.Folder)?.name ?: "All photos & videos",
            position = if (queue.isEmpty()) null else "${pager.currentPage + 1} of ${queue.size}",
            waiting = state.marks.size,
            showScope = state.hasAccess && !state.loading,
            onBack = onBack,
            onScope = { showFolders = true },
            onWaiting = { showPending = true },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        if (state.hasAccess && !state.loading && queue.isNotEmpty()) {
            BottomBar(
                canUndo = state.undoStack.isNotEmpty(),
                hintVisible = hintVisible,
                isVideo = current?.isVideo == true,
                muted = muted,
                onUndo = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    vm.undo()
                },
                onToggleMute = { muted = !muted },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    if (showFolders) {
        FolderSheet(
            cards = state.folderCards,
            total = state.all.size - state.marks.size,
            selected = state.scope,
            onPick = { vm.setScope(it); showFolders = false },
            onClose = { showFolders = false }
        )
    }
    if (showPending) {
        PendingSheet(state.marks, nowMs, onCancel = vm::cancel, onCancelAll = vm::cancelAll, onClose = { showPending = false })
    }
}

/** Hides the status and navigation bars while Cleanup is open (a swipe from the edge shows them briefly). */
@Composable
private fun ImmersiveBars() {
    val context = LocalContext.current
    val activity = remember(context) { context.findHostActivity() }
    DisposableEffect(activity) {
        val a = activity
        if (a != null) {
            val controller = WindowCompat.getInsetsController(a.window, a.window.decorView)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
            onDispose { controller.show(WindowInsetsCompat.Type.systemBars()) }
        } else {
            onDispose { }
        }
    }
}

private fun Modifier.glass(shape: androidx.compose.ui.graphics.Shape = CircleShape): Modifier =
    this.clip(shape).background(GlassFill, shape).border(1.dp, GlassRim, shape)

@Composable
private fun GlassButton(icon: ImageVector, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.size(46.dp).glass().clickable(onClick = onClick), Alignment.Center) {
        Icon(icon, contentDescription = description, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun TopBar(
    scopeName: String,
    position: String?,
    waiting: Int,
    showScope: Boolean,
    onBack: () -> Unit,
    onScope: () -> Unit,
    onWaiting: () -> Unit,
    modifier: Modifier = Modifier
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    Row(
        modifier.fillMaxWidth().padding(top = insets.calculateTopPadding() + 8.dp, start = 12.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GlassButton(AppIcons.ArrowBack, "Back", onBack)
        if (showScope) {
            Row(
                Modifier.weight(1f).height(46.dp).glass().clickable(onClick = onScope).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(AppIcons.Folder, contentDescription = null, tint = Ds.Palette.Cyan, modifier = Modifier.size(20.dp))
                Column(Modifier.weight(1f)) {
                    Text(scopeName, color = Color.White, fontSize = Ds.Type.Label, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (position != null) Text(position, color = Ds.Palette.SoftText.copy(alpha = 0.8f), fontSize = Ds.Type.Caption, maxLines = 1)
                }
                Icon(AppIcons.ExpandMore, contentDescription = "Choose folder", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        } else {
            Spacer(Modifier.weight(1f))
        }
        Box {
            GlassButton(AppIcons.Delete, "Waiting to be deleted", onWaiting)
            if (waiting > 0) {
                Text(
                    waiting.toString(), color = Color.White, fontSize = Ds.Type.Caption, fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.TopEnd).background(Ds.Palette.Bad, CircleShape).padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun BottomBar(
    canUndo: Boolean,
    hintVisible: Boolean,
    isVideo: Boolean,
    muted: Boolean,
    onUndo: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    Column(
        modifier.fillMaxWidth().padding(bottom = insets.calculateBottomPadding() + 18.dp, start = 16.dp, end = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AnimatedVisibility(hintVisible, enter = fadeIn(), exit = fadeOut(tween(250))) {
            Text(
                "Swipe sideways to delete  ·  scroll up for next",
                color = Color.White.copy(alpha = 0.85f), fontSize = Ds.Type.Small, textAlign = TextAlign.Center
            )
        }
        Box(Modifier.fillMaxWidth().height(52.dp)) {
            val undoAlpha by androidx.compose.animation.core.animateFloatAsState(if (canUndo) 1f else 0.38f, tween(200), label = "undo")
            Row(
                Modifier.align(Alignment.Center).height(52.dp).graphicsLayer { alpha = undoAlpha }
                    .clip(CircleShape)
                    .background(Brush.linearGradient(if (canUndo) Ds.Gradients.Aurora.map { it.copy(alpha = 0.92f) } else listOf(GlassFill, GlassFill)), CircleShape)
                    .border(1.dp, GlassRim, CircleShape)
                    .clickable(enabled = canUndo, onClick = onUndo)
                    .padding(horizontal = 26.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(AppIcons.Undo, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                Text("Undo", color = Color.White, fontSize = Ds.Type.BodyLarge, fontWeight = FontWeight.Bold)
            }
            // Plain animated alpha instead of AnimatedVisibility: this Box sits inside a Column, which makes the compiler reject it
            val muteAlpha by androidx.compose.animation.core.animateFloatAsState(if (isVideo) 1f else 0f, tween(200), label = "mute")
            if (muteAlpha > 0.01f) {
                GlassButton(
                    if (muted) AppIcons.VolumeOff else AppIcons.VolumeUp,
                    if (muted) "Turn sound on" else "Turn sound off",
                    onToggleMute,
                    Modifier.align(Alignment.CenterEnd).graphicsLayer {
                        alpha = muteAlpha
                        scaleX = 0.8f + 0.2f * muteAlpha
                        scaleY = 0.8f + 0.2f * muteAlpha
                    }
                )
            }
        }
    }
}

/**
 * One photo or video, full screen. Drag it sideways (or flick it) to mark it; let go early and it springs back.
 * The active video plays by itself; tap to pause.
 */
@Composable
private fun CleanupPage(
    item: CleanupMedia,
    active: Boolean,
    player: ExoPlayer,
    paused: Boolean,
    muted: Boolean,
    onTogglePause: () -> Unit,
    onMark: () -> Unit,
    onArmed: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val offset = remember(item.uri) { Animatable(0f) }
    var width by remember(item.uri) { mutableFloatStateOf(1f) }
    val armed by remember(item.uri) { derivedStateOf { abs(offset.value) > width * SWIPE_FRACTION } }
    LaunchedEffect(armed) { if (armed) onArmed() }

    // Each new card eases in, so the next photo never just pops
    val enter = remember(item.uri) { Animatable(0.92f) }
    LaunchedEffect(item.uri) { enter.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow)) }

    val drag = rememberDraggableState { dx -> scope.launch(start = CoroutineStart.UNDISPATCHED) { offset.snapTo(offset.value + dx) } }

    Box(
        Modifier.fillMaxSize()
            .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f) }
            .draggable(
                state = drag,
                orientation = Orientation.Horizontal,
                onDragStopped = { velocity ->
                    val flung = abs(velocity) > FLING_VELOCITY && (velocity > 0) == (offset.value >= 0f)
                    if (abs(offset.value) > width * SWIPE_FRACTION || flung) {
                        val lean = if (offset.value != 0f) offset.value else velocity
                        val dir = if (lean >= 0f) 1f else -1f
                        scope.launch {
                            offset.animateTo(dir * width * 1.25f, tween(200, easing = FastOutLinearInEasing))
                            onMark()
                        }
                    } else {
                        scope.launch { offset.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium)) }
                    }
                }
            )
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                if (item.isVideo && active) onTogglePause()
            }
    ) {
        // The picture itself, sliding and tilting with the finger
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                translationX = offset.value
                rotationZ = offset.value / width * 7f
                val s = enter.value
                scaleX = s; scaleY = s
                alpha = (1f - 0.45f * min(1f, abs(offset.value) / width)) * ((enter.value - 0.92f) / 0.08f).coerceIn(0.35f, 1f)
            }
        ) {
            MediaThumb(item.uri, item.isVideo, Modifier.fillMaxSize(), ContentScale.Fit)
            if (item.isVideo && active) VideoSurface(player)
        }

        // Red wash and trash badge that grow with the swipe
        Box(
            Modifier.fillMaxSize().graphicsLayer { alpha = min(1f, abs(offset.value) / (width * SWIPE_FRACTION)) }
                .background(Brush.horizontalGradient(listOf(Ds.Palette.Bad.copy(alpha = 0.55f), Ds.Palette.Coral.copy(alpha = 0.35f), Ds.Palette.Bad.copy(alpha = 0.55f)))),
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier.graphicsLayer {
                    val p = min(1f, abs(offset.value) / (width * SWIPE_FRACTION))
                    scaleX = 0.7f + 0.3f * p; scaleY = 0.7f + 0.3f * p
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(Modifier.size(84.dp).background(Color.White.copy(alpha = 0.22f), CircleShape).border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape), Alignment.Center) {
                    Icon(AppIcons.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                }
                Text("Deleted in 12 hours", color = Color.White, fontSize = Ds.Type.BodyLarge, fontWeight = FontWeight.Bold)
                Text("You can cancel until then", color = Color.White.copy(alpha = 0.85f), fontSize = Ds.Type.Small)
            }
        }

        // File name, size and (for videos) a thin progress line
        Column(
            Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 20.dp, bottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding() + 118.dp)
        ) {
            Text(item.name, color = Color.White, fontSize = Ds.Type.BodyLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${item.folder}  ·  ${formatSize(item.sizeBytes)}${if (item.isVideo) "  ·  Video" else ""}", color = Ds.Palette.SoftText.copy(alpha = 0.85f), fontSize = Ds.Type.Small)
        }
        if (item.isVideo && active) {
            VideoProgress(player, Modifier.align(Alignment.BottomCenter))
            AnimatedVisibility(paused, Modifier.align(Alignment.Center), enter = fadeIn() + scaleIn(initialScale = 0.7f), exit = fadeOut() + scaleOut()) {
                Box(Modifier.size(76.dp).glass(), Alignment.Center) {
                    Icon(AppIcons.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(38.dp))
                }
            }
        }
    }
}

@Composable
private fun VideoSurface(player: ExoPlayer) {
    AndroidView(
        factory = { ctx -> (LayoutInflater.from(ctx).inflate(R.layout.reel_player_view, null, false) as PlayerView).apply { this.player = player } },
        update = { it.player = player },
        onRelease = { it.player = null },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun VideoProgress(player: ExoPlayer, modifier: Modifier = Modifier) {
    var fraction by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(player) {
        while (true) {
            val d = player.duration
            fraction = if (d > 0) (player.currentPosition.toFloat() / d).coerceIn(0f, 1f) else 0f
            delay(120)
        }
    }
    Box(modifier.fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = 0.18f))) {
        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(Ds.Palette.Cyan))
    }
}

@Composable
private fun MediaThumb(uri: String, isVideo: Boolean, modifier: Modifier, scale: ContentScale) {
    val context = LocalContext.current
    val request = remember(uri) {
        ImageRequest.Builder(context).data(uri).apply { if (isVideo) decoderFactory(VideoFrameDecoder.Factory()) }.crossfade(true).build()
    }
    AsyncImage(model = request, contentDescription = null, modifier = modifier, contentScale = scale)
}

@Composable
private fun CenterColumn(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        content = content
    )
}

@Composable
private fun BigIcon(icon: ImageVector, colors: List<Color>) {
    Box(
        Modifier.size(96.dp).background(Brush.linearGradient(colors.map { it.copy(alpha = 0.30f) }), CircleShape).border(1.dp, colors.first().copy(alpha = 0.6f), CircleShape),
        Alignment.Center
    ) { Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp)) }
}

@Composable
private fun GradientButton(text: String, onClick: () -> Unit) {
    Text(
        text, color = Color.White, fontSize = Ds.Type.BodyLarge, fontWeight = FontWeight.Bold,
        modifier = Modifier.shadow(10.dp, CircleShape).clip(CircleShape)
            .background(Brush.linearGradient(Ds.Gradients.Sunset), CircleShape)
            .clickable(onClick = onClick).padding(horizontal = 28.dp, vertical = 14.dp)
    )
}

@Composable
private fun AccessPage(onAllow: () -> Unit) = CenterColumn {
    BigIcon(AppIcons.DeleteForever, Ds.Gradients.Sunset)
    Spacer(Modifier.height(24.dp))
    Text("Allow All files access", color = Color.White, fontSize = Ds.Type.Headline, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    Spacer(Modifier.height(10.dp))
    Text(
        "Photos and videos you swipe away are deleted automatically after 12 hours. Android only lets an app do that quietly with All files access. " +
            "Nothing is deleted before then, and you can cancel any file until its time is up.",
        color = Ds.Palette.Muted, fontSize = Ds.Type.Body, textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(28.dp))
    GradientButton("Open settings", onAllow)
}

@Composable
private fun EmptyPage(waiting: Int, onPickFolder: () -> Unit, onShowWaiting: () -> Unit) = CenterColumn {
    BigIcon(AppIcons.AutoAwesome, Ds.Gradients.Aurora)
    Spacer(Modifier.height(24.dp))
    Text("All caught up", color = Color.White, fontSize = Ds.Type.Headline, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    Text(
        if (waiting > 0) "$waiting waiting to be deleted. Nothing left to review here." else "Nothing left to review here.",
        color = Ds.Palette.Muted, fontSize = Ds.Type.Body, textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(28.dp))
    GradientButton("Pick another folder", onPickFolder)
    if (waiting > 0) {
        Spacer(Modifier.height(14.dp))
        Text("See what's waiting", color = Ds.Palette.Cyan, fontSize = Ds.Type.Body, fontWeight = FontWeight.Bold,
            modifier = Modifier.clip(CircleShape).clickable(onClick = onShowWaiting).padding(12.dp))
    }
}

/** Folder picker: a grid of cover cards, like an album view, with "All" on top. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FolderSheet(
    cards: List<CleanupFolderCard>,
    total: Int,
    selected: CleanupScope,
    onPick: (CleanupScope) -> Unit,
    onClose: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Ink,
        shape = RoundedCornerShape(topStart = Ds.Radius.Sheet, topEnd = Ds.Radius.Sheet)
    ) {
        Column(Modifier.fillMaxHeight(0.92f)) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 12.dp)) {
                Text("Choose what to clean", color = Color.White, fontSize = Ds.Type.Headline, fontWeight = FontWeight.Bold)
                Text("Pick a folder, or go through everything", color = Ds.Palette.Muted, fontSize = Ds.Type.Body)
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(2) }) {
                    AllCard(cards.take(3), total, selected is CleanupScope.All) { onPick(CleanupScope.All) }
                }
                items(cards, key = { it.name }) { card ->
                    FolderCardView(card, selected == CleanupScope.Folder(card.name)) { onPick(CleanupScope.Folder(card.name)) }
                }
            }
        }
    }
}

@Composable
private fun AllCard(covers: List<CleanupFolderCard>, total: Int, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Ds.Radius.Xl)
    Box(
        Modifier.fillMaxWidth().height(118.dp).clip(shape).clickable(onClick = onClick)
            .border(if (selected) BorderStroke(2.dp, Ds.Palette.Cyan) else BorderStroke(1.dp, GlassRim), shape)
    ) {
        Row(Modifier.fillMaxSize()) {
            covers.forEach { MediaThumb(it.coverUri, it.coverIsVideo, Modifier.weight(1f).fillMaxHeight(), ContentScale.Crop) }
            if (covers.isEmpty()) Box(Modifier.fillMaxSize().background(Brush.linearGradient(Ds.Gradients.Ocean)))
        }
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.8f), Color.Black.copy(alpha = 0.25f)))))
        Column(Modifier.align(Alignment.CenterStart).padding(horizontal = 18.dp)) {
            Text("Everything", color = Color.White, fontSize = Ds.Type.TitleLarge, fontWeight = FontWeight.Bold)
            Text("$total photos and videos", color = Ds.Palette.SoftText, fontSize = Ds.Type.Body)
        }
        if (selected) SelectedBadge(Modifier.align(Alignment.TopEnd).padding(10.dp))
    }
}

@Composable
private fun FolderCardView(card: CleanupFolderCard, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Ds.Radius.Xl)
    Box(
        Modifier.fillMaxWidth().aspectRatio(1f).clip(shape).background(Color.White.copy(alpha = 0.06f)).clickable(onClick = onClick)
            .border(if (selected) BorderStroke(2.dp, Ds.Palette.Cyan) else BorderStroke(1.dp, GlassRim), shape)
    ) {
        MediaThumb(card.coverUri, card.coverIsVideo, Modifier.fillMaxSize(), ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)), startY = 120f)))
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            Text(card.name, color = Color.White, fontSize = Ds.Type.BodyLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                if (card.videos > 0) "${card.count} items  ·  ${card.videos} videos" else "${card.count} items",
                color = Ds.Palette.SoftText, fontSize = Ds.Type.Small, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        if (selected) SelectedBadge(Modifier.align(Alignment.TopEnd).padding(10.dp))
    }
}

@Composable
private fun SelectedBadge(modifier: Modifier = Modifier) {
    Box(modifier.size(28.dp).background(Ds.Palette.Cyan, CircleShape), Alignment.Center) {
        Icon(AppIcons.Check, contentDescription = "Selected", tint = Ink, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SortChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label, color = if (selected) Ink else Color.White, fontSize = Ds.Type.Label, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(CircleShape)
            .background(if (selected) Ds.Palette.Cyan else Color.White.copy(alpha = 0.08f), CircleShape)
            .border(1.dp, if (selected) Ds.Palette.Cyan else GlassRim, CircleShape)
            .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 9.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PendingSheet(marks: List<CleanupMark>, nowMs: Long, onCancel: (String) -> Unit, onCancelAll: () -> Unit, onClose: () -> Unit) {
    var sort by remember { mutableStateOf(MarkSort.Newest) }
    val sorted = remember(marks, sort) { sortMarks(marks, sort) }
    val totalBytes = remember(marks) { marks.sumOf { it.sizeBytes } }
    ModalBottomSheet(
        onDismissRequest = onClose,
        containerColor = Ink,
        shape = RoundedCornerShape(topStart = Ds.Radius.Sheet, topEnd = Ds.Radius.Sheet)
    ) {
        Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Waiting to be deleted", color = Color.White, fontSize = Ds.Type.TitleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        if (marks.isEmpty()) "Cancel any file before its time runs out"
                        else "${marks.size} files" + (if (totalBytes > 0) "  ·  ${formatSize(totalBytes)} to free" else ""),
                        color = Ds.Palette.Muted, fontSize = Ds.Type.Body
                    )
                }
                if (marks.isNotEmpty()) {
                    Text(
                        "Cancel all", color = Ds.Palette.Cyan, fontSize = Ds.Type.Body, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(CircleShape).clickable(onClick = onCancelAll).padding(10.dp)
                    )
                }
            }
            if (marks.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MarkSort.values().toList()) { option -> SortChip(option.label, option == sort) { sort = option } }
                }
            }
            Spacer(Modifier.height(12.dp))
            if (marks.isEmpty()) {
                Text("Nothing is waiting. Swipe a photo or video sideways to mark it.", color = Ds.Palette.Muted, fontSize = Ds.Type.Body, modifier = Modifier.padding(4.dp))
            } else {
                LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(sorted, key = { it.uri }) { m ->
                        val shape = RoundedCornerShape(Ds.Radius.Lg)
                        Row(
                            Modifier.fillMaxWidth().clip(shape).background(Color.White.copy(alpha = 0.06f)).border(1.dp, GlassRim, shape).padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MediaThumb(m.uri, m.isVideo, Modifier.size(60.dp).clip(RoundedCornerShape(Ds.Radius.Md)), ContentScale.Crop)
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(m.name, color = Color.White, fontSize = Ds.Type.Body, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "Deleted in ${formatRemaining(m.remainingMs(nowMs))}" + (if (m.sizeBytes > 0) "  ·  ${formatSize(m.sizeBytes)}" else ""),
                                    color = Ds.Palette.Bad, fontSize = Ds.Type.Small, maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                "Cancel", color = Ds.Palette.Cyan, fontSize = Ds.Type.Body, fontWeight = FontWeight.Bold,
                                modifier = Modifier.clip(CircleShape).clickable { onCancel(m.uri) }.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatSize(bytes: Long): String = when {
    bytes >= 1_000_000_000 -> "%.1f GB".format(bytes / 1_000_000_000.0)
    bytes >= 1_000_000 -> "${(bytes / 1_000_000.0).roundToInt()} MB"
    else -> "${(bytes / 1_000.0).roundToInt()} KB"
}
