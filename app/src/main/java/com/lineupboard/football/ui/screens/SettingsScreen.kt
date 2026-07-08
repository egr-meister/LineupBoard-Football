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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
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
import com.lineupboard.football.BuildConfig
import com.lineupboard.football.ui.AppViewModel
import com.lineupboard.football.ui.MatchViewModel
import com.lineupboard.football.ui.components.AppCard
import com.lineupboard.football.ui.components.AppScaffold
import com.lineupboard.football.ui.components.ConfirmDialog
import com.lineupboard.football.ui.components.SectionHeader
import com.lineupboard.football.ui.navigation.Routes
import com.lineupboard.football.ui.theme.ErrorRed
import com.lineupboard.football.ui.theme.GraphiteDark
import com.lineupboard.football.ui.theme.TextSecondaryGray

private enum class Confirm { TEAMS, PLAYERS, LINEUPS, RESET }

private const val PRIVACY_NOTE =
    "LineupBoard Football stores teams, players, lineups, notes, settings, and " +
        "cached match data on this device. The app uses internet only to load " +
        "football match data from football-data.org. No account, no ads, no " +
        "analytics, no payments, no Firebase, no location, no notifications, no " +
        "sensors, no Google Fit, and no Health Connect."

private const val LINEUP_DISCLAIMER =
    "LineupBoard Football is a manual football lineup and formation planning app. " +
        "Teams, players, lineups, and notes are created by the user. The app is not " +
        "an official football tool and does not provide professional coaching advice."

private const val API_DISCLAIMER_SETTINGS =
    "Match data is provided by football-data.org. Availability, accuracy, " +
        "competitions, and update frequency depend on the API provider and the current API plan."

@Composable
fun SettingsScreen(navController: NavHostController, appVm: AppViewModel, matchVm: MatchViewModel) {
    val data by appVm.state.collectAsState()
    var confirm by remember { mutableStateOf<Confirm?>(null) }

    val tokenConfigured = BuildConfig.FOOTBALL_DATA_API_TOKEN.isNotBlank() &&
        BuildConfig.FOOTBALL_DATA_API_TOKEN.lowercase() != "your_api_token_here"

    AppScaffold(title = "Settings", onBack = { navController.popBackStack() }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeader("Preferences")
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Compact mode", color = GraphiteDark, fontWeight = FontWeight.SemiBold)
                        Text("Denser cards and spacing.", color = TextSecondaryGray, fontSize = 12.sp)
                    }
                    Switch(checked = data.settings.compactMode, onCheckedChange = { appVm.setCompactMode(it) })
                }
            }
            NavRow("Match Schedule settings") { navController.navigate(Routes.MATCH_SETTINGS) }
            NavRow("Show onboarding again") {
                appVm.showOnboardingAgain()
                navController.navigate(Routes.ONBOARDING) {
                    popUpTo(Routes.HOME) { inclusive = false }
                }
            }

            SectionHeader("Match Schedule")
            AppCard {
                Text("API status", color = GraphiteDark, fontWeight = FontWeight.SemiBold)
                Text(
                    if (tokenConfigured) "API token configured. Live data can be loaded."
                    else "No API token configured. The app uses demo match data.",
                    color = TextSecondaryGray,
                    fontSize = 13.sp
                )
            }
            ActionRow("Clear match cache", destructive = false) {
                appVm.clearMatchCache()
                matchVm.invalidate()
            }

            SectionHeader("Danger zone")
            ActionRow("Delete all teams") { confirm = Confirm.TEAMS }
            ActionRow("Delete all players") { confirm = Confirm.PLAYERS }
            ActionRow("Delete all saved lineups") { confirm = Confirm.LINEUPS }
            ActionRow("Reset all local data") { confirm = Confirm.RESET }

            SectionHeader("App information")
            AppCard {
                Text("LineupBoard Football", color = GraphiteDark, fontWeight = FontWeight.Bold)
                Text("Version ${BuildConfig.VERSION_NAME}", color = TextSecondaryGray, fontSize = 13.sp)
                Text("A manual football lineup and formation planner.", color = TextSecondaryGray, fontSize = 13.sp)
            }

            SectionHeader("Lineup planning disclaimer")
            AppCard { Text(LINEUP_DISCLAIMER, color = TextSecondaryGray, fontSize = 12.sp) }

            SectionHeader("Match schedule API disclaimer")
            AppCard { Text(API_DISCLAIMER_SETTINGS, color = TextSecondaryGray, fontSize = 12.sp) }

            SectionHeader("Privacy")
            AppCard { Text(PRIVACY_NOTE, color = TextSecondaryGray, fontSize = 12.sp) }

            Spacer(Modifier.height(16.dp))
        }
    }

    when (confirm) {
        Confirm.TEAMS -> ConfirmDialog(
            title = "Delete all teams?",
            message = "This removes every team, along with their players and lineups.",
            onConfirm = { appVm.deleteAllTeams(); confirm = null },
            onDismiss = { confirm = null }
        )
        Confirm.PLAYERS -> ConfirmDialog(
            title = "Delete all players?",
            message = "This removes every player and clears them from all lineups.",
            onConfirm = { appVm.deleteAllPlayers(); confirm = null },
            onDismiss = { confirm = null }
        )
        Confirm.LINEUPS -> ConfirmDialog(
            title = "Delete all lineups?",
            message = "This removes every saved lineup. Teams and players stay.",
            onConfirm = { appVm.deleteAllLineups(); confirm = null },
            onDismiss = { confirm = null }
        )
        Confirm.RESET -> ConfirmDialog(
            title = "Reset all local data?",
            message = "This clears teams, players, lineups, notes, and cached matches from this device.",
            onConfirm = {
                appVm.resetAll()
                matchVm.invalidate()
                confirm = null
            },
            onDismiss = { confirm = null }
        )
        null -> Unit
    }
}

@Composable
private fun NavRow(label: String, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = GraphiteDark, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextSecondaryGray)
        }
    }
}

@Composable
private fun ActionRow(label: String, destructive: Boolean = true, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Text(
            label,
            color = if (destructive) ErrorRed else GraphiteDark,
            fontWeight = FontWeight.SemiBold
        )
    }
}
