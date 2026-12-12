package acr.browser.lightning.stealth

import acr.browser.lightning.preference.UserPreferencesDataStore
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reads and writes the stealth mode configuration.
 */
@Singleton
class StealthPreferences @Inject constructor(
    private val userPreferencesDataStore: UserPreferencesDataStore,
) {

    /**
     * True if history must not be recorded and cookies are only persisted for [hiddenEntries].
     */
    suspend fun isEnabled(): Boolean = userPreferencesDataStore.stealthModeEnabled.get()

    /**
     * The configured hidden entries. Falls back to [DEFAULT_ENTRIES] on first launch.
     */
    suspend fun hiddenEntries(): List<HiddenEntry> {
        val stored = HiddenEntryCodec.decode(userPreferencesDataStore.hiddenEntries.get())
        return stored.ifEmpty { DEFAULT_ENTRIES }
    }

    /**
     * Sets the destination for [code] and returns the updated entry list.
     */
    suspend fun updateEntry(code: String, url: String): List<HiddenEntry> {
        val normalized = normalizeUrl(url)
        val existing = hiddenEntries()
        val updated = if (existing.any { it.code == code }) {
            existing.map { if (it.code == code) it.copy(url = normalized) else it }
        } else {
            existing + HiddenEntry(code = code, url = normalized)
        }
        userPreferencesDataStore.hiddenEntries.set(HiddenEntryCodec.encode(updated))
        return updated
    }

    /**
     * The hosts whose cookies and login state survive an app restart.
     */
    suspend fun persistHosts(): Set<String> =
        hiddenEntries().mapNotNull { it.hostOrNull() }.toSet()

    companion object {

        /**
         * The code that opens the hidden entry panel.
         */
        const val GATE_CODE = "pppp"

        /**
         * The entries that exist before the user configures anything.
         */
        val DEFAULT_ENTRIES: List<HiddenEntry> = listOf(
            HiddenEntry(code = "mmmm", url = ""),
            HiddenEntry(code = "oooo", url = ""),
        )
    }
}
