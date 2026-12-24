package com.torrentbd.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.UiState

/**
 * Unified Community Hub matching CommunityView.tsx:
 * Forums | Requests | Mailbox connected pill switcher with live badges and expressive spring transitions.
 */
@Composable
fun CommunityScreen(state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    val reduced = rememberReducedMotion()
    var section by remember { mutableIntStateOf(0) }
    var hideHeader by remember { mutableStateOf(false) }

    LaunchedEffect(section) {
        if (section != 2) hideHeader = false
        when (section) {
            0 -> if (!state.forumsLoaded && !state.forumsLoading) vm.loadForums()
            1 -> if (state.requests.isEmpty() && !state.requestsLoading) vm.loadRequests(reset = true)
            2 -> if (!state.mailboxLoaded && !state.mailboxLoading) vm.loadMailbox()
        }
    }

    val openRequestsCount = state.requests.size
    val unreadMailCount = state.mailboxThreads.count { it.unread }
    val options = remember(openRequestsCount, unreadMailCount) {
        listOf(
            ConnectedOption(0, "Forums", Icons.Outlined.Forum),
            ConnectedOption(1, "Requests", Icons.Outlined.PostAdd, badge = openRequestsCount),
            ConnectedOption(2, "Mailbox", Icons.Outlined.MailOutline, badge = unreadMailCount),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background),
        verticalArrangement = Arrangement.spacedBy(if (hideHeader) 0.dp else 14.dp),
    ) {
        if (!hideHeader) {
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
        }

        AnimatedContent(
            targetState = section,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                if (reduced) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    val dir = if (targetState >= initialState) 1 else -1
                    (slideInHorizontally(TbdMotion.standardSpatial()) { it / 8 * dir } +
                        fadeIn(TbdMotion.effects()) +
                        scaleIn(TbdMotion.standardSpatial(), initialScale = 0.98f)) togetherWith
                        (slideOutHorizontally(TbdMotion.standardSpatial()) { -it / 10 * dir } +
                            fadeOut(tween(120)))
                }
            },
            label = "communitySection",
        ) { target ->
            Box(modifier = Modifier.fillMaxSize()) {
                when (target) {
                    0 -> ForumsScreen(state, vm, embedded = true)
                    1 -> RequestsScreen(state, vm, embedded = true)
                    else -> MailboxScreen(
                        state = state,
                        vm = vm,
                        embedded = true,
                        onSubViewChanged = { active -> hideHeader = active },
                    )
                }
            }
        }
    }
}
