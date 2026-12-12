package acr.browser.lightning.browser.compose.sheets

import acr.browser.lightning.R
import acr.browser.lightning.stealth.HiddenEntry
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

/**
 * The hidden entry panel that is opened by typing the gate code into the search box.
 *
 * @param entries The currently configured entries.
 * @param onEntryClick Called with the URL of the entry that the user wants to open.
 * @param onEntryUpdated Called with the code and the new URL when the user edits an entry.
 * @param onDismiss Called when the panel is dismissed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddenEntriesSheet(
    entries: List<HiddenEntry>,
    exitTargetEnabled: Boolean,
    onExitTargetToggled: (Boolean) -> Unit,
    onEntryClick: (String) -> Unit,
    onEntryUpdated: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    var editingEntry by remember { mutableStateOf<HiddenEntry?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.stealth_hidden_entries_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(8.dp))
            entries.forEach { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEntryClick(entry.url) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = entry.code,
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = FontFamily.Monospace,
                    )
                    Spacer(Modifier.width(16.dp))
                    Text(
                        text = if (entry.url.isEmpty()) {
                            stringResource(R.string.stealth_hidden_entry_unset)
                        } else {
                            entry.url
                        },
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    TextButton(onClick = { editingEntry = entry }) {
                        Text(stringResource(R.string.stealth_action_edit))
                    }
                }
            }
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExitTargetToggled(!exitTargetEnabled) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.stealth_exit_target),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Switch(
                    checked = exitTargetEnabled,
                    onCheckedChange = { onExitTargetToggled(it) },
                )
            }
        }
    }

    editingEntry?.let { entry ->
        var draft by remember(entry.code) { mutableStateOf(entry.url) }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text(entry.code) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.stealth_hidden_entry_hint)) },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEntryUpdated(entry.code, draft)
                        editingEntry = null
                    }
                ) {
                    Text(stringResource(R.string.stealth_action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingEntry = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}
