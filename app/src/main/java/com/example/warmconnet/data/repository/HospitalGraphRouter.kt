package com.example.warmconnet.data.repository

import kotlin.math.abs

data class HospitalNode(
    val id: String,
    val name: String,
    val x: Float,
    val y: Float
)

data class Edge(
    val fromId: String,
    val toId: String,
    val weight: Float
)

object HospitalGraph {
    val nodes = listOf(
        HospitalNode("entrance", "醫院大門", 100f, 500f),
        HospitalNode("info_desk", "服務台", 220f, 500f),
        HospitalNode("inter_a", "走廊交叉點A", 340f, 500f),
        HospitalNode("registration", "掛號櫃檯", 340f, 300f),
        HospitalNode("payment", "繳費處", 340f, 700f),
        HospitalNode("inter_b", "走廊交叉點B", 540f, 500f),
        HospitalNode("waiting", "候診區", 540f, 300f),
        HospitalNode("consultation1", "第一診間", 720f, 240f),
        HospitalNode("consultation2", "第二診間", 720f, 360f),
        HospitalNode("pharmacy", "領藥處", 540f, 700f),
        HospitalNode("restroom", "洗手間", 720f, 700f),
        HospitalNode("elevator", "電梯", 540f, 900f)
    )

    val edges = listOf(
        Edge("entrance", "info_desk", 15f),
        Edge("info_desk", "entrance", 15f),
        Edge("info_desk", "inter_a", 15f),
        Edge("inter_a", "info_desk", 15f),
        Edge("inter_a", "registration", 15f),
        Edge("registration", "inter_a", 15f),
        Edge("inter_a", "payment", 15f),
        Edge("payment", "inter_a", 15f),
        Edge("inter_a", "inter_b", 20f),
        Edge("inter_b", "inter_a", 20f),
        Edge("inter_b", "waiting", 15f),
        Edge("waiting", "inter_b", 15f),
        Edge("waiting", "consultation1", 15f),
        Edge("consultation1", "waiting", 15f),
        Edge("waiting", "consultation2", 15f),
        Edge("consultation2", "waiting", 15f),
        Edge("inter_b", "pharmacy", 15f),
        Edge("pharmacy", "inter_b", 15f),
        Edge("payment", "restroom", 20f),
        Edge("restroom", "payment", 20f),
        Edge("pharmacy", "restroom", 15f),
        Edge("restroom", "pharmacy", 15f),
        Edge("inter_b", "elevator", 20f),
        Edge("elevator", "inter_b", 20f)
    )

    fun findNodeByName(name: String): HospitalNode? = nodes.find { it.name == name }
}

object DijkstraRouter {

    fun computeShortestPath(startName: String, destName: String): List<HospitalNode> {
        val startNode = HospitalGraph.findNodeByName(startName) ?: return emptyList()
        val destNode = HospitalGraph.findNodeByName(destName) ?: return emptyList()

        if (startNode.id == destNode.id) {
            return listOf(startNode)
        }

        val distances = mutableMapOf<String, Float>().withDefault { Float.MAX_VALUE }
        val previous = mutableMapOf<String, String?>()
        val unvisited = mutableSetOf<String>()

        HospitalGraph.nodes.forEach { node ->
            distances[node.id] = Float.MAX_VALUE
            unvisited.add(node.id)
        }
        distances[startNode.id] = 0f

        while (unvisited.isNotEmpty()) {
            val u = unvisited.minByOrNull { distances.getValue(it) } ?: break
            if (u == destNode.id) break
            unvisited.remove(u)

            if (distances.getValue(u) == Float.MAX_VALUE) break

            val neighbors = HospitalGraph.edges.filter { it.fromId == u }
            for (edge in neighbors) {
                if (edge.toId in unvisited) {
                    val alt = distances.getValue(u) + edge.weight
                    if (alt < distances.getValue(edge.toId)) {
                        distances[edge.toId] = alt
                        previous[edge.toId] = u
                    }
                }
            }
        }

        val path = mutableListOf<HospitalNode>()
        var curr: String? = destNode.id
        while (curr != null) {
            val node = HospitalGraph.nodes.find { it.id == curr }
            if (node != null) {
                path.add(0, node)
            }
            curr = previous[curr]
        }

        if (path.isEmpty() || path.first().id != startNode.id) {
            return emptyList()
        }

        return path
    }

    fun generateSteps(path: List<HospitalNode>, startName: String, destName: String): List<RouteStep> {
        if (path.isEmpty()) return emptyList()
        if (path.size == 1) {
            return listOf(
                RouteStep(
                    stepNumber = 1,
                    totalSteps = 1,
                    instruction = "您已在「$destName」，無需移動。",
                    directionType = DirectionType.ARRIVED,
                    locationDescription = destName,
                    node = path.first()
                )
            )
        }

        val steps = mutableListOf<RouteStep>()
        val total = path.size

        val firstNode = path[0]
        val secondNode = path[1]
        val initialDir = getDirectionDescription(firstNode, secondNode)
        steps.add(
            RouteStep(
                stepNumber = 1,
                totalSteps = total,
                instruction = "從「$startName」出發，面向${firstNode.name}，請沿著走廊$initialDir。",
                directionType = DirectionType.STRAIGHT,
                locationDescription = firstNode.name,
                node = firstNode
            )
        )

        for (i in 1 until path.size - 1) {
            val prev = path[i - 1]
            val curr = path[i]
            val next = path[i + 1]

            val turn = calculateTurn(prev, curr, next)
            val instruction = when (turn) {
                DirectionType.LEFT -> "在「${curr.name}」請向左轉，繼續前進。"
                DirectionType.RIGHT -> "在「${curr.name}」請向右轉，繼續前進。"
                else -> "經過「${curr.name}」，請繼續直走。"
            }

            steps.add(
                RouteStep(
                    stepNumber = i + 1,
                    totalSteps = total,
                    instruction = instruction,
                    directionType = turn,
                    locationDescription = curr.name,
                    node = curr
                )
            )
        }

        val lastNode = path.last()
        steps.add(
            RouteStep(
                stepNumber = total,
                totalSteps = total,
                instruction = "您已抵達目的地：「$destName」。",
                directionType = DirectionType.ARRIVED,
                locationDescription = destName,
                node = lastNode
            )
        )

        return steps
    }

    private fun getDirectionDescription(from: HospitalNode, to: HospitalNode): String {
        val dx = to.x - from.x
        val dy = to.y - from.y
        return if (abs(dx) > abs(dy)) {
            if (dx > 0) "向東直走" else "向西直走"
        } else {
            if (dy > 0) "向南直走" else "向北直走"
        }
    }

    private fun calculateTurn(prev: HospitalNode, curr: HospitalNode, next: HospitalNode): DirectionType {
        val v1x = curr.x - prev.x
        val v1y = curr.y - prev.y
        val v2x = next.x - curr.x
        val v2y = next.y - curr.y

        val cross = v1x * v2y - v1y * v2x
        val dot = v1x * v2x + v1y * v2y

        if (cross > 10f) {
            return DirectionType.LEFT
        } else if (cross < -10f) {
            return DirectionType.RIGHT
        } else if (dot < 0) {
            return DirectionType.LEFT
        }
        return DirectionType.STRAIGHT
    }
}