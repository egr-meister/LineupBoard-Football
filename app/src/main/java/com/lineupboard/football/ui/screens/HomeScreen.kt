package com.lineupboard.football.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.lineupboard.football.model.Lineup
import com.lineupboard.football.model.Team
import com.lineupboard.football.ui.AppViewModel
import com.lineupboard.football.ui.components.AppCard
import com.lineupboard.football.ui.components.AppScaffold
import com.lineupboard.football.ui.components.EmptyState
import com.lineupboard.football.ui.components.Pill
import com.lineupboard.football.ui.components.PrimaryButton
import com.lineupboard.football.ui.components.SectionHeader
import com.lineupboard.football.ui.navigation.Routes
import com.lineupboard.football.ui.theme.GraphiteDark
import com.lineupboard.football.ui.theme.LimeSoftPanel
import com.lineupboard.football.ui.theme.TextSecondaryGray

@Composable
fun HomeScreen(navController: NavHostController, appVm: AppViewModel) {
    val data by appVm.state.collectAsState()
    val teams = data.teams
    val recentLineups = data.lineups.sortedByDescending { it.updatedAt }.take(3)

    AppScaffold(
        title = "LineupBoard Football",
        actions = {
            IconButton(onClick = { navController.navigate(Routes.SETTINGS) }) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = GraphiteDark)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    "Football lineup board",
                    color = TextSecondaryGray,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                PrimaryButton(
                    text = "Create Team",
                    onClick = { navController.navigate(Routes.teamEdit()) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item { SectionHeader("Your Teams") }

            if (teams.isEmpty()) {
                item {
                    AppCard {
                        Text(
                            "No teams yet.",
                            color = GraphiteDark,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Create a team and start building your lineup.",
                            color = TextSecondaryGray,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(teams, key = { it.id }) { team ->
                    TeamSummaryCard(
                        team = team,
                        playerCount = data.players.count { it.teamId == team.id },
                        lineupCount = data.lineups.count { it.teamId == team.id },
                        onClick = { navController.navigate(Routes.teamDashboard(team.id)) }
                    )
                }
            }

            item {
                SectionHeader("Latest Lineups", modifier = Modifier.padding(top = 8.dp))
            }
            if (recentLineups.isEmpty()) {
                item {
                    AppCard {
                        Text("No saved lineups yet.", color = TextSecondaryGray, fontSize = 13.sp)
                    }
                }
            } else {
                items(recentLineups, key = { it.id }) { lineup ->
                    LineupMiniCard(
                        lineup = lineup,
                        teamName = data.teams.firstOrNull { it.id == lineup.teamId }?.name ?: "Unknown team",
                        onClick = { navController.navigate(Routes.lineupDetail(lineup.id)) }
                    )
                }
            }

            item {
                SectionHeader("Extra", modifier = Modifier.padding(top = 8.dp))
            }
            item {
                AppCard(onClick = { navController.navigate(Routes.MATCH_SCHEDULE) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = GraphiteDark,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.size(12.dp))
                        Column {
                            Text("Match Schedule", fontWeight = FontWeight.Bold, color = GraphiteDark)
                            Text(
                                "Optional reference from football-data.org",
                                color = TextSecondaryGray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TeamSummaryCard(
    team: Team,
    playerCount: Int,
    lineupCount: Int,
    onClick: () -> Unit
) {
    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Groups,
                contentDescription = null,
                tint = GraphiteDark,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    team.name.ifBlank { "Untitled team" },
                    fontWeight = FontWeight.Bold,
                    color = GraphiteDark,
                    fontSize = 16.sp
                )
                if (team.shortName.isNotBlank()) {
                    Text(team.shortName, color = TextSecondaryGray, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("$playerCount players")
            Pill("$lineupCount lineups", background = LimeSoftPanel)
        }
    }
}

@Composable
private fun LineupMiniCard(lineup: Lineup, teamName: String, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    lineup.name.ifBlank { "Untitled lineup" },
                    fontWeight = FontWeight.Bold,
                    color = GraphiteDark
                )
                Text(teamName, color = TextSecondaryGray, fontSize = 12.sp)
            }
            Pill(lineup.formation.display)
        }
    }
}
