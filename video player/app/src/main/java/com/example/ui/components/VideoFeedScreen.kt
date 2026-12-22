package com.example.ui.components

import com.example.ui.theme.AppIcons
import com.example.ui.viewmodel.unmute
import com.example.ui.viewmodel.toggleWatchLater
import com.example.ui.viewmodel.toggleVideoInPlaylist
import com.example.ui.viewmodel.toggleShuffleMode
import com.example.ui.viewmodel.toggleMute
import com.example.ui.viewmodel.toggleLoopMode
import com.example.ui.viewmodel.toggleGridView
import com.example.ui.viewmodel.toggleFavorite
import com.example.ui.viewmodel.setPlaybackSpeed
import com.example.ui.viewmodel.setDisplayMode
import com.example.ui.viewmodel.setControlsVisible
import com.example.ui.viewmodel.selectVideoFromGrid
import com.example.ui.viewmodel.selectSort
import com.example.ui.viewmodel.selectFilter
import com.example.ui.viewmodel.saveWatchPosition
import com.example.ui.viewmodel.requestDeleteConfirmation
import com.example.ui.viewmodel.openSearch
import com.example.ui.viewmodel.openOptions
import com.example.ui.viewmodel.openMetadata
import com.example.ui.viewmodel.openDownloader
import com.example.ui.viewmodel.openAddToPlaylist
import com.example.ui.viewmodel.onVideoTapped
import com.example.ui.viewmodel.onPageChanged
import com.example.ui.viewmodel.onDeletePermissionGranted
import com.example.ui.viewmodel.loadDemoClips
import com.example.ui.viewmodel.togglePlayPause
import com.example.ui.viewmodel.createPlaylistAndAdd
import com.example.ui.viewmodel.consumeScrollRequest
import com.example.ui.viewmodel.confirmDelete
import com.example.ui.viewmodel.closeOptions
import com.example.ui.viewmodel.closeMetadata
import com.example.ui.viewmodel.closeAddToPlaylist
import com.example.ui.viewmodel.clearWatchHistory
import com.example.ui.viewmodel.clearToast
import com.example.ui.viewmodel.clearSearch
import com.example.ui.viewmodel.cancelDelete
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.ui.model.isHorizontal
import com.example.ui.model.smartTitle
import com.example.ui.viewmodel.cycleMovieFit
import com.example.ui.viewmodel.cyclePlaybackSpeed
import com.example.ui.viewmodel.enterMovieMode
import com.example.ui.viewmodel.exitMovieMode
import com.example.ui.viewmodel.toggleMovieLock
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.LocalVideo
import com.example.ui.model.FeedFilter
import com.example.ui.viewmodel.VideoFeedUiState
import com.example.ui.viewmodel.VideoFeedViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlin.math.abs
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp

/** Plain holder for the video currently on screen (not Compose state on purpose). */
private class PlayedVideoTracker {
    var video: LocalVideo? = null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoFeedScreen(
    uiState: VideoFeedUiState,
    viewModel: VideoFeedViewModel,
    onEnterPiP: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenMusic: () -> Unit = {},
    onOpenCleanup: () -> Unit = {},
    /** Asks for video access (only when the person taps Allow on the welcome screen). */
    onRequestVideoAccess: () -> Unit = {},
    modifier: Modifier = Modifier,
    /** Space to keep clear at the bottom (floating nav bar + system inset when visible). */
    bottomOverlayPadding: Dp = 80.dp
) {
    // First run (or access not given): a welcome screen with three ways in, never a locked app
    if (!uiState.isPermissionGranted && !uiState.isDemoMode) {
        PermissionRequestScreen(
            onRequestPermission = onRequestVideoAccess,
            onLoadDemoClips = { viewModel.loadDemoClips() },
            onOpenDownloader = { viewModel.openDownloader() },
            modifier = modifier
        )
        return
    }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val filteredVideos = uiState.filteredVideos
    // Long-lived effects must always see the CURRENT list, never the one from first composition
    val latestVideos by rememberUpdatedState(filteredVideos)

    val pagerState = rememberPagerState(
        initialPage = uiState.currentIndex.coerceIn(0, (filteredVideos.size - 1).coerceAtLeast(0)),
        pageCount = { filteredVideos.size }
    )

    val showGrid = uiState.isGridView
    val showPager = !uiState.isLoading && filteredVideos.isNotEmpty() && !showGrid

    var currentProgressMs by remember { mutableLongStateOf(0L) }
    var currentTotalMs by remember { mutableLongStateOf(0L) }
    var seekRatio by remember { mutableStateOf<Float?>(null) }
    var isAllFeaturesOpen by remember { mutableStateOf(false) }
    var interactionTick by remember { mutableIntStateOf(0) }
    val tracker = remember { PlayedVideoTracker() }

    // Four shared players for the whole feed: swiping never has to build one
    val playerPool = remember { PlayerPool(context) }
    DisposableEffect(playerPool) {
        onDispose { playerPool.release() }
    }

    // The filter / folder menu lives inside the top bar and reports here when it is open
    var filterMenuOpen by remember { mutableStateOf(false) }

    val hasOverlay = isAllFeaturesOpen ||
        uiState.playlistForVideo != null ||
        uiState.optionsForVideo != null ||
        uiState.selectedMetadata != null ||
        uiState.videoToDelete != null

    // Auto-hide only during uninterrupted playback; scrubbing, sheets and search reset/suspend it
    LaunchedEffect(
        uiState.isPlaying, uiState.areControlsVisible, pagerState.currentPage,
        uiState.isSearchOpen, interactionTick, hasOverlay, showGrid, filterMenuOpen
    ) {
        if (shouldAutoHideControls(
                isPlaying = uiState.isPlaying,
                controlsVisible = uiState.areControlsVisible,
                searchOpen = uiState.isSearchOpen,
                hasOverlay = hasOverlay,
                showGrid = showGrid,
                filterMenuOpen = filterMenuOpen
            )
        ) {
            delay(3500L)
            viewModel.setControlsVisible(false)
        }
    }

    // First-run tour of the gestures (once per install), and again whenever asked from the hub
    var showTour by remember { mutableStateOf(false) }
    LaunchedEffect(filteredVideos.isNotEmpty()) {
        if (filteredVideos.isNotEmpty() && GestureTourState.shouldShow(context)) {
            kotlinx.coroutines.delay(2_500L)
            showTour = true
        }
    }
    if (showTour) {
        GestureTourDialog(onDismiss = {
            GestureTourState.markSeen(context)
            showTour = false
        })
    }

    // Switching to the grid brings the controls back, and they stay while you browse
    LaunchedEffect(showGrid) {
        if (showGrid) viewModel.setControlsVisible(true)
    }

    val deleteIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        // Always check the file itself: some phones report "cancelled" even after a successful delete
        viewModel.onDeletePermissionGranted(
            uiState.pendingDeleteVideoUri,
            userAllowed = result.resultCode == Activity.RESULT_OK
        )
    }

    // Launch system delete consent dialog if needed
    LaunchedEffect(uiState.pendingDeleteIntentSender) {
        uiState.pendingDeleteIntentSender?.let { intentSender ->
            val request = IntentSenderRequest.Builder(intentSender).build()
            deleteIntentLauncher.launch(request)
        }
    }

    // The ViewModel decides where the feed should be (play from library, search result, sort...); obey it
    LaunchedEffect(uiState.scrollRequest) {
        val request = uiState.scrollRequest ?: return@LaunchedEffect
        val size = latestVideos.size
        if (size > 0) {
            // Suspends until the pager is on screen, so this also works while the grid is showing
            pagerState.scrollToPage(request.index.coerceIn(0, size - 1))
        }
        viewModel.consumeScrollRequest(request)
    }

    // Video comes first: if music was playing when you came back to the feed, it pauses so the sounds never overlap
    LaunchedEffect(Unit) { com.example.data.music.MusicPlayerManager.pauseNow() }

    // Movie mode (landscape + hidden bars) only takes effect once the swipe has stopped. A new video becomes "current"
    // halfway through a swipe, and turning the screen then left the feed stuck between two videos.
    val inMovie = movieLayoutActive(uiState.isMovieMode, pagerState.isScrollInProgress)

    // Movie mode: turn the screen to landscape and hide the system bars. Both are put back when it ends.
    val movieActivity = remember(context) { context.findHostActivity() }
    DisposableEffect(inMovie, movieActivity) {
        val activity = movieActivity
        if (inMovie && activity != null) {
            val previousOrientation = activity.requestedOrientation
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
            onDispose {
                activity.requestedOrientation = previousOrientation
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        } else {
            onDispose { }
        }
    }
    BackHandler(enabled = uiState.isMovieMode) { viewModel.exitMovieMode() }

    // After every rotation, snap the pager back onto its page so it can never rest half-way between two videos
    val screenOrientation = androidx.compose.ui.platform.LocalConfiguration.current.orientation
    LaunchedEffect(inMovie, screenOrientation) {
        kotlinx.coroutines.delay(300) // let the rotation finish laying out
        if (pagerState.currentPageOffsetFraction != 0f) pagerState.scrollToPage(pagerState.currentPage)
    }

    // Track which video is actually on screen (also fires when the list changes under the same page)
    LaunchedEffect(pagerState, showPager) {
        if (!showPager) return@LaunchedEffect
        try {
            snapshotFlow {
                pagerState.currentPage to latestVideos.getOrNull(pagerState.currentPage)?.id
            }.distinctUntilChanged().collect { (page, _) ->
                val video = latestVideos.getOrNull(page) ?: return@collect
                tracker.video?.let { previous ->
                    if (previous.id != video.id) viewModel.saveWatchPosition(previous, currentProgressMs)
                }
                tracker.video = video
                currentProgressMs = 0L
                currentTotalMs = video.durationMs
                seekRatio = null
                viewModel.onPageChanged(page)
            }
        } finally {
            tracker.video?.let { viewModel.saveWatchPosition(it, currentProgressMs) }
            tracker.video = null
        }
    }

    // Remember where the user stopped when the app goes to the background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                tracker.video?.let { viewModel.saveWatchPosition(it, currentProgressMs) }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Handle toast messages
    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { msg ->
            Feedback.show(msg)
            viewModel.clearToast()
        }
    }

    val animatedBottomPadding by animateDpAsState(targetValue = bottomOverlayPadding, label = "bottomOverlayPadding")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("video_feed_screen")
    ) {
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF8B7CF2))
            }
        } else if (filteredVideos.isEmpty()) {
            EmptyFeedView(
                filter = uiState.selectedFilter,
                onResetFilter = { viewModel.selectFilter(FeedFilter.All) },
                onRefresh = { viewModel.loadVideos() },
                searchQuery = uiState.searchQuery,
                onClearSearch = { viewModel.clearSearch() }
            )
        } else if (showGrid) {
            // 3-column grid: used for the grid view and for search results
            VideoGridView(
                videos = filteredVideos,
                onSelectVideo = { index -> viewModel.selectVideoFromGrid(index) },
                modifier = Modifier.fillMaxSize(),
                topPadding = statusBarPadding + 100.dp,
                bottomPadding = animatedBottomPadding + 20.dp
            )
        } else {
            // Full Screen Vertical Snap Pager
            VerticalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                userScrollEnabled = !inMovie,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("vertical_video_pager"),
                key = { page ->
                    if (page in filteredVideos.indices) filteredVideos[page].id else page
                }
            ) { pageIndex ->
                val video = filteredVideos.getOrNull(pageIndex) ?: return@VerticalPager
                val isCurrentPage = pageIndex == pagerState.currentPage
                val isNeighbour = !isCurrentPage && abs(pageIndex - pagerState.currentPage) == 1

                // Resume long videos where the user left off
                val savedMs = uiState.watchHistoryMap[video.uri.toString()]?.lastPositionMs ?: 0L
                val resumeMs = if (video.durationMs > 60_000L && savedMs > 5_000L &&
                    savedMs < video.durationMs - 5_000L) savedMs else 0L

                Box(modifier = Modifier.fillMaxSize()) {
                    ReelPlayerItem(
                        video = video,
                        player = playerPool.playerFor(pageIndex),
                        onVolumeAdjusted = { viewModel.unmute() },
                        isCurrentPage = isCurrentPage,
                        isPlaying = uiState.isPlaying && !uiState.isSearchOpen,
                        isMuted = uiState.isMuted,
                        playbackSpeed = uiState.playbackSpeed,
                        displayMode = uiState.displayMode,
                        seekToRatio = if (isCurrentPage) seekRatio else null,
                        isLoopMode = uiState.isLoopMode,
                        userActionTrigger = uiState.playPauseUserActionTrigger,
                        shouldPreload = isNeighbour,
                        startPositionMs = resumeMs,
                        isMovieMode = inMovie,
                        movieFit = uiState.movieFit,
                        isMovieLocked = uiState.isMovieLocked,
                        onEnded = {
                            // Loop is off: move on to the next video instead of stalling
                            val next = pagerState.currentPage + 1
                            if (next < latestVideos.size) {
                                coroutineScope.launch { pagerState.animateScrollToPage(next) }
                            }
                        },
                        onProgressUpdate = { cur, tot ->
                            if (isCurrentPage) {
                                currentProgressMs = cur
                                currentTotalMs = tot
                            }
                        },
                        // Tap shows the controls, the next tap hides them (full screen). Pause/play is the double tap.
                        onSingleTap = { viewModel.onVideoTapped() },
                        // Double tap pauses / resumes. Likes come only from the like button.
                        onDoubleTap = { viewModel.togglePlayPause() }
                    )

                    // Right Side Action Rail (Clean, minimal, thumb-friendly)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = uiState.areControlsVisible && !inMovie,
                        enter = androidx.compose.animation.fadeIn(),
                        exit = androidx.compose.animation.fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = animatedBottomPadding)
                    ) {
                        ActionRail(
                            video = video,
                            isMuted = uiState.isMuted,
                            onLike = { viewModel.toggleFavorite(video) },
                            onOpenPlaylist = { viewModel.openAddToPlaylist(video) },
                            onToggleMute = { viewModel.toggleMute() },
                            onShare = { shareVideo(context, video) },
                            onOpenMore = { viewModel.openOptions(video) },
                            onOpenDetails = { viewModel.openMetadata(video) }
                        )
                    }

                    // Bottom Metadata & TikTok Scrubbing Progress Bar
                    androidx.compose.animation.AnimatedVisibility(
                        visible = uiState.areControlsVisible && !inMovie,
                        enter = androidx.compose.animation.fadeIn(),
                        exit = androidx.compose.animation.fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = animatedBottomPadding)
                    ) {
                        VideoInfoOverlay(
                            video = video,
                            currentProgressMsProvider = { currentProgressMs },
                            totalDurationMs = currentTotalMs,
                            onSeek = { ratio ->
                                seekRatio = ratio
                                interactionTick++
                            },
                            onInteraction = { interactionTick++ },
                            onEnterMovieMode = { viewModel.enterMovieMode() }
                        )
                    }

                    // Movie mode: the landscape controls (skip, speed, fit, audio/subtitles, lock)
                    if (isCurrentPage && inMovie) {
                        val movieTitle = remember(video.displayName) { smartTitle(video.displayName).title }
                        MovieModeOverlay(
                            title = movieTitle,
                            player = playerPool.playerFor(pageIndex),
                            isPlaying = uiState.isPlaying,
                            progressMsProvider = { currentProgressMs },
                            durationMs = currentTotalMs,
                            controlsVisible = uiState.areControlsVisible,
                            locked = uiState.isMovieLocked,
                            fit = uiState.movieFit,
                            speed = uiState.playbackSpeed,
                            onExit = { viewModel.exitMovieMode() },
                            onTogglePlay = { viewModel.togglePlayPause() },
                            onSeekRatio = { ratio ->
                                seekRatio = ratio
                                interactionTick++
                            },
                            onCycleSpeed = { viewModel.cyclePlaybackSpeed() },
                            onCycleFit = { viewModel.cycleMovieFit() },
                            onToggleLock = { viewModel.toggleMovieLock() },
                            onInteraction = { interactionTick++ }
                        )
                    }
                }
            }
        }

        // The real height of the top bar, so the search chip sits just under it at any font size
        var topBarHeightPx by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
        // Top Navigation & Filter Bar
        androidx.compose.animation.AnimatedVisibility(
            visible = uiState.areControlsVisible && !inMovie,
            enter = androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = statusBarPadding)
        ) {
            FeedTopBar(
                modifier = Modifier.onSizeChanged { topBarHeightPx = it.height },
                currentFilter = uiState.selectedFilter,
                selectedSort = uiState.selectedSort,
                isShuffleMode = uiState.isShuffleMode,
                isGridView = uiState.isGridView,
                isSearchActive = uiState.searchQuery.isNotBlank(),
                folders = uiState.folders,
                folderInfos = remember(uiState.allVideos) { buildFolderInfos(uiState.allVideos) },
                playlists = uiState.playlists,
                playlistCounts = uiState.playlistVideosMap.mapValues { it.value.size },
                totalVideosCount = filteredVideos.size,
                currentIndex = if (showPager) pagerState.currentPage else uiState.currentIndex,
                totalStorageFormatted = uiState.totalStorageFormatted,
                // The ViewModel issues the scroll requests, so no manual scrollToPage(0) here
                onSelectFilter = { filter -> viewModel.selectFilter(filter) },
                onFilterMenuToggle = { filterMenuOpen = it },
                onSelectSort = { sort -> viewModel.selectSort(sort) },
                onToggleShuffle = { viewModel.toggleShuffleMode() },
                onToggleGridView = { viewModel.toggleGridView() },
                onOpenSearch = { viewModel.openSearch() },
                onOpenSettings = onOpenSettings,
                onOpenMusic = onOpenMusic,
                onOpenCleanup = onOpenCleanup,
                onOpenDownloader = { viewModel.openDownloader() },
                onRefresh = { viewModel.loadVideos() },
                onOpenPopup = onEnterPiP,
                onOpenAllFeatures = { isAllFeaturesOpen = true }
            )
        }

        // "Search active" chip. The ✕ returns to the full feed on the SAME video that is playing now.
        val chipTop by animateDpAsState(
            targetValue = if (uiState.areControlsVisible) {
                statusBarPadding + (if (topBarHeightPx > 0) with(LocalDensity.current) { topBarHeightPx.toDp() } else 96.dp) + 6.dp
            } else statusBarPadding + 10.dp,
            label = "searchChipTop"
        )
        androidx.compose.animation.AnimatedVisibility(
            visible = uiState.searchQuery.isNotBlank() && !uiState.isSearchOpen,
            enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(initialScale = 0.9f),
            exit = androidx.compose.animation.fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = chipTop)
        ) {
            SearchActiveChip(
                query = uiState.searchQuery,
                count = filteredVideos.size,
                onOpen = { viewModel.openSearch() },
                onClear = { viewModel.clearSearch() }
            )
        }

        // Full-screen search page
        androidx.compose.animation.AnimatedVisibility(
            visible = uiState.isSearchOpen,
            enter = androidx.compose.animation.fadeIn(tween(160)) +
                androidx.compose.animation.slideInVertically(tween(220)) { it / 12 },
            exit = androidx.compose.animation.fadeOut(tween(120)),
            modifier = Modifier.fillMaxSize()
        ) {
            SearchScreen(uiState = uiState, viewModel = viewModel)
        }

        // Add to Playlist Bottom Sheet
        uiState.playlistForVideo?.let { targetVideo ->
            AddToPlaylistSheet(
                video = targetVideo,
                playlists = uiState.playlists,
                playlistVideosMap = uiState.playlistVideosMap,
                onToggleVideoInPlaylist = { playlistId, _ ->
                    viewModel.toggleVideoInPlaylist(playlistId, targetVideo)
                },
                onCreatePlaylistAndAdd = { name, emoji ->
                    viewModel.createPlaylistAndAdd(name, emoji, targetVideo)
                },
                onDismiss = { viewModel.closeAddToPlaylist() }
            )
        }

        // Video Options Bottom Sheet (Speed, Display Aspect, Info, Delete)
        uiState.optionsForVideo?.let { targetVideo ->
            VideoOptionsSheet(
                video = targetVideo,
                playbackSpeed = uiState.playbackSpeed,
                displayMode = uiState.displayMode,
                onSelectSpeed = { speed -> viewModel.setPlaybackSpeed(speed) },
                onSelectDisplayMode = { mode -> viewModel.setDisplayMode(mode) },
                onOpenInfo = { viewModel.openMetadata(targetVideo) },
                onDelete = { viewModel.requestDeleteConfirmation(targetVideo) },
                onEnterPiP = onEnterPiP,
                isWatchLater = uiState.watchLaterUris.contains(targetVideo.uri.toString()),
                onToggleWatchLater = { viewModel.toggleWatchLater(targetVideo) },
                onDismiss = { viewModel.closeOptions() }
            )
        }

        // All Features & Controls Comprehensive 3-Dots Sheet
        if (isAllFeaturesOpen) {
            AllFeaturesSheet(
                currentVideo = filteredVideos.firstOrNull { it.id == uiState.currentVideoId }
                    ?: filteredVideos.getOrNull(pagerState.currentPage),
                displayMode = uiState.displayMode,
                playbackSpeed = uiState.playbackSpeed,
                isMuted = uiState.isMuted,
                isLoopMode = uiState.isLoopMode,
                isShuffleMode = uiState.isShuffleMode,
                isGridView = uiState.isGridView,
                selectedSort = uiState.selectedSort,
                currentFilter = uiState.selectedFilter,
                folders = uiState.folders,
                onSelectDisplayMode = { mode -> viewModel.setDisplayMode(mode) },
                onSelectSpeed = { speed -> viewModel.setPlaybackSpeed(speed) },
                onToggleMute = { viewModel.toggleMute() },
                onToggleLoopMode = { viewModel.toggleLoopMode() },
                onToggleShuffle = { viewModel.toggleShuffleMode() },
                onToggleGridView = { viewModel.toggleGridView() },
                onSelectSort = { sort -> viewModel.selectSort(sort) },
                onSelectFilter = { filter -> viewModel.selectFilter(filter) },
                onEnterPiP = onEnterPiP,
                onRefreshLibrary = { viewModel.loadVideos() },
                onOpenInfo = { v -> viewModel.openMetadata(v) },
                onAddToPlaylist = { v -> viewModel.openAddToPlaylist(v) },
                onClearHistory = { viewModel.clearWatchHistory() },
                onOpenSettings = onOpenSettings,
                onShowTour = { showTour = true },
                onDismiss = { isAllFeaturesOpen = false }
            )
        }

        // Metadata Bottom Sheet
        uiState.selectedMetadata?.let { details ->
            MetadataBottomSheet(
                details = details,
                onDismiss = { viewModel.closeMetadata() }
            )
        }

        // Delete Confirmation Dialog
        uiState.videoToDelete?.let { video ->
            DeleteConfirmDialog(
                video = video,
                onConfirm = { viewModel.confirmDelete(video) },
                onDismiss = { viewModel.cancelDelete() }
            )
        }
    }
}

private fun shareVideo(context: Context, video: LocalVideo) {
    try {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = video.mimeType.ifEmpty { "video/*" }
            putExtra(Intent.EXTRA_STREAM, video.uri)
            putExtra(Intent.EXTRA_TEXT, "Shared from OffScroll: ${video.displayName}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share video"))
    } catch (e: Exception) {
        Feedback.show("Could not share video: ${e.localizedMessage}")
    }
}

@Composable
private fun SearchActiveChip(
    query: String,
    count: Int,
    onOpen: () -> Unit,
    onClear: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .height(44.dp)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(Color(0xE68B7CF2), Color(0xE67479E6))))
            .clickable(onClick = onOpen)
            .padding(start = 12.dp, end = 4.dp)
            .testTag("search_active_chip"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = AppIcons.Search,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$query · $count",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 220.dp)
        )
        IconButton(
            onClick = onClear,
            modifier = Modifier
                .size(30.dp)
                .testTag("search_chip_clear")
        ) {
            Icon(
                imageVector = AppIcons.Close,
                contentDescription = "Clear search",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}


/**
 * The playback controls (top bar, filter menu, buttons) fade away after a few seconds of uninterrupted playback.
 * They must NOT fade while the person is choosing something: an open filter or folder menu, a sheet, the search, or
 * the grid (which is for browsing, not watching).
 */
internal fun shouldAutoHideControls(
    isPlaying: Boolean,
    controlsVisible: Boolean,
    searchOpen: Boolean,
    hasOverlay: Boolean,
    showGrid: Boolean,
    filterMenuOpen: Boolean
): Boolean = isPlaying && controlsVisible && !searchOpen && !hasOverlay && !showGrid && !filterMenuOpen


/** Movie mode's landscape layout applies only while the feed is at rest (never while a swipe is in progress). */
internal fun movieLayoutActive(isMovieMode: Boolean, pagerScrolling: Boolean): Boolean = isMovieMode && !pagerScrolling
