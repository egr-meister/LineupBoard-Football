package com.lineupboard.football.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.lineupboard.football.model.FormationSlot
import com.lineupboard.football.model.FormationType
import com.lineupboard.football.model.Formations
import com.lineupboard.football.model.Lineup
import com.lineupboard.football.model.Player
import com.lineupboard.football.ui.AppViewModel
import com.lineupboard.football.ui.components.AppCard
import com.lineupboard.football.ui.components.AppScaffold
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
import com.lineupboard.football.util.AppUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormationBoardScreen(
    navController: NavHostController,
    appVm: AppViewModel,
    teamId: String,
    lineupId: String
) {
    val data by appVm.state.collectAsState()
    val team = remember(data.teams, teamId) { data.teams.firstOrNull { it.id == teamId } }
    val existing = remember(data.lineups, lineupId) {
        if (lineupId.isBlank()) null else data.lineups.firstOrNull { it.id == lineupId }
    }
    val players = data.players.filter { it.teamId == teamId }

    // Stable working id so "Match notes" can be opened even for a new lineup.
    val workingId = remember(existing?.id) {
        existing?.id?.takeIf { it.isNotBlank() } ?: AppUtils.newId()
    }

    var lineupName by remember(existing?.id) {
        mutableStateOf(existing?.name?.ifBlank { "" } ?: "")
    }
    var formation by remember(existing?.id) {
        mutableStateOf(existing?.formation ?: FormationType.FourFourTwo)
    }
    var slots by remember(existing?.id) {
        mutableStateOf(
            existing?.slotAssignments?.takeIf { it.isNotEmpty() } ?: Formations.slotsFor(FormationType.FourFourTwo)
        )
    }
    var bench by remember(existing?.id) {
        mutableStateOf(existing?.benchPlayerIds ?: emptyList())
    }
    var activeSlotId by remember { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState()

    fun playerFor(id: String?): Player? =
        if (id.isNullOrBlank()) null else players.firstOrNull { it.id == id }

    fun assign(slotId: String, playerId: String?) {
        slots = slots.map { s ->
            when {
                s.slotId == slotId -> s.copy(assignedPlayerId = playerId)
                // A player can only occupy one slot: clear duplicates.
                playerId != null && s.assignedPlayerId == playerId -> s.copy(assignedPlayerId = null)
                else -> s
            }
        }
        // Placing a player removes them from the bench.
        if (playerId != null) bench = bench.filterNot { it == playerId }
    }

    fun currentLineup(): Lineup = Lineup(
        id = workingId,
        teamId = teamId,
        name = lineupName.trim().ifBlank { "Lineup ${formation.display}" },
        formation = formation,
        slotAssignments = slots,
        benchPlayerIds = bench,
        matchOpponent = existing?.matchOpponent.orEmpty(),
        matchDate = existing?.matchDate.orEmpty(),
        matchTime = existing?.matchTime.orEmpty(),
        venue = existing?.venue.orEmpty(),
        attackingNotes = existing?.attackingNotes.orEmpty(),
        defensiveNotes = existing?.defensiveNotes.orEmpty(),
        setPieceNotes = existing?.setPieceNotes.orEmpty(),
        generalNotes = existing?.generalNotes.orEmpty(),
        createdAt = existing?.createdAt.orEmpty()
    )

    if (team == null) {
        AppScaffold(title = "Formation Board", onBack = { navController.popBackStack() }) { p ->
            EmptyState(
                modifier = Modifier.padding(p),
                title = "Team not found.",
                subtitle = "Go back and choose a team to build a lineup."
            )
        }
        return
    }

    AppScaffold(
        title = if (existing == null) "New Lineup" else "Edit Lineup",
        onBack = { navController.popBackStack() },
        actions = {
            IconButton(onClick = {
                appVm.saveLineup(currentLineup())
                navController.navigate(Routes.matchNotes(workingId))
            }) {
                Icon(Icons.Filled.EditNote, contentDescription = "Match notes", tint = GraphiteDark)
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
            Text(team.name.ifBlank { "Team" }, fontWeight = FontWeight.Bold, color = GraphiteDark, fontSize = 18.sp)

            OutlinedTextField(
                value = lineupName,
                onValueChange = { lineupName = it },
                label = { Text("Lineup name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            SectionHeader("Formation")
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormationType.entries.forEach { f ->
                    FilterChip(
                        selected = formation == f,
                        onClick = {
                            formation = f
                            slots = Formations.remap(f, slots)
                        },
                        label = { Text(f.display) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LimeBright,
                            selectedLabelColor = GraphiteDark
                        )
                    )
                }
            }

            if (players.isEmpty()) {
                AppCard {
                    Text("Add players first.", fontWeight = FontWeight.Bold, color = GraphiteDark)
                    Text(
                        "This team has no players yet. Add players, then tap a slot to place them.",
                        color = TextSecondaryGray,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    SecondaryButton("Add players", onClick = { navController.navigate(Routes.playerEdit(teamId)) })
                }
            }

            PitchBoard(
                slots = slots,
                playerFor = { playerFor(it) },
                interactive = true,
                onSlotClick = { slot ->
                    activeSlotId = slot.slotId
                }
            )

            Text(
                "${slots.count { !it.assignedPlayerId.isNullOrBlank() }} of ${slots.size} positions filled",
                color = TextSecondaryGray,
                fontSize = 12.sp
            )

            // Bench
            SectionHeader("Bench")
            val startingIds = slots.mapNotNull { it.assignedPlayerId }.toSet()
            val benchCandidates = players.filterNot { startingIds.contains(it.id) }
            if (benchCandidates.isEmpty()) {
                Text("No available players for the bench.", color = TextSecondaryGray, fontSize = 13.sp)
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    benchCandidates.forEach { p ->
                        val onBench = bench.contains(p.id)
                        FilterChip(
                            selected = onBench,
                            onClick = {
                                bench = if (onBench) bench.filterNot { it == p.id } else bench + p.id
                            },
                            label = {
                                Text((p.number?.let { "$it " } ?: "") + p.name.ifBlank { "Player" })
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LimeSoftPanel,
                                selectedLabelColor = GraphiteDark
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            PrimaryButton(
                text = "Save Lineup",
                onClick = {
                    appVm.saveLineup(currentLineup())
                    navController.navigate(Routes.lineupDetail(workingId)) {
                        popUpTo(Routes.FORMATION) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    // ------------------- Player picker bottom sheet -------------------
    val active = activeSlotId
    if (active != null) {
        val slot = slots.firstOrNull { it.slotId == active }
        ModalBottomSheet(
            onDismissRequest = { activeSlotId = null },
            sheetState = sheetState
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "Assign player · ${slot?.label ?: ""}",
                    fontWeight = FontWeight.Bold,
                    color = GraphiteDark,
                    fontSize = 18.sp
                )
                Spacer(Modifier.height(8.dp))

                if (slot?.assignedPlayerId != null) {
                    SecondaryButton(
                        text = "Clear this slot",
                        onClick = {
                            assign(active, null)
                            activeSlotId = null
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                }

                if (players.isEmpty()) {
                    Text("No players to assign. Add players first.", color = TextSecondaryGray)
                } else {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightInSafe()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        players.forEach { p ->
                            val assignedSlot = slots.firstOrNull { it.assignedPlayerId == p.id }
                            AppCard(onClick = {
                                assign(active, p.id)
                                activeSlotId = null
                            }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            (p.number?.let { "#$it  " } ?: "") + p.name.ifBlank { "Unnamed" },
                                            fontWeight = FontWeight.SemiBold,
                                            color = GraphiteDark
                                        )
                                        Text(p.position.label, color = TextSecondaryGray, fontSize = 12.sp)
                                    }
                                    if (assignedSlot != null) {
                                        Pill("On pitch")
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

// Bounded height for the picker list so the sheet stays usable.
private fun Modifier.heightInSafe(): Modifier = this.then(Modifier.height(360.dp))
