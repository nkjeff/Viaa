package com.nkjeff.viaa.browser

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Local-only persistence for bookmarks and a small, bounded history list. */
class BrowserRepository(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    @Synchronized
    fun getBookmarks(): List<BrowserBookmark> = readArray(KEY_BOOKMARKS).toBookmarks()

    @Synchronized
    fun isBookmarked(url: String): Boolean = getBookmarks().any { it.url == url }

    @Synchronized
    fun addBookmark(title: String, url: String) {
        if (!url.isHttpUrl()) return
        val items = getBookmarks().filterNot { it.url == url }.toMutableList()
        items.add(
            0,
            BrowserBookmark(
                title = title.ifBlank { url },
                url = url,
                createdAt = System.currentTimeMillis(),
            ),
        )
        writeArray(KEY_BOOKMARKS, items.toBookmarksJsonArray())
    }

    @Synchronized
    fun removeBookmark(url: String) {
        writeArray(KEY_BOOKMARKS, getBookmarks().filterNot { it.url == url }.toBookmarksJsonArray())
    }

    @Synchronized
    fun getHistory(): List<BrowserVisit> = readArray(KEY_HISTORY).toVisits()

    @Synchronized
    fun addVisit(title: String, url: String) {
        if (!url.isHttpUrl()) return
        val visits = getHistory().filterNot { it.url == url }.toMutableList()
        visits.add(
            0,
            BrowserVisit(
                title = title.ifBlank { url },
                url = url,
                visitedAt = System.currentTimeMillis(),
            ),
        )
        writeArray(KEY_HISTORY, visits.take(MAX_HISTORY).toVisitsJsonArray())
    }

    @Synchronized
    fun clearHistory() {
        preferences.edit().remove(KEY_HISTORY).apply()
    }

    private fun readArray(key: String): JSONArray = runCatching {
        JSONArray(preferences.getString(key, "[]"))
    }.getOrDefault(JSONArray())

    private fun writeArray(key: String, value: JSONArray) {
        preferences.edit().putString(key, value.toString()).apply()
    }

    private fun JSONArray.toBookmarks(): List<BrowserBookmark> = buildList {
        for (index in 0 until length()) {
            val item = optJSONObject(index) ?: continue
            val url = item.optString("url")
            if (!url.isHttpUrl()) continue
            add(
                BrowserBookmark(
                    title = item.optString("title", url).ifBlank { url },
                    url = url,
                    createdAt = item.optLong("createdAt"),
                ),
            )
        }
    }

    private fun JSONArray.toVisits(): List<BrowserVisit> = buildList {
        for (index in 0 until length()) {
            val item = optJSONObject(index) ?: continue
            val url = item.optString("url")
            if (!url.isHttpUrl()) continue
            add(
                BrowserVisit(
                    title = item.optString("title", url).ifBlank { url },
                    url = url,
                    visitedAt = item.optLong("visitedAt"),
                ),
            )
        }
    }

    private fun List<BrowserBookmark>.toBookmarksJsonArray(): JSONArray = JSONArray().also { array ->
        forEach { bookmark ->
            array.put(
                JSONObject()
                    .put("title", bookmark.title)
                    .put("url", bookmark.url)
                    .put("createdAt", bookmark.createdAt),
            )
        }
    }

    private fun List<BrowserVisit>.toVisitsJsonArray(): JSONArray = JSONArray().also { array ->
        forEach { visit ->
            array.put(
                JSONObject()
                    .put("title", visit.title)
                    .put("url", visit.url)
                    .put("visitedAt", visit.visitedAt),
            )
        }
    }

    private fun String.isHttpUrl(): Boolean = startsWith("https://", ignoreCase = true) ||
        startsWith("http://", ignoreCase = true)

    private companion object {
        const val PREFERENCES_NAME = "viaa_browser_data"
        const val KEY_BOOKMARKS = "bookmarks"
        const val KEY_HISTORY = "history"
        const val MAX_HISTORY = 100
    }
}
