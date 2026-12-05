import Day4.findMinimumInstructions
import java.io.File

fun main() {
    val codes = File("inputs/day4.txt")
        .readLines()
        .map { it.toList() }

    println(findMinimumInstructions(codes))
    println(Day4.findMinimumInstruction(codes.flatten()))
}

object Day4 {
    fun findMinimumInstructions(codes: List<List<Char>>): Int =
        codes.sumOf { findMinimumInstruction(it) }

    fun findMinimumInstruction(code: List<Char>): Int {
        val nonWildcardIndices = code.mapIndexedNotNull { index, ch ->
            if (ch == '?') null else index to ch
        }.toMap()

        if (nonWildcardIndices.isEmpty()) return 1

        return 1.until(code.size).firstNotNullOfOrNull { codeLength ->
            val grouped = nonWildcardIndices.entries.groupBy {
                it.key % codeLength
            }.mapValues { it.value.map { it.value }.distinct().size }
            if (grouped.all { it.value == 1 }) codeLength else null
        } ?: code.size
    }
}