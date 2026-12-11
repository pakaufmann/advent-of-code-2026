import Day9.Coord
import Day9.part1
import Day9.part2
import java.io.File
import kotlin.collections.contains

val tiles = setOf('-', '|', 'F', '7', 'L', 'J')
val rightOpen = setOf('.', '-', 'F', 'L')
val rightOpenNonEmpty = rightOpen.filter { it != '.' }.toSet()

val leftOpen = setOf('.', '-', '7', 'J')
val leftOpenNonEmpty = leftOpen.filter { it != '.' }.toSet()

val bottomOpen = setOf('.', '|', '7', 'F')
val bottomOpenNonEmpty = bottomOpen.filter { it != '.' }.toSet()

val topOpen = setOf('.', '|', 'L', 'J')
val topOpenNonEmpty = topOpen.filter { it != '.' }.toSet()

fun main() {
    val map = File("inputs/day9.txt")
        .readLines()
        .flatMapIndexed { y, line ->
            line.mapIndexed { x, char ->
                Coord(x, y) to char
            }
        }.toMap()

    println(part1(map))
    println(part2(map))
}

object Day9 {

    fun part1(circuit: Map<Coord, Char>): Long {
        val input = circuit.toMutableMap()
        resolveNext(input)

        return calculateMicroseconds(input)
    }

    fun part2(circuit: Map<Coord, Char>): Long {
        val input = circuit.toMutableMap()
        resolveCircuit(input)
        return calculateMicroseconds(input)
    }

    fun calculateMicroseconds(circuit: Map<Coord, Char>): Long {
        return circuit.entries.sumOf { (coord, char) ->
            when (char) {
                '|' -> 2
                '-' -> 3
                'F' -> 5
                '7' -> 7
                'L' -> 11
                'J' -> 13
                else -> 0
            } * (1L + (coord.x * 1000L + coord.y))
        }
    }

    fun printCircuit(circuit: Map<Coord, Char>): String {
        val maxY = circuit.maxOf { it.key.y }
        val maxX = circuit.maxOf { it.key.x }

        return buildString {
            for (y in 0..<(maxY + 1)) {
                for (x in 0..<(maxX + 1)) {
                    append(circuit[Coord(x, y)])
                }
                append("\n")
            }
        }
    }

    fun resolveCircuit(circuit: MutableMap<Coord, Char>): Map<Coord, Char>? {
        val before = circuit.toMap()
        val valid = resolveNext(circuit)
        if (!valid) {
            circuit += before
            return null
        }

        if (circuit.all { it.value != '.' }) {
            if (singleCircuit(circuit)) {
                return circuit
            }
            circuit += before
            return null
        }

        val validTiles = circuit.entries.filter { it.value == '.' }.map {
            it.key to getValidTiles(circuit, it.key)
        }

        if (validTiles.any { it.second.isEmpty() }) {
            circuit += before
            return null
        }

        val (toTest, possibilities) = validTiles.minBy { it.second.size }

        for (possibility in possibilities) {
            circuit[toTest] = possibility

            if (circuit.all { it.value != '.' } || !isCircuit(circuit, toTest)) {
                val tested = resolveCircuit(circuit)
                if (tested != null) return tested
            }
        }
        circuit[toTest] = '.'

        circuit += before
        return null
    }

    fun getValidTiles(circuit: Map<Coord, Char>, coord: Coord): List<Char> {
        val left = circuit[coord.copy(x = coord.x - 1)]
        val right = circuit[coord.copy(x = coord.x + 1)]
        val top = circuit[coord.copy(y = coord.y - 1)]
        val bottom = circuit[coord.copy(y = coord.y + 1)]

        val needLeft = left in rightOpenNonEmpty
        val canLeft = left in rightOpen

        val needRight = right in leftOpenNonEmpty
        val canRight = right in leftOpen

        val needTop = top in bottomOpenNonEmpty
        val canTop = top in bottomOpen

        val needBottom = bottom in topOpenNonEmpty
        val canBottom = bottom in topOpen

        val requiredCount = (if (needLeft) 1 else 0) + (if (needRight) 1 else 0) +
                (if (needTop) 1 else 0) + (if (needBottom) 1 else 0)
        if (requiredCount > 2) return emptyList()

        val result = ArrayList<Char>(6)
        if (canLeft && canRight && !needTop && !needBottom) result.add('-')
        if (canTop && canBottom && !needLeft && !needRight) result.add('|')
        if (canRight && canBottom && !needLeft && !needTop) result.add('F')
        if (canLeft && canBottom && !needRight && !needTop) result.add('7')
        if (canTop && canRight && !needLeft && !needBottom) result.add('L')
        if (canTop && canLeft && !needRight && !needBottom) result.add('J')
        return result
    }

    fun getConnectedNeighbors(coords: Map<Coord, Char>, pos: Coord): List<Coord> {
        val tile = coords[pos] ?: return emptyList()
        val neighbors = mutableListOf<Coord>()

        val left = pos.copy(x = pos.x - 1)
        val right = pos.copy(x = pos.x + 1)
        val top = pos.copy(y = pos.y - 1)
        val bottom = pos.copy(y = pos.y + 1)

        if (tile in leftOpenNonEmpty && coords[left] in rightOpenNonEmpty) neighbors.add(left)
        if (tile in rightOpenNonEmpty && coords[right] in leftOpenNonEmpty) neighbors.add(right)
        if (tile in topOpenNonEmpty && coords[top] in bottomOpenNonEmpty) neighbors.add(top)
        if (tile in bottomOpenNonEmpty && coords[bottom] in topOpenNonEmpty) neighbors.add(bottom)

        return neighbors
    }

    fun singleCircuit(coords: Map<Coord, Char>): Boolean {
        val allPipes = coords.filterValues { it in tiles }.keys
        if (allPipes.isEmpty()) return false

        val start = allPipes.first()
        val visited = mutableSetOf<Coord>()
        var prev: Coord? = null
        var curr = start

        while (true) {
            visited.add(curr)
            val next = getConnectedNeighbors(coords, curr).firstOrNull { it != prev }
                ?: return false // Open end found; not a valid closed circuit
            prev = curr
            curr = next
            if (curr == start) break
        }

        return visited.size == allPipes.size
    }

    fun isCircuit(coords: Map<Coord, Char>, start: Coord): Boolean {
        var prev: Coord? = null
        var curr = start
        var steps = 0

        while (true) {
            val next = getConnectedNeighbors(coords, curr).firstOrNull { it != prev }
                ?: return false // Hit a dead end (not a closed loop)
            prev = curr
            curr = next
            steps++
            if (curr == start) return steps >= 4 // Closed a loop back to start
        }
    }

    fun resolveNext(circuit: MutableMap<Coord, Char>): Boolean {
        do {
            var changed = false
            for ((coord, char) in circuit) {
                if (char != '.') continue

                val checks = getValidTiles(circuit, coord)
                if (checks.size == 1) {
                    changed = true
                    circuit[coord] = checks.first()
                    if (circuit.values.any { it == '.' } && isCircuit(circuit, coord)) {
                        return false
                    }
                } else if (checks.isEmpty()) {
                    return false
                }
            }
        } while (changed)
        return true
    }

    data class Coord(val x: Int, val y: Int)
}