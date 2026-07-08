package com.lineupboard.football.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.lineupboard.football.LineupApplication
import com.lineupboard.football.data.LocalRepository
import com.lineupboard.football.model.AppData
import com.lineupboard.football.model.Lineup
import com.lineupboard.football.model.Player
import com.lineupboard.football.model.Settings
import com.lineupboard.football.model.Team
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Holds the whole app state and exposes safe CRUD operations for teams,
 * players, lineups and settings. All lookups tolerate missing ids.
 */
class AppViewModel(private val repo: LocalRepository) : ViewModel() {

    val state: StateFlow<AppData> = repo.appData
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppData())

    // ---- Lookups (null-safe) ----
    fun teamById(id: String?): Team? =
        if (id.isNullOrBlank()) null else state.value.teams.firstOrNull { it.id == id }

    fun playersForTeam(teamId: String?): List<Player> =
        if (teamId.isNullOrBlank()) emptyList()
        else state.value.players.filter { it.teamId == teamId }

    fun lineupsForTeam(teamId: String?): List<Lineup> =
        if (teamId.isNullOrBlank()) emptyList()
        else state.value.lineups.filter { it.teamId == teamId }

    fun lineupById(id: String?): Lineup? =
        if (id.isNullOrBlank()) null else state.value.lineups.firstOrNull { it.id == id }

    fun playerById(id: String?): Player? =
        if (id.isNullOrBlank()) null else state.value.players.firstOrNull { it.id == id }

    // ---- Teams ----
    fun saveTeam(team: Team) = launchIo { repo.upsertTeam(team) }
    fun deleteTeam(id: String) = launchIo { repo.deleteTeam(id) }

    // ---- Players ----
    fun savePlayer(player: Player) = launchIo { repo.upsertPlayer(player) }
    fun deletePlayer(id: String) = launchIo { repo.deletePlayer(id) }

    // ---- Lineups ----
    fun saveLineup(lineup: Lineup) = launchIo { repo.upsertLineup(lineup) }
    fun deleteLineup(id: String) = launchIo { repo.deleteLineup(id) }
    fun duplicateLineup(id: String) = launchIo { repo.duplicateLineup(id) }

    // ---- Settings ----
    fun completeOnboarding() = launchIo { repo.setOnboardingCompleted(true) }
    fun showOnboardingAgain() = launchIo { repo.setOnboardingCompleted(false) }
    fun setCompactMode(enabled: Boolean) = launchIo { repo.setCompactMode(enabled) }
    fun updateSettings(settings: Settings) = launchIo { repo.updateSettings(settings) }

    // ---- Destructive ----
    fun clearMatchCache() = launchIo { repo.clearMatchCache() }
    fun deleteAllTeams() = launchIo { repo.deleteAllTeams() }
    fun deleteAllPlayers() = launchIo { repo.deleteAllPlayers() }
    fun deleteAllLineups() = launchIo { repo.deleteAllLineups() }
    fun resetAll() = launchIo { repo.resetAll() }

    private fun launchIo(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LineupApplication
                AppViewModel(app.localRepository)
            }
        }
    }
}
