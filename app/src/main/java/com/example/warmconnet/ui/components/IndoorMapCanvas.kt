package com.example.warmconnet.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.warmconnet.data.repository.HospitalGraph
import com.example.warmconnet.data.repository.RouteStep

data class RoomBox(
    val name: String,
    val label: String,
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float
)

val hospitalRooms = listOf(
    RoomBox("醫院入口", "🚪 入口", 50f, 420f, 120f, 90f),
    RoomBox("掛號櫃檯", "📋 掛號", 220f, 200f, 140f, 90f),
    RoomBox("繳費處", "💳 繳費", 220f, 650f, 140f, 90f),
    RoomBox("候診區", "💺 候診", 400f, 200f, 140f, 90f),
    RoomBox("診間", "🩺 診間", 580f, 200f, 140f, 90f),
    RoomBox("領藥處", "💊 領藥", 400f, 650f, 140f, 90f),
    RoomBox("洗手間", "🚻 廁所", 580f, 650f, 140f, 90f),
    RoomBox("電梯", "🛗 電梯", 400f, 820f, 140f, 90f),
    RoomBox("醫院出口", "🚪 出口", 50f, 820f, 120f, 90f)
)

@Composable
fun IndoorMapCanvas(
    currentStep: RouteStep,
    destination: String,
    onMapClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF132220))
            .border(2.dp, Color(0xFFFFD180).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .clickable { onMapClick() }
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(240.dp)) {
            val width = size.width
            val height = size.height

            fun scaleX(x: Float): Float = (x / 800f) * width
            fun scaleY(y: Float): Float = (y / 1000f) * height

            drawRect(
                color = Color(0xFF1E3833),
                size = size
            )

            HospitalGraph.edges.forEach { edge ->
                val fromNode = HospitalGraph.nodes.find { it.id == edge.fromId }
                val toNode = HospitalGraph.nodes.find { it.id == edge.toId }
                if (fromNode != null && toNode != null) {
                    drawLine(
                        color = Color(0xFF326B55).copy(alpha = 0.7f),
                        start = Offset(scaleX(fromNode.x), scaleY(fromNode.y)),
                        end = Offset(scaleX(toNode.x), scaleY(toNode.y)),
                        strokeWidth = 10f
                    )
                }
            }

            hospitalRooms.forEach { room ->
                val isDest = room.name == destination
                val rx = scaleX(room.left)
                val ry = scaleY(room.top)
                val rw = scaleX(room.width)
                val rh = scaleY(room.height)

                drawRect(
                    color = if (isDest) Color(0xFFB76E00) else Color(0xFF263F3A),
                    topLeft = Offset(rx, ry),
                    size = Size(rw, rh)
                )
                drawRect(
                    color = if (isDest) Color(0xFFFFD180) else Color(0xFF326B55),
                    topLeft = Offset(rx, ry),
                    size = Size(rw, rh),
                    style = Stroke(width = if (isDest) 4f else 2f)
                )
            }

            val currentNode = currentStep.node
            HospitalGraph.nodes.forEach { node ->
                val isCurrent = currentNode?.id == node.id
                val isDestNode = node.name == destination

                val circleColor = when {
                    isCurrent -> Color(0xFF42A5F5)
                    isDestNode -> Color(0xFFFF6B6B)
                    else -> Color(0xFFFFD180)
                }
                val radius = if (isCurrent || isDestNode) 14f else 7f

                drawCircle(
                    color = circleColor,
                    radius = radius,
                    center = Offset(scaleX(node.x), scaleY(node.y))
                )
                drawCircle(
                    color = Color.White,
                    radius = radius,
                    center = Offset(scaleX(node.x), scaleY(node.y)),
                    style = Stroke(width = 2f)
                )
            }
        }
    }
}