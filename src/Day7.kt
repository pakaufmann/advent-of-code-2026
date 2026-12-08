import Day7.Between
import Day7.From
import Day7.Point
import Day7.part1
import Day7.part2
import Day7.resolve
import com.microsoft.z3.Context
import com.microsoft.z3.Expr
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import java.io.File

fun main() {
    val pointRegex = """(\S+) is at (\S+),(\S+)""".toRegex()
    val fromRegex = """(\S*+) is (\S+),(\S+) from (\S+)""".toRegex()
    val betweenRegex = """(\S+) is between (\S+) and (\S+)""".toRegex()

    val instructions = File("inputs/day7.txt")
        .readLines().map { line ->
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

    println(part1(instructions.toMap()))
    println(part2(instructions.map { it.second }))
}


object Day7 {
    fun part1(instructions: Map<String, Instruction>): Coordinate {
        val steps = generateSequence(instructions) {
            resolve(it)
        }
        val finalSteps = steps.first { step -> step["SHOVEL"] is Point }
        val shovelPoint = finalSteps["SHOVEL"] as Point
        return Coordinate(shovelPoint.x.toLong(), shovelPoint.y.toLong())
    }

    fun part2(instructions: List<Instruction>): Coordinate {
        return Context().use { ctx ->
            val solver = ctx.mkSolver()
            val vars = mutableMapOf<String, Pair<RealExpr, RealExpr>>()
            val two = ctx.mkReal(2)

            fun point(name: String) = vars.getOrPut(name) {
                ctx.mkRealConst("${name}_x") to ctx.mkRealConst("${name}_y")
            }

            for (instruction in instructions) {
                when (instruction) {
                    is Point -> {
                        val (x, y) = point(instruction.name)
                        solver.add(ctx.mkEq(x, ctx.mkReal(instruction.x)))
                        solver.add(ctx.mkEq(y, ctx.mkReal(instruction.y)))
                    }
                    is From -> {
                        val (ax, ay) = point(instruction.name)
                        val (bx, by) = point(instruction.from)
                        solver.add(ctx.mkEq(ax, ctx.mkAdd(bx, ctx.mkReal(instruction.x))))
                        solver.add(ctx.mkEq(ay, ctx.mkAdd(by, ctx.mkReal(instruction.y))))
                    }

                    is Between -> {
                        val (cx, cy) = point(instruction.name)
                        val (ax, ay) = point(instruction.a)
                        val (bx, by) = point(instruction.b)
                        solver.add(ctx.mkEq(ctx.mkMul(cx, two), ctx.mkAdd(ax, bx)))
                        solver.add(ctx.mkEq(ctx.mkMul(cy, two), ctx.mkAdd(ay, by)))
                    }
                }
            }

            solver.check()
            fun Expr<*>.toLong(): Long {
                val expr = this as RatNum
                return expr.numerator.int64 / expr.denominator.int64
            }

            // Hope for the best.
            val model = solver.model
            val (px, py) = point("X")
            Coordinate(
                x = model.eval(px, true).toLong(),
                y = model.eval(py, true).toLong(),
            )
        }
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

    data class Coordinate(val x: Long, val y: Long)
}
