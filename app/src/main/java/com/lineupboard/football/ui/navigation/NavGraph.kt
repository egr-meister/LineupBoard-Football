package com.lineupboard.football.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.lineupboard.football.ui.AppViewModel
import com.lineupboard.football.ui.MatchViewModel
import com.lineupboard.football.ui.screens.FormationBoardScreen
import com.lineupboard.football.ui.screens.HomeScreen
import com.lineupboard.football.ui.screens.LineupDetailScreen
import com.lineupboard.football.ui.screens.MatchNotesScreen
import com.lineupboard.football.ui.screens.MatchScheduleScreen
import com.lineupboard.football.ui.screens.MatchSettingsScreen
import com.lineupboard.football.ui.screens.OnboardingScreen
import com.lineupboard.football.ui.screens.PlayerEditScreen
import com.lineupboard.football.ui.screens.PlayerListScreen
import com.lineupboard.football.ui.screens.SavedLineupsScreen
import com.lineupboard.football.ui.screens.SettingsScreen
import com.lineupboard.football.ui.screens.TeamDashboardScreen
import com.lineupboard.football.ui.screens.TeamEditScreen
import com.lineupboard.football.ui.screens.TeamListScreen

/**
 * Full navigation graph. Every route reads its arguments defensively; blank or
 * missing ids resolve to safe fallbacks inside each screen.
 */
@Composable
fun LineupNavGraph(
    navController: NavHostController,
    appVm: AppViewModel,
    startDestination: String
) {
    fun arg(bundleKey: String) = navArgument(bundleKey) {
        type = NavType.StringType
        nullable = true
        defaultValue = ""
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinish = {
                    appVm.completeOnboarding()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(navController, appVm)
        }

        composable(Routes.TEAMS) {
            TeamListScreen(navController, appVm)
        }

        composable(
            route = Routes.TEAM_EDIT,
            arguments = listOf(arg(Routes.ARG_TEAM_ID))
        ) { entry ->
            TeamEditScreen(
                navController = navController,
                appVm = appVm,
                teamId = entry.arguments?.getString(Routes.ARG_TEAM_ID).orEmpty()
            )
        }

        composable(
            route = Routes.TEAM_DASHBOARD,
            arguments = listOf(navArgument(Routes.ARG_TEAM_ID) { type = NavType.StringType })
        ) { entry ->
            TeamDashboardScreen(
                navController = navController,
                appVm = appVm,
                teamId = entry.arguments?.getString(Routes.ARG_TEAM_ID).orEmpty()
            )
        }

        composable(
            route = Routes.PLAYERS,
            arguments = listOf(navArgument(Routes.ARG_TEAM_ID) { type = NavType.StringType })
        ) { entry ->
            PlayerListScreen(
                navController = navController,
                appVm = appVm,
                teamId = entry.arguments?.getString(Routes.ARG_TEAM_ID).orEmpty()
            )
        }

        composable(
            route = Routes.PLAYER_EDIT,
            arguments = listOf(
                navArgument(Routes.ARG_TEAM_ID) { type = NavType.StringType },
                arg(Routes.ARG_PLAYER_ID)
            )
        ) { entry ->
            PlayerEditScreen(
                navController = navController,
                appVm = appVm,
                teamId = entry.arguments?.getString(Routes.ARG_TEAM_ID).orEmpty(),
                playerId = entry.arguments?.getString(Routes.ARG_PLAYER_ID).orEmpty()
            )
        }

        composable(
            route = Routes.FORMATION,
            arguments = listOf(
                navArgument(Routes.ARG_TEAM_ID) { type = NavType.StringType },
                arg(Routes.ARG_LINEUP_ID)
            )
        ) { entry ->
            FormationBoardScreen(
                navController = navController,
                appVm = appVm,
                teamId = entry.arguments?.getString(Routes.ARG_TEAM_ID).orEmpty(),
                lineupId = entry.arguments?.getString(Routes.ARG_LINEUP_ID).orEmpty()
            )
        }

        composable(
            route = Routes.SAVED_LINEUPS,
            arguments = listOf(arg(Routes.ARG_TEAM_ID))
        ) { entry ->
            SavedLineupsScreen(
                navController = navController,
                appVm = appVm,
                teamIdFilter = entry.arguments?.getString(Routes.ARG_TEAM_ID).orEmpty()
            )
        }

        composable(
            route = Routes.LINEUP_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_LINEUP_ID) { type = NavType.StringType })
        ) { entry ->
            LineupDetailScreen(
                navController = navController,
                appVm = appVm,
                lineupId = entry.arguments?.getString(Routes.ARG_LINEUP_ID).orEmpty()
            )
        }

        composable(
            route = Routes.MATCH_NOTES,
            arguments = listOf(navArgument(Routes.ARG_LINEUP_ID) { type = NavType.StringType })
        ) { entry ->
            MatchNotesScreen(
                navController = navController,
                appVm = appVm,
                lineupId = entry.arguments?.getString(Routes.ARG_LINEUP_ID).orEmpty()
            )
        }

        composable(Routes.MATCH_SCHEDULE) {
            val matchVm: MatchViewModel = viewModel(factory = MatchViewModel.Factory)
            MatchScheduleScreen(navController, appVm, matchVm)
        }

        composable(Routes.MATCH_SETTINGS) {
            val matchVm: MatchViewModel = viewModel(factory = MatchViewModel.Factory)
            MatchSettingsScreen(navController, appVm, matchVm)
        }

        composable(Routes.SETTINGS) {
            val matchVm: MatchViewModel = viewModel(factory = MatchViewModel.Factory)
            SettingsScreen(navController, appVm, matchVm)
        }
    }
}
