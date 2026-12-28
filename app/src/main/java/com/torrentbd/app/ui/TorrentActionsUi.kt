package com.torrentbd.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.TorrentDetail
import com.torrentbd.app.UiState
import kotlin.math.roundToInt

private val REPORT_REASONS = listOf(
    "Incorrect/Missing Info",
    "Wrong Category",
    "Content violates TBD rules",
    "Duplicate Upload",
    "Other",
)

private val GIFT_AMOUNTS = listOf(50, 100, 200, 500, 1000)

/** Bookmark, thanks, rep, gift, reseed, report pill chips + optional site rating slider. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TorrentActionsCard(detail: TorrentDetail, state: UiState, vm: MainViewModel) {
    val action = detail.action
    val busy = state.actionBusy
    val id = detail.id
    var showGift by remember(id) { mutableStateOf(false) }
    var showReport by remember(id) { mutableStateOf(false) }
    var showReseed by remember(id) { mutableStateOf(false) }
    var rating by remember(id, action.icId) { mutableFloatStateOf(50f) }

    val bookmarked = action.bookmarked || id in state.bookmarkedIds
    val thanked = !action.canThank || "thanks:$id" in state.actionDone
    val repped = !action.canRep || "rep:$id" in state.actionDone
    val reseedSent = !action.canReseed || "reseed:$id" in state.actionDone

    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ExpressiveActionPill(
                label = when {
                    busy == "bookmark:$id" -> "Saving…"
                    bookmarked -> "Bookmarked"
                    else -> "Bookmark"
                },
                icon = if (bookmarked) Icons.Outlined.BookmarkAdded else Icons.Outlined.BookmarkBorder,
                container = if (bookmarked) scheme.primaryContainer else scheme.surfaceContainerHigh,
                content = if (bookmarked) scheme.onPrimaryContainer else scheme.onSurface,
                enabled = busy.isBlank(),
                loading = busy == "bookmark:$id",
                onClick = { vm.toggleTorrentBookmark(id, !bookmarked) },
            )
            ExpressiveActionPill(
                label = when {
                    busy == "thanks:$id" -> "Sending…"
                    thanked -> "Thanked"
                    else -> "Thank"
                },
                icon = Icons.Outlined.FavoriteBorder,
                container = if (thanked) scheme.primaryContainer else scheme.surfaceContainerHigh,
                content = if (thanked) scheme.onPrimaryContainer else scheme.onSurface,
                enabled = busy.isBlank() && !thanked,
                loading = busy == "thanks:$id",
                onClick = { vm.thankTorrent(id) },
            )
            ExpressiveActionPill(
                label = when {
                    busy == "rep:$id" -> "Sending…"
                    repped -> "Repped"
                    else -> "Add Rep"
                },
                icon = Icons.Outlined.WorkspacePremium,
                container = if (repped) scheme.primaryContainer else scheme.surfaceContainerHigh,
                content = if (repped) scheme.onPrimaryContainer else scheme.onSurface,
                enabled = busy.isBlank() && !repped,
                loading = busy == "rep:$id",
                onClick = { vm.repTorrent(id) },
            )
            if (action.canGift) {
                ExpressiveActionPill(
                    label = "Gift SB",
                    icon = Icons.Outlined.CardGiftcard,
                    container = scheme.tertiaryContainer,
                    content = scheme.onTertiaryContainer,
                    enabled = busy.isBlank(),
                    loading = busy == "gift:$id",
                    onClick = { showGift = true },
                )
            }
            if (!reseedSent) {
                ExpressiveActionPill(
                    label = "Reseed",
                    icon = Icons.Outlined.Refresh,
                    container = Color.Transparent,
                    content = scheme.onSurface,
                    borderColor = scheme.outlineVariant.copy(alpha = 0.7f),
                    enabled = busy.isBlank(),
                    loading = busy == "reseed:$id",
                    onClick = { showReseed = true },
                )
            }
            ExpressiveActionPill(
                label = "Report",
                icon = Icons.Outlined.Flag,
                container = Color.Transparent,
                content = scheme.onSurfaceVariant,
                enabled = busy.isBlank(),
                loading = busy == "report:$id",
                onClick = { showReport = true },
            )
        }

        if (action.icId.isNotBlank()) {
            val shown = (rating / 10f).roundToInt().coerceIn(1, 10) * 10
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = scheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.StarOutline,
                            contentDescription = null,
                            tint = scheme.tertiary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "TBD Score",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface,
                        )
                        Text(
                            text = "$shown / 100",
                            style = MaterialTheme.typography.labelLarge.tnum(),
                            fontWeight = FontWeight.Bold,
                            color = scheme.primary,
                        )
                    }
                    Slider(
                        value = rating,
                        onValueChange = { rating = it },
                        valueRange = 10f..100f,
                        steps = 8,
                        enabled = busy.isBlank(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "10 = worst · 100 = best",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                        )
                        FilledTonalButton(
                            onClick = { vm.rateTorrentTitle(action.icId, shown) },
                            enabled = busy.isBlank(),
                            shape = TbdPillShape,
                        ) {
                            if (busy == "rate:$id") {
                                ExpressiveLoader(size = 14.dp, contained = false)
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(if (busy == "rate:$id") "Saving…" else "Save")
                        }
                    }
                }
            }
        }
    }

    if (showGift) {
        GiftDialog(
            busy = busy == "gift:$id",
            onDismiss = { showGift = false },
            onConfirm = { amount ->
                showGift = false
                vm.giftTorrentSeedbonus(id, amount)
            },
        )
    }
    if (showReport) {
        ReportDialog(
            busy = busy == "report:$id",
            onDismiss = { showReport = false },
            onConfirm = { reason, dupeLink, comment ->
                showReport = false
                vm.reportTorrent(id, reason, dupeLink, comment)
            },
        )
    }
    if (showReseed) {
        ReseedDialog(
            quota = action.reseedQuota,
            busy = busy == "reseed:$id",
            onDismiss = { showReseed = false },
            onConfirm = { bounty ->
                showReseed = false
                vm.sendReseed(id, bounty)
            },
        )
    }
}

@Composable
private fun GiftDialog(busy: Boolean, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var amount by remember { mutableStateOf(50) }
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        shape = RoundedCornerShape(28.dp),
        title = { Text("Gift Seedbonus", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "The chosen amount is transferred from your Seedbonus balance to the uploader as a gift. This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                ChoiceChips(
                    options = GIFT_AMOUNTS.map { it.toString() to "$it" },
                    selected = amount.toString(),
                    onSelect = { value -> amount = value.toIntOrNull() ?: 50 },
                )
                Text(
                    text = "Cost: $amount Seedbonus from your balance.",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(amount) }, enabled = !busy, shape = TbdPillShape) { Text("Gift $amount SB") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy, shape = TbdPillShape) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReportDialog(
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit,
) {
    var reason by remember { mutableStateOf("") }
    var dupeLink by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    val needsLink = reason == "Duplicate Upload"
    val valid = reason.isNotBlank() && (!needsLink || dupeLink.isNotBlank()) && !busy
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        shape = RoundedCornerShape(28.dp),
        title = { Text("Report torrent", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Reports go to the moderators. Choose the reason that fits best; duplicate uploads need a link to the original.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    REPORT_REASONS.forEach { option ->
                        FilterChip(
                            selected = reason == option,
                            onClick = { reason = option },
                            label = { Text(option, style = MaterialTheme.typography.labelSmall) },
                            enabled = !busy,
                        )
                    }
                }
                if (needsLink) {
                    OutlinedTextField(
                        value = dupeLink,
                        onValueChange = { dupeLink = it },
                        label = { Text("Link to the original torrent") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !busy,
                    )
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Comment for the moderators (optional)") },
                    minLines = 2,
                    maxLines = 5,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy,
                )
                if (busy) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ExpressiveLoader(size = 16.dp, contained = false)
                        Spacer(Modifier.width(8.dp))
                        Text("Sending report…", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason, dupeLink, comment) },
                enabled = valid,
                shape = TbdPillShape,
            ) { Text("Send report") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy, shape = TbdPillShape) { Text("Cancel") } },
    )
}

@Composable
private fun ReseedDialog(
    quota: String,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var bounty by remember { mutableStateOf("") }
    val bountyValue = bounty.trim().toIntOrNull()
    val bountyError = when {
        bounty.isBlank() -> null
        bountyValue == null || bountyValue < 500 || bountyValue > 2000 ->
            "Bounty must be between 500 and 2000 Seedbonus, or left empty."
        else -> null
    }
    val valid = bountyError == null && !busy
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        shape = RoundedCornerShape(28.dp),
        title = { Text("Request reseed", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "A reseed request costs 300 Seedbonus immediately. You can add an optional bounty (500–2000 SB) that the reseeder receives. Cost and bounty are deducted right away; if nobody reseeds within 7 days the bounty is credited back.",
                    style = MaterialTheme.typography.bodySmall,
                )
                if (quota.isNotBlank()) {
                    Text(
                        text = "Your daily request quota: $quota",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedTextField(
                    value = bounty,
                    onValueChange = { value -> bounty = value.filter { it.isDigit() } },
                    label = { Text("Optional bounty (500–2000 SB)") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = bountyError != null,
                    supportingText = bountyError?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy,
                )
                val total = 300 + (bountyValue ?: 0)
                Text(
                    text = "Deducted now: $total Seedbonus" +
                        if (bounty.isBlank()) " (300 cost, no bounty)." else " (300 cost + ${bountyValue ?: 0} bounty).",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (busy) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ExpressiveLoader(size = 16.dp, contained = false)
                        Spacer(Modifier.width(8.dp))
                        Text("Sending request…", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(bounty.trim()) }, enabled = valid, shape = TbdPillShape) { Text("Send request") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy, shape = TbdPillShape) { Text("Cancel") } },
    )
}

/**
 * Rounded-[26dp] comment composer matching the preview:
 * icon-only BBCode toolbar, dark Preview pill, recessed text box, char count + Post comment pill.
 */
@Composable
fun TorrentCommentComposer(detailId: String, state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    var draft by remember(detailId) { mutableStateOf(TextFieldValue("")) }
    var tagQuoted by remember(detailId) { mutableStateOf(false) }
    var taggedUsers by remember(detailId) { mutableStateOf("") }
    var showPreview by remember(detailId) { mutableStateOf(false) }
    val cooldown = rememberCooldownSeconds(state.commentPostedAt)
    val posting = state.commentPosting
    val canPost = !posting && cooldown <= 0 && draft.text.isNotBlank()

    LaunchedEffect(state.commentVersion) {
        if (state.commentVersion > 0) {
            draft = TextFieldValue("")
            tagQuoted = false
            taggedUsers = ""
            showPreview = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BbCodeToolbar(
            onWrap = { open, close, hint ->
                draft = applyBbCode(draft, open, close, hint)
            },
            enabled = !posting,
        )

        // Dark Preview pill directly below BBCode toolbar (exact match to preview screenshot)
        Surface(
            shape = TbdPillShape,
            color = scheme.background,
            contentColor = scheme.onBackground,
            modifier = Modifier
                .clip(TbdPillShape)
                .clickable(enabled = !posting) {
                    view.tickHaptic()
                    if (showPreview) {
                        showPreview = false
                        vm.dismissBbPreview()
                    } else if (draft.text.isNotBlank()) {
                        showPreview = true
                        vm.previewBbcode(draft.text)
                    }
                },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = null,
                    tint = scheme.onBackground.copy(alpha = if (draft.text.isNotBlank()) 0.92f else 0.55f),
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (showPreview) "Hide preview" else "Preview",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onBackground.copy(alpha = if (draft.text.isNotBlank()) 0.92f else 0.65f),
                )
            }
        }

        if (showPreview) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = scheme.background,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.padding(14.dp)) {
                    when {
                        state.bbPreviewLoading -> Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ExpressiveLoader(size = 15.dp, contained = false)
                            Text("Building preview…", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                        }
                        else -> Text(
                            text = state.bbPreview?.ifBlank { "(empty preview)" } ?: draft.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurface,
                        )
                    }
                }
            }
        } else {
            // Recessed rounded-[18dp] dark text area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 96.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(scheme.background)
                    .padding(14.dp),
            ) {
                if (draft.text.isEmpty()) {
                    Text(
                        text = "Share feedback on quality, sync, or seeding…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant.copy(alpha = 0.65f),
                    )
                }
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    enabled = !posting,
                    textStyle = TextStyle(
                        color = scheme.onSurface,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    ),
                    cursorBrush = SolidColor(scheme.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (draft.text.contains("[quote", ignoreCase = true) || tagQuoted) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = tagQuoted,
                    onCheckedChange = { tagQuoted = it },
                    enabled = !posting,
                )
                Text(
                    text = "Tag quoted users",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
            if (tagQuoted) {
                OutlinedTextField(
                    value = taggedUsers,
                    onValueChange = { taggedUsers = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Usernames to tag (comma separated)") },
                    singleLine = true,
                    enabled = !posting,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = when {
                    posting -> "Posting your comment…"
                    cooldown > 0 -> "Wait ${cooldown}s before posting again"
                    else -> "${draft.text.length} chars · BBCode supported"
                },
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Button(
                onClick = {
                    view.confirmHaptic()
                    vm.postTorrentComment(draft.text, tagQuoted, taggedUsers.trim())
                },
                enabled = canPost,
                shape = TbdPillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                    disabledContainerColor = scheme.primaryContainer.copy(alpha = 0.48f),
                    disabledContentColor = scheme.onPrimaryContainer.copy(alpha = 0.55f),
                ),
            ) {
                if (posting) {
                    ExpressiveLoader(size = 14.dp, contained = false)
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = if (posting) "Posting…" else "Post comment",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun ExpressiveActionPill(
    label: String,
    icon: ImageVector,
    container: Color,
    content: Color,
    enabled: Boolean,
    loading: Boolean,
    onClick: () -> Unit,
    borderColor: Color? = null,
) {
    val view = LocalView.current
    Surface(
        shape = TbdPillShape,
        color = container,
        contentColor = content,
        modifier = Modifier
            .height(38.dp)
            .clip(TbdPillShape)
            .then(
                if (borderColor != null) Modifier.border(1.dp, borderColor, TbdPillShape)
                else Modifier,
            )
            .alpha(if (enabled || loading) 1f else 0.72f)
            .clickable(enabled = enabled) {
                view.tickHaptic()
                onClick()
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (loading) {
                ExpressiveLoader(size = 14.dp, color = content, contained = false)
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = content,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
