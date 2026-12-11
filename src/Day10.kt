import Day10.part1
import Day10.part2
import Day10.toMaps
import java.io.File
import java.util.PriorityQueue

val moves = listOf('L', 'R', 'U', 'D')

fun main() {
    val maps = toMaps(
        File("inputs/day10.txt")
            .readLines()
    )

    println(part1(maps))
    println(part2(maps))
}

object Day10 {
    fun part1(maps: List<Map<Coord, Char>>): Long =
        findShortestPaths(maps).map { it.sum().toLong() }.reduceRight { f, s -> f * s }

    fun part2(maps: List<Map<Coord, Char>>): Long =
        maps.map { map ->
            val shortest = findCommonShortest(map)
            println(shortest)
            shortest
        }.reduceRight { f, s -> f * s }

    fun findCommonShortest(map: Map<Coord, Char>): Long {
        val starts = map.filter { it.value == '@' }.keys
        val ends = map.filter { it.value == 'S' }.keys
        val paths = map.filter { it.value == '.' || it.value == 'S' || it.value == '@' }.keys

        val seen = mutableMapOf<Set<Coord>, Long>()
        val queue = PriorityQueue<Triple<Set<Coord>, Int, Long>>(Comparator.comparing { it.second + it.third })
        queue.add(Triple(starts, starts.maxOf { findShortestPath(paths, ends, it) }, 0L))

        var shortest = Long.MAX_VALUE

        while (queue.isNotEmpty()) {
            val (nextValid, remainingLongest, steps) = queue.remove()

            if (remainingLongest + steps >= shortest) continue

            if (seen.contains(nextValid)) {
                if (seen[nextValid]!! <= steps) {
                    continue
                }
            }
            seen[nextValid] = steps

            for (move in moves) {
                val newPositions = nextValid.map { it.move(paths, move) }.toSet()

                if (newPositions.all { ends.contains(it) }) {
                    shortest = (steps + 1).coerceAtMost(shortest)
                    continue
                }

                val newLongest = newPositions.maxOf { findShortestPath(paths, ends, it) }

                if (newLongest + steps >= shortest) continue
                queue.add(Triple(newPositions, newLongest, steps + 1))
            }
        }
        return shortest
    }

    fun toMaps(input: List<String>): List<Map<Coord, Char>> {
        if (input.isEmpty()) return emptyList()
        val emptyIndex = input.indexOfFirst { it.trim().isEmpty() }
        if (emptyIndex == -1) {
            return listOf(input.flatMapIndexed { y, line ->
                line.mapIndexed { x, char ->
                    Coord(x, y) to char
                }
            }.toMap())
        }

        val map = input.take(emptyIndex)
        val rest = input.drop(emptyIndex + 1)

        return listOf(map.flatMapIndexed { y, line ->
            line.mapIndexed { x, char ->
                Coord(x, y) to char
            }
        }.toMap()) + toMaps(rest)
    }

    fun findShortestPaths(maps: List<Map<Coord, Char>>): List<List<Int>> {
        return maps.map { map ->
            val starts = map.filter { it.value == '@' }.keys
            val ends = map.filter { it.value == 'S' }.keys
            val paths = map.filter { it.value == '.' || it.value == 'S' || it.value == '@' }.keys

            starts.map { start ->
                findShortestPath(paths, ends, start)
            }
        }
    }

    fun findShortestPath(paths: Set<Coord>, ends: Set<Coord>, start: Coord): Int {
        val queue = mutableListOf(start to 0)
        val visited = mutableSetOf<Coord>()

        while (queue.isNotEmpty()) {
            val (check, length) = queue.removeFirst()
            if (visited.contains(check)) {
                continue
            }
            visited.add(check)

            if (ends.contains(check)) {
                return length
            }

            queue.addAll(check.neighbours().filter { paths.contains(it) && !visited.contains(it) }
                .map { it to (length + 1) })
        }
        return -1
    }

    data class Coord(val x: Int, val y: Int) {
        fun neighbours(): List<Coord> =
            listOf(
                Coord(x - 1, y),
                Coord(x + 1, y),
                Coord(x, y - 1),
                Coord(x, y + 1),
            )

        fun move(map: Set<Coord>, move: Char): Coord =
            when (move) {
                'L' -> if (map.contains(Coord(x - 1, y))) Coord(x - 1, y) else this
                'R' -> if (map.contains(Coord(x + 1, y))) Coord(x + 1, y) else this
                'U' -> if (map.contains(Coord(x, y - 1))) Coord(x, y - 1) else this
                'D' -> if (map.contains(Coord(x, y + 1))) Coord(x, y + 1) else this
                else -> this
            }
    }
}