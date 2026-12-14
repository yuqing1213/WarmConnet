package com.example.warmconnet.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AnnotationCanvas(
    modifier: Modifier = Modifier,
    strokeColor: Color = Color(0xFFFF6B6B),
    strokeWidth: Float = 12f
) {
    val paths = remember { mutableStateListOf<List<Offset>>() }
    val currentPath = remember { mutableStateListOf<Offset>() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1E3833))
            .border(2.dp, strokeColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF122421))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            currentPath.clear()
                            currentPath.add(offset)
                        },
                        onDrag = { change, _ ->
                            currentPath.add(change.position)
                        },
                        onDragEnd = {
                            if (currentPath.isNotEmpty()) {
                                paths.add(currentPath.toList())
                                currentPath.clear()
                            }
                        }
                    )
                }
        ) {
            for (pathPoints in paths) {
                if (pathPoints.size > 1) {
                    val path = Path().apply {
                        moveTo(pathPoints.first().x, pathPoints.first().y)
                        for (i in 1 until pathPoints.size) {
                            lineTo(pathPoints[i].x, pathPoints[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = strokeColor,
                        style = Stroke(width = strokeWidth)
                    )
                }
            }

            if (currentPath.size > 1) {
                val path = Path().apply {
                    moveTo(currentPath.first().x, currentPath.first().y)
                    for (i in 1 until currentPath.size) {
                        lineTo(currentPath[i].x, currentPath[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = strokeColor,
                    style = Stroke(width = strokeWidth)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SeniorButton(
                text = "復原上一筆",
                onClick = {
                    if (paths.isNotEmpty()) {
                        paths.removeAt(paths.size - 1)
                    }
                },
                backgroundColor = Color(0xFF264653),
                minHeight = 52.dp,
                baseFontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )

            SeniorButton(
                text = "清除所有標記",
                onClick = { paths.clear() },
                backgroundColor = Color(0xFF8B0000),
                contentColor = Color.White,
                minHeight = 52.dp,
                baseFontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}