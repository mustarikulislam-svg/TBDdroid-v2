package com.torrentbd.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.absoluteValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.torrentbd.app.Exclusive
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.Tbd
import com.torrentbd.app.Torrent
import com.torrentbd.app.UiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Pixel-accurate Kotlin/Compose port of DiscoverView.tsx wired to 100% live TorrentBD data:
 *  - Display header + Archive tonal pill + Bookmarks + circular Refresh
 *  - Full-bleed rounded-[32dp] Exclusives hero carousel with gradient scrim & pill-dot indicator
 *  - 2x2 Account Pulse strip with exact SVG organic watermarks (Ratio, Seedbonus, Swarm, H&R)
 *  - Connected Category button group, Sort pills, Toggle chips, inline Bookmark toggles & thumbnails
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DiscoverScreen(state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    val sem = LocalSemanticColors.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val dataSaver = LocalDataSaver.current
    var gridMode by remember { mutableStateOf(true) }

    val listState = rememberScrollToTopListState()

    LaunchedEffect(Unit) {
        if (state.bookmarks == null && !state.bookmarksLoading) vm.loadBookmarks()
        delay(600)
        if (!state.exclusivesLoaded && !state.exclusivesLoading) vm.loadExclusives()
        if (!state.homeLoaded && !state.homeLoading) vm.loadHomeTorrents(reset = true)
    }

    LaunchedEffect(state.homeTorrents, state.homeFilter, dataSaver) {
        if (!dataSaver && state.homeTorrents.isNotEmpty()) {
            vm.hydrateThumbnails(state.homeTorrents, limit = 40)
        }
    }

    val exclusives = state.exclusives
    val pagerState = rememberPagerState(pageCount = { maxOf(exclusives.size, 1) })
    val reduced = rememberReducedMotion()

    LaunchedEffect(exclusives.size, reduced) {
        if (exclusives.size > 1 && !reduced) {
            while (true) {
                delay(6500)
                if (!pagerState.isScrollInProgress) {
                    val next = (pagerState.currentPage + 1) % exclusives.size
                    pagerState.animateScrollToPage(next)
                }
            }
        }
    }

    // Flexible matching across both rows and extra so real account stats always show cleanly
    val allProfileRows = remember(state.profile) {
        state.profile?.let { it.rows + it.extra }.orEmpty()
    }
    val ratioValue = remember(allProfileRows) {
        findProfileStat(allProfileRows, listOf("ratio"), emptyList()) ?: "—"
    }
    val uploadedValue = remember(allProfileRows) {
        findProfileStat(
            allProfileRows,
            listOf("upload"),
            listOf("speed", "uploads", "count", "last", "history"),
        )?.let { "$it up" } ?: "Live account"
    }
    val bonusValue = remember(state.seedbonusInfo, allProfileRows, ratioValue) {
        val raw = state.seedbonusInfo?.balance?.takeIf { it.isNotBlank() && it != ratioValue }
            ?: findProfileStat(allProfileRows, listOf("seedbonus", "bonus"), listOf("rate", "hour"))
                ?.takeIf { it != ratioValue }
            ?: "—"
        raw.replace(Regex("\\s+([KMBkmb])$"), "$1")
    }
    val seeding = state.activityInfo?.seeding ?: state.profile?.activity?.seeding ?: 0
    val leeching = state.activityInfo?.leeching ?: state.profile?.activity?.leeching ?: 0
    val hnrCount = state.hnr?.items?.size ?: 0

    val activeCategory = if (state.homeCategories.isEmpty()) "" else state.homeCategories.first()
    val categoryOptions = remember {
        listOf(ConnectedOption("", "All")) +
            Tbd.HOME_CATEGORIES.map { ConnectedOption(it, it) }
    }

    val sortOptions = remember {
        listOf(
            Tbd.HomeFilter.ALL to "All",
            Tbd.HomeFilter.STAFF_PICKS to "Staff Picks",
            Tbd.HomeFilter.TRENDING_WEEKLY to "Trending Weekly",
            Tbd.HomeFilter.TRENDING_MONTHLY to "Trending Monthly",
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background),
    ) {
        val widthClass = widthClassFor(maxWidth)
        val gridColumns = when {
            maxWidth >= 960.dp -> 3
            widthClass != WidthClass.COMPACT -> 2
            else -> 1
        }
        val heroEndPeek = when (widthClass) {
            WidthClass.EXPANDED -> 220.dp
            WidthClass.MEDIUM -> 110.dp
            WidthClass.COMPACT -> 24.dp
        }
        val heroHeight = when (widthClass) {
            WidthClass.COMPACT -> 252.dp
            else -> 284.dp
        }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 124.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Header Row
        item("header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Discover",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onBackground,
                    )
                    Text(
                        text = "Curated exclusives and live releases",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = TbdPillShape,
                        color = scheme.secondaryContainer,
                        contentColor = scheme.onSecondaryContainer,
                        modifier = Modifier
                            .height(36.dp)
                            .clip(TbdPillShape)
                            .clickable {
                                view.tickHaptic()
                                vm.openFeatured()
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Archive",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.bookmarkedIds.isNotEmpty()) scheme.primaryContainer
                                else scheme.surfaceContainerHigh,
                            )
                            .clickable {
                                view.tickHaptic()
                                vm.openBookmarks()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmarks",
                            tint = if (state.bookmarkedIds.isNotEmpty()) scheme.primary else scheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(scheme.surfaceContainerHigh)
                            .clickable {
                                view.detentHaptic()
                                vm.loadExclusives(force = true)
                                vm.loadHomeTorrents(reset = true, keepContent = true)
                                vm.loadProfile(force = true)
                                vm.loadBookmarks(force = true)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh",
                            tint = scheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // 2. Full-Bleed Hero Exclusives Carousel
        item("hero") {
            if (exclusives.isEmpty() && state.exclusivesLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroHeight)
                        .clip(RoundedCornerShape(32.dp))
                        .background(scheme.surfaceContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    ExpressiveLoader(size = 54.dp)
                }
            } else if (exclusives.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(end = if (exclusives.size > 1) heroEndPeek else 0.dp),
                        pageSpacing = 12.dp,
                    ) { page ->
                        val item = exclusives[page]
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                            .absoluteValue
                            .coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    val s = 1f - (pageOffset * 0.06f)
                                    scaleX = s
                                    scaleY = s
                                    alpha = 1f - (pageOffset * 0.22f)
                                },
                        ) {
                            ExclusiveHeroCard(
                                item = item,
                                cardHeight = heroHeight,
                                onOpen = {
                                    view.detentHaptic()
                                    vm.openTorrent(item.id)
                                },
                                onPrev = {
                                    scope.launch {
                                        view.tickHaptic()
                                        val prev = (page - 1 + exclusives.size) % exclusives.size
                                        pagerState.animateScrollToPage(prev)
                                    }
                                },
                                onNext = {
                                    scope.launch {
                                        view.tickHaptic()
                                        val next = (page + 1) % exclusives.size
                                        pagerState.animateScrollToPage(next)
                                    }
                                },
                            )
                        }
                    }

                    // Exact 1:1 morphing pill-dot carousel indicator matching all available exclusives
                    val activeDot = pagerState.currentPage.coerceIn(0, (exclusives.size - 1).coerceAtLeast(0))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            repeat(exclusives.size) { idx ->
                                val isActive = idx == activeDot
                                val dotSize = if (exclusives.size > 12) 6.dp else 7.dp
                                val dotW by animateDpAsState(
                                    targetValue = if (isActive) 22.dp else dotSize,
                                    animationSpec = if (reduced) snap() else spring(
                                        dampingRatio = 0.72f,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                    label = "heroDot",
                                )
                                val dotColor by animateColorAsState(
                                    targetValue = if (isActive) scheme.primary else scheme.outlineVariant,
                                    animationSpec = if (reduced) snap() else TbdMotion.effects(),
                                    label = "heroDotColor",
                                )
                                Box(
                                    modifier = Modifier
                                        .width(dotW)
                                        .height(dotSize)
                                        .clip(TbdPillShape)
                                        .background(dotColor)
                                        .clickable {
                                            scope.launch {
                                                view.tickHaptic()
                                                pagerState.animateScrollToPage(idx)
                                            }
                                        },
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "${activeDot + 1}/${exclusives.size}",
                            style = MaterialTheme.typography.labelSmall.tnum(),
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        // 3. 2x2 Account Pulse Strip (exact MaterialShapes.tsx SVG watermarks)
        item("pulse") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PulseStatCard(
                        label = "Ratio",
                        value = ratioValue,
                        meta = uploadedValue,
                        shape = OrganicShape.SOFT_BURST,
                        containerColor = scheme.primaryContainer,
                        contentColor = scheme.onPrimaryContainer,
                        watermarkColor = scheme.primary.copy(alpha = 0.25f),
                        onClick = {
                            view.tickHaptic()
                            vm.openVault(0)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    PulseStatCard(
                        label = "Seedbonus",
                        value = bonusValue,
                        meta = "Shop & perks",
                        shape = OrganicShape.COOKIE_7,
                        containerColor = scheme.tertiaryContainer,
                        contentColor = scheme.onTertiaryContainer,
                        watermarkColor = scheme.tertiary.copy(alpha = 0.25f),
                        onClick = {
                            view.tickHaptic()
                            vm.openVault(3)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PulseStatCard(
                        label = "Active Swarm",
                        value = "$seeding / $leeching",
                        meta = "Seeding / Leeching",
                        shape = OrganicShape.CLOVER,
                        containerColor = scheme.secondaryContainer,
                        contentColor = scheme.onSecondaryContainer,
                        watermarkColor = scheme.secondary.copy(alpha = 0.25f),
                        onClick = {
                            view.tickHaptic()
                            vm.openVault(1)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    PulseStatCard(
                        label = "H&R Shield",
                        value = if (hnrCount == 0) "Clear" else hnrCount.toString(),
                        meta = if (hnrCount == 0) "All cleared" else "Active warning",
                        shape = OrganicShape.SCALLOP,
                        containerColor = if (hnrCount > 0) sem.warningContainer else sem.successContainer,
                        contentColor = if (hnrCount > 0) sem.onWarningContainer else sem.onSuccessContainer,
                        watermarkColor = if (hnrCount > 0) sem.warning.copy(alpha = 0.25f) else sem.success.copy(alpha = 0.25f),
                        onClick = {
                            view.tickHaptic()
                            vm.openVault(2)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 4. Browse Torrents Header + Controls
        item("feedHeader") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Browse torrents",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onBackground,
                    )
                    Row(
                        modifier = Modifier
                            .clip(TbdPillShape)
                            .background(scheme.surfaceContainer)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (gridMode) scheme.surfaceContainerLowest else Color.Transparent)
                                .clickable {
                                    view.toggleHaptic()
                                    gridMode = true
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.GridView,
                                contentDescription = "Grid view",
                                tint = if (gridMode) scheme.primary else scheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (!gridMode) scheme.surfaceContainerLowest else Color.Transparent)
                                .clickable {
                                    view.toggleHaptic()
                                    gridMode = false
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ViewAgenda,
                                contentDescription = "List view",
                                tint = if (!gridMode) scheme.primary else scheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                // Connected Category Group
                ExpressiveConnectedGroup(
                    options = categoryOptions,
                    selected = activeCategory,
                    onSelect = { cat ->
                        if (cat.isEmpty()) {
                            vm.clearHomeFilters()
                        } else {
                            vm.setHomeCategory("")
                            vm.setHomeCategory(cat)
                        }
                    },
                    scrollable = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                // Sort Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    sortOptions.forEach { (filter, label) ->
                        val active = state.homeFilter == filter
                        Box(
                            modifier = Modifier
                                .height(32.dp)
                                .clip(TbdPillShape)
                                .background(if (active) scheme.onSurface else scheme.surfaceContainer)
                                .clickable {
                                    view.tickHaptic()
                                    vm.setHomeFilter(filter)
                                }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) scheme.surface else scheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Filter Toggles (Freeleech / Internal / Active)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ExpressiveFilterToggle(
                        label = "Freeleech",
                        icon = Icons.Outlined.AutoAwesome,
                        active = state.homeFreeleech,
                        onClick = { vm.toggleHomeFreeleech() },
                    )
                    ExpressiveFilterToggle(
                        label = "Internal",
                        icon = Icons.Outlined.VerifiedUser,
                        active = state.homeInternal,
                        onClick = { vm.toggleHomeInternal() },
                    )
                    ExpressiveFilterToggle(
                        label = "Active",
                        icon = Icons.Outlined.TrendingUp,
                        active = state.homeActive,
                        onClick = { vm.toggleHomeActive() },
                    )
                }
            }
        }

        // 5. Feed Content
        if (state.homeLoading && state.homeTorrents.isEmpty()) {
            item("feedLoading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ExpressiveLoader(size = 48.dp)
                }
            }
        } else if (state.homeTorrents.isEmpty()) {
            item("feedEmpty") {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = scheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OrganicShapeView(
                            shape = OrganicShape.COOKIE_7,
                            color = scheme.primaryContainer,
                            modifier = Modifier.size(64.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Text(
                            "No releases match these filters",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Button(
                            onClick = { vm.clearHomeFilters() },
                            shape = TbdPillShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = scheme.primaryContainer,
                                contentColor = scheme.onPrimaryContainer,
                            ),
                        ) {
                            Text("Reset filters")
                        }
                    }
                }
            }
        } else if (gridMode) {
            if (gridColumns <= 1) {
                items(state.homeTorrents, key = { "g-${it.id}" }) { torrent ->
                    val resolvedPoster = torrent.posterUrl.ifBlank { state.posterCache[torrent.id].orEmpty() }
                    val isBookmarked = torrent.id in state.bookmarkedIds
                    DiscoverTorrentCard(
                        torrent = torrent,
                        posterUrl = resolvedPoster,
                        bookmarked = isBookmarked,
                        bookmarkBusy = state.actionBusy == "bookmark:${torrent.id}",
                        downloading = state.downloadingId == torrent.id,
                        onOpen = { vm.openTorrent(torrent.id) },
                        onToggleBookmark = { vm.toggleTorrentBookmark(torrent.id, !isBookmarked) },
                        onDownload = { vm.download(torrent.id, torrent.title) },
                    )
                }
            } else {
                val rows = state.homeTorrents.chunked(gridColumns)
                items(rows, key = { row -> "gr-${row.first().id}" }) { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        row.forEach { torrent ->
                            val resolvedPoster = torrent.posterUrl.ifBlank { state.posterCache[torrent.id].orEmpty() }
                            val isBookmarked = torrent.id in state.bookmarkedIds
                            Box(modifier = Modifier.weight(1f)) {
                                DiscoverTorrentCard(
                                    torrent = torrent,
                                    posterUrl = resolvedPoster,
                                    bookmarked = isBookmarked,
                                    bookmarkBusy = state.actionBusy == "bookmark:${torrent.id}",
                                    downloading = state.downloadingId == torrent.id,
                                    onOpen = { vm.openTorrent(torrent.id) },
                                    onToggleBookmark = { vm.toggleTorrentBookmark(torrent.id, !isBookmarked) },
                                    onDownload = { vm.download(torrent.id, torrent.title) },
                                )
                            }
                        }
                        repeat(gridColumns - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            item("listContainer") {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = scheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, scheme.outlineVariant.copy(alpha = 0.30f), RoundedCornerShape(28.dp)),
                ) {
                    Column {
                        state.homeTorrents.forEachIndexed { idx, torrent ->
                            val resolvedPoster = torrent.posterUrl.ifBlank { state.posterCache[torrent.id].orEmpty() }
                            val isBookmarked = torrent.id in state.bookmarkedIds
                            DiscoverTorrentListRow(
                                torrent = torrent,
                                posterUrl = resolvedPoster,
                                bookmarked = isBookmarked,
                                bookmarkBusy = state.actionBusy == "bookmark:${torrent.id}",
                                downloading = state.downloadingId == torrent.id,
                                onOpen = { vm.openTorrent(torrent.id) },
                                onToggleBookmark = { vm.toggleTorrentBookmark(torrent.id, !isBookmarked) },
                                onDownload = { vm.download(torrent.id, torrent.title) },
                            )
                            if (idx != state.homeTorrents.lastIndex) {
                                HorizontalDivider(
                                    color = scheme.outlineVariant.copy(alpha = 0.28f),
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (state.homeHasNext) {
            item("loadMore") {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Button(
                        onClick = { vm.loadHomeTorrents(reset = false) },
                        enabled = !state.homeLoading,
                        shape = TbdPillShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.secondaryContainer,
                            contentColor = scheme.onSecondaryContainer,
                        ),
                    ) {
                        if (state.homeLoading) {
                            ExpressiveLoader(size = 18.dp, contained = false)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Load more releases")
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun ExclusiveHeroCard(
    item: Exclusive,
    cardHeight: androidx.compose.ui.unit.Dp,
    onOpen: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    val posterWidth = (cardHeight - 36.dp) * (2f / 3f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
            .clip(RoundedCornerShape(30.dp))
            .clickable(onClick = onOpen),
    ) {
        BlurredPosterBackdrop(
            url = item.posterUrl,
            category = "Exclusive",
            seedKey = item.id.ifBlank { item.title },
            scrimAlphaTop = 0.28f,
            scrimAlphaMid = 0.50f,
            scrimAlphaBottom = 0.88f,
            modifier = Modifier.fillMaxSize(),
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AdaptivePosterFrame(
                url = item.posterUrl,
                category = "Exclusive",
                seedKey = item.id.ifBlank { item.title },
                contentDescription = item.title,
                shape = RoundedCornerShape(18.dp),
                targetRatio = PosterAspect.PORTRAIT.ratio,
                rimHighlight = true,
                modifier = Modifier
                    .width(posterWidth)
                    .aspectRatio(PosterAspect.PORTRAIT.ratio),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.36f))
                            .clickable(onClick = onPrev),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChevronLeft,
                            contentDescription = "Previous",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.36f))
                            .clickable(onClick = onNext),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = buildString {
                            append("EXCLUSIVE")
                            if (item.size.isNotBlank()) append(" · ${item.size}")
                        },
                        style = MaterialTheme.typography.labelSmall.tnum(),
                        color = Color(0xFFFFD49E),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${item.seeders} S · ${item.leechers} L",
                        style = MaterialTheme.typography.labelMedium.tnum(),
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                    )
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Open release",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Icon(
                            imageVector = Icons.Outlined.NorthEast,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PulseStatCard(
    label: String,
    value: String,
    meta: String,
    shape: OrganicShape,
    containerColor: Color,
    contentColor: Color,
    watermarkColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(184.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(18.dp),
    ) {
        OrganicShapeView(
            shape = shape,
            color = watermarkColor,
            modifier = Modifier
                .size(136.dp)
                .align(Alignment.TopCenter)
                .offset(y = 8.dp),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor.copy(alpha = 0.82f),
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.tnum(),
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ExpressiveFilterToggle(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    Row(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) scheme.tertiary else Color.Transparent)
            .then(
                if (active) Modifier
                else Modifier.border(1.dp, scheme.outlineVariant.copy(alpha = 0.70f), RoundedCornerShape(12.dp)),
            )
            .clickable {
                view.toggleHaptic()
                onClick()
            }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) scheme.onTertiary else scheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (active) scheme.onTertiary else scheme.onSurfaceVariant,
        )
    }
}

@Composable
fun DiscoverTorrentCard(
    torrent: Torrent,
    posterUrl: String,
    bookmarked: Boolean,
    bookmarkBusy: Boolean,
    downloading: Boolean,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit,
    onDownload: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val sem = LocalSemanticColors.current
    val view = LocalView.current
    val posterAspect = resolvePosterAspect(torrent.category)
    val thumbHeight = 148.dp
    val thumbWidth = when (posterAspect) {
        PosterAspect.PORTRAIT -> 98.dp
        PosterAspect.SQUARE -> 112.dp
        PosterAspect.LANDSCAPE -> 124.dp
    }
    val thumbHeightResolved = when (posterAspect) {
        PosterAspect.PORTRAIT -> thumbHeight
        PosterAspect.SQUARE -> 112.dp
        PosterAspect.LANDSCAPE -> 96.dp
    }
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = scheme.surfaceContainerLowest,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.24f), RoundedCornerShape(26.dp))
            .clickable {
                view.tickHaptic()
                onOpen()
            },
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 20.dp, bottomEnd = 20.dp)),
            ) {
                BlurredPosterBackdrop(
                    url = posterUrl,
                    category = torrent.category,
                    seedKey = torrent.id.ifBlank { torrent.title },
                    scrimAlphaTop = 0.26f,
                    scrimAlphaMid = 0.48f,
                    scrimAlphaBottom = 0.84f,
                    modifier = Modifier.matchParentSize(),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdaptivePosterFrame(
                        url = posterUrl,
                        category = torrent.category,
                        seedKey = torrent.id.ifBlank { torrent.title },
                        contentDescription = torrent.title,
                        shape = RoundedCornerShape(16.dp),
                        targetRatio = posterAspect.ratio,
                        rimHighlight = true,
                        modifier = Modifier.size(width = thumbWidth, height = thumbHeightResolved),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (torrent.freeleech) {
                            Surface(
                                shape = TbdPillShape,
                                color = scheme.tertiaryContainer.copy(alpha = 0.94f),
                                contentColor = scheme.onTertiaryContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = "Freeleech",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                        Text(
                            text = buildString {
                                append(torrent.category.ifBlank { "Release" })
                                if (torrent.added.isNotBlank()) append(" · ${torrent.added}")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = torrent.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = torrent.size,
                            style = MaterialTheme.typography.labelMedium.tnum(),
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                        Text("·", color = scheme.onSurfaceVariant.copy(alpha = 0.5f))
                        Text(
                            text = "${torrent.seeders} S",
                            style = MaterialTheme.typography.labelMedium.tnum(),
                            fontWeight = FontWeight.Medium,
                            color = sem.success,
                            maxLines = 1,
                        )
                        Text(
                            text = "/ ${torrent.leechers} L",
                            style = MaterialTheme.typography.labelMedium.tnum(),
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (bookmarked) scheme.primaryContainer
                                    else scheme.surfaceContainer,
                                )
                                .clickable(enabled = !bookmarkBusy) {
                                    view.toggleHaptic()
                                    onToggleBookmark()
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (bookmarkBusy) {
                                ExpressiveLoader(size = 16.dp, contained = false)
                            } else {
                                Icon(
                                    imageVector = if (bookmarked) Icons.Outlined.BookmarkAdded else Icons.Outlined.BookmarkBorder,
                                    contentDescription = if (bookmarked) "Remove bookmark" else "Bookmark",
                                    tint = if (bookmarked) scheme.primary else scheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                        ExpressiveDownloadButton(
                            downloading = downloading,
                            size = 40.dp,
                            onClick = onDownload,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DiscoverTorrentListRow(
    torrent: Torrent,
    posterUrl: String,
    bookmarked: Boolean,
    bookmarkBusy: Boolean,
    downloading: Boolean,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit,
    onDownload: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    val posterAspect = resolvePosterAspect(torrent.category)
    val rowThumbHeight = 84.dp
    val rowThumbWidth = rowThumbnailWidth(rowThumbHeight, posterAspect)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                view.tickHaptic()
                onOpen()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AdaptivePosterFrame(
            url = posterUrl,
            category = torrent.category,
            seedKey = torrent.id.ifBlank { torrent.title },
            contentDescription = torrent.title,
            shape = RoundedCornerShape(14.dp),
            targetRatio = posterAspect.ratio,
            compact = true,
            modifier = Modifier.size(width = rowThumbWidth, height = rowThumbHeight),
            overlay = if (torrent.freeleech) {
                {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .clip(TbdPillShape)
                            .background(scheme.tertiaryContainer.copy(alpha = 0.94f))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "FL",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = scheme.onTertiaryContainer,
                        )
                    }
                }
            } else null,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = buildString {
                    append(torrent.category.ifBlank { "Release" })
                    if (torrent.added.isNotBlank()) append(" · ${torrent.added}")
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (torrent.freeleech) scheme.tertiary else scheme.primary,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = torrent.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${torrent.size} · ${torrent.seeders} seeders · ${torrent.completed} done",
                style = MaterialTheme.typography.labelSmall.tnum(),
                fontSize = 11.sp,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (bookmarked) scheme.primaryContainer
                        else scheme.surfaceContainer,
                    )
                    .clickable(enabled = !bookmarkBusy) {
                        view.toggleHaptic()
                        onToggleBookmark()
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (bookmarkBusy) {
                    ExpressiveLoader(size = 15.dp, contained = false)
                } else {
                    Icon(
                        imageVector = if (bookmarked) Icons.Outlined.BookmarkAdded else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (bookmarked) "Remove bookmark" else "Bookmark",
                        tint = if (bookmarked) scheme.primary else scheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            ExpressiveDownloadButton(
                downloading = downloading,
                size = 38.dp,
                onClick = onDownload,
            )
        }
    }
}

/** M3 Expressive morphing pill-to-circle download icon button with spring press bounce. */
@Composable
internal fun ExpressiveDownloadButton(
    downloading: Boolean,
    size: androidx.compose.ui.unit.Dp,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium),
        label = "dlScale",
    )
    val corner by animateDpAsState(
        targetValue = if ((pressed && enabled) || downloading) size / 2f else 14.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "dlCorner",
    )
    val shape = RoundedCornerShape(corner)
    val bgColor = when {
        downloading -> scheme.primaryContainer
        !enabled -> scheme.onSurface.copy(alpha = 0.12f)
        else -> scheme.primary
    }
    val iconTint = when {
        !enabled && !downloading -> scheme.onSurface.copy(alpha = 0.38f)
        else -> scheme.onPrimary
    }
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && !downloading,
            ) {
                view.confirmHaptic()
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (downloading) {
            ExpressiveLoader(size = size * 0.44f, color = scheme.onPrimaryContainer, contained = false)
        } else {
            Icon(
                imageVector = Icons.Outlined.Download,
                contentDescription = "Download",
                tint = iconTint,
                modifier = Modifier.size(size * 0.46f),
            )
        }
    }
}

/** Exact Compose port of ExpressivePoster in MaterialShapes.tsx for category artwork headers. */
@Composable
fun ExpressiveCategoryPoster(
    category: String,
    seedKey: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val catLower = category.lowercase()
    val icon = when {
        catLower.contains("tv") || catLower.contains("series") || catLower.contains("episode") -> Icons.Outlined.Tv
        catLower.contains("game") || catLower.contains("pc") || catLower.contains("console") -> Icons.Outlined.SportsEsports
        catLower.contains("music") || catLower.contains("audio") || catLower.contains("flac") -> Icons.Outlined.MusicNote
        catLower.contains("anime") -> Icons.Outlined.AutoAwesome
        catLower.contains("book") || catLower.contains("ebook") || catLower.contains("comic") -> Icons.Outlined.Book
        catLower.contains("tutor") || catLower.contains("course") || catLower.contains("doc") -> Icons.Outlined.School
        else -> Icons.Outlined.Movie
    }
    val hueIndex = kotlin.math.abs(seedKey.hashCode()) % 3
    val container = when (hueIndex) {
        1 -> scheme.secondaryContainer
        2 -> scheme.tertiaryContainer
        else -> scheme.primaryContainer
    }
    val onContainer = when (hueIndex) {
        1 -> scheme.onSecondaryContainer
        2 -> scheme.onTertiaryContainer
        else -> scheme.onPrimaryContainer
    }
    val watermark = when (hueIndex) {
        1 -> scheme.secondary.copy(alpha = 0.22f)
        2 -> scheme.tertiary.copy(alpha = 0.22f)
        else -> scheme.primary.copy(alpha = 0.20f)
    }
    val shape = when (kotlin.math.abs(seedKey.hashCode() / 3) % 4) {
        1 -> OrganicShape.SOFT_BURST
        2 -> OrganicShape.CLOVER
        3 -> OrganicShape.SCALLOP
        else -> OrganicShape.COOKIE_7
    }

    Box(
        modifier = modifier.background(container),
        contentAlignment = Alignment.Center,
    ) {
        OrganicShapeView(
            shape = shape,
            color = watermark,
            modifier = Modifier
                .size(if (compact) 54.dp else 148.dp)
                .rotate(-8f),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 0.dp else 6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 32.dp else 48.dp)
                    .clip(RoundedCornerShape(if (compact) 11.dp else 16.dp))
                    .background(scheme.surfaceContainerLowest.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = onContainer,
                    modifier = Modifier.size(if (compact) 17.dp else 22.dp),
                )
            }
            if (!compact) {
                Text(
                    text = category.ifBlank { "Release" },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = onContainer.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun findProfileStat(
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
