package com.lineupboard.football.ui.screens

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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.lineupboard.football.model.MatchScheduleSettings
import com.lineupboard.football.model.MatchSource
import com.lineupboard.football.model.NormalizedMatch
import com.lineupboard.football.ui.AppViewModel
import com.lineupboard.football.ui.MatchViewModel
import com.lineupboard.football.ui.components.AppCard
import com.lineupboard.football.ui.components.AppScaffold
import com.lineupboard.football.ui.components.EmptyState
import com.lineupboard.football.ui.components.Pill
import com.lineupboard.football.ui.components.PrimaryButton
import com.lineupboard.football.ui.components.SecondaryButton
import com.lineupboard.football.ui.components.SectionHeader
import com.lineupboard.football.ui.navigation.Routes
import com.lineupboard.football.ui.theme.GraphiteDark
import com.lineupboard.football.ui.theme.LimeSoftPanel
import com.lineupboard.football.ui.theme.TextSecondaryGray
import com.lineupboard.football.util.AppUtils

private const val API_DISCLAIMER =
    "Match data is provided by football-data.org. Availability, accuracy, " +
        "competitions, and update frequency depend on the API provider and the current API plan."

// ---------------------------------------------------------------------------
// Match Schedule (secondary feature)
// ---------------------------------------------------------------------------
@Composable
fun MatchScheduleScreen(navController: NavHostController, appVm: AppViewModel, matchVm: MatchViewModel) {
    val state by matchVm.state.collectAsState()

    LaunchedEffect(Unit) { matchVm.loadInitial() }

    AppScaffold(
        title = "Match Schedule",
        onBack = { navController.popBackStack() },
        actions = {
            IconButton(onClick = { matchVm.refresh() }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = GraphiteDark)
            }
            IconButton(onClick = { navController.navigate(Routes.MATCH_SETTINGS) }) {
                Icon(Icons.Filled.Settings, contentDescription = "Match settings", tint = GraphiteDark)
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {

            // Source + last updated indicators
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill(
                    when (state.source) {
                        MatchSource.Api -> "Live data"
                        MatchSource.Cache -> "Cached data"
                        MatchSource.Demo -> "Demo data"
                    },
                    background = if (state.source == MatchSource.Demo) LimeSoftPanel else LimeSoftPanel
                )
                Spacer(Modifier.height(0.dp))
                Text(
                    text = if (state.lastUpdatedAt.isNotBlank())
                        "  Updated ${state.lastUpdatedAt.take(16).replace("T", " ")}" else "",
                    color = TextSecondaryGray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                text = "Refresh",
                onClick = { matchVm.refresh() },
                leadingIcon = Icons.Filled.Refresh
            )

            if (state.message.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(2.dp)
                ) {
                    AppCard {
                        Text(
                            state.message,
                            color = if (state.isWarning) GraphiteDark else TextSecondaryGray,
                            fontSize = 13.sp,
                            fontWeight = if (state.isWarning) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            when {
                state.loading -> {
                    Column(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = GraphiteDark)
                        Spacer(Modifier.height(8.dp))
                        Text("Loading matches…", color = TextSecondaryGray)
                    }
                }
                state.matches.isEmpty() -> {
                    EmptyState(
                        title = "No matches available.",
                        subtitle = "Try refreshing or check API settings."
                    )
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(state.matches, key = { it.id }) { m -> MatchCard(m) }
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                API_DISCLAIMER,
                                color = TextSecondaryGray,
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchCard(m: NormalizedMatch) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                if (m.competitionName.isNotBlank()) {
                    Text(
                        m.competitionName + (if (m.competitionCode.isNotBlank()) " · ${m.competitionCode}" else ""),
                        color = TextSecondaryGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    m.homeTeam.ifBlank { "Unknown" },
                    color = GraphiteDark,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    m.awayTeam.ifBlank { "Unknown" },
                    color = GraphiteDark,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                val hasScore = m.homeScore != null && m.awayScore != null
                if (hasScore) {
                    Text(
                        "${m.homeScore} – ${m.awayScore}",
                        color = GraphiteDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                if (m.date.isNotBlank()) {
                    Text(m.date, color = TextSecondaryGray, fontSize = 12.sp)
                }
                if (m.time.isNotBlank()) {
                    Text(m.time, color = TextSecondaryGray, fontSize = 12.sp)
                }
            }
        }
        if (m.status.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Pill(prettyStatus(m.status))
        }
    }
}

private fun prettyStatus(status: String): String = when (status.uppercase()) {
    "SCHEDULED", "TIMED" -> "Scheduled"
    "IN_PLAY" -> "In play"
    "PAUSED" -> "Paused"
    "FINISHED" -> "Finished"
    "POSTPONED" -> "Postponed"
    "SUSPENDED" -> "Suspended"
    "CANCELLED", "CANCELED" -> "Cancelled"
    else -> status
}

// ---------------------------------------------------------------------------
// Match Schedule settings
// ---------------------------------------------------------------------------
@Composable
fun MatchSettingsScreen(navController: NavHostController, appVm: AppViewModel, matchVm: MatchViewModel) {
    val data by appVm.state.collectAsState()
    val current = data.settings.matchSchedule

    var apiEnabled by remember(current) { mutableStateOf(current.apiEnabled) }
    var useDemo by remember(current) { mutableStateOf(current.useDemoData) }
    var dateFrom by remember(current) { mutableStateOf(current.dateFrom) }
    var dateTo by remember(current) { mutableStateOf(current.dateTo) }
    var competition by remember(current) { mutableStateOf(current.competitionCode) }
    var showError by remember { mutableStateOf(false) }

    val fromInvalid = !AppUtils.isValidDateOrBlank(dateFrom)
    val toInvalid = !AppUtils.isValidDateOrBlank(dateTo)

    AppScaffold(title = "Match Schedule Settings", onBack = { navController.popBackStack() }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ToggleRow("Enable Match Schedule API", apiEnabled) { apiEnabled = it }
            ToggleRow("Always use demo data", useDemo) { useDemo = it }

            OutlinedTextField(
                value = dateFrom, onValueChange = { dateFrom = it },
                label = { Text("Date from (YYYY-MM-DD, optional)") }, singleLine = true,
                isError = showError && fromInvalid,
                supportingText = { if (showError && fromInvalid) Text("Use format YYYY-MM-DD or leave empty.") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = dateTo, onValueChange = { dateTo = it },
                label = { Text("Date to (YYYY-MM-DD, optional)") }, singleLine = true,
                isError = showError && toInvalid,
                supportingText = { if (showError && toInvalid) Text("Use format YYYY-MM-DD or leave empty.") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = competition, onValueChange = { competition = it },
                label = { Text("Competition code (optional, e.g. PL, PD)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            PrimaryButton(
                text = "Save Settings",
                onClick = {
                    if (fromInvalid || toInvalid) {
                        showError = true
                    } else {
                        appVm.updateSettings(
                            data.settings.copy(
                                matchSchedule = MatchScheduleSettings(
                                    apiEnabled = apiEnabled,
                                    useDemoData = useDemo,
                                    dateFrom = dateFrom.trim(),
                                    dateTo = dateTo.trim(),
                                    competitionCode = competition.trim()
                                )
                            )
                        )
                        matchVm.invalidate()
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            SecondaryButton(
                text = "Clear match cache",
                onClick = {
                    appVm.clearMatchCache()
                    matchVm.invalidate()
                }
            )

            SectionHeader("About")
            Text(API_DISCLAIMER, color = TextSecondaryGray, fontSize = 12.sp)
            Text(
                "The app never polls in the background. Data refreshes only when you tap Refresh.",
                color = TextSecondaryGray,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, color = GraphiteDark, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
