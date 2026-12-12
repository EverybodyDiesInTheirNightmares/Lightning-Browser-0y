package acr.browser.lightning.browser.gesture

import android.os.SystemClock
import android.view.MotionEvent
import kotlin.math.abs

/**
 * Detects a fast double tap inside the bottom area of the screen and reports it.
 *
 * The first tap is never consumed, so web pages and the browser UI keep reacting to normal
 * touches. Only the second tap of the double tap is swallowed, which makes the gesture invisible
 * to the page and instantaneous for the user.
 *
 * @param density The display density used to convert the configured dp values into pixels.
 * @param onTriggered Invoked on the main thread as soon as the double tap is detected.
 */
class QuickExitTouchHandler(
    density: Float,
    private val onTriggered: () -> Unit,
) {

    private val hotZoneHeightPx = HOT_ZONE_HEIGHT_DP * density
    private val slopPx = SLOP_DP * density

    private var lastDownTime = 0L
    private var lastDownX = 0f
    private var lastDownY = 0f
    private var isSwallowingGesture = false
    private var isTriggered = false

    /**
     * Consumes [event] if it completes the double tap, false otherwise.
     *
     * @param contentBottomPx The y coordinate of the bottom edge of the visible content. It
     * excludes the keyboard, so the hot zone sits right above the keyboard while typing.
     */
    fun handle(event: MotionEvent, contentBottomPx: Int): Boolean {
        if (isTriggered) return true

        if (isSwallowingGesture) {
            when (event.actionMasked) {
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> isSwallowingGesture = false
                else -> Unit
            }
            return true
        }

        if (event.actionMasked != MotionEvent.ACTION_DOWN || contentBottomPx <= 0) {
            return false
        }

        val hotZoneBottom = contentBottomPx.toFloat()
        val hotZoneTop = hotZoneBottom - hotZoneHeightPx
        if (event.y < hotZoneTop || event.y > hotZoneBottom) {
            lastDownTime = 0L
            return false
        }

        val now = SystemClock.uptimeMillis()
        val elapsed = now - lastDownTime
        val isCloseEnough = abs(event.x - lastDownX) <= slopPx && abs(event.y - lastDownY) <= slopPx

        if (lastDownTime != 0L && elapsed in 0..DOUBLE_TAP_TIMEOUT_MS && isCloseEnough) {
            lastDownTime = 0L
            isSwallowingGesture = true
            isTriggered = true
            onTriggered()
            return true
        }

        lastDownTime = now
        lastDownX = event.x
        lastDownY = event.y
        return false
    }

    companion object {
        /**
         * The height of the hot zone measured from the bottom of the window.
         */
        private const val HOT_ZONE_HEIGHT_DP = 120f

        /**
         * The maximum time between the two taps.
         */
        private const val DOUBLE_TAP_TIMEOUT_MS = 260L

        /**
         * The maximum distance between the two taps.
         */
        private const val SLOP_DP = 80f
    }
}
