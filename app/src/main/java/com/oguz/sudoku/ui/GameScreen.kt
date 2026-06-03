package com.oguz.sudoku.ui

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
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oguz.sudoku.engine.Difficulty

@Composable
fun GameScreen(
    state: GameUiState,
    solution: IntArray,
    onBack: () -> Unit,
    onCellClick: (Int) -> Unit,
    onDigit: (Int) -> Unit,
    onUndo: () -> Unit,
    onErase: () -> Unit,
    onToggleNotes: () -> Unit,
    onHint: () -> Unit,
    onTogglePause: () -> Unit,
    onNewGame: (Difficulty) -> Unit,
) {
    if (state.isGenerating) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text("Bulmaca hazırlanıyor…", color = MaterialTheme.colorScheme.onBackground)
            }
        }
        return
    }

    val errorCells = state.errorCells(solution)
    val interactive = state.status == GameStatus.PLAYING && !state.isPaused

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            TopBar(
                difficulty = state.difficulty,
                mistakes = state.mistakes,
                elapsedSeconds = state.elapsedSeconds,
                isPaused = state.isPaused,
                pauseEnabled = state.status == GameStatus.PLAYING,
                onBack = onBack,
                onTogglePause = onTogglePause,
            )

            Spacer(Modifier.height(12.dp))

            SudokuGrid(
                cells = state.cells,
                selectedIndex = state.selectedIndex,
                errorCells = errorCells,
                enabled = interactive,
                onCellClick = onCellClick,
            )

            Spacer(Modifier.height(16.dp))

            ActionBar(
                notesMode = state.notesMode,
                canUndo = state.canUndo,
                hintsUsed = state.hintsUsed,
                enabled = interactive,
                onUndo = onUndo,
                onErase = onErase,
                onToggleNotes = onToggleNotes,
                onHint = onHint,
            )

            Spacer(Modifier.height(16.dp))

            NumberPad(
                remaining = state.remainingDigits(solution),
                enabled = interactive,
                onDigit = onDigit,
            )

            Spacer(Modifier.weight(1f))
        }

        if (state.isPaused && state.status == GameStatus.PLAYING) {
            PauseOverlay(onResume = onTogglePause)
        }

        when (state.status) {
            GameStatus.WON -> ResultDialog(
                won = true,
                difficulty = state.difficulty,
                elapsedSeconds = state.elapsedSeconds,
                hintsUsed = state.hintsUsed,
                onNewGame = { onNewGame(state.difficulty) },
                onHome = onBack,
            )
            GameStatus.LOST -> ResultDialog(
                won = false,
                difficulty = state.difficulty,
                elapsedSeconds = state.elapsedSeconds,
                hintsUsed = state.hintsUsed,
                onNewGame = { onNewGame(state.difficulty) },
                onHome = onBack,
            )
            GameStatus.PLAYING -> Unit
        }
    }
}

@Composable
private fun TopBar(
    difficulty: Difficulty,
    mistakes: Int,
    elapsedSeconds: Long,
    isPaused: Boolean,
    pauseEnabled: Boolean,
    onBack: () -> Unit,
    onTogglePause: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Geri",
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = difficulty.label,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Hata: $mistakes / $MAX_MISTAKES",
                fontSize = 12.sp,
                color = if (mistakes > 0) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                },
            )
        }
        Text(
            text = formatTime(elapsedSeconds),
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.width(4.dp))
        IconButton(onClick = onTogglePause, enabled = pauseEnabled) {
            Icon(
                imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                contentDescription = if (isPaused) "Devam et" else "Duraklat",
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun PauseOverlay(onResume: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.97f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Duraklatıldı",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(16.dp))
            IconButton(
                onClick = onResume,
                modifier = Modifier.size(64.dp),
            ) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = "Devam et",
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            Text("Devam etmek için dokun", color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@Composable
private fun ResultDialog(
    won: Boolean,
    difficulty: Difficulty,
    elapsedSeconds: Long,
    hintsUsed: Int,
    onNewGame: () -> Unit,
    onHome: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        title = {
            Text(if (won) "Tebrikler! 🎉" else "Oyun Bitti")
        },
        text = {
            Column {
                Text(
                    if (won) {
                        "Bulmacayı çözdün."
                    } else {
                        "$MAX_MISTAKES hata yaptın. Tekrar dene!"
                    },
                )
                Spacer(Modifier.height(8.dp))
                Text("Zorluk: ${difficulty.label}")
                Text("Süre: ${formatTime(elapsedSeconds)}")
                if (hintsUsed > 0) Text("Kullanılan ipucu: $hintsUsed")
            }
        },
        confirmButton = {
            TextButton(onClick = onNewGame) { Text("Yeni Oyun") }
        },
        dismissButton = {
            TextButton(onClick = onHome) { Text("Ana Menü") }
        },
    )
}

fun formatTime(totalSeconds: Long): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%02d:%02d".format(m, s)
}
