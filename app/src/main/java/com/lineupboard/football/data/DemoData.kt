package com.lineupboard.football.data

import com.lineupboard.football.model.MatchSource
import com.lineupboard.football.model.NormalizedMatch

/**
 * Bundled demo match data. Used when there is no API token configured, when the
 * "use demo data" setting is on, or as a last-resort fallback when the network
 * fails and no cache exists. All names are plain text — no official logos.
 */
object DemoData {

    val matches: List<NormalizedMatch> = listOf(
        NormalizedMatch(
            id = "demo-1",
            utcDate = "2026-07-10T14:00:00Z",
            date = "2026-07-10",
            time = "14:00",
            competitionName = "Friendly Series",
            competitionCode = "FRN",
            homeTeam = "Riverside United",
            awayTeam = "Hillcrest Athletic",
            status = "SCHEDULED",
            homeScore = null,
            awayScore = null,
            winner = "",
            source = MatchSource.Demo
        ),
        NormalizedMatch(
            id = "demo-2",
            utcDate = "2026-07-11T16:30:00Z",
            date = "2026-07-11",
            time = "16:30",
            competitionName = "City Cup",
            competitionCode = "CTY",
            homeTeam = "Old Harbour FC",
            awayTeam = "Northgate Rovers",
            status = "SCHEDULED",
            homeScore = null,
            awayScore = null,
            winner = "",
            source = MatchSource.Demo
        ),
        NormalizedMatch(
            id = "demo-3",
            utcDate = "2026-07-06T18:45:00Z",
            date = "2026-07-06",
            time = "18:45",
            competitionName = "Regional League",
            competitionCode = "REG",
            homeTeam = "Meadow Park",
            awayTeam = "Eastside Wanderers",
            status = "FINISHED",
            homeScore = 2,
            awayScore = 1,
            winner = "HOME_TEAM",
            source = MatchSource.Demo
        ),
        NormalizedMatch(
            id = "demo-4",
            utcDate = "2026-07-05T13:00:00Z",
            date = "2026-07-05",
            time = "13:00",
            competitionName = "Regional League",
            competitionCode = "REG",
            homeTeam = "Lakeside Town",
            awayTeam = "Fairview City",
            status = "FINISHED",
            homeScore = 0,
            awayScore = 0,
            winner = "DRAW",
            source = MatchSource.Demo
        ),
        NormalizedMatch(
            id = "demo-5",
            utcDate = "2026-07-12T19:00:00Z",
            date = "2026-07-12",
            time = "19:00",
            competitionName = "Community Shield Series",
            competitionCode = "CSS",
            homeTeam = "Southbank Rangers",
            awayTeam = "Kingsway Albion",
            status = "SCHEDULED",
            homeScore = null,
            awayScore = null,
            winner = "",
            source = MatchSource.Demo
        )
    )
}
