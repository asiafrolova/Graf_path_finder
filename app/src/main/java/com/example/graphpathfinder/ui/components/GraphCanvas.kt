package com.example.graphpathfinder.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.graphpathfinder.model.Graph
import com.example.graphpathfinder.model.PathResult

@Composable
fun GraphCanvas(
    graph: Graph,
    pathResult: PathResult?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            // Рисуем рёбра
            graph.edges.forEach { (fromNodeId, edges) ->
                edges.forEach { edge ->
                    val fromNode = graph.nodes[edge.from]!!
                    val toNode = graph.nodes[edge.to]!!

                    val start = Offset(fromNode.x, fromNode.y)
                    val end = Offset(toNode.x, toNode.y)

                    val isInPath = pathResult?.path?.let { path ->
                        val fromIndex = path.indexOf(edge.from)
                        val toIndex = path.indexOf(edge.to)
                        fromIndex != -1 && toIndex != -1 && kotlin.math.abs(fromIndex - toIndex) == 1
                    } ?: false

                    val edgeColor = if (isInPath) Color.Green else Color.Gray

                    drawLine(
                        color = edgeColor,
                        start = start,
                        end = end,
                        strokeWidth = if (isInPath) 4f else 2f
                    )

                    // Вес ребра
                    val textPosition = Offset(
                        (start.x + end.x) / 2,
                        (start.y + end.y) / 2 - 20f
                    )

                    drawContext.canvas.nativeCanvas.apply {
                        drawText(
                            "%.1f".format(edge.weight),
                            textPosition.x,
                            textPosition.y,
                            android.graphics.Paint().apply {
                                color = android.graphics.Color.BLACK
                                textSize = 24f
                            }
                        )
                    }
                }
            }

            // Рисуем узлы
            graph.nodes.forEach { (nodeId, node) ->
                val isInPath = pathResult?.path?.contains(nodeId) ?: false
                val isVisited = pathResult?.visitedNodes?.contains(nodeId) ?: false

                val nodeColor = when {
                    isInPath -> Color.Green
                    isVisited -> Color.Blue
                    else -> Color.Red
                }

                drawCircle(
                    color = nodeColor,
                    radius = 25f,
                    center = Offset(node.x, node.y)
                )

                drawCircle(
                    color = Color.Black,
                    radius = 25f,
                    center = Offset(node.x, node.y),
                    style = Stroke(width = 2f)
                )

                // ID узла
                drawContext.canvas.nativeCanvas.apply {
                    drawText(
                        nodeId,
                        node.x - 10f,
                        node.y + 5f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.WHITE
                            textSize = 16f
                        }
                    )
                }
            }
        }
    }
}