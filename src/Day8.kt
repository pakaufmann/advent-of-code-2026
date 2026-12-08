import Day8.findIndex
import Day8.gauss
import Day8.invertedGauss
import Day8.passwordGenerator
import java.io.File
import java.math.BigDecimal
import java.math.MathContext
import kotlin.text.drop

fun main() {
    val (seedIn, startIn, lengthIn) = File("inputs/day8.txt").readLines()
    val seed = seedIn.replace("Seed: ", "")
    val start = startIn.replace("Password start: ", "").toLong()
    val length = lengthIn.replace("Password length: ", "").toInt()

    for (i in 0..<length) {
        print(findIndex(start + i, seed))
    }
    println("")

    for (i in 0..<length) {
        print(findIndex(start + 100000000000000L + i, seed))
    }

    // Slower, initial variant.
    if (false) {
        val part1 = passwordGenerator(seed, start, length)
        println(part1.drop(start.toInt() - 1).take(length))

        val realStart = start + 100000000000000L
        val lengthUntilSeed = invertedGauss(realStart.toBigDecimal()).toBigInteger() + 1.toBigInteger()

        val seededLength = start + (lengthUntilSeed.toLong() + lengthUntilSeed.toLong())
        val offset = realStart - (seed.length + gauss(lengthUntilSeed.toLong() - 2))

        val realSeed = passwordGenerator(seed, seededLength, length)

        val realEnd =
            realSeed.drop(lengthUntilSeed.toInt() - 2).take(lengthUntilSeed.toInt() - 1).reversed() +
                    realSeed.drop(lengthUntilSeed.toInt() - 1).take(lengthUntilSeed.toInt()).reversed()
        println(realEnd.drop(offset.toInt() - 1).take(length))
    }
}

object Day8 {
    fun findIndex(start: Long, seed: String): Char {
        var remaining = start - seed.length

        while (remaining > 0) {
            val inverted = invertedGauss(remaining.toBigDecimal())
            val steps = if (!inverted.toString().contains(".")) inverted.toLong() else inverted.toLong() + 1
            val finalLength = gauss(steps)
            val offset = finalLength - remaining
            remaining = steps + offset - seed.length
        }
        return seed[seed.length + remaining.toInt() - 1]
    }

    fun gauss(i: Long): Long = (i * (i + 1)) / 2

    fun invertedGauss(input: BigDecimal): BigDecimal {
        val cxt = MathContext(20)
        return (BigDecimal("-1") + (BigDecimal("1") + ((BigDecimal("8") * input))).sqrt(cxt)) / BigDecimal("2")
    }

    fun passwordGenerator(seed: String, start: Long, length: Int): String {
        val passwordGenerator = generateSequence(seed to 1) { (input, i) ->
            (input + input.drop(i - 1).take(i).reversed()) to i + 1
        }

        return passwordGenerator.map { it.first }.first { it.length > start + length }
    }
}
