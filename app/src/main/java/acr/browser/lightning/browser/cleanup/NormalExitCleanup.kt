package acr.browser.lightning.browser.cleanup

import acr.browser.lightning.log.Logger
import acr.browser.lightning.preference.UserPreferencesDataStore
import acr.browser.lightning.stealth.StealthCookieCleaner
import acr.browser.lightning.stealth.StealthPreferences
import acr.browser.lightning.utils.WebUtils
import javax.inject.Inject

/**
 * Exit cleanup that should run whenever the main browser process is exiting.
 */
class NormalExitCleanup @Inject constructor(
    private val userPreferencesDataStore: UserPreferencesDataStore,
    private val logger: Logger,
    private val webUtils: WebUtils,
    private val stealthPreferences: StealthPreferences,
    private val stealthCookieCleaner: StealthCookieCleaner,
) : ExitCleanup {
    override suspend fun cleanUp() {
        if (userPreferencesDataStore.clearCacheExit.get()) {
            webUtils.clearCache()
            logger.log(TAG, "Cache Cleared")
        }
        if (userPreferencesDataStore.clearHistoryExitEnabled.get()) {
            webUtils.clearHistory()
            logger.log(TAG, "History Cleared")
        }
        if (stealthPreferences.isEnabled()) {
            // Keep the login state of the hidden entries, drop everything else.
            stealthCookieCleaner.clearNonPersistedCookies()
            logger.log(TAG, "Cookies cleared except hidden entries")
        } else if (userPreferencesDataStore.clearCookiesExitEnabled.get()) {
            webUtils.clearCookies()
            logger.log(TAG, "Cookies Cleared")
        }
        if (userPreferencesDataStore.clearWebStorageExitEnabled.get()) {
            webUtils.clearWebStorage()
            logger.log(TAG, "WebStorage Cleared")
        }
    }

    companion object {
        const val TAG = "NormalExitCleanup"
    }
}
