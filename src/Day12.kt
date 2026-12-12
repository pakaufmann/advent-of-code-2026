import Day12.recursiveDistance
import Day12.toRooms
import Day12.Coord
import Day12.Dir
import java.io.File

const val lengthX = 18
const val centerX = 9
const val lengthY = 18
const val centerY = 9

fun main() {
    val rooms =
        toRooms(
            File("inputs/day12.txt")
                .readLines()
        )

    val roomMap = rooms.associateBy { it.name }
    println(
        recursiveDistance(
            'T',
            roomMap,
            Coord(0, centerY) to Dir.LEFT,
            Coord(lengthX, centerY) to Dir.RIGHT,
            9
        )
    )
}

object Day12 {

    data class HashKey(val room: Char, val from: Pair<Coord, Dir>, val to: Pair<Coord, Dir>, val recursionLevel: Int)

    val hashedDistances = mutableMapOf<HashKey, Long>()

    fun recursiveDistance(
        room: Char,
        rooms: Map<Char, Room>,
        from: Pair<Coord, Dir>,
        to: Pair<Coord, Dir>,
        recursionLevel: Int
    ): Long {
        val hashKey = HashKey(room, from, to, recursionLevel)
        val hashed = hashedDistances[hashKey]

        if (hashed != null) {
            return hashed
        }

        val weights = rooms[room]!!.recursive.map { (coord, c) ->
            coord to getWeights(c, rooms, recursionLevel - 1)
        }.toMap()

        val distance = findDistance(weights, from, to)
        hashedDistances += hashKey to distance
        return distance
    }

    fun getWeights(roomId: Char, rooms: Map<Char, Room>, recursionLevel: Int): Weights {
        val room = rooms[roomId]!!

        fun calculateWeights(from: Pair<Coord, Dir>, to: Pair<Coord, Dir>): Long {
            return if (recursionLevel == 0) {
                findDistance(room.map, from, to)
            } else {
                recursiveDistance(room.name, rooms, from, to, recursionLevel)
            }
        }

        return Weights(
            mapOf(
                (Dir.LEFT to Dir.RIGHT) to calculateWeights(
                    Coord(0, centerY) to Dir.LEFT,
                    Coord(lengthX, centerY) to Dir.RIGHT
                ),
                (Dir.LEFT to Dir.TOP) to calculateWeights(
                    Coord(0, centerY) to Dir.LEFT,
                    Coord(centerX, 0) to Dir.TOP
                ),
                (Dir.LEFT to Dir.BOTTOM) to calculateWeights(
                    Coord(0, centerY) to Dir.LEFT,
                    Coord(centerX, lengthY) to Dir.BOTTOM
                ),
                (Dir.TOP to Dir.RIGHT) to calculateWeights(
                    Coord(centerX, 0) to Dir.TOP,
                    Coord(lengthX, centerY) to Dir.RIGHT
                ),
                (Dir.TOP to Dir.BOTTOM) to calculateWeights(
                    Coord(centerX, 0) to Dir.TOP,
                    Coord(centerX, lengthY) to Dir.BOTTOM
                ),
                (Dir.RIGHT to Dir.BOTTOM) to calculateWeights(
                    Coord(lengthX, centerY) to Dir.RIGHT,
                    Coord(centerX, lengthY) to Dir.BOTTOM
                ),
            )
        )
    }

    fun findDistance(room: Map<Coord, Weights>, from: Pair<Coord, Dir>, to: Pair<Coord, Dir>): Long {
        val queue = mutableListOf(from to 0L)
        val visited = mutableSetOf<Pair<Coord, Dir>>()

        val (toCoord, toDir) = to

        while (queue.isNotEmpty()) {
            val (posDir, steps) = queue.removeFirst()
            val (pos, dir) = posDir

            val weights = room[pos]!!

            if (pos == toCoord) {
                val toRight = weights.getWeight(dir, toDir)
                if (toRight != Long.MAX_VALUE) {
                    return steps + toRight
                }
            }

            if (visited.contains(posDir)) continue
            visited.add(posDir)

            fun addToQueue(coord: Coord, toDir: Dir, inDir: Dir) {
                if (room.containsKey(coord) && dir != toDir) {
                    val weight = weights.getWeight(dir, toDir)
                    if (weight != Long.MAX_VALUE) {
                        queue.add((coord to inDir) to steps + weight + 1)
                    }
                }
            }

            addToQueue(Coord(pos.x, pos.y - 1), Dir.TOP, Dir.BOTTOM)
            addToQueue(Coord(pos.x + 1, pos.y), Dir.RIGHT, Dir.LEFT)
            addToQueue(Coord(pos.x - 1, pos.y), Dir.LEFT, Dir.RIGHT)
            addToQueue(Coord(pos.x, pos.y + 1), Dir.BOTTOM, Dir.TOP)
        }
        return Long.MAX_VALUE
    }

    fun toRooms(input: List<String>): List<Room> {
        if (input.isEmpty()) return emptyList()
        var emptyIndex = input.windowed(2).indexOfFirst { it.first().trim().isEmpty() && it.last().trim().isEmpty() }
        if (emptyIndex == -1) {
            emptyIndex = input.size
        }

        val map = input.take(emptyIndex)
        val name = map.first().replace("Room \"", "").replace("\":", "")
        val recursive = map.drop(2).takeWhile { it.isNotEmpty() }.flatMapIndexed { y, line ->
            line.mapIndexed { x, char ->
                Coord(x, y) to char
            }
        }.toMap()
        val normal = map.drop(2).dropWhile { it.isNotEmpty() }.drop(1).flatMapIndexed { y, line ->
            line.mapIndexedNotNull { x, char ->
                if (char == '.') {
                    Coord(x, y) to Weights(
                        mapOf(
                            (Dir.LEFT to Dir.RIGHT) to 0,
                            (Dir.LEFT to Dir.BOTTOM) to 0,
                            (Dir.LEFT to Dir.TOP) to 0,
                            (Dir.TOP to Dir.RIGHT) to 0,
                            (Dir.TOP to Dir.BOTTOM) to 0,
                            (Dir.RIGHT to Dir.BOTTOM) to 0,
                        )
                    )
                } else {
                    null
                }
            }
        }.toMap()

        val rest = input.drop(emptyIndex + 2)

        return listOf(
            Room(name.first(), recursive, normal)
        ) + toRooms(rest)
    }

    enum class Dir {
        RIGHT,
        BOTTOM,
        LEFT,
        TOP
    }

    data class Weights(val map: Map<Pair<Dir, Dir>, Long>) {
        fun getWeight(from: Dir, to: Dir): Long {
            return map.getOrElse(Pair(from, to)) {
                map[Pair(to, from)]!!
            }
        }
    }

    data class Room(val name: Char, val recursive: Map<Coord, Char>, val map: Map<Coord, Weights>)

    data class Coord(val x: Int, val y: Int) {
        fun neighbours(): List<Coord> =
            listOf(
                Coord(x - 1, y),
                Coord(x + 1, y),
                Coord(x, y - 1),
                Coord(x, y + 1),
            )
    }
}