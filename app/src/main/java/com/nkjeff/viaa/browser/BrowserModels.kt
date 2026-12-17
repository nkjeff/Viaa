package com.nkjeff.viaa.browser

data class BrowserBookmark(
    val title: String,
    val url: String,
    val createdAt: Long,
)

data class BrowserVisit(
    val title: String,
    val url: String,
    val visitedAt: Long,
)
