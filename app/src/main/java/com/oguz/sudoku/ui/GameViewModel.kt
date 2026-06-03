package com.oguz.sudoku.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.oguz.sudoku.data.DifficultyStats
import com.oguz.sudoku.data.ScoreRepository
import com.oguz.sudoku.engine.Difficulty
import com.oguz.sudoku.engine.SudokuEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val MAX_MISTAKES = 3

enum class Screen { HOME, GAME }

enum class GameStatus { PLAYING, WON, LOST }

data class CellState(
    val value: Int = 0,
    val isGiven: Boolean = false,
    val notes: Set<Int> = emptySet(),
)

data class GameUiState(
    val screen: Screen = Screen.HOME,
    val isGenerating: Boolean = false,
    val cells: List<CellState> = List(SudokuEngine.CELLS) { CellState() },
    val difficulty: Difficulty = Difficulty.EASY,
    val selectedIndex: Int? = null,
    val notesMode: Boolean = false,
    val mistakes: Int = 0,
    val hintsUsed: Int = 0,
    val elapsedSeconds: Long = 0,
    val isPaused: Boolean = false,
    val status: GameStatus = GameStatus.PLAYING,
    val canUndo: Boolean = false,
) {
    /** Indices whose value is wrong (differs from the solution). */
    fun errorCells(solution: IntArray): Set<Int> =
        cells.indices.filter { cells[it].value != 0 && cells[it].value != solution[it] }.toSet()

    /** Remaining count for each digit 1..9 (9 minus how many are correctly placed). */
    fun remainingDigits(solution: IntArray): Map<Int, Int> {
        val placed = IntArray(10)
        for (i in cells.indices) {
            val v = cells[i].value
            if (v != 0 && v == solution[i]) placed[v]++
        }
        return (1..9).associateWith { 9 - placed[it] }
    }
}

private data class Snapshot(
    val cells: List<CellState>,
    val mistakes: Int,
    val hintsUsed: Int,
)

class GameViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = ScoreRepository(app)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val stats: StateFlow<Map<Difficulty, DifficultyStats>> =
        repository.stats.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            Difficulty.entries.associateWith { DifficultyStats() },
        )

    private var solution: IntArray = IntArray(SudokuEngine.CELLS)
    private val history = ArrayDeque<Snapshot>()
    private var timerActive = false

    // --- Game lifecycle -----------------------------------------------------

    fun newGame(difficulty: Difficulty) {
        _uiState.value = _uiState.value.copy(isGenerating = true, screen = Screen.GAME)
        viewModelScope.launch {
            val puzzle = withContext(Dispatchers.Default) {
                SudokuEngine.generate(difficulty)
            }
            solution = puzzle.solution
            history.clear()
            _uiState.value = GameUiState(
                screen = Screen.GAME,
                isGenerating = false,
                cells = puzzle.given.map { v ->
                    CellState(value = v, isGiven = v != 0)
                },
                difficulty = difficulty,
                status = GameStatus.PLAYING,
            )
            startTimer()
        }
    }

    fun backToHome() {
        timerActive = false
        _uiState.value = _uiState.value.copy(screen = Screen.HOME)
    }

    private fun startTimer() {
        if (timerActive) return
        timerActive = true
        viewModelScope.launch {
            while (isActive && timerActive) {
                delay(1_000)
                val s = _uiState.value
                if (s.status == GameStatus.PLAYING && !s.isPaused && !s.isGenerating) {
                    _uiState.value = s.copy(elapsedSeconds = s.elapsedSeconds + 1)
                }
            }
        }
    }

    fun togglePause() {
        val s = _uiState.value
        if (s.status != GameStatus.PLAYING) return
        _uiState.value = s.copy(isPaused = !s.isPaused, selectedIndex = null)
    }

    // --- Input --------------------------------------------------------------

    fun selectCell(index: Int) {
        val s = _uiState.value
        if (s.status != GameStatus.PLAYING || s.isPaused) return
        _uiState.value = s.copy(selectedIndex = if (s.selectedIndex == index) null else index)
    }

    fun toggleNotesMode() {
        val s = _uiState.value
        _uiState.value = s.copy(notesMode = !s.notesMode)
    }

    fun enterDigit(digit: Int) {
        val s = _uiState.value
        val index = s.selectedIndex ?: return
        if (s.status != GameStatus.PLAYING || s.isPaused) return
        val cell = s.cells[index]
        if (cell.isGiven) return

        pushHistory()

        if (s.notesMode) {
            // Notes only make sense on an empty cell.
            if (cell.value != 0) {
                history.removeLastOrNull()
                return
            }
            val notes = cell.notes.toMutableSet()
            if (!notes.add(digit)) notes.remove(digit)
            updateCell(index, cell.copy(notes = notes))
            return
        }

        // Tapping the same digit again clears the cell.
        if (cell.value == digit) {
            updateCell(index, cell.copy(value = 0))
            return
        }

        val newCells = s.cells.toMutableList()
        newCells[index] = cell.copy(value = digit, notes = emptySet())
        // Clear this digit from notes of peer cells.
        clearPeerNotes(newCells, index, digit)

        var mistakes = s.mistakes
        if (digit != solution[index]) {
            mistakes++
        }

        var status = s.status
        if (mistakes >= MAX_MISTAKES) {
            status = GameStatus.LOST
            timerActive = false
        } else if (isBoardComplete(newCells)) {
            status = GameStatus.WON
            timerActive = false
        }

        _uiState.value = s.copy(
            cells = newCells,
            mistakes = mistakes,
            status = status,
            canUndo = history.isNotEmpty(),
        )

        if (status == GameStatus.WON) {
            viewModelScope.launch { repository.recordWin(s.difficulty, _uiState.value.elapsedSeconds) }
        }
    }

    fun eraseCell() {
        val s = _uiState.value
        val index = s.selectedIndex ?: return
        if (s.status != GameStatus.PLAYING || s.isPaused) return
        val cell = s.cells[index]
        if (cell.isGiven || (cell.value == 0 && cell.notes.isEmpty())) return
        pushHistory()
        updateCell(index, cell.copy(value = 0, notes = emptySet()))
    }

    fun useHint() {
        val s = _uiState.value
        if (s.status != GameStatus.PLAYING || s.isPaused) return
        // Reveal the selected empty cell, or the first wrong/empty cell.
        val index = s.selectedIndex?.takeIf { !s.cells[it].isGiven && s.cells[it].value != solution[it] }
            ?: s.cells.indices.firstOrNull { !s.cells[it].isGiven && s.cells[it].value != solution[it] }
            ?: return

        pushHistory()
        val newCells = s.cells.toMutableList()
        newCells[index] = CellState(value = solution[index], isGiven = false, notes = emptySet())
        clearPeerNotes(newCells, index, solution[index])

        val status = if (isBoardComplete(newCells)) GameStatus.WON else s.status
        if (status == GameStatus.WON) timerActive = false

        _uiState.value = s.copy(
            cells = newCells,
            hintsUsed = s.hintsUsed + 1,
            selectedIndex = index,
            status = status,
            canUndo = history.isNotEmpty(),
        )

        if (status == GameStatus.WON) {
            viewModelScope.launch { repository.recordWin(s.difficulty, _uiState.value.elapsedSeconds) }
        }
    }

    fun undo() {
        val previous = history.removeLastOrNull() ?: return
        val s = _uiState.value
        _uiState.value = s.copy(
            cells = previous.cells,
            mistakes = previous.mistakes,
            hintsUsed = previous.hintsUsed,
            status = GameStatus.PLAYING,
            canUndo = history.isNotEmpty(),
        )
        // A LOST game stops the timer; undoing the fatal move resumes it.
        if (!timerActive) startTimer()
    }

    // --- Helpers ------------------------------------------------------------

    private fun pushHistory() {
        val s = _uiState.value
        history.addLast(Snapshot(s.cells, s.mistakes, s.hintsUsed))
        if (history.size > 100) history.removeFirst()
    }

    private fun updateCell(index: Int, newCell: CellState) {
        val s = _uiState.value
        val newCells = s.cells.toMutableList()
        newCells[index] = newCell
        _uiState.value = s.copy(cells = newCells, canUndo = history.isNotEmpty())
    }

    private fun clearPeerNotes(cells: MutableList<CellState>, index: Int, digit: Int) {
        val row = SudokuEngine.rowOf(index)
        val col = SudokuEngine.colOf(index)
        val box = SudokuEngine.boxOf(index)
        for (i in cells.indices) {
            if (i == index) continue
            val sameUnit = SudokuEngine.rowOf(i) == row ||
                SudokuEngine.colOf(i) == col ||
                SudokuEngine.boxOf(i) == box
            if (sameUnit && digit in cells[i].notes) {
                cells[i] = cells[i].copy(notes = cells[i].notes - digit)
            }
        }
    }

    private fun isBoardComplete(cells: List<CellState>): Boolean {
        for (i in cells.indices) {
            if (cells[i].value != solution[i]) return false
        }
        return true
    }

    fun currentSolution(): IntArray = solution
}
