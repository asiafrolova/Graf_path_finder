package com.example.graphpathfinder.algorithm

import android.util.Log
import com.example.graphpathfinder.model.Graph
import com.example.graphpathfinder.model.GraphEdge
import com.example.graphpathfinder.model.GraphNode
import com.example.graphpathfinder.model.UserGraphInput
import kotlin.random.Random

class GraphBuilder {

    private companion object {
        const val TAG = "GraphBuilder"
    }

    fun buildGraphFromInput(input: UserGraphInput): Graph {
        Log.d(TAG, "Строим граф из входных данных: $input")

        // Создаем узлы
        val nodes = input.nodes.associate { nodeId ->
            nodeId to GraphNode(
                id = nodeId,
                x = Random.nextFloat() * 600 + 100,
                y = Random.nextFloat() * 400 + 100
            )
        }

        Log.d(TAG, "Создано узлов: ${nodes.size}")

        // Создаем рёбра - исправленная логика
        val edges = mutableMapOf<String, MutableList<GraphEdge>>()

        // Инициализируем пустые списки для всех узлов
        nodes.keys.forEach { nodeId ->
            edges[nodeId] = mutableListOf()
        }

        input.edges.forEach { (from, to, weight) ->
            Log.d(TAG, "Обрабатываем ребро: $from -> $to ($weight)")

            // Проверяем существование узлов
            if (!nodes.containsKey(from)) {
                Log.w(TAG, "Узел $from не существует, пропускаем ребро")
                return@forEach
            }
            if (!nodes.containsKey(to)) {
                Log.w(TAG, "Узел $to не существует, пропускаем ребро")
                return@forEach
            }

            // Прямое направление
            edges[from]?.add(GraphEdge(from, to, weight))
            Log.d(TAG, "Добавлено ребро: $from -> $to")

            // Обратное направление (для неориентированного графа)
            edges[to]?.add(GraphEdge(to, from, weight))
            Log.d(TAG, "Добавлено обратное ребро: $to -> $from")
        }

        val graph = Graph(nodes, edges)
        Log.d(TAG, "Построен граф: ${graph.nodes.size} узлов, ${graph.edges.values.sumOf { it.size }} рёбер")

        return graph
    }

}
