package com.oguz.sudoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oguz.sudoku.ui.GameScreen
import com.oguz.sudoku.ui.GameViewModel
import com.oguz.sudoku.ui.HomeScreen
import com.oguz.sudoku.ui.Screen
import com.oguz.sudoku.ui.theme.SudokuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SudokuTheme {
                Surface(modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars)) {
                    SudokuApp()
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun SudokuApp() {
    val vm: GameViewModel = viewModel()
    val state by vm.uiState.collectAsState()
    val stats by vm.stats.collectAsState()

    BackHandler(enabled = state.screen == Screen.GAME) {
        vm.backToHome()
    }

    when (state.screen) {
        Screen.HOME -> HomeScreen(
            stats = stats,
            onSelectDifficulty = vm::newGame,
        )
        Screen.GAME -> GameScreen(
            state = state,
            solution = vm.currentSolution(),
            onBack = vm::backToHome,
            onCellClick = vm::selectCell,
            onDigit = vm::enterDigit,
            onUndo = vm::undo,
            onErase = vm::eraseCell,
            onToggleNotes = vm::toggleNotesMode,
            onHint = vm::useHint,
            onTogglePause = vm::togglePause,
            onNewGame = vm::newGame,
        )
    }
}
