package com.torrentbd.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.Tbd
import com.torrentbd.app.UiState

private enum class VaultTab(val label: String) {
    OVERVIEW("Overview"),
    SWARM("Swarm"),
    HNR("H&R Shield"),
    SEEDBONUS("Seedbonus"),
    LIBRARY("Library"),
    GUIDE("Guide"),
}

private enum class GuideTab(val label: String) {
    RULES("Rules"),
    CLASSES("Classes"),
    TEAMS("Teams"),
    FAQ("FAQ"),
}

/**
 * Pixel-accurate Kotlin/Compose port of VaultView.tsx wired to 100% live TorrentBD data:
 *  - Scallop-framed Profile Hero Card with exact SOFT_BURST watermark & 3-column Uploaded/Downloaded/Ratio
 *  - Scrollable connected pill switcher: Overview | Swarm | H&R Shield | Seedbonus | Library | Guide
 *  - Inline Overview tonal cards, Swarm rows, H&R Shield, Seedbonus shop, Library & Guide previews
 */
@Composable
fun VaultScreen(state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    val sem = LocalSemanticColors.current
    val view = LocalView.current
    val reduced = rememberReducedMotion()
    val activeTab = VaultTab.entries[state.vaultTab.coerceIn(0, VaultTab.entries.lastIndex)]
    var guideTab by remember { mutableStateOf(GuideTab.RULES) }

    LaunchedEffect(Unit) {
        if (state.profile == null && !state.profileLoading) vm.loadProfile()
        if (state.hnr == null && !state.hnrLoading) vm.loadHnr()
    }

    LaunchedEffect(activeTab) {
        when (activeTab) {
            VaultTab.SWARM -> if (state.activityInfo == null && !state.activityLoading) vm.loadActivityFull()
            VaultTab.HNR -> if (state.hnr == null && !state.hnrLoading) vm.loadHnr()
            VaultTab.SEEDBONUS -> if (state.seedbonusInfo == null && !state.seedbonusLoading) vm.loadSeedbonus()
            VaultTab.LIBRARY -> {
                if (state.bookmarks == null && !state.bookmarksLoading) vm.loadBookmarks()
                if (state.downloadHistory.isEmpty() && !state.downloadHistoryLoading) vm.loadDownloadHistory(reset = true)
            }
            else -> Unit
        }
    }

    val profile = state.profile
    val allProfileRows = remember(profile) {
        profile?.let { it.rows + it.extra }.orEmpty()
    }
    val uploadedStat = remember(allProfileRows) {
        findVaultStat(allProfileRows, listOf("total upload", "uploaded", "upload"), listOf("avg", "speed", "uploads", "count", "last", "history")) ?: "—"
    }
    val downloadedStat = remember(allProfileRows) {
        findVaultStat(allProfileRows, listOf("total download", "downloaded", "download"), listOf("avg", "speed", "history", "last", "count")) ?: "—"
    }
    val ratioStat = remember(allProfileRows) {
        findVaultStat(allProfileRows, listOf("ratio"), emptyList()) ?: "—"
    }
    val repStat = remember(allProfileRows) {
        findVaultStat(allProfileRows, listOf("reputation", "rep"), listOf("report"))
    }
    val flTokensStat = remember(allProfileRows) {
        findVaultStat(allProfileRows, listOf("fl token", "freeleech token"), emptyList())
    }
    val bonusStat = remember(state.seedbonusInfo, allProfileRows, ratioStat) {
        state.seedbonusInfo?.balance?.takeIf { it.isNotBlank() && it != ratioStat }
            ?: findVaultStat(allProfileRows, listOf("seedbonus", "bonus"), listOf("rate", "hour"))
                ?.takeIf { it != ratioStat }
            ?: "—"
    }
    val joinedStat = remember(allProfileRows) {
        findVaultStat(allProfileRows, listOf("join"), emptyList())
    }
    val seedingCount = state.activityInfo?.seeding ?: profile?.activity?.seeding ?: 0
    val leechingCount = state.activityInfo?.leeching ?: profile?.activity?.leeching ?: 0
    val hnrCount = state.hnr?.items?.size ?: 0
    val savedQueueCount = state.localDownloads.size
    val bookmarkCount = maxOf(state.bookmarkedIds.size, state.bookmarks?.torrents?.size ?: 0)

    val tabs = remember(seedingCount, leechingCount, hnrCount, bookmarkCount) {
        listOf(
            ConnectedOption(VaultTab.OVERVIEW, "Overview"),
            ConnectedOption(VaultTab.SWARM, "Swarm", badge = seedingCount + leechingCount),
            ConnectedOption(VaultTab.HNR, "H&R Shield", badge = hnrCount),
            ConnectedOption(VaultTab.SEEDBONUS, "Seedbonus"),
            ConnectedOption(VaultTab.LIBRARY, "Library", badge = bookmarkCount),
            ConnectedOption(VaultTab.GUIDE, "Guide"),
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // 1. Expressive Profile Hero Card (matches VaultView.tsx:91-125)
        item("heroProfile") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(scheme.primaryContainer)
                    .clickable {
                        view.tickHaptic()
                        vm.loadProfile(force = true)
                    },
            ) {
                OrganicShapeView(
                    shape = OrganicShape.SOFT_BURST,
                    color = scheme.primary.copy(alpha = 0.15f),
                    modifier = Modifier
                        .size(196.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 46.dp, y = (-42).dp),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        ExpressiveAvatar(
                            label = profile?.username?.ifBlank { "Member" } ?: "T",
                            imageUrl = profile?.avatarUrl.orEmpty(),
                            size = 70.dp,
                            shape = OrganicShape.SCALLOP,
                            containerColor = scheme.surfaceContainerLowest,
                            contentColor = scheme.primary,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = buildString {
                                    append(profile?.rank?.ifBlank { "TorrentBD Member" } ?: "Account")
                                    if (!joinedStat.isNullOrBlank()) append(" · Joined $joinedStat")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onPrimaryContainer.copy(alpha = 0.80f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = profile?.username?.ifBlank { "Member" }
                                    ?: if (state.profileLoading) "Loading…" else "Member",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = scheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val heroChips = buildList {
                                if (!repStat.isNullOrBlank()) add("Rep $repStat")
                                if (bonusStat != "—") add("$bonusStat SB")
                                if (!flTokensStat.isNullOrBlank()) add("$flTokensStat FL")
                            }
                            if (heroChips.isNotEmpty()) {
                                Text(
                                    text = heroChips.joinToString(" · "),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    color = scheme.onPrimaryContainer.copy(alpha = 0.82f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "Open full profile",
                            tint = scheme.onPrimaryContainer,
                        )
                    }
                    // 3-Column Uploaded / Downloaded / Ratio
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        listOf(
                            "Uploaded" to uploadedStat,
                            "Downloaded" to downloadedStat,
                            "Ratio" to ratioStat,
                        ).forEach { (label, value) ->
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onPrimaryContainer.copy(alpha = 0.75f),
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Scrollable Connected Switcher (matches VaultView.tsx:128-142)
        item("switcher") {
            ExpressiveConnectedGroup(
                options = tabs,
                selected = activeTab,
                onSelect = { vm.setVaultTab(it.ordinal) },
                scrollable = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // 3. Active Section Body
        item("body") {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    if (reduced) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        (fadeIn(TbdMotion.effects()) + scaleIn(TbdMotion.standardSpatial(), initialScale = 0.98f)) togetherWith
                            fadeOut(tween(110))
                    }
                },
                label = "vaultTab",
            ) { tab ->
                when (tab) {
                    VaultTab.OVERVIEW -> VaultOverviewSection(
                        bonusStat = bonusStat,
                        hnrCount = hnrCount,
                        bookmarkCount = bookmarkCount,
                        savedQueueCount = savedQueueCount,
                        onOpenTab = { vm.setVaultTab(it.ordinal) },
                        onOpenProfile = { vm.loadProfile(force = true) },
                    )

                    VaultTab.SWARM -> VaultSwarmSection(state = state, vm = vm)
                    VaultTab.HNR -> VaultHnrSection(state = state, vm = vm)
                    VaultTab.SEEDBONUS -> VaultSeedbonusSection(bonusStat = bonusStat, state = state, vm = vm)
                    VaultTab.LIBRARY -> VaultLibrarySection(state = state, vm = vm)
                    VaultTab.GUIDE -> VaultGuideSection(
                        guideTab = guideTab,
                        onSelectGuide = { guideTab = it },
                        vm = vm,
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultOverviewSection(
    bonusStat: String,
    hnrCount: Int,
    bookmarkCount: Int,
    savedQueueCount: Int,
    onOpenTab: (VaultTab) -> Unit,
    onOpenProfile: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val sem = LocalSemanticColors.current
    val view = LocalView.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Seedbonus Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(scheme.tertiaryContainer)
                .clickable {
                    view.tickHaptic()
                    onOpenTab(VaultTab.SEEDBONUS)
                }
                .padding(22.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = Icons.Outlined.MonetizationOn,
                    contentDescription = null,
                    tint = scheme.onTertiaryContainer,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = "Seedbonus Balance",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onTertiaryContainer.copy(alpha = 0.80f),
                )
                Text(
                    text = if (bonusStat == "—") "—" else "$bonusStat SB",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = MonoFontFamily,
                    color = scheme.onTertiaryContainer,
                )
                Text(
                    text = "Shop perks, invites & exchange history",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onTertiaryContainer.copy(alpha = 0.80f),
                )
            }
        }

        // H&R Shield Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(if (hnrCount > 0) sem.warningContainer else sem.successContainer)
                .clickable {
                    view.tickHaptic()
                    onOpenTab(VaultTab.HNR)
                }
                .padding(22.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = if (hnrCount > 0) sem.onWarningContainer else sem.onSuccessContainer,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = "H&R Shield",
                    style = MaterialTheme.typography.labelMedium,
                    color = (if (hnrCount > 0) sem.onWarningContainer else sem.onSuccessContainer).copy(alpha = 0.80f),
                )
                Text(
                    text = if (hnrCount == 0) "All Clear" else "$hnrCount Warning",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (hnrCount > 0) sem.onWarningContainer else sem.onSuccessContainer,
                )
                Text(
                    text = if (hnrCount == 0) "Zero active Hit & Run warnings"
                    else "Tap to zap with Seedbonus or coupon",
                    style = MaterialTheme.typography.labelSmall,
                    color = (if (hnrCount > 0) sem.onWarningContainer else sem.onSuccessContainer).copy(alpha = 0.80f),
                )
            }
        }

        // Saved Library Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(scheme.secondaryContainer)
                .clickable {
                    view.tickHaptic()
                    onOpenTab(VaultTab.LIBRARY)
                }
                .padding(22.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkBorder,
                    contentDescription = null,
                    tint = scheme.onSecondaryContainer,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = "Saved Library",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSecondaryContainer.copy(alpha = 0.80f),
                )
                Text(
                    text = "$bookmarkCount Saved",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = MonoFontFamily,
                    color = scheme.onSecondaryContainer,
                )
                Text(
                    text = "$savedQueueCount .torrent files queued on this device",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSecondaryContainer.copy(alpha = 0.80f),
                )
            }
        }

        FilledTonalButton(
            onClick = {
                view.tickHaptic()
                onOpenProfile()
            },
            shape = TbdPillShape,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("View complete account details", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun VaultSwarmSection(state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    val info = state.activityInfo
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (state.activityLoading && info == null) {
            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                ExpressiveLoader(size = 44.dp)
            }
        } else {
            val seedingItems = info?.seedingItems.orEmpty()
            val leechingItems = info?.leechingItems.orEmpty()
            Text(
                text = "Currently Seeding (${info?.seeding ?: seedingItems.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = scheme.surfaceContainerLowest,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, scheme.outlineVariant.copy(alpha = 0.24f), RoundedCornerShape(28.dp)),
            ) {
                if (seedingItems.isEmpty()) {
                    Text(
                        text = "No active seeding rows loaded yet.",
                        modifier = Modifier.padding(20.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                } else {
                    Column {
                        seedingItems.take(8).forEachIndexed { idx, row ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = scheme.outlineVariant.copy(alpha = 0.28f),
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { vm.openTorrent(row.id) }
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = "${row.size} · ${row.seedtime}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.primary,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = row.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "↑ ${row.uploaded} · Ratio ${row.ratio}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            if (leechingItems.isNotEmpty()) {
                Text(
                    text = "Currently Leeching (${info?.leeching ?: leechingItems.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = scheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, scheme.outlineVariant.copy(alpha = 0.24f), RoundedCornerShape(28.dp)),
                ) {
                    Column {
                        leechingItems.take(5).forEachIndexed { idx, row ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = scheme.outlineVariant.copy(alpha = 0.28f),
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { vm.openTorrent(row.id) }
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = row.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${row.size} · ↓ ${row.downloaded} · ↑ ${row.uploaded}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoFontFamily,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            FilledTonalButton(
                onClick = { vm.openActivity() },
                shape = TbdPillShape,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Open full Activity & Tracker status", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun VaultHnrSection(state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    val sem = LocalSemanticColors.current
    val items = state.hnr?.items.orEmpty()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.hnrLoading && state.hnr == null) {
            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                ExpressiveLoader(size = 44.dp)
            }
        } else if (items.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = sem.successContainer,
                contentColor = sem.onSuccessContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(38.dp),
                    )
                    Text(
                        text = "Clean Record",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Every completed download is seeded cleanly with zero Hit & Run warnings.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        } else {
            items.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = scheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, scheme.outlineVariant.copy(alpha = 0.24f), RoundedCornerShape(28.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = listOfNotNull(
                                item.seedtime.takeIf { it.isNotBlank() },
                                item.seedToGo.takeIf { it.isNotBlank() }?.let { "$it left" },
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = sem.warning,
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = buildString {
                                if (item.data.isNotBlank()) append("Size: ${item.data}")
                                if (item.zapCost.isNotBlank()) append(" · Zap: ${item.zapCost}")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = scheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { vm.openHnr() },
                            shape = TbdPillShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = scheme.tertiaryContainer,
                                contentColor = scheme.onTertiaryContainer,
                            ),
                        ) {
                            Icon(Icons.Outlined.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Manage & Zap H&R", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultSeedbonusSection(bonusStat: String, state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    val shop = state.seedbonusInfo?.shop.orEmpty()
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = scheme.tertiaryContainer,
            contentColor = scheme.onTertiaryContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("Available Balance", style = MaterialTheme.typography.labelMedium)
                Text(
                    text = if (bonusStat == "—") "Loading…" else "$bonusStat SB",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = MonoFontFamily,
                )
            }
        }
        if (state.seedbonusLoading && shop.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                ExpressiveLoader(size = 40.dp)
            }
        } else if (shop.isNotEmpty()) {
            shop.take(4).forEach { item ->
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = scheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, scheme.outlineVariant.copy(alpha = 0.24f), RoundedCornerShape(26.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (item.description.isNotBlank()) {
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = item.cost,
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = scheme.tertiary,
                            )
                            FilledTonalButton(
                                onClick = { vm.openSeedbonus() },
                                shape = TbdPillShape,
                            ) { Text("Open shop") }
                        }
                    }
                }
            }
        }
        FilledTonalButton(
            onClick = { vm.openSeedbonus() },
            shape = TbdPillShape,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Open full Seedbonus Lab & History", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun VaultLibrarySection(state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    val bookmarkedTorrents = state.bookmarks?.torrents.orEmpty()
    val saved = state.localDownloads
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = scheme.tertiaryContainer,
            contentColor = scheme.onTertiaryContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp).padding(top = 2.dp),
                )
                Text(
                    text = "Local queue files stay strictly on this device; bookmarks sync directly with your TorrentBD account.",
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 19.sp,
                )
            }
        }

        // Bookmarked Releases
        Text(
            text = "Bookmarked Releases (${bookmarkedTorrents.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = scheme.surfaceContainerLowest,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, scheme.outlineVariant.copy(alpha = 0.24f), RoundedCornerShape(26.dp)),
        ) {
            if (bookmarkedTorrents.isEmpty()) {
                Text(
                    text = "Tap the bookmark button on any torrent to save it here.",
                    modifier = Modifier.padding(20.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            } else {
                Column {
                    bookmarkedTorrents.take(5).forEachIndexed { idx, t ->
                        if (idx > 0) {
                            HorizontalDivider(
                                color = scheme.outlineVariant.copy(alpha = 0.28f),
                                modifier = Modifier.padding(horizontal = 18.dp),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { vm.openTorrent(t.id) }
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                        ) {
                            Text(
                                text = t.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${t.category} · ${t.size} · ${t.seeders} seeders",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Saved .torrent Queue
        Text(
            text = "Saved .torrent Queue (${saved.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = scheme.surfaceContainerLowest,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, scheme.outlineVariant.copy(alpha = 0.24f), RoundedCornerShape(26.dp)),
        ) {
            if (saved.isEmpty()) {
                Text(
                    text = "No downloaded .torrent files saved yet.",
                    modifier = Modifier.padding(20.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            } else {
                Column {
                    saved.take(5).forEachIndexed { idx, s ->
                        if (idx > 0) {
                            HorizontalDivider(
                                color = scheme.outlineVariant.copy(alpha = 0.28f),
                                modifier = Modifier.padding(horizontal = 18.dp),
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { vm.openTorrent(s.id) },
                            ) {
                                Text(
                                    text = s.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = s.fileName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable { vm.removeLocalDownload(s.id) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove",
                                    tint = scheme.error,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(
                onClick = { vm.openBookmarks() },
                shape = TbdPillShape,
                modifier = Modifier.weight(1f),
            ) { Text("All Bookmarks") }
            FilledTonalButton(
                onClick = { vm.openDownloadHistory() },
                shape = TbdPillShape,
                modifier = Modifier.weight(1f),
            ) { Text("Snatch History") }
        }
        FilledTonalButton(
            onClick = { vm.openMyDownloads() },
            shape = TbdPillShape,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Outlined.DownloadDone, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Manage Saved .torrent Queue")
        }
    }
}

@Composable
private fun VaultGuideSection(
    guideTab: GuideTab,
    onSelectGuide: (GuideTab) -> Unit,
    vm: MainViewModel,
) {
    val scheme = MaterialTheme.colorScheme
    val options = remember {
        listOf(
            ConnectedOption(GuideTab.RULES, "Rules", Icons.Outlined.Gavel),
            ConnectedOption(GuideTab.CLASSES, "Classes", Icons.Outlined.WorkspacePremium),
            ConnectedOption(GuideTab.TEAMS, "Teams", Icons.Outlined.Groups),
            ConnectedOption(GuideTab.FAQ, "FAQ", Icons.Outlined.HelpOutline),
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ExpressiveConnectedGroup(
            options = options,
            selected = guideTab,
            onSelect = onSelectGuide,
            scrollable = true,
            modifier = Modifier.fillMaxWidth(),
        )

        val (title, summary, actionLabel, onOpen) = when (guideTab) {
            GuideTab.RULES -> Quad(
                "Site Rules",
                "Read TorrentBD ratio policies, Hit & Run windows, uploading guidelines, and community conduct straight from the live site.",
                "Open Site Rules",
            ) { vm.openReference(Tbd.ReferenceKind.RULES) }
            GuideTab.CLASSES -> Quad(
                "User Classes",
                "Compare promotion thresholds, upload perks, FL token allocations, and class requirements directly from TorrentBD.",
                "Open User Classes",
            ) { vm.openUserClasses() }
            GuideTab.TEAMS -> Quad(
                "Official Teams",
                "Browse staff groups, internal encoding teams, and community maintainers.",
                "Open Teams",
            ) { vm.openTeams() }
            GuideTab.FAQ -> Quad(
                "Frequently Asked Questions",
                "Find answers about seeding credits, client configuration, passkeys, and account troubleshooting.",
                "Open FAQ",
            ) { vm.openReference(Tbd.ReferenceKind.FAQ) }
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = scheme.surfaceContainerLowest,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, scheme.outlineVariant.copy(alpha = 0.24f), RoundedCornerShape(28.dp)),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Book,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(26.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onSurface,
                )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onOpen,
                    shape = TbdPillShape,
                ) {
                    Text(actionLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private data class Quad(
    val title: String,
    val summary: String,
    val actionLabel: String,
    val onOpen: () -> Unit,
)

private fun findVaultStat(
    rows: List<Pair<String, String>>,
    includeAny: List<String>,
    excludeAny: List<String>,
): String? {
    return rows.firstOrNull { (k, v) ->
        val kl = k.lowercase()
        v.isNotBlank() &&
            includeAny.any { kl.contains(it) } &&
            excludeAny.none { kl.contains(it) }
    }?.second
}
