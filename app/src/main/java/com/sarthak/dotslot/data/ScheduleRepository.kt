package com.sarthak.dotslot.data

import android.content.Context

object ScheduleRepository {
    @Volatile
    private var cached: ScheduleData? = null

    fun load(context: Context): ScheduleData {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val json = context.assets.open("schedule.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            return ScheduleParser.parse(json).also { cached = it }
        }
    }
}
