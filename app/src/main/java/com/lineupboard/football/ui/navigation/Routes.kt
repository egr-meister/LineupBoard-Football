package com.lineupboard.football.ui.navigation

/**
 * Central place for all navigation routes and argument keys. Builder functions
 * URL-encode nothing sensitive — ids are UUIDs. Missing args are handled
 * defensively in each screen.
 */
object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val TEAMS = "teams"
    const val SETTINGS = "settings"
    const val MATCH_SCHEDULE = "matchSchedule"
    const val MATCH_SETTINGS = "matchSettings"

    const val ARG_TEAM_ID = "teamId"
    const val ARG_PLAYER_ID = "playerId"
    const val ARG_LINEUP_ID = "lineupId"

    // team edit: optional teamId (blank = create)
    const val TEAM_EDIT = "teamEdit?$ARG_TEAM_ID={$ARG_TEAM_ID}"
    fun teamEdit(teamId: String? = null) =
        "teamEdit?$ARG_TEAM_ID=${teamId.orEmpty()}"

    const val TEAM_DASHBOARD = "teamDashboard/{$ARG_TEAM_ID}"
    fun teamDashboard(teamId: String) = "teamDashboard/$teamId"

    const val PLAYERS = "players/{$ARG_TEAM_ID}"
    fun players(teamId: String) = "players/$teamId"

    // player edit: required teamId, optional playerId
    const val PLAYER_EDIT = "playerEdit/{$ARG_TEAM_ID}?$ARG_PLAYER_ID={$ARG_PLAYER_ID}"
    fun playerEdit(teamId: String, playerId: String? = null) =
        "playerEdit/$teamId?$ARG_PLAYER_ID=${playerId.orEmpty()}"

    // formation board: required teamId, optional lineupId (blank = new)
    const val FORMATION = "formation/{$ARG_TEAM_ID}?$ARG_LINEUP_ID={$ARG_LINEUP_ID}"
    fun formation(teamId: String, lineupId: String? = null) =
        "formation/$teamId?$ARG_LINEUP_ID=${lineupId.orEmpty()}"

    // saved lineups: optional team filter
    const val SAVED_LINEUPS = "savedLineups?$ARG_TEAM_ID={$ARG_TEAM_ID}"
    fun savedLineups(teamId: String? = null) =
        "savedLineups?$ARG_TEAM_ID=${teamId.orEmpty()}"

    const val LINEUP_DETAIL = "lineupDetail/{$ARG_LINEUP_ID}"
    fun lineupDetail(lineupId: String) = "lineupDetail/$lineupId"

    const val MATCH_NOTES = "matchNotes/{$ARG_LINEUP_ID}"
    fun matchNotes(lineupId: String) = "matchNotes/$lineupId"
}
