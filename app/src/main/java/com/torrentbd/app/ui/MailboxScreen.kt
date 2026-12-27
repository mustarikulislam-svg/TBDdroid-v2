package com.torrentbd.app.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.torrentbd.app.MailMessage
import com.torrentbd.app.MailThread
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.UiState

/**
 * Expressive private messaging platform: searchable inbox with avatars & unread badges,
 * full chat-bubble thread view with docked keyboard-aware pill composer, and clean compose screen.
 * Note: Parent TabLayer / DetailLayer apply imePadding(), so docked bars only apply navigationBarsPadding()
 * to avoid double keyboard inset padding.
 */
@Composable
fun MailboxScreen(
    state: UiState,
    vm: MainViewModel,
    embedded: Boolean = false,
    onSubViewChanged: (Boolean) -> Unit = {},
) {
    var mode by remember { mutableStateOf("list") }
    var activeThreadId by remember { mutableStateOf("") }
    var showDelete by remember { mutableStateOf(false) }
    var composeTo by remember { mutableStateOf("") }
    var composeSubject by remember { mutableStateOf("") }
    var composeMsg by remember { mutableStateOf("") }
    var replyDraft by remember { mutableStateOf("") }

    LaunchedEffect(mode) {
        onSubViewChanged(mode != "list")
    }

    // Intercept system back inside chat or compose to return cleanly to inbox list.
    BackHandler(enabled = mode != "list") {
        if (mode == "compose") vm.clearPmCheck()
        mode = "list"
    }

    // Clear drafts and leave compose after a successful send/reply/delete.
    LaunchedEffect(state.mailVersion) {
        if (state.mailVersion > 0) {
            replyDraft = ""
            composeTo = ""
            composeSubject = ""
            composeMsg = ""
            if (mode == "compose") mode = "list"
            vm.clearPmCheck()
        }
    }
    LaunchedEffect(state.mailboxThreads) {
        if (mode == "thread" && state.mailboxThreads.none { it.id == activeThreadId }) {
            mode = "list"
        }
    }

    when (mode) {
        "thread" -> {
            val thread = state.mailboxThreads.firstOrNull { it.id == activeThreadId }
            if (thread == null) {
                MailboxList(
                    state = state,
                    vm = vm,
                    embedded = embedded,
                    onOpen = { id ->
                        activeThreadId = id
                        mode = "thread"
                    },
                    onCompose = {
                        vm.clearPmCheck()
                        mode = "compose"
                    },
                )
            } else {
                MailThreadView(
                    thread = thread,
                    state = state,
                    replyDraft = replyDraft,
                    onReplyDraft = { replyDraft = it },
                    onBack = { mode = "list" },
                    onRefresh = { vm.loadMailbox(force = true) },
                    onDelete = { showDelete = true },
                    onReply = {
                        val text = replyDraft.trim()
                        if (text.isNotBlank()) vm.replyMail(thread.id, text)
                    },
                )
                if (showDelete) {
                    ConfirmActionDialog(
                        title = "Delete conversation",
                        message = "Delete the whole conversation with ${thread.sender.ifBlank { "this member" }} (${thread.subject.ifBlank { "no subject" }})? This cannot be undone.",
                        confirmLabel = "Delete",
                        onConfirm = {
                            showDelete = false
                            mode = "list"
                            vm.deleteMailThread(thread.id)
                        },
                        onDismiss = { if (!state.mailSending) showDelete = false },
                        busy = state.mailSending,
                        destructive = true,
                    )
                }
            }
        }

        "compose" -> MailCompose(
            state = state,
            vm = vm,
            to = composeTo,
            subject = composeSubject,
            message = composeMsg,
            onTo = {
                composeTo = it
                val current = state.pmCheck
                if (current != null && !current.username.equals(it.trim(), ignoreCase = true)) {
                    vm.clearPmCheck()
                }
            },
            onSubject = { composeSubject = it },
            onMessage = { composeMsg = it },
            onBack = {
                vm.clearPmCheck()
                mode = "list"
            },
            onSend = {
                vm.sendMail(composeTo.trim(), composeSubject.trim(), composeMsg)
            },
        )

        else -> MailboxList(
            state = state,
            vm = vm,
            embedded = embedded,
            onOpen = { id ->
                activeThreadId = id
                mode = "thread"
            },
            onCompose = {
                vm.clearPmCheck()
                mode = "compose"
            },
        )
    }
}

@Composable
private fun MailboxList(
    state: UiState,
    vm: MainViewModel,
    embedded: Boolean = false,
    onOpen: (String) -> Unit,
    onCompose: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current

    Column(Modifier.fillMaxSize()) {
        // Search + New message toolbar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!embedded) {
                    Text(
                        text = "Mailbox",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onBackground,
                    )
                } else {
                    Text(
                        text = "${state.mailboxThreads.size} conversations",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(scheme.surfaceContainerHigh)
                        .clickable(enabled = !state.mailboxLoading) {
                            view.tickHaptic()
                            vm.loadMailbox(force = true)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.mailboxLoading) {
                        ExpressiveLoader(size = 18.dp, contained = false)
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh mailbox",
                            tint = scheme.onSurface,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
                Button(
                    onClick = {
                        view.tickHaptic()
                        onCompose()
                    },
                    enabled = !state.mailSending,
                    shape = TbdPillShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("New message", fontWeight = FontWeight.SemiBold)
                }
            }

            // Expressive Pill Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(TbdPillShape)
                    .background(scheme.surfaceContainerHigh)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp),
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (state.mailboxQuery.isEmpty()) {
                        Text(
                            text = "Search conversations…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    BasicTextField(
                        value = state.mailboxQuery,
                        onValueChange = vm::setMailboxQuery,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = scheme.onSurface,
                            fontSize = 15.sp,
                        ),
                        cursorBrush = SolidColor(scheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { vm.searchMailbox() }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        when {
            state.mailboxLoading && state.mailboxThreads.isEmpty() ->
                LoadingScreen("Loading conversations…")

            state.mailboxThreads.isEmpty() -> Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                OrganicShapeView(
                    shape = OrganicShape.COOKIE_7,
                    color = scheme.primaryContainer,
                    modifier = Modifier.size(64.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MailOutline,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = state.error ?: if (state.mailboxQuery.isBlank()) {
                        "Your mailbox is empty"
                    } else {
                        "No conversations match your search"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { vm.loadMailbox(force = true) },
                    shape = TbdPillShape,
                ) { Text("Retry") }
            }

            else -> LazyColumn(
                state = rememberScrollToTopListState(),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = if (embedded) 124.dp else 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                itemsIndexed(
                    state.mailboxThreads,
                    key = { _, thread -> "mail-${thread.id}" },
                ) { index, thread ->
                    MailThreadCard(
                        thread = thread,
                        shape = segmentedCardShape(index, state.mailboxThreads.size, outer = 24.dp, inner = 6.dp),
                        modifier = Modifier.staggeredAppear(index),
                        onClick = {
                            view.tickHaptic()
                            onOpen(thread.id)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MailThreadCard(
    thread: MailThread,
    shape: Shape = RoundedCornerShape(24.dp),
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val lastPreview = thread.messages.lastOrNull()?.body?.replace(Regex("\\s+"), " ")?.trim().orEmpty()
    Surface(
        shape = shape,
        color = if (thread.unread) scheme.primaryContainer.copy(alpha = 0.42f) else scheme.surfaceContainerLowest,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (thread.unread) scheme.primary.copy(alpha = 0.35f) else scheme.outlineVariant.copy(alpha = 0.24f),
                shape = shape,
            )
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExpressiveAvatar(
                label = thread.sender.ifBlank { "?" },
                size = 46.dp,
                shape = if (thread.unread) OrganicShape.SCALLOP else OrganicShape.SQUIRCLE,
                containerColor = if (thread.unread) scheme.primary else scheme.secondaryContainer,
                contentColor = if (thread.unread) scheme.onPrimary else scheme.onSecondaryContainer,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = thread.sender.ifBlank { "Member" },
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (thread.unread) FontWeight.ExtraBold else FontWeight.Bold,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (thread.date.isNotBlank()) {
                        Text(
                            text = thread.date,
                            style = MaterialTheme.typography.labelSmall.tnum(),
                            fontSize = 10.sp,
                            color = if (thread.unread) scheme.primary else scheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (thread.unread) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(scheme.primary),
                        )
                    }
                    Text(
                        text = thread.subject.ifBlank { "(no subject)" },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (thread.unread) FontWeight.Bold else FontWeight.Medium,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (thread.messages.size > 1) {
                        Surface(
                            shape = TbdPillShape,
                            color = scheme.surfaceContainerHigh,
                        ) {
                            Text(
                                text = thread.messages.size.toString(),
                                style = MaterialTheme.typography.labelSmall.tnum(),
                                fontSize = 10.sp,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
                if (lastPreview.isNotBlank()) {
                    Text(
                        text = lastPreview,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 12.sp,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun MailThreadView(
    thread: MailThread,
    state: UiState,
    replyDraft: String,
    onReplyDraft: (String) -> Unit,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onDelete: () -> Unit,
    onReply: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    val busy = state.mailSending
    val chatListState = rememberLazyListState()

    // Always scroll to the latest message when opening a conversation or when a new message lands.
    LaunchedEffect(thread.id, thread.messages.size) {
        if (thread.messages.isNotEmpty()) {
            chatListState.scrollToItem(thread.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background),
    ) {
        // Chat Header
        Surface(
            color = scheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onBack, enabled = !busy) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back to inbox",
                        tint = scheme.onSurface,
                    )
                }
                ExpressiveAvatar(
                    label = thread.sender.ifBlank { "?" },
                    size = 38.dp,
                    shape = OrganicShape.SCALLOP,
                    containerColor = scheme.primaryContainer,
                    contentColor = scheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = thread.sender.ifBlank { "Member" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = thread.subject.ifBlank { "(no subject)" },
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onRefresh, enabled = !state.mailboxLoading) {
                    if (state.mailboxLoading) {
                        ExpressiveLoader(size = 18.dp, contained = false)
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh thread",
                            tint = scheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(onClick = onDelete, enabled = !busy) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete conversation",
                        tint = scheme.error,
                    )
                }
            }
        }
        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.28f))

        // Message Bubble Stream
        if (thread.messages.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "No messages loaded in this thread yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                state = chatListState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(
                    thread.messages,
                    key = { index, message -> "msg-${thread.id}-$index-${message.time}" },
                ) { _, message ->
                    ChatBubble(message)
                }
            }
        }

        // Docked Keyboard-Aware Pill Composer Bar
        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.22f))
        Surface(
            color = scheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp, max = 128.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(scheme.surfaceContainerHigh)
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (replyDraft.isEmpty()) {
                        Text(
                            text = "Message ${thread.sender.ifBlank { "member" }}…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = replyDraft,
                        onValueChange = onReplyDraft,
                        enabled = !busy,
                        textStyle = TextStyle(
                            color = scheme.onSurface,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                        ),
                        cursorBrush = SolidColor(scheme.primary),
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                val canSend = !busy && replyDraft.isNotBlank()
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (canSend) scheme.primary else scheme.surfaceContainerHighest)
                        .clickable(enabled = canSend) {
                            view.confirmHaptic()
                            onReply()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (busy) {
                        ExpressiveLoader(size = 18.dp, color = scheme.onPrimary, contained = false)
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = "Send message",
                            tint = if (canSend) scheme.onPrimary else scheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: MailMessage) {
    val scheme = MaterialTheme.colorScheme
    val bubbleShape = if (message.mine) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp)
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.mine) Alignment.End else Alignment.Start,
    ) {
        Surface(
            shape = bubbleShape,
            color = if (message.mine) scheme.primaryContainer else scheme.surfaceContainerHigh,
            contentColor = if (message.mine) scheme.onPrimaryContainer else scheme.onSurface,
            modifier = Modifier.widthIn(max = 310.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                if (!message.mine && message.from.isNotBlank()) {
                    Text(
                        text = message.from,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.primary,
                    )
                }
                if (message.body.isNotBlank()) {
                    Text(
                        text = message.body,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 20.sp,
                    )
                }
                if (message.time.isNotBlank()) {
                    Text(
                        text = message.time,
                        style = MaterialTheme.typography.labelSmall.tnum(),
                        fontSize = 10.sp,
                        color = (if (message.mine) scheme.onPrimaryContainer else scheme.onSurfaceVariant).copy(alpha = 0.72f),
                        modifier = Modifier.align(Alignment.End),
                    )
                }
            }
        }
    }
}

@Composable
private fun MailCompose(
    state: UiState,
    vm: MainViewModel,
    to: String,
    subject: String,
    message: String,
    onTo: (String) -> Unit,
    onSubject: (String) -> Unit,
    onMessage: (String) -> Unit,
    onBack: () -> Unit,
    onSend: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val sem = LocalSemanticColors.current
    val view = LocalView.current
    val busy = state.mailSending
    val check = state.pmCheck?.takeIf { it.username.equals(to.trim(), ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background),
    ) {
        Surface(
            color = scheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onBack, enabled = !busy) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = scheme.onSurface,
                    )
                }
                Text(
                    text = "New message",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.28f))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = to,
                        onValueChange = onTo,
                        label = { Text("Recipient username") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !busy,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                view.tickHaptic()
                                vm.checkPmReceiver(to.trim())
                            },
                            enabled = to.isNotBlank() && !state.pmChecking && !busy,
                            shape = TbdPillShape,
                        ) {
                            if (state.pmChecking) {
                                ExpressiveLoader(size = 14.dp, contained = false)
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(if (state.pmChecking) "Checking…" else "Check user")
                        }
                        if (check != null) {
                            Surface(
                                shape = TbdPillShape,
                                color = if (check.ok) sem.successContainer else scheme.errorContainer,
                                contentColor = if (check.ok) sem.onSuccessContainer else scheme.onErrorContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (check.ok) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = check.message.ifBlank { if (check.ok) "Valid user" else "Not found" },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = onSubject,
                        label = { Text("Subject") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !busy,
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = onMessage,
                        label = { Text("Write your message…") },
                        minLines = 6,
                        maxLines = 14,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !busy,
                    )
                }
            }
        }

        // Pinned Send Action Bar
        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.22f))
        Surface(
            color = scheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Delivered to member's mailbox",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        view.confirmHaptic()
                        onSend()
                    },
                    enabled = !busy && to.isNotBlank() && subject.isNotBlank() && message.isNotBlank(),
                    shape = TbdPillShape,
                ) {
                    if (busy) {
                        ExpressiveLoader(size = 15.dp, color = scheme.onPrimary, contained = false)
                        Spacer(Modifier.width(6.dp))
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(if (busy) "Sending…" else "Send message", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
