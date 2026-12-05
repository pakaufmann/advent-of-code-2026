import java.io.File

fun main() {
    val input = File("inputs/day5.txt")
        .readLines()[0]

    val buttons = input.split(" ").map { button ->
        val input = button.replace("[", "").replace("]", "")

        when {
            input.toIntOrNull() != null -> Append(input.toInt())
            input.startsWith("*") -> Multiply(input.drop(1).toInt())
            input.startsWith("/") -> Divide(input.drop(1).toInt())
            input == "oct" -> Octal
            input == "bksp" -> RemoveLast
            else -> Replace(input.split("->")[0], input.split("->")[1])
        }
    }

    println(Day5.findNumbers(0, buttons, 3).sum())
    println(Day5.findNumbersMax(0, buttons, 9999).sum())
}

object Day5 {
    fun findNumbers(number: Int, buttons: List<Button>, presses: Int): Set<Int> {
        if (presses == 0) return setOf(number)

        return buttons.flatMap { button ->
            findNumbers(button.run(number), buttons, presses - 1)
        }.toSet()
    }

    fun findNumbersMax(number: Int, buttons: List<Button>, max: Int): Set<Int> {
        val seen = mutableSetOf<Int>()

        fun findNumbers(number: Int, buttons: List<Button>): Set<Int> {
            if (seen.contains(number)) return emptySet()
            seen.add(number)

            return buttons.flatMap { button ->
                val result = button.run(number)
                findNumbers(if (result > max) number else result, buttons)
            }.toSet() + number
        }

        return findNumbers(number, buttons)
    }
}

sealed interface Button {
    fun run(input: Int): Int
}

data class Append(val number: Int) : Button {
    override fun run(input: Int): Int = input * 10 + number
}

data class Multiply(val number: Int) : Button {
    override fun run(input: Int): Int = input * number
}

data class Divide(val number: Int) : Button {
    override fun run(input: Int): Int = input / number
}

data class Replace(val from: String, val to: String) : Button {
    override fun run(input: Int): Int = input.toString().replace(from, to).toInt()
}

data object Octal : Button {
    override fun run(input: Int): Int {
        var num = input
        var octal = 0
        var i = 1
        while (num > 0) {
            val r = num % 8
            octal += r * i
            num /= 8
            i *= 10
        }
        return octal
    }
}

data object RemoveLast : Button {
    override fun run(input: Int): Int = input / 10
}