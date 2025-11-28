package com.example.graphpathfinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.graphpathfinder.algorithm.GraphBuilder
import com.example.graphpathfinder.algorithm.ShortestPathFinder
import com.example.graphpathfinder.model.Graph
import com.example.graphpathfinder.model.PathResult
import com.example.graphpathfinder.model.UserGraphInput
import com.example.graphpathfinder.ui.components.GraphCanvas
import com.example.graphpathfinder.ui.components.InputForm

@Composable
fun GraphScreen() {
    val pathFinder = remember { ShortestPathFinder() }
    val graphBuilder = remember { GraphBuilder() }

    var userInput by remember {
        mutableStateOf(UserGraphInput())
    }

    var currentGraph by remember {
        mutableStateOf<Graph?>(null)
    }

    var pathResult by remember {
        mutableStateOf<PathResult?>(null)
    }

    LaunchedEffect(userInput) {
        if (userInput.nodes.isNotEmpty() && userInput.edges.isNotEmpty()) {
            currentGraph = graphBuilder.buildGraphFromInput(userInput)
            pathResult = null // Сбрасываем результат при изменении графа
        }
    }


    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Форма ввода
        InputForm(
            userInput = userInput,
            onUserInputChange = { newInput ->
                userInput = newInput
                pathResult = null
            },
            onFindPath = {
                currentGraph?.let { graph ->
                    pathResult = pathFinder.findShortestPath(
                        graph = graph,
                        startNodeId = userInput.startNode,
                        endNodeId = userInput.endNode
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.4f)
        )

        // Визуализация графа
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.4f)
                .padding(8.dp)
        ) {
            currentGraph?.let { graph ->
                GraphCanvas(
                    graph = graph,
                    pathResult = pathResult,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Отображение результата
            pathResult?.let { result ->
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            "Результат поиска:",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Расстояние: ${result.distance}")
                        Text("Путь: ${result.path.joinToString(" → ")}")
                    }
                }
            }

            // Сообщение об ошибке
            pathResult ?: run {
                if (currentGraph != null && userInput.startNode.isNotEmpty() && userInput.endNode.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                    ) {
                        Text(
                            "Путь не найден",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}