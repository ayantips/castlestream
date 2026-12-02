package com.kaleem.castlestream.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WatchlistStore(context: Context) {
    private val prefs = context.getSharedPreferences("castlestream_prefs", Context.MODE_PRIVATE)

    private val _watchlistIds = MutableStateFlow(
        prefs.getStringSet(KEY_WATCHLIST, emptySet())?.toSet() ?: emptySet()
    )
    val watchlistIds: StateFlow<Set<String>> = _watchlistIds.asStateFlow()

    private val _offlineQueueIds = MutableStateFlow(
        prefs.getStringSet(KEY_OFFLINE_QUEUE, emptySet())?.toSet() ?: emptySet()
    )
    val offlineQueueIds: StateFlow<Set<String>> = _offlineQueueIds.asStateFlow()

    fun toggleWatchlist(id: String): Boolean {
        val current = _watchlistIds.value.toMutableSet()
        val added = if (current.contains(id)) {
            current.remove(id)
            false
        } else {
            current.add(id)
            true
        }
        _watchlistIds.value = current
        prefs.edit().putStringSet(KEY_WATCHLIST, current).apply()
        return added
    }

    fun toggleOfflineQueue(id: String): Boolean {
        val current = _offlineQueueIds.value.toMutableSet()
        val added = if (current.contains(id)) {
            current.remove(id)
            false
        } else {
            current.add(id)
            true
        }
        _offlineQueueIds.value = current
        prefs.edit().putStringSet(KEY_OFFLINE_QUEUE, current).apply()
        return added
    }

    private companion object {
        const val KEY_WATCHLIST = "watchlist_ids"
        const val KEY_OFFLINE_QUEUE = "offline_queue_ids"
    }
}
