import Day7.Between
import Day7.Coordinate
import Day7.From
import Day7.Point
import Day7.part1
import Day7.resolve
import java.io.File
import kotlin.math.abs

fun main() {
    val pointRegex = """(\S+) is at (\S+),(\S+)""".toRegex()
    val fromRegex = """(\S*+) is (\S+),(\S+) from (\S+)""".toRegex()
    val betweenRegex = """(\S+) is between (\S+) and (\S+)""".toRegex()

    val instructions = File("inputs/day7.txt")
        .readLines().associate { line ->
            when {
                pointRegex.matches(line) -> {
                    val (_, name, x, y) = pointRegex.find(line)!!.groupValues
                    name to Point(name, x.toInt(), y.toInt())
                }

                fromRegex.matches(line) -> {
                    val (_, name, x, y, from) = fromRegex.find(line)!!.groupValues
                    name to From(name, x.toInt(), y.toInt(), from)
                }

                betweenRegex.matches(line) -> {
                    val (_, name, a, b) = betweenRegex.find(line)!!.groupValues
                    name to Between(name, a, b)
                }

                else -> throw IllegalArgumentException()
            }
        }

    println(part1(instructions))

    val steps = generateSequence(instructions) {
        resolve(it)
    }
    val allPoints = steps.first { step -> step["HMRNCQ"] is Point }
    println(allPoints)
}


object Day7 {
    fun <T> elementPairs(arr: List<T>): Sequence<Pair<T, T>> = sequence {
        for(i in 0..<arr.size-1)
            for(j in i+1..<arr.size)
                yield(arr[i] to arr[j])
    }

    fun part1(instructions: Map<String, Instruction>): Coordinate {
        val steps = generateSequence(instructions) {
            resolve(it)
        }
        val finalSteps = steps.first { step -> step["SHOVEL"] is Point }
        val shovelPoint = finalSteps["SHOVEL"] as Point
        return Coordinate(shovelPoint.x, shovelPoint.y)
    }

    fun resolve(instructions: Map<String, Instruction>): Map<String, Instruction> {
        val foo = instructions.mapValues { (_, instruction) ->
            when (instruction) {
                is Point -> instruction
                is From -> {
                    val from = instructions[instruction.from]
                    if (from != null && from is Point) {
                        Point(instruction.name, from.x + instruction.x, from.y + instruction.y)
                    } else {
                        instruction
                    }
                }

                is Between -> {
                    val a = instructions[instruction.a]
                    val b = instructions[instruction.b]
                    if (a != null && b != null && a is Point && b is Point) {
                        Point(instruction.name, (a.x + b.x) / 2, (a.y + b.y) / 2)
                    } else {
                        instruction
                    }
                }
            }
        }
        return foo
    }

    sealed interface Instruction {
        val name: String
    }

    data class Point(override val name: String, val x: Int, val y: Int) : Instruction

    data class From(override val name: String, val x: Int, val y: Int, val from: String) : Instruction

    data class Between(override val name: String, val a: String, val b: String) : Instruction

    data class Coordinate(val x: Int, val y: Int)

    data class LinearFunction(val slope: Int, val yIntercept: Int) {
        fun evaluate(x: Int): Int = slope * x + yIntercept
    }

    fun calculateLinearFunction(p1: Coordinate, p2: Coordinate): LinearFunction? {
        // A vertical line (x1 == x2) is not a valid function f(x)
        if (p1.x == p2.x) return null
        val slope = (p2.y - p1.y) / (p2.x - p1.x)
        val yIntercept = p1.y - slope * p1.x
        return LinearFunction(slope, yIntercept)
    }

    fun findIntersection(f1: LinearFunction, f2: LinearFunction, epsilon: Double = 1e-9): Coordinate? {
        // Check if lines are parallel (slopes are equal within floating-point tolerance)
        if (abs(f1.slope - f2.slope) < epsilon) {
            return null // No unique crossing point (parallel or identical lines)
        }

        val x = (f2.yIntercept - f1.yIntercept) / (f1.slope - f2.slope)
        val y = f1.evaluate(x)

        return Coordinate(x, y)
    }
}
