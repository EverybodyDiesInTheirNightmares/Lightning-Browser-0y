package acr.browser.lightning.utils

import javax.inject.Inject

/**
 * No-op version of the utility. Debug builds no longer bundle a leak detector.
 */
class LeakCanaryUtils @Inject constructor() {

    /**
     * Setup LeakCanary
     */
    fun setup() = Unit
}
