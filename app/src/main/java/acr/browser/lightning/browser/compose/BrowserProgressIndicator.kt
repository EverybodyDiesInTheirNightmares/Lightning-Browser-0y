package acr.browser.lightning.browser.compose

import acr.browser.lightning.browser.BrowserComposeState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A hairline loading indicator, like the thin bar at the top of the address bar in Via.
 */
@Composable
fun BrowserProgressIndicator(browserViewState: BrowserComposeState) {
    val progress = browserViewState.progress.coerceIn(0, 100)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        if (progress < 100 && progress > 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress / 100f)
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}
