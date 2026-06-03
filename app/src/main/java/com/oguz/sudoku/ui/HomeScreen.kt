package com.oguz.sudoku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oguz.sudoku.data.DifficultyStats
import com.oguz.sudoku.engine.Difficulty

@Composable
fun HomeScreen(
    stats: Map<Difficulty, DifficultyStats>,
    onSelectDifficulty: (Difficulty) -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(40.dp))
            AppLogo()
            Spacer(Modifier.height(8.dp))
            Text(
                text = "SUDOKU",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Bir zorluk seç ve başla",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            )
            Spacer(Modifier.height(36.dp))

            Difficulty.entries.forEach { difficulty ->
                DifficultyCard(
                    difficulty = difficulty,
                    stats = stats[difficulty] ?: DifficultyStats(),
                    onClick = { onSelectDifficulty(difficulty) },
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun AppLogo() {
    Box(
        Modifier
            .size(72.dp)
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.size(40.dp).background(MaterialTheme.colorScheme.onPrimary),
        ) {
            for (r in 0 until 3) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    for (c in 0 until 3) {
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .padding(1.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DifficultyCard(
    difficulty: Difficulty,
    stats: DifficultyStats,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = difficulty.label,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${difficulty.clues} ipucu • " + statLine(stats),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}

private fun statLine(stats: DifficultyStats): String {
    val best = stats.bestSeconds
    return if (best != null) {
        "En iyi: ${formatTime(best)} • ${stats.gamesWon} galibiyet"
    } else {
        "Henüz oynanmadı"
    }
}
