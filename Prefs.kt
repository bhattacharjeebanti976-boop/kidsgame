package com.latencybustersstudio.candyslide

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("puzzle", Context.MODE_PRIVATE)
    var level: Int
        get() = sp.getInt("level", 1)
        set(v) = sp.edit().putInt("level", v).apply()
    fun best(level: Int): Int = sp.getInt("best_$level", Int.MAX_VALUE)
    fun saveBest(level: Int, moves: Int) {
        if (moves < best(level)) sp.edit().putInt("best_$level", moves).apply()
    }
}
