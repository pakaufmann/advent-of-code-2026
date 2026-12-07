import java.io.File
import kotlin.math.absoluteValue

fun main() {
    val connections = File("inputs/day6.txt")
        .readLines()
        .flatMap { line ->
            val (from, to, _) = line.split("-")
            val toList = to.split(",")

            listOf(from to toList.toSet()) + toList.map { it to setOf(from) }
        }
        .groupBy { it.first }
        .mapValues { it.value.flatMap { it.second }.toSet() }

    println(Day6.part1(connections))
    println(
        Day6.part2(
            connections, mapOf(
                "1" to Day6.Coordinate(47, 30),
                "2" to Day6.Coordinate(29, 59),
                "3" to Day6.Coordinate(56, 35)
            ),
            "2026"
        )
    )
}


object Day6 {
    fun part1(connections: Map<String, Set<String>>): String {
        val remove = generateSequence(connections) { input ->
            val result = removeBorder(input)
            result
        }
        return remove.find { it.size == 1 }!!.keys.first()
    }

    fun part2(connections: Map<String, Set<String>>, referencePoints: Map<String, Coordinate>, to: String): Coordinate {
        val allUniquePoints = connections
            .map { it.key to triangulate(connections, referencePoints, it.key) }
            .filter { it.second.size == 1 }.associate { it.first to it.second.first() }

        return triangulate(
            connections,
            allUniquePoints,
            to
        ).first()
    }

    fun triangulate(
        connections: Map<String, Set<String>>,
        referencePoints: Map<String, Coordinate>,
        to: String
    ): Set<Coordinate> {
        val distances = referencePoints.map {
            Triple(it.key, it.value, findDistance(connections, it.key, to))
        }

        val coordinates = distances.map {
            it.first to coordinatesAtDistance(it.second, it.third)
        }

        return coordinates.map { it.second }.reduce { acc, coordinates ->
            acc.intersect(coordinates)
        }
    }

    fun coordinatesAtDistance(coordinate: Coordinate, distance: Int): Set<Coordinate> {
        val coordinates = mutableSetOf<Coordinate>()

        for (dx in (distance) downTo 0) {
            val dy = distance - dx
            coordinates += Coordinate(coordinate.x + dx, coordinate.y + dy)
            coordinates += Coordinate(coordinate.x + dx, coordinate.y - dy)
            coordinates += Coordinate(coordinate.x - dx, coordinate.y + dy)
            coordinates += Coordinate(coordinate.x - dx, coordinate.y - dy)
        }

        return coordinates
    }

    fun findDistance(connections: Map<String, Set<String>>, from: String, to: String): Int {
        val visited = mutableSetOf<String>()
        val next = mutableListOf(from to 0)

        while (next.isNotEmpty()) {
            val (check, distance) = next.removeFirst()
            if (visited.contains(check)) continue

            if (check == to) return distance
            visited.add(check)
            val neighbours = connections.get(check)!!
            val toCheck = neighbours.filter { !visited.contains(it) }
            next += toCheck.map { it to (distance + 1) }
        }

        return -1
    }

    fun findBorder(connections: Map<String, Set<String>>): Set<String> =
        connections.filter { it.value.size < 4 }.keys

    fun removeBorder(connections: Map<String, Set<String>>): Map<String, Set<String>> {
        val border = findBorder(connections)
        return connections
            .filter { !border.contains(it.key) }
            .mapValues { (_, v) -> v.subtract(border) }
    }

    data class Coordinate(val x: Int, val y: Int)
}