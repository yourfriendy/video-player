package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cleanup.CleanupRepository
import com.example.data.cleanup.CleanupScheduler
import com.example.data.cleanup.CleanupStore
import com.example.data.cleanup.CleanupWorker
import com.example.ui.model.CleanupMark
import com.example.ui.model.CleanupMedia
import com.example.ui.model.CleanupScope
import com.example.ui.model.CleanupFolderCard
import com.example.ui.model.cleanupFolderCards
import com.example.ui.model.resumeIndex
import com.example.ui.model.cleanupQueue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CleanupUiState(
    val loading: Boolean = true,
    val hasAccess: Boolean = false,
    val all: List<CleanupMedia> = emptyList(),
    val marks: List<CleanupMark> = emptyList(),
    val scope: CleanupScope = CleanupScope.All,
    /** Files swiped away in this visit, newest last. Undo takes from the end. */
    val undoStack: List<String> = emptyList(),
    /** Set by Undo so the screen can scroll back to the file that returned. */
    val restoredUri: String? = null
) {
    private val markedUris get() = marks.mapTo(HashSet()) { it.uri }
    val queue: List<CleanupMedia> get() = cleanupQueue(all, scope, markedUris)
    val folderCards: List<CleanupFolderCard> get() = cleanupFolderCards(all, markedUris)
}

/** Cleanup mode: review photos and videos, swipe to mark them, and keep each mark for 12 hours before deleting. */
class CleanupViewModel(app: Application) : AndroidViewModel(app) {
    private val store = CleanupStore(app)
    private val repo = CleanupRepository(app)
    private val _state = MutableStateFlow(CleanupUiState())
    val state: StateFlow<CleanupUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    /** Re-reads the phone's files, deletes anything already due, and re-checks the access permission. */
    fun refresh() {
        viewModelScope.launch {
            val access = repo.hasAllFilesAccess()
            _state.update { it.copy(hasAccess = access) }
            if (access) CleanupWorker.runNow(getApplication())
            val media = repo.loadAll()
            _state.update { it.copy(loading = false, all = media, marks = store.marks()) }
            CleanupScheduler.scheduleNext(getApplication())
        }
    }

    private fun key(scope: CleanupScope) = if (scope is CleanupScope.Folder) "f:${scope.name}" else "all"

    /** Where to start in this scope: the index of the file the person stopped on last time. */
    fun startIndex(queue: List<CleanupMedia>, scope: CleanupScope): Int =
        resumeIndex(queue, store.resumeDate(key(scope)), store.resumeUri(key(scope)))

    /** Remember the file that is on screen, so the next visit starts here. */
    fun saveResume(scope: CleanupScope, item: CleanupMedia) = store.setResume(key(scope), item.dateAddedSec, item.uri)

    fun setScope(scope: CleanupScope) = _state.update { it.copy(scope = scope) }

    /** The person swiped this file away: it is deleted in 12 hours unless cancelled. */
    fun mark(item: CleanupMedia) {
        store.add(CleanupMark(item.uri, item.name, item.isVideo, System.currentTimeMillis(), item.sizeBytes))
        _state.update { it.copy(undoStack = it.undoStack + item.uri) }
        afterChange()
    }

    /** Takes back the last swipe: the file leaves the waiting list and comes back into the queue. */
    fun undo() {
        val stillWaiting = store.marks().mapTo(HashSet()) { it.uri }
        val stack = _state.value.undoStack.toMutableList()
        while (stack.isNotEmpty()) {
            val uri = stack.removeAt(stack.lastIndex)
            if (uri in stillWaiting) {
                store.cancel(uri)
                _state.update { it.copy(undoStack = stack, restoredUri = uri) }
                afterChange()
                return
            }
        }
        _state.update { it.copy(undoStack = stack) }
    }

    fun consumeRestored() = _state.update { it.copy(restoredUri = null) }

    fun cancel(uri: String) {
        store.cancel(uri)
        _state.update { it.copy(undoStack = it.undoStack - uri) }
        afterChange()
    }

    fun cancelAll() {
        store.cancelAll()
        _state.update { it.copy(undoStack = emptyList()) }
        afterChange()
    }

    private fun afterChange() {
        _state.update { it.copy(marks = store.marks()) }
        CleanupScheduler.scheduleNext(getApplication())
    }
}
