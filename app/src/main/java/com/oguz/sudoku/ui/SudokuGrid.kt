package com.oguz.sudoku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import com.oguz.sudoku.engine.SudokuEngine
import com.oguz.sudoku.ui.theme.SudokuTheme

@Composable
fun SudokuGrid(
    cells: List<CellState>,
    selectedIndex: Int?,
    errorCells: Set<Int>,
    enabled: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SudokuTheme.colors
    val selectedValue = selectedIndex?.let { cells[it].value }?.takeIf { it != 0 }
    val selRow = selectedIndex?.let { SudokuEngine.rowOf(it) }
    val selCol = selectedIndex?.let { SudokuEngine.colOf(it) }
    val selBox = selectedIndex?.let { SudokuEngine.boxOf(it) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .drawBehind {
                val cell = size.width / 9f
                val thin = 1.dp.toPx()
                val bold = 2.5.dp.toPx()
                for (i in 0..9) {
                    val stroke = if (i % 3 == 0) bold else thin
                    val color = if (i % 3 == 0) colors.gridLineBold else colors.gridLine
                    // vertical
                    drawLine(
                        color = color,
                        start = Offset(i * cell, 0f),
                        end = Offset(i * cell, size.height),
                        strokeWidth = stroke,
                    )
                    // horizontal
                    drawLine(
                        color = color,
                        start = Offset(0f, i * cell),
                        end = Offset(size.width, i * cell),
                        strokeWidth = stroke,
                    )
                }
            },
    ) {
        Column(Modifier.fillMaxSize()) {
            for (row in 0 until 9) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    for (col in 0 until 9) {
                        val index = row * 9 + col
                        val state = cells[index]
                        val isSelected = index == selectedIndex
                        val isPeer = !isSelected && selectedIndex != null &&
                            (row == selRow || col == selCol || SudokuEngine.boxOf(index) == selBox)
                        val isSameValue = !isSelected && selectedValue != null &&
                            state.value == selectedValue
                        val isError = index in errorCells

                        val bg = when {
                            isError && isSelected -> colors.errorCell
                            isSelected -> colors.selectedCell
                            isError -> colors.errorCell
                            isSameValue -> colors.sameValueCell
                            isPeer -> colors.peerCell
                            else -> Color.Transparent
                        }

                        SudokuCell(
                            state = state,
                            background = bg,
                            isError = isError,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clickable(
                                    enabled = enabled,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) { onCellClick(index) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SudokuCell(
    state: CellState,
    background: Color,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = SudokuTheme.colors
    Box(
        modifier = modifier.background(background),
        contentAlignment = Alignment.Center,
    ) {
        when {
            state.value != 0 -> {
                Text(
                    text = state.value.toString(),
                    fontSize = 24.sp,
                    fontWeight = if (state.isGiven) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                        isError -> colors.errorText
                        state.isGiven -> colors.givenText
                        else -> colors.enteredText
                    },
                )
            }
            state.notes.isNotEmpty() -> {
                NotesGrid(state.notes)
            }
        }
    }
}

@Composable
private fun NotesGrid(notes: Set<Int>) {
    val colors = SudokuTheme.colors
    Column(
        Modifier.fillMaxSize().padding(1.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        for (r in 0 until 3) {
            Row(
                Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                for (c in 0 until 3) {
                    val n = r * 3 + c + 1
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (n in notes) n.toString() else "",
                            fontSize = 9.sp,
                            color = colors.gridLineBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.wrapContentSize(),
                        )
                    }
                }
            }
        }
    }
}
