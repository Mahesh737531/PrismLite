package com.prismlite.app.model

import android.content.Context

data class StreamProfile(val name: String, val url: String, val key: String)

object ProfileStore {
    private const val PREFS = "prismlite_profiles"

    private fun enc(s: String): String =
        s.replace("%", "%25").replace("|", "%7C").replace("\n", "%0A")

    private fun dec(s: String): String =
        s.replace("%0A", "\n").replace("%7C", "|").replace("%25", "%")

    fun list(context: Context): List<StreamProfile> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("items", "") ?: ""
        return raw.split("\n").filter { it.isNotBlank() }.mapNotNull { line ->
            val p = line.split("|")
            if (p.size < 3) null else StreamProfile(dec(p[0]), dec(p[1]), dec(p[2]))
        }
    }

    fun save(context: Context, profiles: List<StreamProfile>) {
        val raw = profiles.joinToString("\n") { "${enc(it.name)}|${enc(it.url)}|${enc(it.key)}" }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("items", raw).apply()
    }

    fun add(context: Context, profile: StreamProfile) {
        val existing = list(context).filterNot { it.url == profile.url && it.key == profile.key }
        save(context, (listOf(profile) + existing).take(10))
    }

    fun remove(context: Context, profile: StreamProfile) {
        save(context, list(context).filterNot { it.url == profile.url && it.key == profile.key })
    }
}
