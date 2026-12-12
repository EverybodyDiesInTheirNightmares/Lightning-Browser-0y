package acr.browser.lightning.stealth

import androidx.core.net.toUri

/**
 * A keyword that, when typed into the search box, opens [url] directly instead of searching for it.
 *
 * @param code The lowercase keyword that the user must type.
 * @param url The destination that should be loaded, empty if it has not been configured yet.
 */
data class HiddenEntry(
    val code: String,
    val url: String,
) {

    /**
     * The host of [url], or null if the URL is empty or has no host.
     */
    fun hostOrNull(): String? = url.toUri().host?.takeIf { it.isNotEmpty() }
}

/**
 * Adds a scheme to [raw] if it is missing so that it can be loaded by the WebView.
 */
internal fun normalizeUrl(raw: String): String {
    val trimmed = raw.trim()
    return when {
        trimmed.isEmpty() -> ""
        trimmed.startsWith("http://", ignoreCase = true) -> trimmed
        trimmed.startsWith("https://", ignoreCase = true) -> trimmed
        else -> "https://$trimmed"
    }
}

/**
 * Persists a list of [HiddenEntry] as a simple `code|url` line based format.
 */
object HiddenEntryCodec {

    fun encode(entries: List<HiddenEntry>): String =
        entries.joinToString(separator = "\n") { "${it.code}|${it.url}" }

    fun decode(raw: String): List<HiddenEntry> = raw.split('\n').mapNotNull { line ->
        val separator = line.indexOf('|')
        if (separator <= 0) return@mapNotNull null
        val code = line.substring(0, separator).trim().lowercase()
        if (code.isEmpty()) return@mapNotNull null
        HiddenEntry(code = code, url = normalizeUrl(line.substring(separator + 1)))
    }
}
