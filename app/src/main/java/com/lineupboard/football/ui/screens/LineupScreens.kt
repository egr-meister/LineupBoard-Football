package com.lineupboard.football.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.lineupboard.football.model.Lineup
import com.lineupboard.football.ui.AppViewModel
import com.lineupboard.football.ui.components.AppCard
import com.lineupboard.football.ui.components.AppScaffold
import com.lineupboard.football.ui.components.ConfirmDialog
import com.lineupboard.football.ui.components.EmptyState
import com.lineupboard.football.ui.components.Pill
import com.lineupboard.football.ui.components.PitchBoard
import com.lineupboard.football.ui.components.PrimaryButton
import com.lineupboard.football.ui.components.SecondaryButton
import com.lineupboard.football.ui.components.SectionHeader
import com.lineupboard.football.ui.navigation.Routes
import com.lineupboard.football.ui.theme.GraphiteDark
import com.lineupboard.football.ui.theme.LimeBright
import com.lineupboard.football.ui.theme.LimeSoftPanel
import com.lineupboard.football.ui.theme.TextSecondaryGray

// ---------------------------------------------------------------------------
// Saved lineups
// ---------------------------------------------------------------------------
@Composable
fun SavedLineupsScreen(navController: NavHostController, appVm: AppViewModel, teamIdFilter: String) {
    val data by appVm.state.collectAsState()
    var filterTeamId by remember { mutableStateOf(teamIdFilter) }
    var toDelete by remember { mutableStateOf<Lineup?>(null) }

    val lineups = data.lineups
        .filter { filterTeamId.isBlank() || it.teamId == filterTeamId }
        .sortedByDescending { it.updatedAt }

    AppScaffold(title = "Saved Lineups", onBack = { navController.popBackStack() }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (data.teams.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filterTeamId.isBlank(),
                        onClick = { filterTeamId = "" },
                        label = { Text("All teams") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LimeBright, selectedLabelColor = GraphiteDark
                        )
                    )
                    data.teams.forEach { t ->
                        FilterChip(
                            selected = filterTeamId == t.id,
                            onClick = { filterTeamId = t.id },
                            label = { Text(t.name.ifBlank { "Team" }) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LimeBright, selectedLabelColor = GraphiteDark
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            if (lineups.isEmpty()) {
                EmptyState(
                    title = "No saved lineups yet.",
                    subtitle = "Create your first formation board."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(lineups, key = { it.id }) { lineup ->
                        val teamName = data.teams.firstOrNull { it.id == lineup.teamId }?.name ?: "Unknown team"
                        LineupCard(
                            lineup = lineup,
                            teamName = teamName,
                            onOpen = { navController.navigate(Routes.lineupDetail(lineup.id)) },
                            onDuplicate = { appVm.duplicateLineup(lineup.id) },
                            onDelete = { toDelete = lineup }
                        )
                    }
                }
            }
        }
    }

    toDelete?.let { l ->
        ConfirmDialog(
            title = "Delete lineup?",
            message = "Remove \"${l.name.ifBlank { "this lineup" }}\"? This cannot be undone.",
            onConfirm = { appVm.deleteLineup(l.id); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
private fun LineupCard(
    lineup: Lineup,
    teamName: String,
    onOpen: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    AppCard(onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(lineup.name.ifBlank { "Untitled lineup" }, fontWeight = FontWeight.Bold, color = GraphiteDark, fontSize = 16.sp)
                Text(teamName, color = TextSecondaryGray, fontSize = 12.sp)
            }
            Pill(lineup.formation.display)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("${lineup.assignedCount} assigned", background = LimeSoftPanel)
            if (lineup.matchOpponent.isNotBlank()) Pill("vs ${lineup.matchOpponent}", background = LimeSoftPanel)
            if (lineup.matchDate.isNotBlank()) Pill(lineup.matchDate, background = LimeSoftPanel)
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Updated ${lineup.updatedAt.take(10).ifBlank { "recently" }}",
                color = TextSecondaryGray,
                fontSize = 11.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDuplicate) {
                Icon(Icons.Filled.ContentCopy, "Duplicate", tint = GraphiteDark)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, "Delete", tint = GraphiteDark)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Lineup detail
// ---------------------------------------------------------------------------
@Composable
fun LineupDetailScreen(navController: NavHostController, appVm: AppViewModel, lineupId: String) {
    val data by appVm.state.collectAsState()
    val lineup = remember(data.lineups, lineupId) { data.lineups.firstOrNull { it.id == lineupId } }
    var showDelete by remember { mutableStateOf(false) }

    if (lineup == null) {
        AppScaffold(title = "Lineup", onBack = { navController.popBackStack() }) { p ->
            EmptyState(
                modifier = Modifier.padding(p),
                title = "Lineup not found.",
                subtitle = "It may have been deleted. Go back to your saved lineups."
            )
        }
        return
    }

    val team = data.teams.firstOrNull { it.id == lineup.teamId }
    val teamPlayers = data.players.filter { it.teamId == lineup.teamId }
    fun playerFor(id: String?) = if (id.isNullOrBlank()) null else teamPlayers.firstOrNull { it.id == id }

    AppScaffold(
        title = lineup.name.ifBlank { "Lineup" },
        onBack = { navController.popBackStack() },
        actions = {
            IconButton(onClick = { navController.navigate(Routes.formation(lineup.teamId, lineup.id)) }) {
                Icon(Icons.Filled.Edit, "Edit", tint = GraphiteDark)
            }
            IconButton(onClick = { appVm.duplicateLineup(lineup.id) }) {
                Icon(Icons.Filled.ContentCopy, "Duplicate", tint = GraphiteDark)
            }
            IconButton(onClick = { showDelete = true }) {
                Icon(Icons.Filled.Delete, "Delete", tint = GraphiteDark)
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(team?.name ?: "Unknown team", color = TextSecondaryGray)
                    Text(lineup.name.ifBlank { "Untitled lineup" }, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = GraphiteDark)
                }
                Pill(lineup.formation.display)
            }

            PitchBoard(
                slots = lineup.slotAssignments.ifEmpty { com.lineupboard.football.model.Formations.slotsFor(lineup.formation) },
                playerFor = { playerFor(it) },
                interactive = false
            )

            SectionHeader("Starting XI")
            val assigned = lineup.slotAssignments.filter { !it.assignedPlayerId.isNullOrBlank() }
            if (assigned.isEmpty()) {
                Text("No players assigned yet.", color = TextSecondaryGray, fontSize = 13.sp)
            } else {
                assigned.forEach { slot ->
                    val p = playerFor(slot.assignedPlayerId)
                    AppCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Pill(slot.label)
                            Spacer(Modifier.height(0.dp))
                            Text(
                                "  " + (p?.number?.let { "#$it " } ?: "") + (p?.name ?: "Unknown player"),
                                color = GraphiteDark,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f).padding(start = 8.dp)
                            )
                        }
                    }
                }
            }

            val benchPlayers = lineup.benchPlayerIds.mapNotNull { id -> playerFor(id) }
            if (benchPlayers.isNotEmpty()) {
                SectionHeader("Bench")
                benchPlayers.forEach { p ->
                    Text(
                        "• " + (p.number?.let { "#$it " } ?: "") + p.name.ifBlank { "Player" },
                        color = GraphiteDark,
                        fontSize = 14.sp
                    )
                }
            }

            SectionHeader("Match notes")
            MatchNotesSummary(lineup)
            SecondaryButton(
                text = "Open match notes",
                onClick = { navController.navigate(Routes.matchNotes(lineup.id)) },
                leadingIcon = Icons.Filled.Edit
            )

            PrimaryButton(
                text = "Edit lineup",
                onClick = { navController.navigate(Routes.formation(lineup.teamId, lineup.id)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Delete lineup?",
            message = "Remove \"${lineup.name.ifBlank { "this lineup" }}\"? This cannot be undone.",
            onConfirm = {
                appVm.deleteLineup(lineup.id)
                showDelete = false
                navController.popBackStack()
            },
            onDismiss = { showDelete = false }
        )
    }
}

@Composable
private fun MatchNotesSummary(lineup: Lineup) {
    val hasAny = listOf(
        lineup.matchOpponent, lineup.matchDate, lineup.matchTime, lineup.venue,
        lineup.attackingNotes, lineup.defensiveNotes, lineup.setPieceNotes, lineup.generalNotes
    ).any { it.isNotBlank() }

    AppCard {
        if (!hasAny) {
            Text("No match notes yet.", color = TextSecondaryGray, fontSize = 13.sp)
        } else {
            if (lineup.matchOpponent.isNotBlank()) NoteLine("Opponent", lineup.matchOpponent)
            if (lineup.matchDate.isNotBlank() || lineup.matchTime.isNotBlank())
                NoteLine("Kickoff", "${lineup.matchDate} ${lineup.matchTime}".trim())
            if (lineup.venue.isNotBlank()) NoteLine("Venue", lineup.venue)
            if (lineup.attackingNotes.isNotBlank()) NoteLine("Attacking", lineup.attackingNotes)
            if (lineup.defensiveNotes.isNotBlank()) NoteLine("Defensive", lineup.defensiveNotes)
            if (lineup.setPieceNotes.isNotBlank()) NoteLine("Set pieces", lineup.setPieceNotes)
            if (lineup.generalNotes.isNotBlank()) NoteLine("General", lineup.generalNotes)
        }
    }
}

@Composable
private fun NoteLine(label: String, value: String) {
    Column(Modifier.padding(vertical = 3.dp)) {
        Text(label, color = TextSecondaryGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Text(value, color = GraphiteDark, fontSize = 14.sp)
    }
}
