import Day11.Instruction
import Day11.part1
import Day11.part2
import java.io.File

fun main() {
    val instructions =
        File("inputs/day11.txt")
            .readLines()
            .map {
                val splitted = it.split(" ")
                val op = splitted[3]
                var condition: String? = null
                var conditionValue: Long? = null

                if (splitted.size > 5) {
                    condition = splitted[7]
                    conditionValue = splitted[8].toLong()
                }

                if (op == "-") {
                    Instruction(op, splitted[2].toLong(), condition, conditionValue)
                } else {
                    Instruction(op, splitted[4].toLong(), condition, conditionValue)
                }
            }

    println(part1(instructions))
    println(part2(instructions))
}

object Day11 {

    fun part1(instructions: List<Instruction>): Long {
        return instructions.fold(2026) { acc, instruction ->
            instruction.run(acc)
        }
    }

    fun part2(instructions: List<Instruction>): Long {
        return instructions.asReversed().fold(listOf(2026L..2026)) { acc, instruction ->
            acc.flatMap { instruction.backPropagation(it) }.removeOverlaps()
        }.sumOf { it.last - it.first + 1 }
    }

    fun Iterable<LongRange>.removeOverlaps(): List<LongRange> = buildList {
        val ranges = this@removeOverlaps
            .filterNot(LongRange::isEmpty)
            .sortedBy(LongRange::first)
        add(ranges.firstOrNull() ?: return@buildList)

        for (range in ranges) {
            val last = last()
            if (last.last >= range.first - 1) {
                this[lastIndex] = last.first..maxOf(last.last, range.last)
            } else {
                addLast(range)
            }
        }
    }

    data class Instruction(val operator: String, val value: Long, val condition: String?, val conditionValue: Long?) {
        fun run(input: Long): Long {
            if (condition != null) {
                when (condition) {
                    ">" -> if (input <= conditionValue!!) return input
                    else -> if (input >= conditionValue!!) return input
                }
            }

            return when (operator) {
                "+" -> value + input
                else -> value - input
            }
        }


        fun backPropagation(range: LongRange): List<LongRange> {
            val previous =
                if (operator == "+") (range.first - value)..(range.last - value)
                else (value - range.last)..(value - range.first)

            val (noop, apply) = when (condition) {
                ">" -> Long.MIN_VALUE..conditionValue!! to conditionValue.inc()..Long.MAX_VALUE
                "<" -> conditionValue!!..Long.MAX_VALUE to Long.MIN_VALUE..conditionValue.dec()
                else -> return listOf(previous)
            }

            return listOf(previous.intersectWith(apply), range.intersectWith(noop))
        }

        private infix fun LongRange.intersectWith(other: LongRange): LongRange =
            maxOf(this.first, other.first)..minOf(this.last, other.last)
    }
}