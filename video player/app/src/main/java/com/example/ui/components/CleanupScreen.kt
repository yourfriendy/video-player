package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import com.example.data.cleanup.CleanupRepository
import com.example.ui.model.CleanupMark
import com.example.ui.model.CleanupMedia
import com.example.ui.model.CleanupScope
import com.example.ui.model.formatRemaining
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Ds
import com.example.ui.theme.Slate950
import com.example.ui.viewmodel.CleanupViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Cleanup mode: its own screen, separate from the video feed. Go through your photos and videos one at a time.
 * Swipe left or right to mark one for deletion, scroll up for the next. Marked files are deleted after 12 hours
 * and can be cancelled until then.
 */
@Composable
fun CleanupScreen(onBack: () -> Unit, modifier: Modifier = Modifier, vm: CleanupViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var showPending by remember { mutableStateOf(false) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Coming back from the system settings page: re-check the permission
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) vm.refresh() }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    LaunchedEffect(Unit) { while (true) { nowMs = System.currentTimeMillis(); delay(30_000) } }

    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier.fillMaxSize().background(Slate950).padding(top = top)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(AppIcons.ArrowBack, onBack)
            Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                Text("Cleanup", color = Color.White, fontSize = Ds.Type.Title, fontWeight = FontWeight.Bold)
                Text("Swipe to delete, scroll up to keep", color = Ds.Palette.Muted, fontSize = Ds.Type.Small)
            }
            Box {
                RoundIcon(AppIcons.Delete, { showPending = true })
                if (state.marks.isNotEmpty()) {
                    Text(
                        state.marks.size.toString(), color = Color.White, fontSize = Ds.Type.Caption, fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.TopEnd).background(Ds.Palette.Bad, CircleShape).padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }

        when {
            !state.hasAccess -> AccessCard(
                onAllow = { context.startActivity(CleanupRepository(context).allFilesAccessIntent()) },
                modifier = Modifier.padding(20.dp)
            )
            state.loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Ds.Palette.Cyan) }
            else -> {
                ScopeRow(state.folders, state.scope, state.all.size - state.marks.size, vm::setScope)
                val queue = state.queue
                if (queue.isEmpty()) {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Text("All caught up. Nothing left to review here.", color = Ds.Palette.Muted, fontSize = Ds.Type.Body)
                    }
                } else {
                    val pager = rememberPagerState { queue.size }
                    VerticalPager(pager, Modifier.fillMaxSize().padding(bottom = bottom), key = { queue[it].uri }) { page ->
                        val item = queue[page]
                        SwipeCard(item, active = pager.currentPage == page, onMark = { vm.mark(item) })
                    }
                }
            }
        }
    }

    if (showPending) {
        PendingSheet(state.marks, nowMs, onCancel = vm::cancel, onCancelAll = vm::cancelAll, onClose = { showPending = false })
    }
}

@Composable
private fun RoundIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(Modifier.size(Ds.MinTouch).clip(CircleShape).clickable(onClick = onClick), Alignment.Center) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun AccessCard(onAllow: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(Ds.Radius.Xl)
    Column(modifier.fillMaxWidth().clip(shape).background(Ds.Palette.Warn.copy(alpha = 0.10f)).padding(18.dp)) {
        Text("Allow All files access", color = Color.White, fontSize = Ds.Type.BodyLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Marked photos and videos are deleted automatically after 12 hours. Android only lets an app do that " +
                "quietly with All files access. Nothing is deleted before the 12 hours, and you can cancel any file until then.",
            color = Ds.Palette.Muted, fontSize = Ds.Type.Body
        )
        Spacer(Modifier.height(14.dp))
        Text(
            "Open settings", color = Slate950, fontSize = Ds.Type.Body, fontWeight = FontWeight.Bold,
            modifier = Modifier.clip(CircleShape).background(Ds.Palette.Warn).clickable(onClick = onAllow).padding(horizontal = 18.dp, vertical = 10.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScopeRow(folders: List<Pair<String, Int>>, scope: CleanupScope, total: Int, onPick: (CleanupScope) -> Unit) {
    LazyRow(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(selected = scope is CleanupScope.All, onClick = { onPick(CleanupScope.All) }, label = { Text("All ($total)") })
        }
        items(folders, key = { it.first }) { (name, count) ->
            FilterChip(
                selected = scope == CleanupScope.Folder(name),
                onClick = { onPick(CleanupScope.Folder(name)) },
                label = { Text("$name ($count)", maxLines = 1, overflow = TextOverflow.Ellipsis) }
            )
        }
    }
}

/** One photo or video. Drag it sideways past a third of the width to mark it; let go earlier and it springs back. */
@Composable
private fun SwipeCard(item: CleanupMedia, active: Boolean, onMark: () -> Unit) {
    val scope = rememberCoroutineScope()
    val offset = remember(item.uri) { Animatable(0f) }
    var widthPx by remember { mutableLongStateOf(1L) }
    var playing by remember(item.uri) { mutableStateOf(false) }
    LaunchedEffect(active) { if (!active) playing = false }

    Box(
        Modifier.fillMaxSize().padding(16.dp).clip(RoundedCornerShape(Ds.Radius.Xxl))
            .background(Ds.Palette.Muted.copy(alpha = 0.10f))
            .onSizeChanged { widthPx = it.width.toLong() }
            .pointerInput(item.uri) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        val w = widthPx.toFloat()
                        scope.launch {
                            if (abs(offset.value) > w * 0.33f) {
                                offset.animateTo(if (offset.value > 0) w * 1.3f else -w * 1.3f)
                                onMark()
                            } else {
                                offset.animateTo(0f)
                            }
                        }
                    },
                    onDragCancel = { scope.launch { offset.animateTo(0f) } },
                    onHorizontalDrag = { change, dx -> change.consume(); scope.launch { offset.snapTo(offset.value + dx) } }
                )
            }
    ) {
        Box(Modifier.fillMaxSize().graphicsLayer { translationX = offset.value; rotationZ = offset.value / 60f }) {
            if (item.isVideo && playing && active) {
                VideoPreview(Uri.parse(item.uri))
            } else {
                MediaThumb(item.uri, item.isVideo, Modifier.fillMaxSize(), ContentScale.Fit)
                if (item.isVideo) {
                    Box(
                        Modifier.align(Alignment.Center).size(64.dp).background(Color.Black.copy(alpha = 0.55f), CircleShape)
                            .clickable { playing = true },
                        Alignment.Center
                    ) { Text("Play", color = Color.White, fontSize = Ds.Type.Label, fontWeight = FontWeight.Bold) }
                }
            }
            Column(
                Modifier.align(Alignment.BottomStart).fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))))
                    .padding(16.dp)
            ) {
                Text(item.name, color = Color.White, fontSize = Ds.Type.Body, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${item.folder}  ·  ${formatSize(item.sizeBytes)}", color = Ds.Palette.SoftText, fontSize = Ds.Type.Small)
            }
        }
        // Red veil that grows as you drag, so it is clear the file is about to be marked
        val strength = (abs(offset.value) / (widthPx.toFloat() * 0.33f)).coerceIn(0f, 1f)
        if (strength > 0f) {
            Box(Modifier.fillMaxSize().background(Ds.Palette.Bad.copy(alpha = 0.45f * strength)), Alignment.Center) {
                Text("Delete in 12 h", color = Color.White.copy(alpha = strength), fontSize = Ds.Type.TitleLarge, fontWeight = FontWeight.Bold)
            }
        }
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
private fun VideoPreview(uri: Uri) {
    val context = LocalContext.current
    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri)); repeatMode = Player.REPEAT_MODE_ONE; prepare(); playWhenReady = true
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    AndroidView(factory = { PlayerView(it).apply { this.player = player; useController = true } }, modifier = Modifier.fillMaxSize())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PendingSheet(marks: List<CleanupMark>, nowMs: Long, onCancel: (String) -> Unit, onCancelAll: () -> Unit, onClose: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onClose, containerColor = Slate950) {
        Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Waiting to be deleted", color = Color.White, fontSize = Ds.Type.Title, fontWeight = FontWeight.Bold)
                    Text("Cancel any file before its time runs out", color = Ds.Palette.Muted, fontSize = Ds.Type.Small)
                }
                if (marks.isNotEmpty()) {
                    Text(
                        "Cancel all", color = Ds.Palette.Cyan, fontSize = Ds.Type.Body, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(CircleShape).clickable(onClick = onCancelAll).padding(10.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            if (marks.isEmpty()) {
                Text("Nothing is waiting. Swipe a photo or video sideways to mark it.", color = Ds.Palette.Muted, fontSize = Ds.Type.Body)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(marks.sortedBy { it.dueAtMs }, key = { it.uri }) { m ->
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(Ds.Radius.Lg)).background(Ds.Palette.Muted.copy(alpha = 0.10f)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            MediaThumb(m.uri, m.isVideo, Modifier.size(56.dp).clip(RoundedCornerShape(Ds.Radius.Md)), ContentScale.Crop)
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(m.name, color = Color.White, fontSize = Ds.Type.Body, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Deleted in ${formatRemaining(m.remainingMs(nowMs))}", color = Ds.Palette.Bad, fontSize = Ds.Type.Small)
                            }
                            Text(
                                "Cancel", color = Ds.Palette.Cyan, fontSize = Ds.Type.Body, fontWeight = FontWeight.Bold,
                                modifier = Modifier.clip(CircleShape).clickable { onCancel(m.uri) }.padding(horizontal = 12.dp, vertical = 10.dp)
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
