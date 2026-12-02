import java.io.File

val pattern = "roygbv"
val doublePattern = "roygbvroygbv".toList()

fun main() {
    val program = File("inputs/day2.txt").readLines()[0].toList()
    println(part1(program))
    println(part2(program))
}

fun part1(program: List<Char>): Int = program.fold(0) { pos, step ->
    pos + doublePattern.drop((pos + 1) % pattern.length).indexOf(step) + 1
}

fun part2(program: List<Char>): Int {
    val jumpMap = pattern.mapIndexed { index, char ->
        char to listOf(
            pattern[index],
            pattern[(index + 5) % pattern.length],
            pattern[(index + 4) % pattern.length],
            pattern[(index + 3) % pattern.length],
            pattern[(index + 2) % pattern.length],
            pattern[(index + 1) % pattern.length],
        )
    }.toMap()

    val remaining = program.groupingBy { it }.eachCount().toMutableMap()
    var pos = 0

    while (remaining.isNotEmpty()) {
        val char = pattern[pos % pattern.length]
        val (jumpIndex, newRemaining, jumpTo) = jumpMap[char]!!.withIndex()
            .firstNotNullOf { (jumpIndex, jumpTo) ->
                val newRemaining = remaining.computeIfPresent(jumpTo) { _, v -> v - 1 }
                if (newRemaining != null) Triple(jumpIndex, newRemaining, jumpTo) else null
            }

        if (newRemaining == 0) remaining.remove(jumpTo)
        pos += pattern.length - jumpIndex
    }

    return pos
}