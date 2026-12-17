package com.nkjeff.viaa.browser

import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** Converts address-bar input into an HTTP(S) URL or a search URL. */
object BrowserUrlResolver {
    private const val SEARCH_URL = "https://duckduckgo.com/?q="

    private val domainPattern = Regex(
        "^(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,}(?::\\d{1,5})?(?:[/\\?#].*)?$",
    )
    private val ipv4Pattern = Regex(
        "^(?:\\d{1,3}\\.){3}\\d{1,3}(?::\\d{1,5})?(?:[/\\?#].*)?$",
    )

    fun resolve(input: String): String? {
        val value = input.trim()
        if (value.isEmpty()) return null

        val lower = value.lowercase()
        if (lower.startsWith("https://") || lower.startsWith("http://")) {
            return value.takeIf(::isValidHttpUrl) ?: search(value)
        }

        if (!value.any(Char::isWhitespace) && isBareHostOrUrl(value)) {
            val candidate = "https://$value"
            return candidate.takeIf(::isValidHttpUrl) ?: search(value)
        }

        return search(value)
    }

    private fun isBareHostOrUrl(value: String): Boolean {
        val hostPart = value.substringBefore('/')
        return domainPattern.matches(value) ||
            ipv4Pattern.matches(value) ||
            hostPart.equals("localhost", ignoreCase = true) ||
            hostPart.startsWith("localhost:", ignoreCase = true)
    }

    private fun isValidHttpUrl(value: String): Boolean = runCatching {
        val uri = URI(value)
        (uri.scheme.equals("http", ignoreCase = true) ||
            uri.scheme.equals("https", ignoreCase = true)) &&
            !uri.host.isNullOrBlank()
    }.getOrDefault(false)

    private fun search(query: String): String =
        SEARCH_URL + URLEncoder.encode(query, StandardCharsets.UTF_8)
}
