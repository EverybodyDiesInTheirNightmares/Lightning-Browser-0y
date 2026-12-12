package acr.browser.lightning.stealth

import javax.inject.Inject

/**
 * The outcome of resolving user input against the configured secret codes.
 */
sealed interface StealthCodeResult {

    /**
     * The user typed the gate code, so the hidden entry panel should be shown.
     */
    data class HiddenGate(val entries: List<HiddenEntry>) : StealthCodeResult

    /**
     * The user typed the code of a hidden entry, so [url] should be loaded.
     */
    data class Navigate(val url: String) : StealthCodeResult
}

/**
 * Resolves the text typed into the search box against the configured secret codes.
 */
class StealthCodeHandler @Inject constructor(
    private val stealthPreferences: StealthPreferences,
) {

    /**
     * Returns the matching [StealthCodeResult], or null if the input is a normal search.
     */
    suspend fun resolve(input: String): StealthCodeResult? {
        if (!stealthPreferences.isEnabled()) return null
        val code = input.trim().lowercase()
        if (code.isEmpty() || code.contains(' ') || code.contains('.')) return null

        val entries = stealthPreferences.hiddenEntries()
        if (code == StealthPreferences.GATE_CODE) {
            return StealthCodeResult.HiddenGate(entries)
        }
        return entries.firstOrNull { it.code == code }
            ?.let { StealthCodeResult.Navigate(it.url) }
    }
}
