package acr.browser.lightning.browser

import acr.browser.lightning.IncognitoBrowserActivity
import acr.browser.lightning.browser.cleanup.ExitCleanup
import acr.browser.lightning.concurrency.AppCoroutineScope
import acr.browser.lightning.di.IncognitoMode
import acr.browser.lightning.download.FileDownloader
import acr.browser.lightning.download.PendingDownload
import acr.browser.lightning.extensions.copyToClipboard
import acr.browser.lightning.log.Logger
import acr.browser.lightning.preference.UserPreferencesDataStore
import acr.browser.lightning.settings.activity.SettingsActivity
import acr.browser.lightning.shortcuts.ShortcutGenerator
import acr.browser.lightning.utils.IntentUtils
import android.app.ActivityManager
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import android.widget.Toast
import acr.browser.lightning.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import javax.inject.Inject
import kotlin.system.exitProcess

/**
 * The navigator implementation.
 */
class BrowserNavigator @Inject constructor(
    private val activity: FragmentActivity,
    private val clipboardManager: ClipboardManager,
    private val logger: Logger,
    private val exitCleanup: ExitCleanup,
    @IncognitoMode private val incognitoMode: Boolean,
    private val activityManager: ActivityManager,
    private val appCoroutineScope: AppCoroutineScope,
    private val fileDownloader: FileDownloader,
    private val intentUtils: IntentUtils,
    private val shortcutGenerator: ShortcutGenerator,
    private val userPreferencesDataStore: UserPreferencesDataStore,
) : BrowserContract.Navigator {

    private var isExiting = false

    override fun openSettings() {
        activity.startActivity(Intent(activity, SettingsActivity::class.java))
    }

    override fun sharePage(url: String, title: String?) {
        intentUtils.shareUrl(url, title)
    }

    override fun copyPageLink(url: String) {
        clipboardManager.copyToClipboard(url)
    }

    override suspend fun closeBrowser() {
        exitCleanup.cleanUp()
        if (incognitoMode) {
            activityManager.appTasks
                .first { it.taskInfo?.topActivity?.className == IncognitoBrowserActivity::class.java.name }
                .finishAndRemoveTask()
        } else {
            activity.finish()
        }
    }

    override suspend fun exitImmediately() {
        if (isExiting) return
        isExiting = true

        // Bring the target app up first while we still have the foreground launch privilege,
        // then drop the browser task so the user lands directly in that app.
        if (userPreferencesDataStore.exitToTargetAppEnabled.get()) {
            launchTargetApp()
        }

        activity.finishAndRemoveTask()
        appCoroutineScope.launch {
            runCatching { exitCleanup.cleanUp() }
            // Give the system a moment to bring the target app forward before the process dies.
            delay(300.milliseconds)
            exitProcess(0)
        }
    }

    /**
     * Launches [TARGET_PACKAGE] if it is installed, otherwise the browser simply goes away and
     * the system reveals the previously used task.
     */
    private fun launchTargetApp() {
        val packageManager = activity.packageManager
        val launchIntent = runCatching {
            packageManager.getLaunchIntentForPackage(TARGET_PACKAGE)
        }.getOrNull() ?: runCatching {
            val deepLink = Intent(Intent.ACTION_VIEW, TARGET_DEEP_LINK.toUri())
            val resolved = packageManager.resolveActivity(deepLink, PackageManager.MATCH_DEFAULT_ONLY)
            if (resolved?.activityInfo?.packageName != activity.packageName) deepLink else null
        }.getOrNull() ?: run {
            Toast.makeText(activity, R.string.target_app_missing, Toast.LENGTH_SHORT).show()
            return
        }

        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        runCatching { activity.startActivity(launchIntent) }
    }

    override fun addToHomeScreen(url: String, title: String, favicon: Bitmap?): Boolean {
        logger.log(TAG, "Creating shortcut: $title $url")
        return shortcutGenerator.createShortcut(url, title, favicon)
    }

    override fun download(pendingDownload: PendingDownload) {
        appCoroutineScope.launch {
            fileDownloader.download(pendingDownload)
        }
    }

    override fun backgroundBrowser() {
        if (incognitoMode) {
            appCoroutineScope.launch {
                exitCleanup.cleanUp()
                activityManager.appTasks
                    .first { it.taskInfo?.topActivity?.className == IncognitoBrowserActivity::class.java.name }
                    .finishAndRemoveTask()
            }
        } else {
            activity.moveTaskToBack(true)
        }
    }

    override fun launchIncognito(url: String?) {
        IncognitoBrowserActivity.launch(activity, url)
    }

    companion object {
        private const val TAG = "BrowserNavigator"

        /**
         * The application that is opened when the user leaves the browser.
         */
        private const val TARGET_PACKAGE = "com.taobao.taobao"

        /**
         * Deep link used when the launch intent of [TARGET_PACKAGE] cannot be resolved.
         */
        private const val TARGET_DEEP_LINK = "taobao://m.taobao.com/"
    }

}
