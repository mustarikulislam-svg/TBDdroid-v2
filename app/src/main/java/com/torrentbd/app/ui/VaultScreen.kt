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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.Tbd
import com.torrentbd.app.UiState

/**
 * Unified Account Vault matching VaultView.tsx:
 * Scallop-framed profile hero card + clean expressive rows into every real TorrentBD personal screen.
 */
@Composable
fun VaultScreen(state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    val sem = LocalSemanticColors.current
    val view = LocalView.current

    LaunchedEffect(Unit) {
        if (state.profile == null && !state.profileLoading) vm.loadProfile()
        if (state.hnr == null && !state.hnrLoading) vm.loadHnr()
    }

    val profile = state.profile
    val allProfileRows = remember(profile) {
        profile?.let { it.rows + it.extra }.orEmpty()
    }
    val hnrCount = state.hnr?.items?.size ?: 0
    val savedCount = state.localDownloads.size
    val uploadedStat = allProfileRows.firstOrNull { it.first.contains("uploaded", ignoreCase = true) }?.second ?: "—"
    val downloadedStat = allProfileRows.firstOrNull { it.first.contains("downloaded", ignoreCase = true) }?.second ?: "—"
    val ratioStat = allProfileRows.firstOrNull { it.first.contains("ratio", ignoreCase = true) }?.second ?: "—"
    val bonusStat = state.seedbonusInfo?.balance?.takeIf { it.isNotBlank() && it != ratioStat }
        ?: allProfileRows.firstOrNull { it.first.contains("seedbonus", ignoreCase = true) }?.second
        ?: allProfileRows.firstOrNull { it.first.contains("bonus", ignoreCase = true) }?.second

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item("heading") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Vault",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onBackground,
                )
                Text(
                    text = "Your account pulse, swarm, perks, and saved queue",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }

        // Expressive Profile Hero Card matching VaultView.tsx
        item("heroProfile") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(scheme.primaryContainer)
                    .clickable {
                        view.tickHaptic()
                        vm.openProfile()
                    },
            ) {
                OrganicShapeView(
                    shape = OrganicShape.SOFT_BURST,
                    color = scheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier
                        .size(180.dp)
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
                        OrganicShapeView(
                            shape = OrganicShape.SCALLOP,
                            color = scheme.primary.copy(alpha = 0.22f),
                            modifier = Modifier.size(76.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(scheme.surfaceContainerLowest),
                                contentAlignment = Alignment.Center,
                            ) {
                                ProfileAvatar(url = profile?.avatarUrl.orEmpty(), size = 52)
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = profile?.rank?.ifBlank { "TorrentBD Member" } ?: "Account",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onPrimaryContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = profile?.username?.ifBlank { "Member" } ?: "Loading profile…",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = scheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = scheme.onPrimaryContainer,
                        )
                    }
                    // 3-Column Uploaded / Downloaded / Ratio Mono Readout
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
                                    color = scheme.onPrimaryContainer.copy(alpha = 0.72f),
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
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

        // Tracker Activity & Economy
        item("economy") {
            VaultSectionCard(title = "Swarm & Economy") {
                VaultRow(
                    icon = Icons.Outlined.Radar,
                    iconBg = scheme.secondaryContainer,
                    iconTint = scheme.onSecondaryContainer,
                    title = "Active Swarm",
                    subtitle = "Live seeding, leeching & tracker status",
                    onClick = { vm.openActivity() },
                )
                VaultDivider()
                VaultRow(
                    icon = Icons.Outlined.Shield,
                    iconBg = if (hnrCount > 0) sem.warningContainer else sem.successContainer,
                    iconTint = if (hnrCount > 0) sem.onWarningContainer else sem.onSuccessContainer,
                    title = "H&R Shield",
                    subtitle = if (hnrCount == 0) "All clear — zero warnings" else "$hnrCount active warning(s)",
                    onClick = { vm.openHnr() },
                )
                VaultDivider()
                VaultRow(
                    icon = Icons.Outlined.Stars,
                    iconBg = scheme.tertiaryContainer,
                    iconTint = scheme.onTertiaryContainer,
                    title = "Seedbonus Shop",
                    subtitle = bonusStat?.let { "Balance: $it SB" }
                        ?: "Exchange points, history & rates",
                    onClick = { vm.openSeedbonus() },
                )
            }
        }

        // Personal Library
        item("library") {
            VaultSectionCard(title = "Library") {
                VaultRow(
                    icon = Icons.Outlined.Bookmark,
                    iconBg = scheme.primaryContainer,
                    iconTint = scheme.onPrimaryContainer,
                    title = "Bookmarks",
                    subtitle = "Saved torrents & followed topics",
                    onClick = { vm.openBookmarks() },
                )
                VaultDivider()
                VaultRow(
                    icon = Icons.Outlined.DownloadDone,
                    iconBg = scheme.secondaryContainer,
                    iconTint = scheme.onSecondaryContainer,
                    title = "Saved .torrent Queue",
                    subtitle = if (savedCount == 0) "No files saved yet" else "$savedCount file(s) on this device",
                    onClick = { vm.openMyDownloads() },
                )
                VaultDivider()
                VaultRow(
                    icon = Icons.Outlined.History,
                    iconBg = scheme.surfaceContainerHigh,
                    iconTint = scheme.onSurface,
                    title = "Download History",
                    subtitle = "Past snatched releases",
                    onClick = { vm.openDownloadHistory() },
                )
            }
        }

        // Tracker Guide
        item("guide") {
            VaultSectionCard(title = "Tracker Guide") {
                VaultRow(
                    icon = Icons.Outlined.Gavel,
                    iconBg = scheme.surfaceContainerHigh,
                    iconTint = scheme.onSurface,
                    title = "Rules",
                    subtitle = "Site guidelines and ratio policies",
                    onClick = { vm.openReference(Tbd.ReferenceKind.RULES) },
                )
                VaultDivider()
                VaultRow(
                    icon = Icons.Outlined.WorkspacePremium,
                    iconBg = scheme.surfaceContainerHigh,
                    iconTint = scheme.onSurface,
                    title = "User Classes",
                    subtitle = "Promotion requirements & perks",
                    onClick = { vm.openUserClasses() },
                )
                VaultDivider()
                VaultRow(
                    icon = Icons.Outlined.Groups,
                    iconBg = scheme.surfaceContainerHigh,
                    iconTint = scheme.onSurface,
                    title = "Teams",
                    subtitle = "Official staff & internal groups",
                    onClick = { vm.openTeams() },
                )
                VaultDivider()
                VaultRow(
                    icon = Icons.Outlined.HelpOutline,
                    iconBg = scheme.surfaceContainerHigh,
                    iconTint = scheme.onSurface,
                    title = "FAQ",
                    subtitle = "Common questions & troubleshooting",
                    onClick = { vm.openReference(Tbd.ReferenceKind.FAQ) },
                )
            }
        }
    }
}

@Composable
private fun VaultSectionCard(title: String, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = scheme.surfaceContainerLowest,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(28.dp)),
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            )
            Spacer(Modifier.height(2.dp))
            content()
        }
    }
}

@Composable
private fun VaultDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f),
        modifier = Modifier.padding(horizontal = 20.dp),
    )
}

@Composable
private fun VaultRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                view.tickHaptic()
                onClick()
            }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(21.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = scheme.onSurfaceVariant,
        )
    }
}
