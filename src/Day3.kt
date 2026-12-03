import java.io.File

fun main() {
    val trees = File("inputs/day3.txt")
        .readLines()
        .flatMapIndexed { x, line ->
            line.mapIndexedNotNull { y, char ->
                if (char == '#') Tree(x, y) else null
            }
        }
        .toSet()

    println(findSquares(trees))
    println(findSquares(trees, maxRotate = trees.maxOf { it.x.coerceAtLeast(it.y) }))
}

fun findSquares(trees: Set<Tree>, maxRotate: Int = 0): Int {
    val maxX = trees.maxOf { it.x }
    val maxY = trees.maxOf { it.y }

    return trees.sumOf { tree ->
        val diffX = maxX - tree.x
        val diffY = maxY - tree.y

        1.rangeTo(diffX.coerceAtMost(diffY)).sumOf { checkX ->
            0.rangeTo(diffX.coerceAtLeast(diffY).coerceAtMost(maxRotate))
                .count { checkY ->
                    val right = Tree(tree.x + checkX, tree.y + checkY)
                    val diagonal = Tree(right.x - checkY, right.y + checkX)
                    val bottom = Tree(diagonal.x - checkX, diagonal.y - checkY)
                    trees.containsAll(listOf(right, bottom, diagonal))
                }
        }
    }
}

fun printTrees(trees: List<Tree>) {
    val maxX = trees.maxOf { it.x }
    val maxY = trees.maxOf { it.y }

    for (x in 0..maxX) {
        for (y in 0..maxY) {
            if (trees.contains(Tree(x, y))) {
                print("#")
            } else {
                print(".")
            }
        }
        println("")
    }
    println("")
    println("------------------------------------------------")
}

data class Tree(val x: Int, val y: Int)