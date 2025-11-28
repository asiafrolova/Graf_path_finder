package com.example.graphpathfinder.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.graphpathfinder.model.UserGraphInput

@Composable
fun InputForm(
    userInput: UserGraphInput,
    onUserInputChange: (UserGraphInput) -> Unit,
    onFindPath: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nodesText by remember { mutableStateOf(userInput.nodes.joinToString(",")) }
    var edgesText by remember { mutableStateOf(
        userInput.edges.joinToString(";") { "${it.first}-${it.second}-${it.third}" }
    ) }
    var startNode by remember { mutableStateOf(userInput.startNode) }
    var endNode by remember { mutableStateOf(userInput.endNode) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Ввод графа",
            style = MaterialTheme.typography.headlineSmall
        )


        // Ввод узлов
        Column {
            Text("Узлы (через запятую):")
            BasicTextField(
                value = nodesText,
                onValueChange = {
                    nodesText = it
                    onUserInputChange(
                        userInput.copy(
                            nodes = it.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp)
            )
        }

        // Ввод рёбер
        Column {
            Text("Рёбра (Формат: A-B-вес; C-D-вес):")
            BasicTextField(
                value = edgesText,
                onValueChange = {
                    edgesText = it
                    val edges = it.split(";").map { edgeStr ->
                        edgeStr.split("-").map { it.trim() }
                    }.filter { it.size == 3 }.map { triple ->
                        Triple(triple[0], triple[1], triple[2].toFloatOrNull() ?: 1f)
                    }
                    onUserInputChange(userInput.copy(edges = edges))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp)
            )
        }

        // Начальная и конечная вершины
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Начальная вершина:")
                BasicTextField(
                    value = startNode,
                    onValueChange = {
                        startNode = it
                        onUserInputChange(userInput.copy(startNode = it))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(8.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text("Конечная вершина:")
                BasicTextField(
                    value = endNode,
                    onValueChange = {
                        endNode = it
                        onUserInputChange(userInput.copy(endNode = it))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(8.dp)
                )
            }
        }
        // Кнопки
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Button(
                onClick = onFindPath,
                modifier = Modifier.weight(1f),
                enabled = startNode.isNotEmpty() && endNode.isNotEmpty() &&
                        userInput.nodes.isNotEmpty() && userInput.edges.isNotEmpty()
            ) {
                Text("Найти путь")
            }
        }


    }
}