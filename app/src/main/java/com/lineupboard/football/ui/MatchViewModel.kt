package com.lineupboard.football.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.lineupboard.football.LineupApplication
import com.lineupboard.football.data.DemoData
import com.lineupboard.football.data.LocalRepository
import com.lineupboard.football.data.remote.FootballDataRepository
import com.lineupboard.football.model.MatchSource
import com.lineupboard.football.model.NormalizedMatch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** UI state for the secondary Match Schedule screen. */
data class MatchUiState(
    val loading: Boolean = false,
    val matches: List<NormalizedMatch> = emptyList(),
    val source: MatchSource = MatchSource.Demo,
    val message: String = "",
    val isWarning: Boolean = false,
    val lastUpdatedAt: String = "",
    val hasLoadedOnce: Boolean = false
)

/**
 * Drives the Match Schedule screen. Shows cached data first, fetches only on
 * user action (or first open when the cache is empty). Never polls, never runs
 * in the background, and always degrades gracefully to cache or demo data.
 */
class MatchViewModel(
    private val local: LocalRepository,
    private val football: FootballDataRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MatchUiState())
    val state: StateFlow<MatchUiState> = _state.asStateFlow()

    /** Called when the screen first appears. Prefers cache, avoids a network hit. */
    fun loadInitial() {
        if (_state.value.hasLoadedOnce) return
        viewModelScope.launch {
            val data = local.appData.first()
            val cache = data.matchScheduleCache
            if (cache.cachedMatches.isNotEmpty()) {
                _state.value = MatchUiState(
                    loading = false,
                    matches = cache.cachedMatches.map { it.copy(source = MatchSource.Cache) },
                    source = MatchSource.Cache,
                    message = "Showing cached matches. Tap Refresh for the latest.",
                    isWarning = false,
                    lastUpdatedAt = cache.lastUpdatedAt,
                    hasLoadedOnce = true
                )
            } else {
                refresh()
            }
        }
    }

    /** Manual refresh triggered by the Refresh button. */
    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, hasLoadedOnce = true)
            val data = local.appData.first()
            val settings = data.settings.matchSchedule
            val cache = data.matchScheduleCache
            val result = football.fetchMatches(settings)

            when {
                // Live API success -> persist to cache.
                result.ok && !result.usedDemoData -> {
                    local.saveMatchCache(result.matches, "")
                    _state.value = MatchUiState(
                        loading = false,
                        matches = result.matches,
                        source = MatchSource.Api,
                        message = if (result.matches.isEmpty())
                            "No matches available for the current filters." else "",
                        isWarning = result.matches.isEmpty(),
                        lastUpdatedAt = com.lineupboard.football.util.AppUtils.nowIso(),
                        hasLoadedOnce = true
                    )
                }
                // Demo data (no token or demo mode).
                result.ok && result.usedDemoData -> {
                    _state.value = MatchUiState(
                        loading = false,
                        matches = result.matches,
                        source = MatchSource.Demo,
                        message = result.error,
                        isWarning = false,
                        lastUpdatedAt = "",
                        hasLoadedOnce = true
                    )
                }
                // Failure but we have cache -> show cache with a warning.
                cache.cachedMatches.isNotEmpty() -> {
                    _state.value = MatchUiState(
                        loading = false,
                        matches = cache.cachedMatches.map { it.copy(source = MatchSource.Cache) },
                        source = MatchSource.Cache,
                        message = result.error + " Showing cached matches.",
                        isWarning = true,
                        lastUpdatedAt = cache.lastUpdatedAt,
                        hasLoadedOnce = true
                    )
                }
                // Failure and no cache -> demo fallback with a warning.
                else -> {
                    _state.value = MatchUiState(
                        loading = false,
                        matches = DemoData.matches,
                        source = MatchSource.Demo,
                        message = result.error + " Showing demo matches.",
                        isWarning = true,
                        lastUpdatedAt = "",
                        hasLoadedOnce = true
                    )
                }
            }
        }
    }

    /** After settings change or cache clear, force a fresh state on next open. */
    fun invalidate() {
        _state.value = MatchUiState()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LineupApplication
                MatchViewModel(app.localRepository, app.footballRepository)
            }
        }
    }
}
