package com.lineupboard.football.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lineupboard.football.model.AppData
import com.lineupboard.football.model.Lineup
import com.lineupboard.football.model.MatchScheduleCache
import com.lineupboard.football.model.MatchScheduleSettings
import com.lineupboard.football.model.NormalizedMatch
import com.lineupboard.football.model.Player
import com.lineupboard.football.model.Settings
import com.lineupboard.football.model.Team
import com.lineupboard.football.util.AppUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

// Single DataStore instance for the whole app.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lineupboard")

/**
 * All user data is stored locally as ONE JSON string inside DataStore
 * Preferences, serialized with kotlinx.serialization.
 *
 * Every read is defensive: corrupted or missing JSON falls back to defaults,
 * and unknown keys are ignored, so the app never crashes on load.
 */
class LocalRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    private val appDataKey = stringPreferencesKey("app_data_json")

    /** Reactive stream of the full app state, always non-null. */
    val appData: Flow<AppData> = context.dataStore.data.map { prefs ->
        decode(prefs[appDataKey])
    }

    private fun decode(raw: String?): AppData {
        if (raw.isNullOrBlank()) return AppData()
        return try {
            json.decodeFromString(AppData.serializer(), raw)
        } catch (t: Throwable) {
            // Corrupted JSON -> safe defaults (never crash).
            AppData()
        }
    }

    private suspend fun update(transform: (AppData) -> AppData) {
        context.dataStore.edit { prefs ->
            val current = decode(prefs[appDataKey])
            val next = try {
                transform(current)
            } catch (t: Throwable) {
                current
            }
            prefs[appDataKey] = json.encodeToString(AppData.serializer(), next)
        }
    }

    // ----------------------- Teams -----------------------

    suspend fun upsertTeam(team: Team) = update { data ->
        val now = AppUtils.nowIso()
        val existing = data.teams.firstOrNull { it.id == team.id }
        val normalized = if (existing == null) {
            team.copy(
                id = team.id.ifBlank { AppUtils.newId() },
                createdAt = team.createdAt.ifBlank { now },
                updatedAt = now
            )
        } else {
            team.copy(createdAt = existing.createdAt, updatedAt = now)
        }
        val list = if (existing == null) data.teams + normalized
        else data.teams.map { if (it.id == normalized.id) normalized else it }
        data.copy(teams = list)
    }

    suspend fun deleteTeam(teamId: String) = update { data ->
        data.copy(
            teams = data.teams.filterNot { it.id == teamId },
            players = data.players.filterNot { it.teamId == teamId },
            lineups = data.lineups.filterNot { it.teamId == teamId }
        )
    }

    // ----------------------- Players -----------------------

    suspend fun upsertPlayer(player: Player) = update { data ->
        val now = AppUtils.nowIso()
        val existing = data.players.firstOrNull { it.id == player.id }
        val normalized = if (existing == null) {
            player.copy(
                id = player.id.ifBlank { AppUtils.newId() },
                createdAt = player.createdAt.ifBlank { now },
                updatedAt = now
            )
        } else {
            player.copy(createdAt = existing.createdAt, updatedAt = now)
        }
        val list = if (existing == null) data.players + normalized
        else data.players.map { if (it.id == normalized.id) normalized else it }
        data.copy(players = list)
    }

    suspend fun deletePlayer(playerId: String) = update { data ->
        // Also detach from any lineup slot / bench so nothing dangles.
        val cleanedLineups = data.lineups.map { lineup ->
            lineup.copy(
                slotAssignments = lineup.slotAssignments.map {
                    if (it.assignedPlayerId == playerId) it.copy(assignedPlayerId = null) else it
                },
                benchPlayerIds = lineup.benchPlayerIds.filterNot { it == playerId }
            )
        }
        data.copy(
            players = data.players.filterNot { it.id == playerId },
            lineups = cleanedLineups
        )
    }

    // ----------------------- Lineups -----------------------

    suspend fun upsertLineup(lineup: Lineup) = update { data ->
        val now = AppUtils.nowIso()
        val existing = data.lineups.firstOrNull { it.id == lineup.id }
        val normalized = if (existing == null) {
            lineup.copy(
                id = lineup.id.ifBlank { AppUtils.newId() },
                createdAt = lineup.createdAt.ifBlank { now },
                updatedAt = now
            )
        } else {
            lineup.copy(createdAt = existing.createdAt, updatedAt = now)
        }
        val list = if (existing == null) data.lineups + normalized
        else data.lineups.map { if (it.id == normalized.id) normalized else it }
        data.copy(lineups = list)
    }

    suspend fun deleteLineup(lineupId: String) = update { data ->
        data.copy(lineups = data.lineups.filterNot { it.id == lineupId })
    }

    suspend fun duplicateLineup(lineupId: String) = update { data ->
        val src = data.lineups.firstOrNull { it.id == lineupId } ?: return@update data
        val now = AppUtils.nowIso()
        val copy = src.copy(
            id = AppUtils.newId(),
            name = (src.name.ifBlank { "Lineup" }) + " (copy)",
            createdAt = now,
            updatedAt = now
        )
        data.copy(lineups = data.lineups + copy)
    }

    // ----------------------- Settings -----------------------

    suspend fun setOnboardingCompleted(completed: Boolean) = update { data ->
        data.copy(settings = data.settings.copy(onboardingCompleted = completed))
    }

    suspend fun setCompactMode(enabled: Boolean) = update { data ->
        data.copy(settings = data.settings.copy(compactMode = enabled))
    }

    suspend fun updateMatchScheduleSettings(settings: MatchScheduleSettings) = update { data ->
        data.copy(settings = data.settings.copy(matchSchedule = settings))
    }

    suspend fun updateSettings(settings: Settings) = update { data ->
        data.copy(settings = settings)
    }

    // ----------------------- Match cache -----------------------

    suspend fun saveMatchCache(matches: List<NormalizedMatch>, error: String) = update { data ->
        data.copy(
            matchScheduleCache = MatchScheduleCache(
                cachedMatches = matches,
                lastUpdatedAt = AppUtils.nowIso(),
                lastError = error
            )
        )
    }

    suspend fun clearMatchCache() = update { data ->
        data.copy(matchScheduleCache = MatchScheduleCache())
    }

    // ----------------------- Destructive resets -----------------------

    suspend fun deleteAllTeams() = update { data ->
        // Teams own players & lineups, so removing all teams clears them too.
        data.copy(teams = emptyList(), players = emptyList(), lineups = emptyList())
    }

    suspend fun deleteAllPlayers() = update { data ->
        val cleanedLineups = data.lineups.map { lineup ->
            lineup.copy(
                slotAssignments = lineup.slotAssignments.map { it.copy(assignedPlayerId = null) },
                benchPlayerIds = emptyList()
            )
        }
        data.copy(players = emptyList(), lineups = cleanedLineups)
    }

    suspend fun deleteAllLineups() = update { data ->
        data.copy(lineups = emptyList())
    }

    suspend fun resetAll() = update {
        // Preserve nothing except we keep onboarding completed so the user is
        // not forced through onboarding again after a data reset.
        AppData(settings = Settings(onboardingCompleted = true))
    }
}
