package acr.browser.lightning.browser.compose

import acr.browser.lightning.BrowserUiEvent
import acr.browser.lightning.R
import acr.browser.lightning.browser.BrowserComposeState
import acr.browser.lightning.browser.BrowserPresenter
import acr.browser.lightning.browser.menu.MenuSelection
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties

@Composable
fun BrowserOverflowMenu(presenter: BrowserPresenter, browserViewState: BrowserComposeState) {
    Box {
        var dropDownExpanded by remember { mutableStateOf(false) }
        IconButton(onClick = {
            dropDownExpanded = !dropDownExpanded
        }) {
            Icon(
                painter = painterResource(R.drawable.more),
                contentDescription = null
            )
        }
        DropdownMenu(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .defaultMinSize(minWidth = 168.dp),
            shape = RectangleShape,
            properties = PopupProperties(focusable = true, clippingEnabled = false),
            expanded = dropDownExpanded,
            onDismissRequest = { dropDownExpanded = false }
        ) {
            MenuEntry(R.string.action_new_tab) {
                presenter.onEvent(BrowserUiEvent.MenuClick(MenuSelection.NEW_TAB))
                dropDownExpanded = false
            }
            if (!browserViewState.isIncognito) {
                MenuEntry(R.string.action_incognito) {
                    presenter.onEvent(BrowserUiEvent.MenuClick(MenuSelection.NEW_INCOGNITO_TAB))
                    dropDownExpanded = false
                }
            }
            if (browserViewState.enableFullMenu) {
                MenuEntry(R.string.action_share) {
                    presenter.onEvent(BrowserUiEvent.MenuClick(MenuSelection.SHARE))
                    dropDownExpanded = false
                }
            }
            if (!browserViewState.isIncognito) {
                MenuEntry(R.string.action_history) {
                    presenter.onEvent(BrowserUiEvent.MenuClick(MenuSelection.HISTORY))
                    dropDownExpanded = false
                }
                MenuEntry(R.string.action_downloads) {
                    presenter.onEvent(BrowserUiEvent.MenuClick(MenuSelection.DOWNLOADS))
                    dropDownExpanded = false
                }
            }
            MenuEntry(R.string.action_find) {
                presenter.onEvent(BrowserUiEvent.MenuClick(MenuSelection.FIND))
                dropDownExpanded = false
            }
            if (browserViewState.enableFullMenu) {
                MenuEntry(R.string.action_copy) {
                    presenter.onEvent(BrowserUiEvent.MenuClick(MenuSelection.COPY_LINK))
                    dropDownExpanded = false
                }
                if (!browserViewState.isIncognito) {
                    MenuEntry(R.string.action_add_to_homescreen) {
                        presenter.onEvent(BrowserUiEvent.MenuClick(MenuSelection.ADD_TO_HOME))
                        dropDownExpanded = false
                    }
                }
            }
            MenuEntry(R.string.action_bookmarks) {
                presenter.onEvent(BrowserUiEvent.MenuClick(MenuSelection.BOOKMARKS))
                dropDownExpanded = false
            }
            if (browserViewState.enableFullMenu && !browserViewState.isIncognito) {
                MenuEntry(R.string.action_add_bookmark) {
                    presenter.onEvent(BrowserUiEvent.MenuClick(MenuSelection.ADD_BOOKMARK))
                    dropDownExpanded = false
                }
            }
            if (!browserViewState.isIncognito) {
                MenuEntry(R.string.settings) {
                    presenter.onEvent(BrowserUiEvent.MenuClick(MenuSelection.SETTINGS))
                    dropDownExpanded = false
                }
            }
        }
    }
}

@Composable
private fun MenuEntry(label: Int, onClick: () -> Unit) {
    DropdownMenuItem(
        modifier = Modifier.height(42.dp),
        text = {
            Text(
                text = stringResource(label),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        onClick = onClick
    )
}
