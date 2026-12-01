package ch.rmy.android.http_shortcuts.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val CHECKER_LIGHT = Color(0xFFE0E0E0)
private val CHECKER_DARK = Color(0xFFBDBDBD)

@Composable
fun TransparencyCheckerboard(
    modifier: Modifier = Modifier,
    cellSize: Dp = 6.dp,
) {
    Canvas(modifier = modifier) {
        val cell = cellSize.toPx()
        if (cell <= 0f) return@Canvas

        val cols = (size.width / cell).toInt() + 1
        val rows = (size.height / cell).toInt() + 1

        for (row in 0 until rows) {
            for (col in 0 until cols) {
                drawRect(
                    color = if ((row + col) % 2 == 0) CHECKER_LIGHT else CHECKER_DARK,
                    topLeft = Offset(col * cell, row * cell),
                    size = Size(cell, cell),
                )
            }
        }
    }
}
