package com.lineupboard.football.model

import kotlinx.serialization.Serializable

/**
 * All persisted data models for LineupBoard Football.
 *
 * Every model is [Serializable] via kotlinx.serialization. New fields must have
 * default values so that older stored JSON keeps deserializing safely (forward /
 * backward compatible). Nothing here ever throws on missing data.
 */

// ---------------------------------------------------------------------------
// Enums
// ---------------------------------------------------------------------------

@Serializable
enum class PlayerPosition(val label: String) {
    Goalkeeper("Goalkeeper"),
    Defender("Defender"),
    Midfielder("Midfielder"),
    Forward("Forward"),
    Custom("Custom");

    companion object {
        /** Safe parse — never throws, defaults to [Custom]. */
        fun fromNameOrDefault(name: String?): PlayerPosition =
            entries.firstOrNull { it.name == name } ?: Custom
    }
}

@Serializable
enum class FormationType(val display: String) {
    FourFourTwo("4-4-2"),
    FourThreeThree("4-3-3"),
    ThreeFiveTwo("3-5-2"),
    FiveThreeTwo("5-3-2"),
    FourTwoThreeOne("4-2-3-1"),
    FourThreeOneTwo("4-3-1-2");

    companion object {
        fun fromNameOrDefault(name: String?): FormationType =
            entries.firstOrNull { it.name == name } ?: FourFourTwo
    }
}

@Serializable
enum class MatchSource { Api, Cache, Demo }

// ---------------------------------------------------------------------------
// Core domain
// ---------------------------------------------------------------------------

@Serializable
data class Team(
    val id: String = "",
    val name: String = "",
    val shortName: String = "",
    val note: String = "",
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Serializable
data class Player(
    val id: String = "",
    val teamId: String = "",
    val name: String = "",
    val number: Int? = null,
    val position: PlayerPosition = PlayerPosition.Custom,
    val note: String = "",
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Serializable
data class FormationSlot(
    val slotId: String = "",
    val label: String = "",
    val line: String = "",
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val assignedPlayerId: String? = null
)

@Serializable
data class Lineup(
    val id: String = "",
    val teamId: String = "",
    val name: String = "",
    val formation: FormationType = FormationType.FourFourTwo,
    val slotAssignments: List<FormationSlot> = emptyList(),
    val benchPlayerIds: List<String> = emptyList(),
    val matchOpponent: String = "",
    val matchDate: String = "",
    val matchTime: String = "",
    val venue: String = "",
    val attackingNotes: String = "",
    val defensiveNotes: String = "",
    val setPieceNotes: String = "",
    val generalNotes: String = "",
    val createdAt: String = "",
    val updatedAt: String = ""
) {
    val assignedCount: Int
        get() = slotAssignments.count { !it.assignedPlayerId.isNullOrBlank() }
}

// ---------------------------------------------------------------------------
// Match schedule (secondary feature)
// ---------------------------------------------------------------------------

@Serializable
data class NormalizedMatch(
    val id: String = "",
    val utcDate: String = "",
    val date: String = "",
    val time: String = "",
    val competitionName: String = "",
    val competitionCode: String = "",
    val homeTeam: String = "Unknown",
    val awayTeam: String = "Unknown",
    val status: String = "",
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val winner: String = "",
    val source: MatchSource = MatchSource.Demo
)

@Serializable
data class MatchScheduleSettings(
    val apiEnabled: Boolean = true,
    val useDemoData: Boolean = false,
    val dateFrom: String = "",
    val dateTo: String = "",
    val competitionCode: String = ""
)

@Serializable
data class MatchScheduleCache(
    val cachedMatches: List<NormalizedMatch> = emptyList(),
    val lastUpdatedAt: String = "",
    val lastError: String = ""
)

// ---------------------------------------------------------------------------
// Settings & top-level app data
// ---------------------------------------------------------------------------

@Serializable
data class Settings(
    val onboardingCompleted: Boolean = false,
    val compactMode: Boolean = false,
    val matchSchedule: MatchScheduleSettings = MatchScheduleSettings()
)

@Serializable
data class AppData(
    val teams: List<Team> = emptyList(),
    val players: List<Player> = emptyList(),
    val lineups: List<Lineup> = emptyList(),
    val settings: Settings = Settings(),
    val matchScheduleCache: MatchScheduleCache = MatchScheduleCache()
)

/** Result object returned by the football-data.org repository. Never throws. */
data class FootballApiResult(
    val ok: Boolean,
    val matches: List<NormalizedMatch>,
    val error: String,
    val usedDemoData: Boolean
)
