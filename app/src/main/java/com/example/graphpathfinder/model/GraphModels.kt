package com.example.graphpathfinder.model

data class GraphNode(
    val id: String,
    val x: Float = 0f,
    val y: Float = 0f
)

data class GraphEdge(
    val from: String,
    val to: String,
    val weight: Float
)

data class Graph(
    val nodes: Map<String, GraphNode>,
    val edges: Map<String, List<GraphEdge>>
)

data class PathResult(
    val path: List<String>,
    val distance: Float,
    val visitedNodes: Set<String>
)

data class UserGraphInput(
    val nodes: List<String> = emptyList(),
    val edges: List<Triple<String, String, Float>> = emptyList(),
    val startNode: String = "",
    val endNode: String = ""
)