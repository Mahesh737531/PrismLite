package com.prismlite.app.model

import android.content.Context

object StreamHistory {
    private const val PREFS = "prismlite_history"

    fun add(context: Context, entry: String) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val list = (p.getString("entries", "") ?: "")
            .split("\n")
            .filter { it.isNotBlank() }
            .toMutableList()
        list.add(0, entry)
        val count = p.getInt("count", 0) + 1
        p.edit()
            .putString("entries", list.take(10).joinToString("\n"))
            .putInt("count", count)
            .apply()
    }

    fun count(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("count", 0)

    fun list(context: Context): List<String> {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return (p.getString("entries", "") ?: "")
            .split("\n")
            .filter { it.isNotBlank() }
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("entries", "")
            .putInt("count", 0)
            .apply()
    }
}
