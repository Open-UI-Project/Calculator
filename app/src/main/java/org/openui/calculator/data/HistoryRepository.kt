package org.openui.calculator.data

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val rawValue: Double,
    val timestamp: Long,
) {
    companion object {
        const val MAX_ENTRIES = 250
    }
}

/**
 * History lives only in a local SharedPreferences file (JSON).
 * No network, no cloud, no analytics.
 */
class HistoryRepository(private val preferences: SharedPreferences) {

    private val key = "history_v1"

    fun load(): List<HistoryEntry> {
        val raw = preferences.getString(key, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        HistoryEntry(
                            id = item.optLong("id", index.toLong()),
                            expression = item.optString("expression"),
                            result = item.optString("result"),
                            rawValue = item.optDouble("rawValue", 0.0),
                            timestamp = item.optLong("timestamp", 0L),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(entries: List<HistoryEntry>) {
        val array = JSONArray()
        entries.take(HistoryEntry.MAX_ENTRIES).forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("expression", entry.expression)
                    put("result", entry.result)
                    put("rawValue", entry.rawValue)
                    put("timestamp", entry.timestamp)
                },
            )
        }
        preferences.edit().putString(key, array.toString()).apply()
    }
}
