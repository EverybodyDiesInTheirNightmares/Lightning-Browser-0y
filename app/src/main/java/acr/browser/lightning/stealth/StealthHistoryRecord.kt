package acr.browser.lightning.stealth

import acr.browser.lightning.browser.history.HistoryRecord
import acr.browser.lightning.concurrency.AppCoroutineScope
import acr.browser.lightning.database.history.HistoryRepository
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * A history record that silently drops every visit while stealth mode is enabled.
 */
class StealthHistoryRecord @Inject constructor(
    private val stealthPreferences: StealthPreferences,
    private val historyRepository: HistoryRepository,
    private val appCoroutineScope: AppCoroutineScope,
) : HistoryRecord {

    override fun visit(title: String, url: String) {
        appCoroutineScope.launch {
            if (!stealthPreferences.isEnabled()) {
                historyRepository.visitHistoryEntry(url, title)
            }
        }
    }
}
