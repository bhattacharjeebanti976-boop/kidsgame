package com.latencybustersstudio.candyslide

import kotlin.random.Random

/** Board: tiles 1..n*n-1, 0 = empty. Solved = 1,2,3,...,0 */
class Puzzle(val size: Int, shuffleMoves: Int) {
    var tiles = IntArray(size * size) { (it + 1) % (size * size) }
        private set
    var moves = 0
        private set
    private val history = ArrayDeque<IntArray>()

    init {
        // Shuffle by making random legal moves from the solved state => always solvable.
        var last = -1
        repeat(shuffleMoves) {
            val empty = tiles.indexOf(0)
            val options = neighbours(empty).filter { it != last }
            val pick = options[Random.nextInt(options.size)]
            tiles[empty] = tiles[pick]; tiles[pick] = 0
            last = empty
        }
        if (isSolved()) { // extremely unlikely, but make sure we start unsolved
            val e = tiles.indexOf(0); val n = neighbours(e)[0]
            tiles[e] = tiles[n]; tiles[n] = 0
        }
    }

    private fun neighbours(i: Int): List<Int> {
        val r = i / size; val c = i % size
        return buildList {
            if (r > 0) add(i - size)
            if (r < size - 1) add(i + size)
            if (c > 0) add(i - 1)
            if (c < size - 1) add(i + 1)
        }
    }

    /** Tap a tile: moves it (and the whole row/column of tiles between it and the gap). */
    fun tap(index: Int): Boolean {
        val empty = tiles.indexOf(0)
        val (r, c) = index / size to index % size
        val (er, ec) = empty / size to empty % size
        if (r != er && c != ec) return false
        if (index == empty) return false
        history.addLast(tiles.copyOf())
        val step = when {
            r == er -> if (c < ec) 1 else -1
            else -> if (r < er) size else -size
        }
        var cur = empty
        while (cur != index) {
            tiles[cur] = tiles[cur - step]
            cur -= step
        }
        tiles[index] = 0
        moves++
        return true
    }

    fun undo(): Boolean {
        val prev = history.removeLastOrNull() ?: return false
        tiles = prev
        if (moves > 0) moves--
        return true
    }

    fun isSolved(): Boolean {
        for (i in 0 until tiles.size - 1) if (tiles[i] != i + 1) return false
        return tiles.last() == 0
    }

    fun copyTiles(): IntArray = tiles.copyOf()
}

object Levels {
    fun sizeFor(level: Int) = when {
        level <= 5 -> 3
        level <= 15 -> 4
        else -> 5
    }
    fun shuffleFor(level: Int) = (30 + level * 12).coerceAtMost(400)
}
