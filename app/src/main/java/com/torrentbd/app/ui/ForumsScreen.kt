package com.torrentbd.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PersonAddAlt
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.torrentbd.app.ForumBoard
import com.torrentbd.app.ForumPost
import com.torrentbd.app.ForumSection
import com.torrentbd.app.ForumTopicPage
import com.torrentbd.app.ForumTopicSummary
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.R
import com.torrentbd.app.Tbd
import com.torrentbd.app.UiState

/**
 * Forum index matching CommunityView.tsx pixel-for-pixel:
 *  - Rounded-[28dp] hairline-divided Latest Discussions card
 *  - Rounded-[24dp] tonal Forum Section cards with group caption, bold title, description & mono topic count
 */
@Composable
fun ForumsScreen(state: UiState, vm: MainViewModel, embedded: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    val forums = state.forums
    val view = LocalView.current
    when {
        forums == null && state.forumsLoading -> {
            LoadingScreen("Loading forums…")
        }

        forums == null -> {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = state.error ?: "Could not load the forums.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        view.tickHaptic()
                        vm.loadForums(force = true)
                    },
                    shape = TbdPillShape,
                ) { Text("Retry") }
            }
        }

        else -> {
            LazyColumn(
                state = rememberScrollToTopListState(),
                modifier = Modifier
                    .fillMaxSize()
                    .background(scheme.background),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (embedded) 4.dp else 12.dp,
                    bottom = if (embedded) 112.dp else 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (!embedded) {
                    item {
                        TbdHeroHeader(
                            title = stringResource(R.string.nav_forums),
                            icon = Icons.Outlined.Forum,
                            modifier = Modifier.staggeredAppear(0),
                        )
                    }
                } else {
                    item(key = "embedded-forums-toolbar") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${forums.groups.sumOf { it.sections.size }} sections across ${forums.groups.size} categories",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = MonoFontFamily,
                                color = scheme.onSurfaceVariant,
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(scheme.surfaceContainerHigh)
                                    .clickable(enabled = !state.forumsLoading) {
                                        view.tickHaptic()
                                        vm.loadForums(force = true)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (state.forumsLoading) {
                                    ExpressiveLoader(size = 16.dp, contained = false)
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = "Refresh forums",
                                        tint = scheme.onSurface,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (forums.latest.isNotEmpty()) {
                    item(key = "latest-discussions") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Latest Discussions",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onBackground,
                            )
                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = scheme.surfaceContainerLowest,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, scheme.outlineVariant.copy(alpha = 0.24f), RoundedCornerShape(28.dp)),
                            ) {
                                Column(Modifier.fillMaxWidth()) {
                                    forums.latest.forEachIndexed { index, topic ->
                                        if (index > 0) {
                                            HorizontalDivider(
                                                color = scheme.outlineVariant.copy(alpha = 0.28f),
                                                modifier = Modifier.padding(horizontal = 20.dp),
                                            )
                                        }
                                        ForumTopicRow(
                                            topic = topic,
                                            modifier = Modifier.staggeredAppear(index),
                                        ) {
                                            view.tickHaptic()
                                            vm.openForumTopic(topic.id, topic.title)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                forums.groups.forEach { group ->
                    item(key = "group-${group.title}") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = group.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onBackground,
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                group.sections.forEachIndexed { index, section ->
                                    ForumSectionCard(
                                        groupLabel = group.title,
                                        section = section,
                                        modifier = Modifier.staggeredAppear(index),
                                    ) {
                                        view.tickHaptic()
                                        vm.openForum(section.id, section.title)
                                    }
                                }
                            }
                        }
                    }
                }

                if (forums.latest.isEmpty() && forums.groups.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = scheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "The forum index came back empty. Tap refresh to reload.",
                                modifier = Modifier.padding(24.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        FilledTonalButton(
                            onClick = {
                                view.tickHaptic()
                                vm.loadForums(force = true)
                            },
                            shape = TbdPillShape,
                        ) {
                            Text(if (state.forumsLoading) "Refreshing…" else "Refresh forums")
                        }
                    }
                }
            }
        }
    }
}

/** One forum section's topic list styled with rounded-[28dp] hairline-divided surface. */
@Composable
fun ForumBoardScreen(
    state: UiState,
    vm: MainViewModel,
    board: ForumBoard? = state.forumBoard,
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    var showNewTopic by remember { mutableStateOf(false) }
    LaunchedEffect(state.forumReplyVersion) {
        if (state.forumReplyVersion > 0) showNewTopic = false
    }
    when {
        board == null && state.forumBoardLoading -> {
            LoadingScreen("Loading topics…")
        }

        board == null -> {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = state.error ?: "Could not load this forum section.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = vm::retryForumBoard, shape = TbdPillShape) { Text("Retry") }
            }
        }

        else -> {
            LazyColumn(
                state = rememberScrollToTopListState(),
                modifier = Modifier
                    .fillMaxSize()
                    .background(scheme.background),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 124.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = board.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = scheme.onBackground,
                            )
                            Text(
                                text = "${board.topics.size} topics on this page",
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = { showNewTopic = true },
                            enabled = !state.forumReplyPosting,
                            shape = TbdPillShape,
                        ) { Text("New topic", fontWeight = FontWeight.SemiBold) }
                    }
                }

                if (board.topics.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = scheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "No topics on this page.",
                                modifier = Modifier.padding(24.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    item(key = "board-topics") {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = scheme.surfaceContainerLowest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, scheme.outlineVariant.copy(alpha = 0.24f), RoundedCornerShape(28.dp)),
                        ) {
                            Column(Modifier.fillMaxWidth()) {
                                board.topics.forEachIndexed { index, topic ->
                                    if (index > 0) {
                                        HorizontalDivider(
                                            color = scheme.outlineVariant.copy(alpha = 0.28f),
                                            modifier = Modifier.padding(horizontal = 20.dp),
                                        )
                                    }
                                    ForumTopicRow(
                                        topic = topic,
                                        modifier = Modifier.staggeredAppear(index),
                                    ) {
                                        view.tickHaptic()
                                        vm.openForumTopic(topic.id, topic.title)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        FilledTonalButton(
                            onClick = vm::retryForumBoard,
                            enabled = !state.forumBoardLoading,
                            shape = TbdPillShape,
                        ) {
                            Text(if (state.forumBoardLoading) "Loading…" else "Refresh")
                        }
                    }
                }
            }
        }
    }
    if (showNewTopic && board != null) {
        NewTopicDialog(
            board = board,
            state = state,
            vm = vm,
            onDismiss = { if (!state.forumReplyPosting) showNewTopic = false },
        )
    }
}

@Composable
private fun NewTopicDialog(board: ForumBoard, state: UiState, vm: MainViewModel, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf(TextFieldValue("")) }
    var notify by remember { mutableStateOf(true) }
    val busy = state.forumReplyPosting
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = {
            Text(
                text = "New topic in ${board.title}",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = { Text("Topic title") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy,
                )
                BbCodeToolbar(
                    onWrap = { open, close, hint ->
                        draft = applyBbCode(draft, open, close, hint)
                    },
                    enabled = !busy,
                )
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Post body (BBCode supported)") },
                    minLines = 4,
                    maxLines = 8,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = notify,
                        onCheckedChange = { notify = it },
                        enabled = !busy,
                    )
                    Text(
                        text = "Receive notifications for replies",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                BbPreviewPanel(state, vm)
                if (busy) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ExpressiveLoader(size = 16.dp, contained = false)
                        Spacer(Modifier.width(8.dp))
                        Text("Posting topic…", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { vm.createForumTopic(board.id, title.trim(), draft.text, notify) },
                enabled = !busy && title.isNotBlank() && draft.text.isNotBlank(),
                shape = TbdPillShape,
            ) { Text(if (busy) "Posting…" else "Create topic") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy, shape = TbdPillShape) { Text("Cancel") }
        },
    )
}

/**
 * Expressive Forum Topic Viewer matching CommunityView.tsx:232-379:
 *  - Pill Follow / Save controls with hollow icons
 *  - Rounded-[28dp] hero title card
 *  - Rounded-[26dp] post cards with ExpressiveAvatar (SOFT_BURST for OP, SQUIRCLE for replies),
 *    pill Upvote + circular Quote icon button, rounded-[16dp] tonal quote box, relaxed typography
 *  - Rounded-[26dp] tonal BBCode reply composer card
 */
@Composable
fun ForumTopicScreen(
    state: UiState,
    vm: MainViewModel,
    topic: ForumTopicPage? = state.forumTopic,
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    val uri = LocalUriHandler.current
    var draft by remember(topic?.id) { mutableStateOf(TextFieldValue("")) }
    var tagQuoted by remember(topic?.id) { mutableStateOf(false) }
    var taggedUsers by remember(topic?.id) { mutableStateOf("") }
    var followReply by remember(topic?.id) { mutableStateOf(false) }
    var reportPost by remember(topic?.id) { mutableStateOf<ForumPost?>(null) }
    var tagPost by remember(topic?.id) { mutableStateOf<ForumPost?>(null) }
    LaunchedEffect(state.forumReplyVersion) {
        if (state.forumReplyVersion > 0) {
            draft = TextFieldValue("")
            tagQuoted = false
            taggedUsers = ""
            followReply = false
        }
    }
    when {
        topic == null && state.forumTopicLoading -> {
            LoadingScreen("Loading posts…")
        }

        topic == null -> {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = state.error ?: "Could not load this topic.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = vm::retryForumTopic, shape = TbdPillShape) { Text("Retry") }
            }
        }

        else -> {
            LazyColumn(
                state = rememberScrollToTopListState(),
                modifier = Modifier
                    .fillMaxSize()
                    .background(scheme.background),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 124.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Action Pill Bar (Follow / Save)
                item(key = "topic-controls") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val followBusy = state.forumActionBusy == "follow:${topic.id}"
                        val bookmarkBusy = state.forumActionBusy == "bookmark:${topic.id}"
                        if (topic.extra.followed) {
                            Button(
                                onClick = {
                                    view.toggleHaptic()
                                    vm.toggleForumTopicFlag(true)
                                },
                                enabled = state.forumActionBusy.isBlank(),
                                shape = TbdPillShape,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (followBusy) "Updating…" else "Following", fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    view.toggleHaptic()
                                    vm.toggleForumTopicFlag(true)
                                },
                                enabled = state.forumActionBusy.isBlank(),
                                shape = TbdPillShape,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsNone,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (followBusy) "Updating…" else "Follow", fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        if (topic.extra.bookmarked) {
                            Button(
                                onClick = {
                                    view.toggleHaptic()
                                    vm.toggleForumTopicFlag(false)
                                },
                                enabled = state.forumActionBusy.isBlank(),
                                shape = TbdPillShape,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.BookmarkAdded,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (bookmarkBusy) "Updating…" else "Saved", fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    view.toggleHaptic()
                                    vm.toggleForumTopicFlag(false)
                                },
                                enabled = state.forumActionBusy.isBlank(),
                                shape = TbdPillShape,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (bookmarkBusy) "Updating…" else "Save", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // Rounded-[28dp] Hero Topic Title Card
                item(key = "topic-hero") {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = scheme.surfaceContainerLowest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.24f), RoundedCornerShape(28.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Forum Discussion · ${topic.posts.size} posts",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.primary,
                            )
                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = scheme.onSurface,
                                lineHeight = 30.sp,
                            )
                        }
                    }
                }

                // Expressive Post Cards
                itemsIndexed(topic.posts, key = { _, post -> post.id }) { index, post ->
                    val doneKey = "fvote:${topic.id}:${post.id}"
                    val upvoted = doneKey in state.actionDone
                    val votable = post.id in topic.extra.votablePostIds || upvoted
                    val isOp = index == 0 && topic.page <= 1
                    ForumPostCard(
                        post = post,
                        isOp = isOp,
                        upvoted = upvoted,
                        votable = votable,
                        voting = state.forumActionBusy == "vote:${post.id}",
                        canReply = topic.extra.canReply && !state.forumReplyPosting,
                        actionsEnabled = state.forumActionBusy.isBlank(),
                        onUpvote = {
                            view.confirmHaptic()
                            vm.voteForumPost(post.id)
                        },
                        onQuote = {
                            view.tickHaptic()
                            draft = prependToDraft(draft, bbQuoteBlock(post))
                            vm.dismissBbPreview()
                        },
                        onTag = { tagPost = post },
                        onReport = { reportPost = post },
                        modifier = Modifier.staggeredAppear(index),
                    )
                }

                if (topic.posts.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = scheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "This topic has no readable posts.",
                                modifier = Modifier.padding(20.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Rounded-[26dp] Tonal Reply Composer
                item(key = "reply-composer") {
                    if (topic.extra.canReply) {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = scheme.surfaceContainerLowest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, scheme.outlineVariant.copy(alpha = 0.28f), RoundedCornerShape(26.dp)),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Reply to this topic",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.primary,
                                )
                                BbCodeToolbar(
                                    onWrap = { open, close, hint ->
                                        draft = applyBbCode(draft, open, close, hint)
                                    },
                                    enabled = !state.forumReplyPosting,
                                )
                                OutlinedTextField(
                                    value = draft,
                                    onValueChange = { draft = it },
                                    placeholder = { Text("Write a helpful reply… (BBCode supported)") },
                                    minLines = 3,
                                    maxLines = 8,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !state.forumReplyPosting,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = tagQuoted,
                                        onCheckedChange = { tagQuoted = it },
                                        enabled = !state.forumReplyPosting,
                                    )
                                    Text(
                                        text = "Tag quoted users",
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (tagQuoted) {
                                    OutlinedTextField(
                                        value = taggedUsers,
                                        onValueChange = { taggedUsers = it },
                                        label = { Text("Usernames to tag (comma separated)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !state.forumReplyPosting,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = followReply,
                                        onCheckedChange = { followReply = it },
                                        enabled = !state.forumReplyPosting,
                                    )
                                    Text(
                                        text = "Notify me of replies to this topic",
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                BbPreviewPanel(state, vm)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { vm.previewBbcode(draft.text) },
                                        enabled = !state.bbPreviewLoading &&
                                            draft.text.isNotBlank() && !state.forumReplyPosting,
                                        shape = TbdPillShape,
                                    ) { Text("Preview") }
                                    Spacer(Modifier.weight(1f))
                                    Button(
                                        onClick = {
                                            vm.postForumReply(
                                                draft.text,
                                                tagQuoted,
                                                followReply,
                                                taggedUsers.trim(),
                                            )
                                        },
                                        enabled = !state.forumReplyPosting && draft.text.isNotBlank(),
                                        shape = TbdPillShape,
                                    ) {
                                        if (state.forumReplyPosting) {
                                            ExpressiveLoader(size = 14.dp, contained = false)
                                            Spacer(Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = if (state.forumReplyPosting) "Posting…" else "Post reply",
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = scheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "You cannot reply to this topic (it may be locked, or your account lacks permission).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant,
                                )
                                OutlinedButton(
                                    onClick = {
                                        runCatching { uri.openUri(Tbd.forumTopicUrl(topic.id)) }
                                    },
                                    shape = TbdPillShape,
                                ) { Text("Open in browser") }
                            }
                        }
                    }
                }
            }
        }
    }

    tagPost?.let { post ->
        var usernames by remember(post.id) { mutableStateOf("") }
        val busy = state.forumActionBusy == "tag:${post.id}"
        AlertDialog(
            onDismissRequest = { if (!busy) tagPost = null },
            title = { Text("Tag users in post", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Tag members in ${post.author.ifBlank { "this post" }}'s post so they get a notification. Separate usernames with commas.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = usernames,
                        onValueChange = { usernames = it },
                        label = { Text("Usernames (comma separated)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !busy,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val text = usernames.trim()
                        tagPost = null
                        vm.tagForumPost(post.id, text)
                    },
                    enabled = usernames.isNotBlank() && state.forumActionBusy.isBlank(),
                    shape = TbdPillShape,
                ) { Text("Tag users") }
            },
            dismissButton = {
                TextButton(onClick = { tagPost = null }, enabled = !busy, shape = TbdPillShape) { Text("Cancel") }
            },
        )
    }

    reportPost?.let { post ->
        var reason by remember(post.id) { mutableStateOf("") }
        val busy = state.forumActionBusy == "freport:${post.id}"
        AlertDialog(
            onDismissRequest = { if (!busy) reportPost = null },
            title = { Text("Report post", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Report ${post.author.ifBlank { "this post" }}'s post to the staff. A reason is required.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason for reporting") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !busy,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val text = reason.trim()
                        reportPost = null
                        vm.reportForumPost(post.id, text)
                    },
                    enabled = reason.isNotBlank() && state.forumActionBusy.isBlank(),
                    shape = TbdPillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = scheme.error,
                        contentColor = scheme.onError,
                    ),
                ) { Text("Send report") }
            },
            dismissButton = {
                TextButton(onClick = { reportPost = null }, enabled = !busy, shape = TbdPillShape) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ForumTopicRow(
    topic: ForumTopicSummary,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (topic.pinned) {
                Icon(
                    imageVector = Icons.Outlined.PushPin,
                    contentDescription = "Pinned",
                    tint = scheme.tertiary,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = "Pinned",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.tertiary,
                )
                if (topic.lastPost.isNotBlank()) {
                    Text("·", color = scheme.onSurfaceVariant.copy(alpha = 0.5f), style = MaterialTheme.typography.labelSmall)
                }
            }
            if (topic.lastPost.isNotBlank()) {
                Text(
                    text = topic.lastPost,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = topic.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        val facts = listOfNotNull(
            topic.replies.takeIf { it.isNotBlank() }?.let { "$it replies" },
            topic.views.takeIf { it.isNotBlank() }?.let { "$it views" },
        ).joinToString(" · ")
        if (facts.isNotBlank()) {
            Text(
                text = facts,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = MonoFontFamily,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ForumSectionCard(
    groupLabel: String,
    section: ForumSection,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainer,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = groupLabel,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
            Text(
                text = section.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
            )
            if (section.description.isNotBlank()) {
                Text(
                    text = section.description,
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 19.sp,
                    color = scheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val meta = listOfNotNull(
                section.topics.takeIf { it.isNotBlank() }?.let { "$it topics" },
                section.posts.takeIf { it.isNotBlank() }?.let { "$it posts" },
            ).joinToString(" · ")
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun ForumPostCard(
    post: ForumPost,
    isOp: Boolean,
    upvoted: Boolean,
    votable: Boolean,
    voting: Boolean,
    canReply: Boolean,
    actionsEnabled: Boolean,
    onUpvote: () -> Unit,
    onQuote: () -> Unit,
    onTag: () -> Unit,
    onReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = scheme.surfaceContainerLowest,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.24f), RoundedCornerShape(26.dp)),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    ExpressiveAvatar(
                        label = post.author.ifBlank { "Member" },
                        size = 40.dp,
                        shape = if (isOp) OrganicShape.SOFT_BURST else OrganicShape.SQUIRCLE,
                        containerColor = if (isOp) scheme.primaryContainer else scheme.secondaryContainer,
                        contentColor = if (isOp) scheme.onPrimaryContainer else scheme.onSecondaryContainer,
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = post.author.ifBlank { "Forum member" },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (isOp) {
                                Text(
                                    text = "OP",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.primary,
                                )
                            }
                        }
                        val meta = listOfNotNull(
                            post.rank.takeIf { it.isNotBlank() },
                            post.posted.takeIf { it.isNotBlank() },
                        ).joinToString(" · ")
                        if (meta.isNotBlank()) {
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (votable || post.likes.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .height(32.dp)
                                .clip(TbdPillShape)
                                .background(
                                    if (upvoted) scheme.primaryContainer else scheme.surfaceContainer,
                                )
                                .clickable(enabled = votable && !upvoted && actionsEnabled) { onUpvote() }
                                .padding(horizontal = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (voting) {
                                ExpressiveLoader(size = 13.dp, contained = false)
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.ThumbUp,
                                    contentDescription = "Upvote",
                                    tint = if (upvoted) scheme.primary else scheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            Text(
                                text = post.likes.ifBlank { if (upvoted) "1" else "0" },
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                color = if (upvoted) scheme.primary else scheme.onSurfaceVariant,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(scheme.surfaceContainer)
                            .clickable(enabled = canReply) { onQuote() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FormatQuote,
                            contentDescription = "Quote post",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (post.quote.isNotBlank() || post.quoteAuthor.isNotBlank()) {
                        Surface(
                            color = scheme.surfaceContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                if (post.quoteAuthor.isNotBlank()) {
                                    Text(
                                        text = "${post.quoteAuthor} wrote:",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = scheme.onSurface,
                                    )
                                }
                                Text(
                                    text = post.quote.ifBlank { "(quoted post)" },
                                    style = MaterialTheme.typography.bodySmall,
                                    lineHeight = 19.sp,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Text(
                        text = post.body.ifBlank { "(no text)" },
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp,
                        color = scheme.onSurface,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onTag,
                    enabled = actionsEnabled,
                    shape = TbdPillShape,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAddAlt,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Tag", style = MaterialTheme.typography.labelSmall)
                }
                TextButton(
                    onClick = onReport,
                    enabled = actionsEnabled,
                    shape = TbdPillShape,
                    colors = ButtonDefaults.textButtonColors(contentColor = scheme.error),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Flag,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Report", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
