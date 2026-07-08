package com.lineupboard.football.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.lineupboard.football.ui.AppViewModel
import com.lineupboard.football.ui.components.AppScaffold
import com.lineupboard.football.ui.components.EmptyState
import com.lineupboard.football.ui.components.PrimaryButton
import com.lineupboard.football.ui.components.SecondaryButton
import com.lineupboard.football.ui.theme.GraphiteDark
import com.lineupboard.football.ui.theme.TextSecondaryGray
import com.lineupboard.football.util.AppUtils

@Composable
fun MatchNotesScreen(navController: NavHostController, appVm: AppViewModel, lineupId: String) {
    val data by appVm.state.collectAsState()
    val lineup = remember(data.lineups, lineupId) { data.lineups.firstOrNull { it.id == lineupId } }

    if (lineup == null) {
        AppScaffold(title = "Match Notes", onBack = { navController.popBackStack() }) { p ->
            EmptyState(
                modifier = Modifier.padding(p),
                title = "Lineup not found.",
                subtitle = "Save the lineup first, then add match notes."
            )
        }
        return
    }

    var opponent by remember(lineup.id) { mutableStateOf(lineup.matchOpponent) }
    var matchDate by remember(lineup.id) { mutableStateOf(lineup.matchDate) }
    var matchTime by remember(lineup.id) { mutableStateOf(lineup.matchTime) }
    var venue by remember(lineup.id) { mutableStateOf(lineup.venue) }
    var attacking by remember(lineup.id) { mutableStateOf(lineup.attackingNotes) }
    var defensive by remember(lineup.id) { mutableStateOf(lineup.defensiveNotes) }
    var setPiece by remember(lineup.id) { mutableStateOf(lineup.setPieceNotes) }
    var general by remember(lineup.id) { mutableStateOf(lineup.generalNotes) }
    var showError by remember { mutableStateOf(false) }

    val dateInvalid = !AppUtils.isValidDateOrBlank(matchDate)
    val timeInvalid = !AppUtils.isValidTimeOrBlank(matchTime)

    fun save(): Boolean {
        if (dateInvalid || timeInvalid) {
            showError = true
            return false
        }
        appVm.saveLineup(
            lineup.copy(
                matchOpponent = opponent.trim(),
                matchDate = matchDate.trim(),
                matchTime = matchTime.trim(),
                venue = venue.trim(),
                attackingNotes = attacking.trim(),
                defensiveNotes = defensive.trim(),
                setPieceNotes = setPiece.trim(),
                generalNotes = general.trim()
            )
        )
        return true
    }

    AppScaffold(title = "Match Notes", onBack = { navController.popBackStack() }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                lineup.name.ifBlank { "Lineup" },
                fontWeight = FontWeight.Bold,
                color = GraphiteDark
            )

            OutlinedTextField(
                value = opponent, onValueChange = { opponent = it },
                label = { Text("Opponent") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = matchDate, onValueChange = { matchDate = it },
                label = { Text("Match date (YYYY-MM-DD)") }, singleLine = true,
                isError = showError && dateInvalid,
                supportingText = { if (showError && dateInvalid) Text("Use format YYYY-MM-DD or leave empty.") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = matchTime, onValueChange = { matchTime = it },
                label = { Text("Match time (HH:mm)") }, singleLine = true,
                isError = showError && timeInvalid,
                supportingText = { if (showError && timeInvalid) Text("Use format HH:mm or leave empty.") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = venue, onValueChange = { venue = it },
                label = { Text("Venue") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = attacking, onValueChange = { attacking = it },
                label = { Text("Attacking notes") }, minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = defensive, onValueChange = { defensive = it },
                label = { Text("Defensive notes") }, minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = setPiece, onValueChange = { setPiece = it },
                label = { Text("Set-piece notes") }, minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = general, onValueChange = { general = it },
                label = { Text("General notes") }, minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            PrimaryButton(
                text = "Save Notes",
                onClick = { if (save()) navController.popBackStack() },
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryButton(
                text = "Clear Notes",
                onClick = {
                    opponent = ""; matchDate = ""; matchTime = ""; venue = ""
                    attacking = ""; defensive = ""; setPiece = ""; general = ""
                    showError = false
                }
            )
            Text(
                "Notes are stored locally on this device with the lineup.",
                color = TextSecondaryGray,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}
