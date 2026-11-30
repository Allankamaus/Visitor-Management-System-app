package com.executive.vms.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun QrCodeCanvas(
    modifier: Modifier = Modifier,
    size: Dp = 180.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .background(Color.White)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val gridCount = 21
            val cellSize = this.size.width / gridCount

            // Helper to draw QR finder pattern (3 large corners)
            fun drawFinderPattern(row: Int, col: Int) {
                val startX = col * cellSize
                val startY = row * cellSize

                // Outer 7x7 square
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(startX, startY),
                    size = Size(cellSize * 7, cellSize * 7)
                )
                // Inner 5x5 white square
                drawRect(
                    color = Color.White,
                    topLeft = Offset(startX + cellSize, startY + cellSize),
                    size = Size(cellSize * 5, cellSize * 5)
                )
                // Center 3x3 black square
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(startX + cellSize * 2, startY + cellSize * 2),
                    size = Size(cellSize * 3, cellSize * 3)
                )
            }

            // Top-left finder
            drawFinderPattern(0, 0)
            // Top-right finder
            drawFinderPattern(0, gridCount - 7)
            // Bottom-left finder
            drawFinderPattern(gridCount - 7, 0)

            // Pattern modules (simulated QR code data cells)
            val matrix = Array(gridCount) { BooleanArray(gridCount) }
            val randomPattern = listOf(
                Pair(8, 2), Pair(8, 4), Pair(8, 6), Pair(8, 10), Pair(8, 12), Pair(8, 14), Pair(8, 18),
                Pair(10, 8), Pair(10, 10), Pair(10, 12), Pair(10, 15), Pair(10, 17),
                Pair(12, 8), Pair(12, 11), Pair(12, 13), Pair(12, 16), Pair(12, 19),
                Pair(14, 8), Pair(14, 10), Pair(14, 12), Pair(14, 14), Pair(14, 18), Pair(14, 20),
                Pair(16, 9), Pair(16, 11), Pair(16, 13), Pair(16, 15), Pair(16, 17), Pair(16, 19),
                Pair(18, 8), Pair(18, 10), Pair(18, 13), Pair(18, 15), Pair(18, 17), Pair(18, 19),
                Pair(20, 8), Pair(20, 11), Pair(20, 14), Pair(20, 16), Pair(20, 18), Pair(20, 20),
                // Right side data
                Pair(2, 9), Pair(3, 11), Pair(4, 9), Pair(5, 12), Pair(6, 10),
                Pair(1, 14), Pair(3, 15), Pair(5, 17), Pair(2, 19), Pair(4, 20)
            )

            randomPattern.forEach { (r, c) ->
                if (r in 0 until gridCount && c in 0 until gridCount) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(c * cellSize, r * cellSize),
                        size = Size(cellSize, cellSize)
                    )
                }
            }
        }
    }
}
