package acr.browser.lightning.stealth

import acr.browser.lightning.concurrency.CoroutineDispatchers
import android.webkit.CookieManager
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Removes the cookies of every host visited in the session except the hidden entries, which keep
 * their session and therefore their login state.
 */
@Singleton
class StealthCookieCleaner @Inject constructor(
    private val stealthPreferences: StealthPreferences,
    private val stealthSessionTracker: StealthSessionTracker,
    private val coroutineDispatchers: CoroutineDispatchers,
) {

    suspend fun clearNonPersistedCookies() = withContext(coroutineDispatchers.io) {
        val persistedHosts = stealthPreferences.persistHosts()
        val hostsToClear = stealthSessionTracker.visitedHosts() - persistedHosts
        val cookieManager = CookieManager.getInstance()

        hostsToClear.forEach { host ->
            val url = "https://$host"
            val cookieHeader = cookieManager.getCookie(url).orEmpty()
            cookieHeader.split(';')
                .map { it.substringBefore('=').trim() }
                .filter { it.isNotEmpty() }
                .forEach { name ->
                    cookieManager.setCookie(url, "$name=; Max-Age=0; Path=/")
                }
        }
        cookieManager.flush()
    }
}
