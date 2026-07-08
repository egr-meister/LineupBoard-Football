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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.lineupboard.football.model.Team
import com.lineupboard.football.ui.AppViewModel
import com.lineupboard.football.ui.components.AppCard
import com.lineupboard.football.ui.components.AppScaffold
import com.lineupboard.football.ui.components.ConfirmDialog
import com.lineupboard.football.ui.components.EmptyState
import com.lineupboard.football.ui.components.Pill
import com.lineupboard.football.ui.components.PrimaryButton
import com.lineupboard.football.ui.components.SectionHeader
import com.lineupboard.football.ui.navigation.Routes
import com.lineupboard.football.ui.theme.GraphiteDark
import com.lineupboard.football.ui.theme.LimeSoftPanel
import com.lineupboard.football.ui.theme.TextSecondaryGray

// ---------------------------------------------------------------------------
// Team list
// ---------------------------------------------------------------------------
@Composable
fun TeamListScreen(navController: NavHostController, appVm: AppViewModel) {
    val data by appVm.state.collectAsState()
    var teamToDelete by remember { mutableStateOf<Team?>(null) }

    AppScaffold(
        title = "Teams",
        onBack = { navController.popBackStack() }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            PrimaryButton(
                text = "Create Team",
                onClick = { navController.navigate(Routes.teamEdit()) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            if (data.teams.isEmpty()) {
                EmptyState(
                    title = "No teams yet.",
                    subtitle = "Create your first football team."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(data.teams, key = { it.id }) { team ->
                        AppCard(onClick = { navController.navigate(Routes.teamDashboard(team.id)) }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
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
                                IconButton(onClick = { navController.navigate(Routes.teamEdit(team.id)) }) {
                                    Icon(Icons.Filled.Edit, "Edit team", tint = GraphiteDark)
                                }
                                IconButton(onClick = { teamToDelete = team }) {
                                    Icon(Icons.Filled.Delete, "Delete team", tint = GraphiteDark)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Pill("${data.players.count { it.teamId == team.id }} players")
                                Pill(
                                    "${data.lineups.count { it.teamId == team.id }} lineups",
                                    background = LimeSoftPanel
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    teamToDelete?.let { team ->
        ConfirmDialog(
            title = "Delete team?",
            message = "This removes \"${team.name.ifBlank { "this team" }}\", its players and its lineups. This cannot be undone.",
            onConfirm = {
                appVm.deleteTeam(team.id)
                teamToDelete = null
            },
            onDismiss = { teamToDelete = null }
        )
    }
}

// ---------------------------------------------------------------------------
// Create / edit team
// ---------------------------------------------------------------------------
@Composable
fun TeamEditScreen(navController: NavHostController, appVm: AppViewModel, teamId: String) {
    val data by appVm.state.collectAsState()
    val existing = remember(data.teams, teamId) {
        if (teamId.isBlank()) null else data.teams.firstOrNull { it.id == teamId }
    }

    var name by remember(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var shortName by remember(existing?.id) { mutableStateOf(existing?.shortName.orEmpty()) }
    var note by remember(existing?.id) { mutableStateOf(existing?.note.orEmpty()) }
    var showError by remember { mutableStateOf(false) }

    val nameBlank = name.isBlank()

    AppScaffold(
        title = if (existing == null) "Create Team" else "Edit Team",
        onBack = { navController.popBackStack() }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Team name") },
                singleLine = true,
                isError = showError && nameBlank,
                supportingText = {
                    if (showError && nameBlank) Text("Team name is required.")
                },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = shortName,
                onValueChange = { if (it.length <= 6) shortName = it },
                label = { Text("Short name (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            PrimaryButton(
                text = "Save Team",
                onClick = {
                    if (nameBlank) {
                        showError = true
                    } else {
                        appVm.saveTeam(
                            Team(
                                id = existing?.id.orEmpty(),
                                name = name.trim(),
                                shortName = shortName.trim(),
                                note = note.trim(),
                                createdAt = existing?.createdAt.orEmpty()
                            )
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Team dashboard
// ---------------------------------------------------------------------------
@Composable
fun TeamDashboardScreen(navController: NavHostController, appVm: AppViewModel, teamId: String) {
    val data by appVm.state.collectAsState()
    val team = remember(data.teams, teamId) { data.teams.firstOrNull { it.id == teamId } }

    if (team == null) {
        AppScaffold(title = "Team", onBack = { navController.popBackStack() }) { padding ->
            EmptyState(
                modifier = Modifier.padding(padding),
                title = "Team not found.",
                subtitle = "It may have been deleted. Go back and pick another team."
            )
        }
        return
    }

    val players = data.players.filter { it.teamId == team.id }
    val lineups = data.lineups.filter { it.teamId == team.id }
    val latest = lineups.maxByOrNull { it.updatedAt }

    AppScaffold(
        title = team.name.ifBlank { "Team" },
        onBack = { navController.popBackStack() }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppCard {
                Text(team.name.ifBlank { "Untitled team" }, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = GraphiteDark)
                if (team.shortName.isNotBlank()) {
                    Text(team.shortName, color = TextSecondaryGray)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("${players.size} players")
                    Pill("${lineups.size} lineups", background = LimeSoftPanel)
                }
                if (team.note.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(team.note, color = TextSecondaryGray, fontSize = 13.sp)
                }
            }

            AppCard {
                Text("Latest lineup", fontWeight = FontWeight.Bold, color = GraphiteDark)
                Spacer(Modifier.height(4.dp))
                if (latest == null) {
                    Text("No lineups yet for this team.", color = TextSecondaryGray, fontSize = 13.sp)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(latest.name.ifBlank { "Untitled lineup" }, color = GraphiteDark, fontWeight = FontWeight.SemiBold)
                            Text("${latest.assignedCount} players assigned", color = TextSecondaryGray, fontSize = 12.sp)
                        }
                        Pill(latest.formation.display)
                    }
                    Spacer(Modifier.height(8.dp))
                    PrimaryButton(
                        text = "Open latest lineup",
                        onClick = { navController.navigate(Routes.lineupDetail(latest.id)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            SectionHeader("Quick actions")

            DashboardAction(Icons.Filled.PersonAdd, "Add Player") {
                navController.navigate(Routes.playerEdit(team.id))
            }
            DashboardAction(Icons.Filled.Groups, "Player List") {
                navController.navigate(Routes.players(team.id))
            }
            DashboardAction(Icons.Filled.SportsSoccer, "Create Lineup") {
                navController.navigate(Routes.formation(team.id))
            }
            DashboardAction(Icons.Filled.SportsSoccer, "Saved Lineups") {
                navController.navigate(Routes.savedLineups(team.id))
            }
            DashboardAction(Icons.Filled.EditNote, "Match Notes") {
                if (latest != null) navController.navigate(Routes.matchNotes(latest.id))
                else navController.navigate(Routes.formation(team.id))
            }
            DashboardAction(Icons.Filled.CalendarMonth, "Match Schedule") {
                navController.navigate(Routes.MATCH_SCHEDULE)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DashboardAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = GraphiteDark, modifier = Modifier.size(24.dp))
            Spacer(Modifier.size(12.dp))
            Text(label, color = GraphiteDark, fontWeight = FontWeight.SemiBold)
        }
    }
}
