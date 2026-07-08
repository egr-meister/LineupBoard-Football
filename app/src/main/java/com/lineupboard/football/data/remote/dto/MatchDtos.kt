package com.lineupboard.football.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * DTOs mirroring the football-data.org v4 GET /matches response.
 *
 * EVERY field is nullable with a null default so a missing or changed field in
 * the API response never causes a serialization crash. Only the fields the app
 * actually uses are declared; unknown keys are ignored by the JSON config.
 */

@Serializable
data class MatchesResponseDto(
    val matches: List<MatchDto>? = null
)

@Serializable
data class MatchDto(
    val id: Long? = null,
    val utcDate: String? = null,
    val status: String? = null,
    val competition: CompetitionDto? = null,
    val homeTeam: TeamDto? = null,
    val awayTeam: TeamDto? = null,
    val score: ScoreDto? = null
)

@Serializable
data class CompetitionDto(
    val id: Long? = null,
    val name: String? = null,
    val code: String? = null
)

@Serializable
data class TeamDto(
    val id: Long? = null,
    val name: String? = null,
    val shortName: String? = null,
    val tla: String? = null
)

@Serializable
data class ScoreDto(
    val winner: String? = null,
    val fullTime: ScoreDetailDto? = null
)

@Serializable
data class ScoreDetailDto(
    val home: Int? = null,
    val away: Int? = null
)
