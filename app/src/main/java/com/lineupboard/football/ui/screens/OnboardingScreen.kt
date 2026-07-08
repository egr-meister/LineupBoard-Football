package com.lineupboard.football.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lineupboard.football.ui.components.AppCard
import com.lineupboard.football.ui.components.PrimaryButton
import com.lineupboard.football.ui.theme.GraphiteDark
import com.lineupboard.football.ui.theme.LimeBright
import com.lineupboard.football.ui.theme.LimeSoftPanel
import com.lineupboard.football.ui.theme.TextSecondaryGray

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LimeBright)
            .verticalScroll(scroll)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(GraphiteDark),
            contentAlignment = Alignment.Center
        ) {
            Text("LB", color = LimeBright, fontWeight = FontWeight.Bold, fontSize = 26.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "LineupBoard Football",
            color = GraphiteDark,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp
        )
        Text(
            "Build your football lineup.",
            color = GraphiteDark,
            fontSize = 16.sp
        )
        Spacer(Modifier.height(20.dp))

        AppCard {
            FeatureLine("Create teams, add players, and plan formations.")
            FeatureLine("Place players on a top-view pitch board.")
            FeatureLine("Save multiple lineups and match notes.")
            FeatureLine("View football matches as an extra planning tool.")
            FeatureLine("No account. No ads. No betting. No official logos.")
        }

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(LimeSoftPanel)
                .padding(14.dp)
        ) {
            Text(
                "LineupBoard Football is a manual football lineup and formation " +
                    "planning app. Teams, players, lineups, and notes are created by " +
                    "the user. The app is not an official football tool and does not " +
                    "provide professional coaching advice.",
                color = GraphiteDark,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        PrimaryButton(
            text = "Start Building",
            onClick = onFinish,
            modifier = Modifier.fillMaxWidth()
        )
        TextButton(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
            Text("Skip", color = GraphiteDark, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun FeatureLine(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(LimeBright)
        )
        Spacer(Modifier.size(10.dp))
        Text(text, color = TextSecondaryGray, fontSize = 14.sp)
    }
}
