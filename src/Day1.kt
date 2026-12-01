import java.io.File

fun main() {
    val numberCount = File("inputs/day1.txt").readLines().map { it.toInt() }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .map { it.key }
    println(sum(numberCount.take(3)))
    println(sum(numberCount.takeLast(3)))
}

fun sum(numbers: List<Int>) = numbers.reduce { acc, i -> acc * i }
