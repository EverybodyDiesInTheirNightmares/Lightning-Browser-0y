package acr.browser.lightning.stealth

import androidx.core.net.toUri
import java.util.Collections
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remembers which hosts were visited during the current session so that their cookies can be
 * removed on exit, except for the hosts that must keep their login state.
 */
@Singleton
class StealthSessionTracker @Inject constructor() {

    private val visitedHosts = Collections.synchronizedSet(mutableSetOf<String>())

    fun record(url: String) {
        url.toUri().host?.takeIf { it.isNotEmpty() }?.let { visitedHosts.add(it) }
    }

    fun visitedHosts(): Set<String> = visitedHosts.toSet()
}
