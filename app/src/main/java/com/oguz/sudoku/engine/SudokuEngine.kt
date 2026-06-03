package com.oguz.sudoku.engine

import kotlin.random.Random

/** Difficulty levels with the target number of given clues. */
enum class Difficulty(val label: String, val clues: Int) {
    EASY("Kolay", 45),
    MEDIUM("Orta", 36),
    HARD("Zor", 30),
    EXPERT("Uzman", 25);
}

/** A generated puzzle: the starting grid plus its unique solution. */
data class Puzzle(
    val given: IntArray,      // 81 cells, 0 = empty
    val solution: IntArray,   // 81 cells, fully solved
    val difficulty: Difficulty,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Puzzle) return false
        return given.contentEquals(other.given) &&
            solution.contentEquals(other.solution) &&
            difficulty == other.difficulty
    }

    override fun hashCode(): Int {
        var result = given.contentHashCode()
        result = 31 * result + solution.contentHashCode()
        result = 31 * result + difficulty.hashCode()
        return result
    }
}

/**
 * Core Sudoku logic: solving, uniqueness checking and puzzle generation.
 * The board is a flat IntArray of 81 entries, row-major, 0 meaning empty.
 */
object SudokuEngine {

    const val SIZE = 9
    const val CELLS = 81

    fun rowOf(index: Int) = index / SIZE
    fun colOf(index: Int) = index % SIZE
    fun boxOf(index: Int) = (rowOf(index) / 3) * 3 + colOf(index) / 3

    /** True if [value] can be placed at [index] without breaking row/col/box rules. */
    fun isSafe(board: IntArray, index: Int, value: Int): Boolean {
        val row = rowOf(index)
        val col = colOf(index)
        val boxRow = (row / 3) * 3
        val boxCol = (col / 3) * 3
        for (i in 0 until SIZE) {
            if (board[row * SIZE + i] == value) return false
            if (board[i * SIZE + col] == value) return false
        }
        for (r in boxRow until boxRow + 3) {
            for (c in boxCol until boxCol + 3) {
                if (board[r * SIZE + c] == value) return false
            }
        }
        return true
    }

    /** Indices that conflict with the value currently placed at [index]. Empty if none. */
    fun conflictsFor(board: IntArray, index: Int): List<Int> {
        val value = board[index]
        if (value == 0) return emptyList()
        val result = mutableListOf<Int>()
        val row = rowOf(index)
        val col = colOf(index)
        val boxRow = (row / 3) * 3
        val boxCol = (col / 3) * 3
        for (i in 0 until SIZE) {
            val rIdx = row * SIZE + i
            if (rIdx != index && board[rIdx] == value) result += rIdx
            val cIdx = i * SIZE + col
            if (cIdx != index && board[cIdx] == value) result += cIdx
        }
        for (r in boxRow until boxRow + 3) {
            for (c in boxCol until boxCol + 3) {
                val bIdx = r * SIZE + c
                if (bIdx != index && board[bIdx] == value) result += bIdx
            }
        }
        return result.distinct()
    }

    /** True if every cell is filled and no rule is broken. */
    fun isSolved(board: IntArray): Boolean {
        for (i in 0 until CELLS) {
            if (board[i] == 0) return false
            if (conflictsFor(board, i).isNotEmpty()) return false
        }
        return true
    }

    /** Solves [board] in place using backtracking. Returns true if a solution was found. */
    fun solve(board: IntArray, random: Random? = null): Boolean {
        val index = board.indexOfFirst { it == 0 }
        if (index == -1) return true
        val candidates = (1..9).toMutableList()
        if (random != null) candidates.shuffle(random)
        for (value in candidates) {
            if (isSafe(board, index, value)) {
                board[index] = value
                if (solve(board, random)) return true
                board[index] = 0
            }
        }
        return false
    }

    /** Counts solutions, stopping early once [limit] is reached. */
    private fun countSolutions(board: IntArray, limit: Int = 2): Int {
        val index = board.indexOfFirst { it == 0 }
        if (index == -1) return 1
        var count = 0
        for (value in 1..9) {
            if (isSafe(board, index, value)) {
                board[index] = value
                count += countSolutions(board, limit)
                board[index] = 0
                if (count >= limit) return count
            }
        }
        return count
    }

    fun hasUniqueSolution(board: IntArray): Boolean =
        countSolutions(board.copyOf(), limit = 2) == 1

    /** Generates a full valid grid. */
    private fun generateSolved(random: Random): IntArray {
        val board = IntArray(CELLS)
        solve(board, random)
        return board
    }

    /**
     * Generates a puzzle of the requested [difficulty]. Cells are removed from a full
     * solution while keeping the solution unique; removal is symmetric for a clean look.
     */
    fun generate(difficulty: Difficulty, random: Random = Random.Default): Puzzle {
        val solution = generateSolved(random)
        val puzzle = solution.copyOf()

        val order = (0 until CELLS).toMutableList()
        order.shuffle(random)

        var filled = CELLS
        val target = difficulty.clues
        for (index in order) {
            if (filled <= target) break
            val mirror = CELLS - 1 - index
            if (puzzle[index] == 0) continue

            val backupA = puzzle[index]
            val backupB = puzzle[mirror]
            puzzle[index] = 0
            puzzle[mirror] = 0
            val removed = if (index == mirror) 1 else 2

            if (hasUniqueSolution(puzzle)) {
                filled -= removed
            } else {
                puzzle[index] = backupA
                puzzle[mirror] = backupB
            }
        }

        return Puzzle(given = puzzle, solution = solution, difficulty = difficulty)
    }
}
