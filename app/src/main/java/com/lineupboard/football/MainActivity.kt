package com.lineupboard.football

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.lineupboard.football.ui.AppViewModel
import com.lineupboard.football.ui.navigation.LineupNavGraph
import com.lineupboard.football.ui.navigation.Routes
import com.lineupboard.football.ui.theme.LineupBoardTheme
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Keep the splash on screen until we know whether onboarding is done.
        var appReady = false
        splash.setKeepOnScreenCondition { !appReady }

        setContent {
            LineupBoardTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RootContent(onReady = { appReady = true })
                }
            }
        }
    }
}

@Composable
private fun RootContent(onReady: () -> Unit) {
    val appVm: AppViewModel = viewModel(factory = AppViewModel.Factory)

    // Resolve the start destination from the first stored value, once.
    var startDestination by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        val data = appVm.state.first()
        startDestination = if (data.settings.onboardingCompleted) Routes.HOME else Routes.ONBOARDING
        onReady()
    }

    // Also observe state so the composition is alive while we wait.
    appVm.state.collectAsState()

    val dest = startDestination ?: return
    val navController = rememberNavController()
    LineupNavGraph(navController = navController, appVm = appVm, startDestination = dest)
}
