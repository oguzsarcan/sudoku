package com.oguz.sudoku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oguz.sudoku.ui.theme.SudokuTheme
import androidx.compose.material.icons.outlined.Delete

private const val MAX_HINTS = 3

@Composable
fun ActionBar(
    notesMode: Boolean,
    canUndo: Boolean,
    hintsUsed: Int,
    enabled: Boolean,
    onUndo: () -> Unit,
    onErase: () -> Unit,
    onToggleNotes: () -> Unit,
    onHint: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        ActionButton(
            icon = Icons.AutoMirrored.Filled.Undo,
            label = "Geri Al",
            enabled = enabled && canUndo,
            onClick = onUndo,
        )
        ActionButton(
            icon = Icons.Outlined.Delete,
            label = "Sil",
            enabled = enabled,
            onClick = onErase,
        )
        ActionButton(
            icon = Icons.Filled.Edit,
            label = if (notesMode) "Notlar: Açık" else "Notlar",
            enabled = enabled,
            highlighted = notesMode,
            onClick = onToggleNotes,
        )
        val hintsLeft = (MAX_HINTS - hintsUsed).coerceAtLeast(0)
        ActionButton(
            icon = Icons.Filled.Lightbulb,
            label = "İpucu",
            enabled = enabled && hintsLeft > 0,
            badge = if (hintsLeft > 0) hintsLeft.toString() else null,
            onClick = onHint,
        )
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    highlighted: Boolean = false,
    badge: String? = null,
) {
    val tint = when {
        !enabled -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
        highlighted -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onBackground
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(enabled = enabled, onClick = onClick)
            .padding(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(
                    color = if (highlighted) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    } else {
                        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f)
                    },
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (badge != null) {
                BadgedBox(badge = { Badge { Text(badge) } }) {
                    Icon(icon, contentDescription = label, tint = tint)
                }
            } else {
                Icon(icon, contentDescription = label, tint = tint)
            }
        }
        Text(
            text = label,
            fontSize = 11.sp,
            color = tint,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
fun NumberPad(
    remaining: Map<Int, Int>,
    enabled: Boolean,
    onDigit: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (digit in 1..9) {
            val left = remaining[digit] ?: 0
            val done = left <= 0
            val keyEnabled = enabled && !done
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(0.78f)
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(10.dp),
                    )
                    .clickable(enabled = keyEnabled) { onDigit(digit) }
                    .alpha(if (keyEnabled) 1f else 0.35f),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = digit.toString(),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = if (done) "✓" else left.toString(),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    )
                }
            }
        }
    }
}
