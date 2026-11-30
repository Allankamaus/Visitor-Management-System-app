package com.executive.vms.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.executive.vms.theme.SecondaryText

@Composable
fun InteractiveSignatureBox(
    modifier: Modifier = Modifier,
    onClear: () -> Unit = {}
) {
    val paths = remember { mutableStateListOf<Path>() }
    var currentPath by remember { mutableStateOf<Path?>(null) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Label + Clear Signature Action Text
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Signature",
                    fontSize = 13.sp,
                    color = SecondaryText
                )
                Text(
                    text = " *",
                    fontSize = 13.sp,
                    color = Color.Red,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.clickable {
                    paths.clear()
                    onClear()
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Clear",
                    tint = SecondaryText,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Clear signature",
                    fontSize = 12.sp,
                    color = SecondaryText
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Drawing Canvas Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFEFF6FF))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val path = Path().apply { moveTo(offset.x, offset.y) }
                                currentPath = path
                                paths.add(path)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                currentPath?.let { path ->
                                    val lastPoint = change.position
                                    path.lineTo(lastPoint.x, lastPoint.y)
                                }
                            },
                            onDragEnd = {
                                currentPath = null
                            }
                        )
                    }
            ) {
                // Draw initial sample signature path if empty
                if (paths.isEmpty()) {
                    val defaultPath = Path().apply {
                        moveTo(size.width * 0.40f, size.height * 0.65f)
                        cubicTo(
                            size.width * 0.45f, size.height * 0.3f,
                            size.width * 0.50f, size.height * 0.9f,
                            size.width * 0.55f, size.height * 0.4f
                        )
                        cubicTo(
                            size.width * 0.60f, size.height * 0.7f,
                            size.width * 0.65f, size.height * 0.5f,
                            size.width * 0.70f, size.height * 0.6f
                        )
                    }
                    drawPath(
                        path = defaultPath,
                        color = Color(0xFF0F172A),
                        style = Stroke(width = 4f)
                    )
                } else {
                    paths.forEach { path ->
                        drawPath(
                            path = path,
                            color = Color(0xFF0F172A),
                            style = Stroke(width = 4f)
                        )
                    }
                }
            }

            // Bottom Right Helper Caption
            Text(
                text = "Tap & draw to sign",
                fontSize = 11.sp,
                color = Color(0xFF94A3B8),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
            )
        }
    }
}
