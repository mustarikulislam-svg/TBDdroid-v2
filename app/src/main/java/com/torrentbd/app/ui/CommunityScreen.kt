package com.torrentbd.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.UiState

/** Unified Community Hub matching CommunityView.tsx: Forums | Requests | Mailbox in one sleek switcher. */
@Composable
fun CommunityScreen(state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    var section by remember { mutableIntStateOf(0) }

    LaunchedEffect(section) {
        when (section) {
            0 -> if (!state.forumsLoaded && !state.forumsLoading) vm.loadForums()
            1 -> if (state.requests.isEmpty() && !state.requestsLoading) vm.loadRequests(reset = true)
            2 -> if (!state.mailboxLoaded && !state.mailboxLoading) vm.loadMailbox()
        }
    }

    val options = remember {
        listOf(
            ConnectedOption(0, "Forums", Icons.Rounded.Forum),
            ConnectedOption(1, "Requests", Icons.Rounded.PostAdd),
            ConnectedOption(2, "Mailbox", Icons.Rounded.Mail),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Community",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onBackground,
                )
                Text(
                    text = "Forums, bounty requests, and private mailbox in one calm space",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
            ExpressiveConnectedGroup(
                options = options,
                selected = section,
                onSelect = { section = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (section) {
                0 -> ForumsScreen(state, vm, embedded = true)
                1 -> RequestsScreen(state, vm, embedded = true)
                else -> MailboxScreen(state, vm, embedded = true)
            }
        }
    }
}
