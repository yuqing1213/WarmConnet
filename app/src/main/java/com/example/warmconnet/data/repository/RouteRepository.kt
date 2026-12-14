package com.example.warmconnet.data.repository

data class RouteStep(
    val stepNumber: Int,
    val totalSteps: Int,
    val instruction: String,
    val directionType: DirectionType, // STRAIGHT, LEFT, RIGHT, ARRIVED
    val locationDescription: String,
    val node: HospitalNode? = null
)

enum class DirectionType {
    STRAIGHT,
    LEFT,
    RIGHT,
    ARRIVED
}

object RouteRepository {

    val availableLocations = listOf(
        "醫院大門",
        "服務台",
        "掛號櫃檯",
        "候診區",
        "第一診間",
        "第二診間",
        "領藥處",
        "繳費處",
        "洗手間",
        "電梯"
    )

    val availableDestinations = availableLocations
    val commonStartLocations = availableLocations

    fun generateRoute(startLocation: String, destination: String): List<RouteStep> {
        val path = DijkstraRouter.computeShortestPath(startLocation, destination)
        if (path.isEmpty()) {
            return listOf(
                RouteStep(1, 1, "從「$startLocation」直走即可抵達「$destination」。", DirectionType.ARRIVED, destination)
            )
        }
        return DijkstraRouter.generateSteps(path, startLocation, destination)
    }
}