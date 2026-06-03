package com.oguz.sudoku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Sudoku-specific colors that don't map onto the standard Material roles. */
data class SudokuColors(
    val gridLine: Color,
    val gridLineBold: Color,
    val givenText: Color,
    val enteredText: Color,
    val selectedCell: Color,
    val peerCell: Color,
    val sameValueCell: Color,
    val errorCell: Color,
    val errorText: Color,
)

val LocalSudokuColors = staticCompositionLocalOf {
    SudokuColors(
        gridLine = LightGridLine,
        gridLineBold = LightGridLineBold,
        givenText = LightGivenText,
        enteredText = LightEnteredText,
        selectedCell = LightSelectedCell,
        peerCell = LightPeerCell,
        sameValueCell = LightSameValueCell,
        errorCell = LightErrorCell,
        errorText = LightErrorText,
    )
}

private val LightScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
)

private val DarkScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
)

private val LightSudoku = SudokuColors(
    gridLine = LightGridLine,
    gridLineBold = LightGridLineBold,
    givenText = LightGivenText,
    enteredText = LightEnteredText,
    selectedCell = LightSelectedCell,
    peerCell = LightPeerCell,
    sameValueCell = LightSameValueCell,
    errorCell = LightErrorCell,
    errorText = LightErrorText,
)

private val DarkSudoku = SudokuColors(
    gridLine = DarkGridLine,
    gridLineBold = DarkGridLineBold,
    givenText = DarkGivenText,
    enteredText = DarkEnteredText,
    selectedCell = DarkSelectedCell,
    peerCell = DarkPeerCell,
    sameValueCell = DarkSameValueCell,
    errorCell = DarkErrorCell,
    errorText = DarkErrorText,
)

object SudokuTheme {
    val colors: SudokuColors
        @Composable get() = LocalSudokuColors.current
}

@Composable
fun SudokuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkScheme else LightScheme
    val sudokuColors = if (darkTheme) DarkSudoku else LightSudoku

    CompositionLocalProvider(LocalSudokuColors provides sudokuColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(),
            content = content,
        )
    }
}
