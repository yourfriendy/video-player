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
import com.example.ui.model.cleanupFolders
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
    val scope: CleanupScope = CleanupScope.All
) {
    private val markedUris get() = marks.mapTo(HashSet()) { it.uri }
    val queue: List<CleanupMedia> get() = cleanupQueue(all, scope, markedUris)
    val folders: List<Pair<String, Int>> get() = cleanupFolders(all, markedUris)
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

    fun setScope(scope: CleanupScope) = _state.update { it.copy(scope = scope) }

    /** The person swiped this file away: it is deleted in 12 hours unless cancelled. */
    fun mark(item: CleanupMedia) {
        store.add(CleanupMark(item.uri, item.name, item.isVideo, System.currentTimeMillis()))
        afterChange()
    }

    fun cancel(uri: String) {
        store.cancel(uri)
        afterChange()
    }

    fun cancelAll() {
        store.cancelAll()
        afterChange()
    }

    private fun afterChange() {
        _state.update { it.copy(marks = store.marks()) }
        CleanupScheduler.scheduleNext(getApplication())
    }
}
