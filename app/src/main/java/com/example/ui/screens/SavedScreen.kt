package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TroubleshootingCodeEntity
import com.example.ui.components.CodeResultCard
import com.example.ui.components.EmptyDiagnosticState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    bookmarkedCodes: List<TroubleshootingCodeEntity>,
    recentCodes: List<TroubleshootingCodeEntity>,
    isDark: Boolean,
    selectedCodeId: Int?,
    onCodeClick: (TroubleshootingCodeEntity) -> Unit,
    onBookmarkToggle: (TroubleshootingCodeEntity) -> Unit,
    onClearRecentHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Saved & Field History",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Stored offline in device SQLite database",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("${stringResource(R.string.tab_bookmarked)} (${bookmarkedCodes.size})") },
                modifier = Modifier.testTag("saved_tab_bookmarks")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("${stringResource(R.string.tab_recent)} (${recentCodes.size})") },
                modifier = Modifier.testTag("saved_tab_recent")
            )
        }

        val activeList = if (selectedTab == 0) bookmarkedCodes else recentCodes

        if (selectedTab == 1 && recentCodes.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onClearRecentHistory,
                    modifier = Modifier.testTag("clear_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text(stringResource(R.string.clear_history))
                }
            }
        }

        if (activeList.isEmpty()) {
            EmptyDiagnosticState(
                icon = if (selectedTab == 0) Icons.Filled.Bookmarks else Icons.Filled.History,
                title = stringResource(
                    if (selectedTab == 0) R.string.saved_empty_bookmarks else R.string.saved_empty_recent
                ),
                body = stringResource(
                    if (selectedTab == 0) R.string.saved_empty_bookmarks_desc else R.string.saved_empty_recent_desc
                )
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = activeList,
                    key = { "${selectedTab}_${it.id}" }
                ) { codeItem ->
                    CodeResultCard(
                        codeItem = codeItem,
                        isDark = isDark,
                        isSelected = codeItem.id == selectedCodeId,
                        onClick = { onCodeClick(codeItem) },
                        onBookmarkToggle = { onBookmarkToggle(codeItem) }
                    )
                }
            }
        }
    }
}
