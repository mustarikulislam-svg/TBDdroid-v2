package com.torrentbd.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.SearchFilters
import com.torrentbd.app.Tbd
import com.torrentbd.app.UiState

/**
 * Pixel-accurate Kotlin/Compose port of ExploreView.tsx wired to 100% live TorrentBD Khoj search:
 *  - Display heading "Explore" + subtitle + tonal Watchlists button
 *  - Giant 56dp pill search bar + 56dp rounded-[18dp] filter toggle button
 *  - Connected scope switcher (Torrents | Movies | TV Series | Forums | Users | FAQ)
 *  - Expandable rounded-[28dp] filter panel + clean zero-pill rounded-[28dp] results container
 */
@Composable
fun BrowseScreen(state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    val sem = LocalSemanticColors.current
    val scope = state.searchScope
    val uri = LocalUriHandler.current
    val reduced = rememberReducedMotion()
    val view = LocalView.current
    val focusManager = LocalFocusManager.current
    var showFilters by remember { mutableStateOf(false) }
    var searchFocused by remember { mutableStateOf(false) }
    var torrentGridMode by remember { mutableStateOf(true) }
    val listState = rememberScrollToTopListState()
    val activeChips = activeFilterChips(state.searchFilters, scope)
    val filterCount = activeFilterCount(state.searchFilters, scope)

    val resultCount = when (scope) {
        Tbd.SearchScope.TORRENTS -> state.searchTorrents.size
        Tbd.SearchScope.MOVIES, Tbd.SearchScope.SERIES -> state.searchMedia.size
        Tbd.SearchScope.FORUMS -> state.searchTopics.size
        Tbd.SearchScope.FAQ -> state.searchFaqs.size
        Tbd.SearchScope.USERS -> state.searchUsers.size
    }

    val scopeOptions = remember {
        listOf(
            ConnectedOption(Tbd.SearchScope.TORRENTS, "Torrents"),
            ConnectedOption(Tbd.SearchScope.MOVIES, "Movies"),
            ConnectedOption(Tbd.SearchScope.SERIES, "TV Series"),
            ConnectedOption(Tbd.SearchScope.FORUMS, "Forums"),
            ConnectedOption(Tbd.SearchScope.USERS, "Users"),
            ConnectedOption(Tbd.SearchScope.FAQ, "FAQ"),
        )
    }

    val placeholder = when (scope) {
        Tbd.SearchScope.TORRENTS -> "Search releases, tags, IMDb…"
        Tbd.SearchScope.MOVIES -> "Search movies…"
        Tbd.SearchScope.SERIES -> "Search TV series…"
        Tbd.SearchScope.FORUMS -> "Search forum topics…"
        Tbd.SearchScope.FAQ -> "Search FAQ…"
        Tbd.SearchScope.USERS -> "Search members…"
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Header Row
        item("exploreHeader") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Explore",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onBackground,
                    )
                    Text(
                        text = "Unified Khoj search, Movies & TV, and Watchlists",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = TbdPillShape,
                    color = scheme.secondaryContainer,
                    contentColor = scheme.onSecondaryContainer,
                    modifier = Modifier
                        .height(36.dp)
                        .clip(TbdPillShape)
                        .clickable {
                            view.tickHaptic()
                            val kind = if (scope == Tbd.SearchScope.SERIES) {
                                Tbd.MediaKind.TV
                            } else {
                                Tbd.MediaKind.MOVIE
                            }
                            vm.openWatchlists(kind)
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Watchlists",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // 2. Expressive Expandable 56dp Search Bar + Filter Toggle Button
        item("searchBar") {
            val barCorner by animateDpAsState(
                targetValue = if (searchFocused) 22.dp else 28.dp,
                animationSpec = if (reduced) snap() else TbdMotion.expressiveSpatialFast(),
                label = "searchCorner",
            )
            val barBg by animateColorAsState(
                targetValue = if (searchFocused) scheme.surfaceContainerHigh else scheme.surfaceContainer,
                animationSpec = if (reduced) snap() else TbdMotion.effects(),
                label = "searchBg",
            )
            val barBorder by animateColorAsState(
                targetValue = if (searchFocused) scheme.primary.copy(alpha = 0.55f) else Color.Transparent,
                animationSpec = if (reduced) snap() else TbdMotion.effects(),
                label = "searchBorder",
            )
            val barShape = RoundedCornerShape(barCorner)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(barShape)
                        .background(barBg)
                        .border(1.5.dp, barBorder, barShape)
                        .padding(start = 18.dp, end = if (state.query.isNotEmpty() || searchFocused) 10.dp else 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (state.query.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = scheme.onSurfaceVariant.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = state.query,
                            onValueChange = vm::setQuery,
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = BodyFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = scheme.onSurface,
                            ),
                            cursorBrush = SolidColor(scheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    view.confirmHaptic()
                                    focusManager.clearFocus()
                                    vm.search(reset = true)
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { searchFocused = it.isFocused },
                        )
                    }
                    if (state.busy) {
                        ExpressiveLoader(size = 18.dp, contained = false)
                    } else if (state.query.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(scheme.surfaceContainerHighest)
                                .clickable {
                                    view.tickHaptic()
                                    vm.setQuery("")
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear search",
                                tint = scheme.onSurface,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Surface(
                            shape = TbdPillShape,
                            color = scheme.primary,
                            contentColor = scheme.onPrimary,
                            modifier = Modifier
                                .height(36.dp)
                                .clip(TbdPillShape)
                                .clickable {
                                    view.confirmHaptic()
                                    focusManager.clearFocus()
                                    vm.search(reset = true)
                                },
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Go",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                // 56dp rounded-[18dp] Filter Toggle Button
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (showFilters || filterCount > 0) scheme.primary
                            else scheme.secondaryContainer,
                        )
                        .clickable {
                            view.toggleHaptic()
                            showFilters = !showFilters
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Toggle filters",
                        tint = if (showFilters || filterCount > 0) scheme.onPrimary
                        else scheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                    if (filterCount > 0 && !showFilters) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(scheme.tertiary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = filterCount.toString(),
                                color = scheme.onTertiary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // 3. Connected Scope Switcher
        item("scopeSwitcher") {
            ExpressiveConnectedGroup(
                options = scopeOptions,
                selected = scope,
                onSelect = { vm.setSearchScope(it) },
                scrollable = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // 4. Expandable Filter Panel
        item("filtersPanel") {
            AnimatedVisibility(
                visible = showFilters,
                enter = expandVertically(
                    animationSpec = if (reduced) snap() else TbdMotion.standardSpatial(),
                ) + fadeIn(tween(if (reduced) 0 else TbdMotion.DEFAULT_MS)),
                exit = shrinkVertically(
                    animationSpec = if (reduced) snap() else TbdMotion.standardSpatial(),
                ) + fadeOut(tween(if (reduced) 0 else TbdMotion.FAST_MS)),
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = scheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SearchFilterPanel(
                        scope = scope,
                        initial = state.searchFilters,
                        onApply = {
                            vm.updateSearchFilters(it)
                            showFilters = false
                        },
                    )
                }
            }
        }

        // 5. Active Filter Summary Line
        if (activeChips.isNotEmpty()) {
            item("activeChips") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    activeChips.forEach { label ->
                        Box(
                            modifier = Modifier
                                .clip(TbdPillShape)
                                .background(scheme.secondaryContainer)
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            view.tickHaptic()
                            vm.clearSearchFilters()
                        },
                    ) { Text("Clear all") }
                }
            }
        }

        // 6. Recent Searches Row
        if (state.query.isBlank() && state.searchHistory.isNotEmpty() && state.searchFilters == SearchFilters()) {
            item("recentSearches") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Recent:",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                    state.searchHistory.forEach { history ->
                        Box(
                            modifier = Modifier
                                .height(30.dp)
                                .clip(TbdPillShape)
                                .background(scheme.surfaceContainer)
                                .clickable {
                                    view.tickHaptic()
                                    vm.applySearchHistory(history)
                                }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = history,
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onSurface,
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            view.tickHaptic()
                            vm.clearSearchHistory()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp),
                    ) { Text("Clear", style = MaterialTheme.typography.labelMedium) }
                }
            }
        }

        // 7. Result Count Label
        if (resultCount > 0) {
            item("resultCount") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = buildString {
                            append(state.total?.let { "$it results" } ?: "$resultCount results")
                            append(" · Page ${state.page}")
                        },
                        style = MaterialTheme.typography.labelMedium.tnum(),
                        color = scheme.onSurfaceVariant,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (state.busy) ExpressiveLoader(size = 16.dp, contained = false)
                        if (scope == Tbd.SearchScope.TORRENTS) {
                            Row(
                                modifier = Modifier
                                    .clip(TbdPillShape)
                                    .background(scheme.surfaceContainer)
                                    .padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(if (torrentGridMode) scheme.surfaceContainerLowest else Color.Transparent)
                                        .clickable {
                                            view.toggleHaptic()
                                            torrentGridMode = true
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.GridView,
                                        contentDescription = "Card view",
                                        tint = if (torrentGridMode) scheme.primary else scheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(if (!torrentGridMode) scheme.surfaceContainerLowest else Color.Transparent)
                                        .clickable {
                                            view.toggleHaptic()
                                            torrentGridMode = false
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ViewAgenda,
                                        contentDescription = "List view",
                                        tint = if (!torrentGridMode) scheme.primary else scheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 8. Results Content
        when {
            state.busy && resultCount == 0 -> item("searching") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 52.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ExpressiveLoader(size = 48.dp)
                        Text(
                            text = "Searching ${scope.label.lowercase()}…",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }

            resultCount == 0 -> item("empty") {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = scheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 42.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OrganicShapeView(
                            shape = OrganicShape.COOKIE_7,
                            color = scheme.primaryContainer,
                            modifier = Modifier.size(64.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Text(
                            text = if (state.searched) "Nothing found" else "Search ${scope.label}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface,
                        )
                        Text(
                            text = if (state.searched) "Try a different keyword or loosen filters."
                            else "Type a release, movie, member, or tap Filters to browse.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }

            scope == Tbd.SearchScope.TORRENTS && torrentGridMode -> {
                itemsIndexed(
                    state.searchTorrents,
                    key = { _, torrent -> "tg-${torrent.id}" },
                ) { index, torrent ->
                    val resolvedPoster = torrent.posterUrl.ifBlank { state.posterCache[torrent.id].orEmpty() }
                    val isBookmarked = torrent.id in state.bookmarkedIds
                    Box(modifier = Modifier.staggeredAppear(index)) {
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
            }

            scope == Tbd.SearchScope.TORRENTS -> item("torrentResultsList") {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = scheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, scheme.outlineVariant.copy(alpha = 0.28f), RoundedCornerShape(28.dp)),
                ) {
                    Column {
                        state.searchTorrents.forEachIndexed { idx, torrent ->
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
                            if (idx != state.searchTorrents.lastIndex) {
                                HorizontalDivider(
                                    color = scheme.outlineVariant.copy(alpha = 0.28f),
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }

            scope == Tbd.SearchScope.MOVIES || scope == Tbd.SearchScope.SERIES -> {
                itemsIndexed(
                    state.searchMedia,
                    key = { _, item -> "m-${item.id}" },
                ) { index, item ->
                    MediaCard(
                        item = item,
                        onClick = { vm.openMediaDetail(item.kind, item.id) },
                        modifier = Modifier.staggeredAppear(index),
                    )
                }
            }

            scope == Tbd.SearchScope.FORUMS -> item("forumResults") {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = scheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, scheme.outlineVariant.copy(alpha = 0.28f), RoundedCornerShape(28.dp)),
                ) {
                    Column {
                        state.searchTopics.forEachIndexed { idx, topic ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        view.tickHaptic()
                                        vm.openForumTopic(topic.topicId, topic.title)
                                    }
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = topic.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (topic.meta.isNotBlank()) {
                                    Text(
                                        text = topic.meta,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (idx != state.searchTopics.lastIndex) {
                                HorizontalDivider(
                                    color = scheme.outlineVariant.copy(alpha = 0.28f),
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                )
                            }
                        }
                    }
                }
            }

            scope == Tbd.SearchScope.FAQ -> {
                itemsIndexed(
                    state.searchFaqs,
                    key = { _, item -> "faq-${item.id}" },
                ) { _, faq ->
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = scheme.surfaceContainerLowest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.28f), RoundedCornerShape(24.dp))
                            .clickable {
                                view.tickHaptic()
                                runCatching { uri.openUri(faq.url) }
                            },
                    ) {
                        Text(
                            text = faq.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface,
                            modifier = Modifier.padding(18.dp),
                        )
                    }
                }
            }

            scope == Tbd.SearchScope.USERS -> {
                itemsIndexed(
                    state.searchUsers,
                    key = { _, item -> "u-${item.id}" },
                ) { _, user ->
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = scheme.surfaceContainerLowest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.28f), RoundedCornerShape(26.dp))
                            .clickable {
                                view.tickHaptic()
                                vm.openUser(user.id)
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.username,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurface,
                                )
                                if (user.rank.isNotBlank() || user.details.isNotBlank()) {
                                    Text(
                                        text = listOf(user.rank, user.details)
                                            .filter { it.isNotBlank() }
                                            .distinct()
                                            .joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 9. Pagination Row
        if (scope != Tbd.SearchScope.FAQ && (state.page > 1 || state.hasNext)) {
            item("pagination") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = {
                            view.tickHaptic()
                            vm.jumpToFirstPage()
                        },
                        enabled = state.page > 1 && !state.busy,
                    ) { Text("First page") }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = TbdPillShape,
                        color = scheme.secondaryContainer,
                        contentColor = scheme.onSecondaryContainer,
                    ) {
                        Text(
                            text = "Page ${state.page}",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelLarge.tnum(),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(
                        onClick = {
                            view.tickHaptic()
                            vm.nextPage()
                        },
                        enabled = state.hasNext && !state.busy,
                    ) { Text("Next") }
                }
            }
        }
    }
}

private fun activeFilterCount(filters: SearchFilters, scope: Tbd.SearchScope): Int {
    var count = 0
    if (filters.special.isNotBlank() && !isDefaultSpecial(filters.special, scope)) count++
    if (scope == Tbd.SearchScope.TORRENTS) {
        if (filters.categories.isNotEmpty()) count++
        if (filters.sort.isNotBlank() && filters.sort != "time") count++
        if (filters.freeleech) count++
        if (filters.internalOnly) count++
        if (filters.activeOnly) count++
        if (filters.yearFrom.isNotBlank()) count++
        if (filters.yearTo.isNotBlank()) count++
        if (filters.minRating.isNotBlank()) count++
    }
    if (scope == Tbd.SearchScope.MOVIES || scope == Tbd.SearchScope.SERIES) {
        if (filters.genre.isNotBlank()) count++
        if (filters.yearFrom.isNotBlank()) count++
        if (filters.yearTo.isNotBlank()) count++
        if (filters.minRating.isNotBlank()) count++
    }
    if (scope == Tbd.SearchScope.FORUMS) {
        if (filters.deepSearch) count++
        if (filters.forumSection.isNotBlank()) count++
    }
    return count
}

private fun isDefaultSpecial(value: String, scope: Tbd.SearchScope): Boolean = when (scope) {
    Tbd.SearchScope.MOVIES -> value == "new_movies"
    Tbd.SearchScope.SERIES -> value == "new_series"
    Tbd.SearchScope.TORRENTS -> value == "all_torrent"
    else -> value.isBlank()
}

private fun activeFilterChips(filters: SearchFilters, scope: Tbd.SearchScope): List<String> {
    val chips = mutableListOf<String>()
    if (filters.special.isNotBlank() && !isDefaultSpecial(filters.special, scope)) {
        val label = when (scope) {
            Tbd.SearchScope.TORRENTS -> Tbd.TORRENT_SPECIALS
            Tbd.SearchScope.MOVIES -> Tbd.MOVIE_SPECIALS
            Tbd.SearchScope.SERIES -> Tbd.SERIES_SPECIALS
            else -> emptyList()
        }.firstOrNull { it.first == filters.special }?.second ?: filters.special
        chips += label
    }
    if (scope == Tbd.SearchScope.TORRENTS) {
        filters.categories.forEach { chips += it }
        if (filters.sort.isNotBlank() && filters.sort != "time") {
            chips += "Sort: " + (Tbd.SORTS.firstOrNull { it.first == filters.sort }?.second ?: filters.sort)
        }
        if (filters.freeleech) chips += "Freeleech"
        if (filters.internalOnly) chips += "Internal"
        if (filters.activeOnly) chips += "Active"
    }
    if (scope == Tbd.SearchScope.TORRENTS || scope == Tbd.SearchScope.MOVIES || scope == Tbd.SearchScope.SERIES) {
        if (filters.genre.isNotBlank() && scope != Tbd.SearchScope.TORRENTS) chips += "Genre: ${filters.genre}"
        if (filters.yearFrom.isNotBlank()) chips += "From ${filters.yearFrom}"
        if (filters.yearTo.isNotBlank()) chips += "To ${filters.yearTo}"
        if (filters.minRating.isNotBlank()) chips += "Rating ≥ ${filters.minRating}"
    }
    if (scope == Tbd.SearchScope.FORUMS) {
        if (filters.deepSearch) chips += "Deep search"
        if (filters.forumSection.isNotBlank()) {
            chips += "Section: " + (Tbd.FORUM_SECTIONS.firstOrNull { it.first == filters.forumSection }?.second
                ?: filters.forumSection)
        }
    }
    return chips
}

@Composable
private fun SearchFilterPanel(
    scope: Tbd.SearchScope,
    initial: SearchFilters,
    onApply: (SearchFilters) -> Unit,
) {
    val view = LocalView.current
    var special by remember(initial, scope) { mutableStateOf(initial.special) }
    var categories by remember(initial) { mutableStateOf(initial.categories) }
    var sort by remember(initial) { mutableStateOf(initial.sort.ifBlank { "time" }) }
    var freeleech by remember(initial) { mutableStateOf(initial.freeleech) }
    var internalOnly by remember(initial) { mutableStateOf(initial.internalOnly) }
    var activeOnly by remember(initial) { mutableStateOf(initial.activeOnly) }
    var yearFrom by remember(initial) { mutableStateOf(initial.yearFrom) }
    var yearTo by remember(initial) { mutableStateOf(initial.yearTo) }
    var minRating by remember(initial) { mutableStateOf(initial.minRating) }
    var deepSearch by remember(initial) { mutableStateOf(initial.deepSearch) }
    var forumSection by remember(initial) { mutableStateOf(initial.forumSection) }
    var genre by remember(initial) { mutableStateOf(initial.genre) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Filters",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        val specials = when (scope) {
            Tbd.SearchScope.TORRENTS -> Tbd.TORRENT_SPECIALS
            Tbd.SearchScope.MOVIES -> Tbd.MOVIE_SPECIALS
            Tbd.SearchScope.SERIES -> Tbd.SERIES_SPECIALS
            else -> emptyList()
        }
        if (specials.isNotEmpty()) {
            Text("Special filter", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(specials) { (value, label) ->
                    FilterChip(
                        selected = special == value,
                        onClick = { special = if (special == value) "" else value },
                        label = { Text(label) },
                    )
                }
            }
        }

        if (scope == Tbd.SearchScope.TORRENTS) {
            Text("Categories", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(Tbd.HOME_CATEGORIES) { category ->
                    FilterChip(
                        selected = category in categories,
                        onClick = {
                            categories = if (category in categories) categories - category else categories + category
                        },
                        label = { Text(category) },
                    )
                }
            }
            Text("Sort by", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(Tbd.SORTS) { (value, label) ->
                    FilterChip(
                        selected = sort == value,
                        onClick = { sort = value },
                        label = { Text(label) },
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(selected = freeleech, onClick = { freeleech = !freeleech }, label = { Text("Freeleech") })
                FilterChip(selected = internalOnly, onClick = { internalOnly = !internalOnly }, label = { Text("Internal") })
                FilterChip(selected = activeOnly, onClick = { activeOnly = !activeOnly }, label = { Text("Active") })
            }
        }

        if (scope == Tbd.SearchScope.MOVIES || scope == Tbd.SearchScope.SERIES) {
            Text("Genre", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(selected = genre.isBlank(), onClick = { genre = "" }, label = { Text("Any") })
                }
                items(Tbd.MEDIA_GENRES) { item ->
                    FilterChip(
                        selected = genre == item,
                        onClick = { genre = if (genre == item) "" else item },
                        label = { Text(item) },
                    )
                }
            }
        }

        if (scope == Tbd.SearchScope.FORUMS) {
            FilterChip(
                selected = deepSearch,
                onClick = { deepSearch = !deepSearch },
                label = { Text("Deep search") },
            )
            Text("Forum section", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = forumSection.isBlank(),
                        onClick = { forumSection = "" },
                        label = { Text("All sections") },
                    )
                }
                items(Tbd.FORUM_SECTIONS) { (value, label) ->
                    FilterChip(
                        selected = forumSection == value,
                        onClick = { forumSection = if (forumSection == value) "" else value },
                        label = { Text(label) },
                    )
                }
            }
        }

        if (scope == Tbd.SearchScope.TORRENTS || scope == Tbd.SearchScope.MOVIES || scope == Tbd.SearchScope.SERIES) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = yearFrom,
                    onValueChange = { yearFrom = it.filter(Char::isDigit).take(4) },
                    label = { Text("Year from") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = yearTo,
                    onValueChange = { yearTo = it.filter(Char::isDigit).take(4) },
                    label = { Text("Year to") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                )
            }
            Text("Minimum rating", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(selected = minRating.isBlank(), onClick = { minRating = "" }, label = { Text("Any") })
                }
                items(listOf("5.5", "6", "6.5", "7", "7.5", "8", "8.5", "9")) { value ->
                    FilterChip(
                        selected = minRating == value,
                        onClick = { minRating = if (minRating == value) "" else value },
                        label = { Text(value) },
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    view.tickHaptic()
                    onApply(SearchFilters())
                },
                shape = TbdPillShape,
            ) { Text("Reset") }
            Button(
                onClick = {
                    view.confirmHaptic()
                    onApply(
                        SearchFilters(
                            special = special.ifBlank {
                                when (scope) {
                                    Tbd.SearchScope.MOVIES -> "new_movies"
                                    Tbd.SearchScope.SERIES -> "new_series"
                                    Tbd.SearchScope.TORRENTS -> "all_torrent"
                                    else -> ""
                                }
                            },
                            categories = categories,
                            sort = sort,
                            freeleech = freeleech,
                            internalOnly = internalOnly,
                            activeOnly = activeOnly,
                            yearFrom = yearFrom,
                            yearTo = yearTo,
                            minRating = minRating,
                            deepSearch = deepSearch,
                            forumSection = forumSection,
                            genre = genre,
                        ),
                    )
                },
                shape = TbdPillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.weight(1f),
            ) { Text("Apply filters") }
        }
    }
}
