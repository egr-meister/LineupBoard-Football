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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.navigation.NavHostController
import com.lineupboard.football.model.Player
import com.lineupboard.football.model.PlayerPosition
import com.lineupboard.football.ui.AppViewModel
import com.lineupboard.football.ui.components.AppCard
import com.lineupboard.football.ui.components.AppScaffold
import com.lineupboard.football.ui.components.ConfirmDialog
import com.lineupboard.football.ui.components.EmptyState
import com.lineupboard.football.ui.components.PrimaryButton
import com.lineupboard.football.ui.navigation.Routes
import com.lineupboard.football.ui.theme.GraphiteDark
import com.lineupboard.football.ui.theme.LimeBright
import com.lineupboard.football.ui.theme.LimeSoftPanel
import com.lineupboard.football.ui.theme.TextSecondaryGray

// ---------------------------------------------------------------------------
// Player list
// ---------------------------------------------------------------------------
@Composable
fun PlayerListScreen(navController: NavHostController, appVm: AppViewModel, teamId: String) {
    val data by appVm.state.collectAsState()
    val team = remember(data.teams, teamId) { data.teams.firstOrNull { it.id == teamId } }
    var filter by remember { mutableStateOf<PlayerPosition?>(null) }
    var toDelete by remember { mutableStateOf<Player?>(null) }

    val players = data.players.filter { it.teamId == teamId }
    val shown = if (filter == null) players else players.filter { it.position == filter }

    AppScaffold(
        title = "Players · ${team?.name?.ifBlank { "Team" } ?: "Team"}",
        onBack = { navController.popBackStack() }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            PrimaryButton(
                text = "Add Player",
                onClick = { navController.navigate(Routes.playerEdit(teamId)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PositionFilterChip("All", filter == null) { filter = null }
                PlayerPosition.entries.forEach { pos ->
                    PositionFilterChip(pos.label, filter == pos) { filter = pos }
                }
            }
            Spacer(Modifier.height(10.dp))

            if (players.isEmpty()) {
                EmptyState(
                    title = "No players yet.",
                    subtitle = "Add players to build your formation."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(shown, key = { it.id }) { player ->
                        AppCard(onClick = { navController.navigate(Routes.playerEdit(teamId, player.id)) }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                NumberBadge(player.number)
                                Spacer(Modifier.size(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        player.name.ifBlank { "Unnamed player" },
                                        fontWeight = FontWeight.Bold,
                                        color = GraphiteDark
                                    )
                                    Text(player.position.label, color = TextSecondaryGray, fontSize = 12.sp)
                                    if (player.note.isNotBlank()) {
                                        Text(
                                            player.note,
                                            color = TextSecondaryGray,
                                            fontSize = 12.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                                IconButton(onClick = { navController.navigate(Routes.playerEdit(teamId, player.id)) }) {
                                    Icon(Icons.Filled.Edit, "Edit", tint = GraphiteDark)
                                }
                                IconButton(onClick = { toDelete = player }) {
                                    Icon(Icons.Filled.Delete, "Delete", tint = GraphiteDark)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    toDelete?.let { p ->
        ConfirmDialog(
            title = "Delete player?",
            message = "Remove \"${p.name.ifBlank { "this player" }}\"? They will also be removed from any lineup slots.",
            onConfirm = { appVm.deletePlayer(p.id); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
private fun PositionFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = LimeBright,
            selectedLabelColor = GraphiteDark
        )
    )
}

@Composable
private fun NumberBadge(number: Int?) {
    Column(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(LimeSoftPanel),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = number?.toString() ?: "–",
            color = GraphiteDark,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

// ---------------------------------------------------------------------------
// Add / edit player
// ---------------------------------------------------------------------------
@Composable
fun PlayerEditScreen(
    navController: NavHostController,
    appVm: AppViewModel,
    teamId: String,
    playerId: String
) {
    val data by appVm.state.collectAsState()
    val existing = remember(data.players, playerId) {
        if (playerId.isBlank()) null else data.players.firstOrNull { it.id == playerId }
    }

    var name by remember(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var numberText by remember(existing?.id) { mutableStateOf(existing?.number?.toString() ?: "") }
    var position by remember(existing?.id) { mutableStateOf(existing?.position ?: PlayerPosition.Midfielder) }
    var note by remember(existing?.id) { mutableStateOf(existing?.note.orEmpty()) }
    var showError by remember { mutableStateOf(false) }

    val nameBlank = name.isBlank()
    val parsedNumber = numberText.trim().toIntOrNull()
    val numberInvalid = numberText.isNotBlank() && (parsedNumber == null || parsedNumber < 1 || parsedNumber > 99)

    AppScaffold(
        title = if (existing == null) "Add Player" else "Edit Player",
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
                label = { Text("Player name") },
                singleLine = true,
                isError = showError && nameBlank,
                supportingText = { if (showError && nameBlank) Text("Player name is required.") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = numberText,
                onValueChange = { input -> numberText = input.filter { it.isDigit() }.take(2) },
                label = { Text("Number (optional, 1–99)") },
                singleLine = true,
                isError = showError && numberInvalid,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText = { if (showError && numberInvalid) Text("Number must be between 1 and 99.") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Position", fontWeight = FontWeight.SemiBold, color = GraphiteDark)
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlayerPosition.entries.forEach { pos ->
                    FilterChip(
                        selected = position == pos,
                        onClick = { position = pos },
                        label = { Text(pos.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LimeBright,
                            selectedLabelColor = GraphiteDark
                        )
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            PrimaryButton(
                text = "Save Player",
                onClick = {
                    if (nameBlank || numberInvalid) {
                        showError = true
                    } else {
                        appVm.savePlayer(
                            Player(
                                id = existing?.id.orEmpty(),
                                teamId = teamId,
                                name = name.trim(),
                                number = parsedNumber,
                                position = position,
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
