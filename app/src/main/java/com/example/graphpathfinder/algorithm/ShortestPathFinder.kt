package com.example.graphpathfinder.algorithm

import android.util.Log
import com.example.graphpathfinder.model.Graph
import com.example.graphpathfinder.model.PathResult
import java.util.PriorityQueue

class ShortestPathFinder {

    private companion object {
        const val TAG = "ShortestPathFinder"
    }

    fun findShortestPath(
        graph: Graph,
        startNodeId: String,
        endNodeId: String
    ): PathResult? {
        Log.d(TAG, "=== НАЧАЛО ПОИСКА ПУТИ ===")
        Log.d(TAG, "Поиск пути от '$startNodeId' до '$endNodeId'")
        Log.d(TAG, "Доступные узлы: ${graph.nodes.keys}")
        Log.d(TAG, "Рёбра графа:")
        graph.edges.forEach { (node, edges) ->
            Log.d(TAG, "  $node -> ${edges.joinToString { "${it.to}(${it.weight})" }}")
        }

        if (!graph.nodes.containsKey(startNodeId)) {
            Log.e(TAG, "Стартовый узел '$startNodeId' не найден в графе")
            return null
        }
        if (!graph.nodes.containsKey(endNodeId)) {
            Log.e(TAG, "Конечный узел '$endNodeId' не найден в графе")
            return null
        }

        val distances = mutableMapOf<String, Float>()
        val previous = mutableMapOf<String, String?>()
        val visited = mutableSetOf<String>()

        // Инициализация
        graph.nodes.keys.forEach { nodeId ->
            distances[nodeId] = Float.MAX_VALUE
            previous[nodeId] = null
        }
        distances[startNodeId] = 0f

        Log.d(TAG, "Начальные расстояния: $distances")

        val priorityQueue = PriorityQueue<String>(compareBy { distances[it] })
        priorityQueue.add(startNodeId)

        var iteration = 0
        while (priorityQueue.isNotEmpty()) {
            iteration++
            val currentNodeId = priorityQueue.poll()
            Log.d(TAG, "\n--- Итерация $iteration ---")
            Log.d(TAG, "Обрабатываем узел: '$currentNodeId', расстояние: ${distances[currentNodeId]}")

            if (currentNodeId == endNodeId) {
                Log.d(TAG, "✓ Достигнут конечный узел '$endNodeId'")
                break
            }

            if (visited.contains(currentNodeId)) {
                Log.d(TAG, "Узел '$currentNodeId' уже посещен, пропускаем")
                continue
            }
            visited.add(currentNodeId)

            val neighbors = graph.edges[currentNodeId] ?: emptyList()
            Log.d(TAG, "Соседи '$currentNodeId': ${neighbors.map { "${it.to}(${it.weight})" }}")

            for (edge in neighbors) {
                val neighborId = edge.to
                Log.d(TAG, "  Проверяем соседа: '$neighborId' через ребро весом ${edge.weight}")

                if (visited.contains(neighborId)) {
                    Log.d(TAG, "  Сосед '$neighborId' уже посещен, пропускаем")
                    continue
                }

                val currentDistance = distances[currentNodeId]!!
                val newDistance = currentDistance + edge.weight
                val neighborCurrentDistance = distances[neighborId]!!

                Log.d(TAG, "  Текущее расстояние до '$neighborId': $neighborCurrentDistance")
                Log.d(TAG, "  Новое расстояние через '$currentNodeId': $newDistance")

                if (newDistance < neighborCurrentDistance) {
                    distances[neighborId] = newDistance
                    previous[neighborId] = currentNodeId
                    Log.d(TAG, "  ✓ Обновляем расстояние до '$neighborId': $newDistance")
                    Log.d(TAG, "  ✓ Предыдущий узел для '$neighborId': '$currentNodeId'")

                    // Обновляем очередь
                    if (priorityQueue.contains(neighborId)) {
                        priorityQueue.remove(neighborId)
                    }
                    priorityQueue.add(neighborId)
                    Log.d(TAG, "  ✓ Обновлена очередь приоритетов")
                } else {
                    Log.d(TAG, "  ✗ Новое расстояние не лучше, пропускаем")
                }
            }
        }

        Log.d(TAG, "\n=== ЗАВЕРШЕНИЕ АЛГОРИТМА ===")
        Log.d(TAG, "Финальные расстояния: $distances")
        Log.d(TAG, "Предыдущие узлы: $previous")
        Log.d(TAG, "Посещенные узлы: $visited")

        val path = reconstructPath(previous, endNodeId, startNodeId)
        val finalDistance = distances[endNodeId]

        Log.d(TAG, "Восстановленный путь: $path")
        Log.d(TAG, "Расстояние до конечного узла: $finalDistance")

        val isPathValid = path.isNotEmpty() &&
                path.first() == startNodeId &&
                path.last() == endNodeId &&
                finalDistance != null &&
                finalDistance < Float.MAX_VALUE

        Log.d(TAG, "Путь валиден: $isPathValid")

        return if (isPathValid) {
            Log.d(TAG, "✓ ПУТЬ НАЙДЕН: $path, расстояние: $finalDistance")
            PathResult(
                path = path,
                distance = finalDistance,
                visitedNodes = visited
            )
        } else {
            Log.e(TAG, "✗ ПУТЬ НЕ НАЙДЕН")
            Log.e(TAG, "Причина:")
            Log.e(TAG, "  - Путь пустой: ${path.isEmpty()}")
            Log.e(TAG, "  - Начинается с старта: ${path.firstOrNull() == startNodeId}")
            Log.e(TAG, "  - Заканчивается целью: ${path.lastOrNull() == endNodeId}")
            Log.e(TAG, "  - Расстояние конечно: ${finalDistance != null && finalDistance < Float.MAX_VALUE}")
            null
        }
    }

    private fun reconstructPath(
        previous: Map<String, String?>,
        endNodeId: String,
        startNodeId: String
    ): List<String> {
        Log.d(TAG, "Восстановление пути от '$endNodeId' до '$startNodeId'")
        Log.d(TAG, "Предыдущие узлы: $previous")

        val path = mutableListOf<String>()
        var currentNode: String? = endNodeId

        while (currentNode != null) {
            path.add(0, currentNode)
            Log.d(TAG, "  Добавлен узел: '$currentNode', путь: $path")
            currentNode = previous[currentNode]

            // Защита от циклов
            if (path.size > previous.size + 1) {
                Log.e(TAG, "Обнаружен возможный цикл при восстановлении пути")
                break
            }
        }

        Log.d(TAG, "Итоговый восстановленный путь: $path")

        // Проверяем, что путь начинается со стартового узла
        return if (path.isNotEmpty() && path.first() == startNodeId) {
            path
        } else {
            Log.e(TAG, "Восстановленный путь не начинается со стартового узла '$startNodeId'")
            emptyList()
        }
    }
}