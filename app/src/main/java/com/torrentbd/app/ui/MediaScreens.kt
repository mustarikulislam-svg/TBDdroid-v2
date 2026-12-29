package com.torrentbd.app.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.torrentbd.app.FeaturedTorrent
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.MediaCredit
import com.torrentbd.app.MediaDetail
import com.torrentbd.app.MediaItem
import com.torrentbd.app.MediaRating
import com.torrentbd.app.MediaTorrent
import com.torrentbd.app.Tbd
import com.torrentbd.app.Tbd.MediaFilter
import com.torrentbd.app.UiState
import kotlin.math.roundToInt

// ---------------------------------------------------------------- shared cards

/** One catalogue card from movies.php / tv.php: poster, title, facts and plot. */
@Composable
fun MediaCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .bouncyClickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(Modifier.padding(14.dp)) {
            AdaptivePosterFrame(
                url = item.posterUrl,
                category = if (item.kind == Tbd.MediaKind.TV) "TV" else "Movies",
                seedKey = item.id.ifBlank { item.title },
                contentDescription = item.title,
                shape = RoundedCornerShape(18.dp),
                targetRatio = PosterAspect.PORTRAIT.ratio,
                modifier = Modifier
                    .width(88.dp)
                    .aspectRatio(PosterAspect.PORTRAIT.ratio),
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = listOfNotNull(
                        item.title.takeIf { it.isNotBlank() },
                        item.year.takeIf { it.isNotBlank() }?.let { "($it)" },
                    ).joinToString(" "),
                    style = MaterialTheme.typography.titleMedium.tnum(),
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.rating.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Badge(
                        text = "IMDb ${item.rating}",
                        container = MaterialTheme.colorScheme.tertiaryContainer,
                        content = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
                val meta = listOf(item.genres, item.language).filter { it.isNotBlank() }
                if (meta.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = meta.joinToString("  ·  "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val body = item.stars.ifBlank { item.plot }
                if (body.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Discover catalogue for the current kind: module chips, filter summary, paged list. */
@Composable
fun DiscoverSection(state: UiState, vm: MainViewModel) {
    val kind = state.mediaKind
    val label = if (kind == Tbd.MediaKind.MOVIE) "Movies" else "TV"
    val view = LocalView.current
    var showFilters by remember(kind) { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(Tbd.MediaModule.values().toList()) { module ->
                FilterChip(
                    selected = state.mediaModule == module,
                    onClick = {
                        view.toggleHaptic()
                        vm.setMediaModule(module)
                    },
                    label = {
                        Text(
                            when (module) {
                                Tbd.MediaModule.NEW -> "New Releases"
                                Tbd.MediaModule.TRENDING -> "Trending"
                                Tbd.MediaModule.FILTER -> "Browse & Filter"
                            },
                        )
                    },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = {
                    view.tickHaptic()
                    vm.openWatchlists(kind)
                },
            ) { Text("$label Watchlists") }
            TextButton(
                onClick = {
                    view.tickHaptic()
                    vm.openFeatured(false)
                },
            ) { Text("Featured") }
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = {
                    view.tickHaptic()
                    showFilters = !showFilters
                },
            ) {
                Text(if (showFilters) "Hide filters" else "Filters")
            }
        }

        if (state.mediaModule == Tbd.MediaModule.FILTER || showFilters) {
            MediaFilterPanel(
                kind = kind,
                initial = state.mediaFilter,
                onApply = vm::applyMediaFilter,
                onClear = vm::clearMediaFilter,
            )
        }

        when {
            state.mediaLoading && state.mediaItems.isEmpty() -> LoadingScreen("Loading $label…")

            state.mediaItems.isEmpty() -> Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = state.error ?: "No titles found. Try another filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        view.tickHaptic()
                        vm.loadMedia(reset = true)
                    },
                    enabled = !state.mediaLoading,
                ) { Text("Retry") }
            }

            else -> BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 960.dp -> 3
                    maxWidth >= 600.dp -> 2
                    else -> 1
                }
                LazyColumn(
                    state = rememberScrollToTopListState(),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = TbdPillShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ) {
                                Text(
                                    text = listOfNotNull(
                                        state.mediaTitle.takeIf { it.isNotBlank() },
                                        "page ${state.mediaPage}",
                                        "${state.mediaItems.size} titles",
                                    ).joinToString(" · "),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            if (state.mediaLoading) ExpressiveLoader(size = 18.dp, contained = false)
                        }
                    }
                    if (columns <= 1) {
                        itemsIndexed(state.mediaItems, key = { _, item -> item.id }) { index, item ->
                            MediaCard(
                                item = item,
                                onClick = { vm.openMediaDetail(kind, item.id) },
                                modifier = Modifier.staggeredAppear(index),
                            )
                        }
                    } else {
                        val rows = state.mediaItems.chunked(columns)
                        itemsIndexed(rows, key = { _, row -> "mr-${row.first().id}" }) { rowIndex, row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                row.forEach { item ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        MediaCard(
                                            item = item,
                                            onClick = { vm.openMediaDetail(kind, item.id) },
                                            modifier = Modifier.staggeredAppear(rowIndex),
                                        )
                                    }
                                }
                                repeat(columns - row.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(
                                onClick = {
                                    view.tickHaptic()
                                    vm.loadMedia(reset = false)
                                },
                                enabled = state.mediaHasNext && !state.mediaLoading,
                            ) {
                                Text(if (state.mediaHasNext) "Load next page" else "End of list")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaFilterPanel(
    kind: Tbd.MediaKind,
    initial: MediaFilter,
    onApply: (MediaFilter) -> Unit,
    onClear: () -> Unit,
) {
    var query by remember(initial) { mutableStateOf(initial.query) }
    var yearFrom by remember(initial) { mutableStateOf(initial.yearFrom) }
    var yearTo by remember(initial) { mutableStateOf(initial.yearTo) }
    var language by remember(initial) { mutableStateOf(initial.language) }
    var genre by remember(initial) { mutableStateOf(initial.genre) }
    var network by remember(initial) { mutableStateOf(initial.network) }
    var topRated by remember(initial) { mutableStateOf(initial.topRated) }
    var allTimeHits by remember(initial) { mutableStateOf(initial.allTimeHits) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Title contains") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = yearFrom,
                onValueChange = { yearFrom = it.filter(Char::isDigit).take(4) },
                label = { Text("Year from") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = yearTo,
                onValueChange = { yearTo = it.filter(Char::isDigit).take(4) },
                label = { Text("Year to") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f),
            )
        }

        Text("Genre", style = MaterialTheme.typography.labelMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = genre.isBlank(),
                    onClick = { genre = "" },
                    label = { Text("Any") },
                )
            }
            items(Tbd.MEDIA_GENRES) { item ->
                FilterChip(
                    selected = genre == item,
                    onClick = { genre = if (genre == item) "" else item },
                    label = { Text(item) },
                )
            }
        }

        if (kind == Tbd.MediaKind.MOVIE) {
            Text("Language", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = language.isBlank(),
                        onClick = { language = "" },
                        label = { Text("Any") },
                    )
                }
                items(Tbd.MOVIE_LANGUAGES) { item ->
                    FilterChip(
                        selected = language == item,
                        onClick = { language = if (language == item) "" else item },
                        label = { Text(item) },
                    )
                }
            }
        } else {
            Text("Network", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = network.isBlank(),
                        onClick = { network = "" },
                        label = { Text("Any") },
                    )
                }
                items(Tbd.TV_NETWORKS) { item ->
                    FilterChip(
                        selected = network == item,
                        onClick = { network = if (network == item) "" else item },
                        label = { Text(item) },
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = topRated,
                onClick = { topRated = !topRated },
                label = { Text("Top rated") },
            )
            FilterChip(
                selected = allTimeHits,
                onClick = { allTimeHits = !allTimeHits },
                label = { Text("All-time hits") },
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onClear, shape = TbdPillShape) { Text("Reset") }
            Button(
                onClick = {
                    onApply(
                        MediaFilter(
                            query = query.trim(),
                            yearFrom = yearFrom,
                            yearTo = yearTo,
                            language = language,
                            genre = genre,
                            network = network,
                            topRated = topRated,
                            allTimeHits = allTimeHits,
                        ),
                    )
                },
                shape = TbdPillShape,
            ) { Text("Apply filters") }
        }
    }
}

// ---------------------------------------------------------------- title page

@Composable
fun MediaDetailScreen(detail: MediaDetail?, state: UiState, vm: MainViewModel) {
    when {
        detail == null && state.mediaDetailLoading -> LoadingScreen("Loading title…")
        detail == null -> Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = state.error ?: "Could not load this title.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = vm::retryMediaDetail) { Text("Retry") }
        }

        else -> MediaDetailContent(detail, state, vm)
    }
}

@Composable
private fun MediaDetailContent(detail: MediaDetail, state: UiState, vm: MainViewModel) {
    val uri = LocalUriHandler.current
    val view = LocalView.current
    var slot = 0
    fun nextSlot(): Int = slot++

    LazyColumn(
        state = rememberScrollToTopListState(),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "hero") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredAppear(nextSlot()),
                shape = TbdHeroShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 1.dp,
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp)) {
                    if (detail.posterUrl.isNotBlank()) {
                        AdaptivePosterFrame(
                            url = detail.posterUrl,
                            category = if (detail.kind == Tbd.MediaKind.TV) "TV" else "Movies",
                            seedKey = detail.id.ifBlank { detail.title },
                            contentDescription = detail.title,
                            shape = RoundedCornerShape(20.dp),
                            targetRatio = PosterAspect.PORTRAIT.ratio,
                            modifier = Modifier
                                .width(118.dp)
                                .aspectRatio(PosterAspect.PORTRAIT.ratio),
                        )
                        Spacer(Modifier.width(14.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = listOfNotNull(
                                detail.title.takeIf { it.isNotBlank() },
                                detail.year.takeIf { it.isNotBlank() }?.let { "($it)" },
                            ).joinToString(" "),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        if (detail.genres.isNotBlank()) {
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = detail.genres,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (detail.language.isNotBlank()) {
                            Text(
                                text = detail.language,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        if (detail.trailerUrl.isNotBlank()) {
                            Button(
                                onClick = {
                                    view.tickHaptic()
                                    runCatching { uri.openUri(detail.trailerUrl) }
                                },
                                shape = TbdPillShape,
                            ) {
                                Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Play trailer")
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                        if (detail.imdbUrl.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    view.tickHaptic()
                                    runCatching { uri.openUri(detail.imdbUrl) }
                                },
                                shape = TbdPillShape,
                            ) { Text("Open on IMDb") }
                        }
                    }
                }
            }
        }

        if (detail.ratings.isNotEmpty()) {
            item(key = "ratings") {
                MediaDetailCard("Ratings", nextSlot()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(detail.ratings) { rating ->
                            RatingChip(rating)
                        }
                    }
                }
            }
        }

        if (detail.icId.isNotBlank()) {
            item(key = "participate") {
                MediaParticipateCard(
                    detail = detail,
                    state = state,
                    vm = vm,
                    modifier = Modifier.staggeredAppear(nextSlot()),
                )
            }
        }

        if (detail.plot.isNotBlank()) {
            item(key = "plot") {
                MediaDetailCard("Plot", nextSlot()) {
                    Text(detail.plot, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        val creditGroups = listOf(
            "Director" to detail.directors,
            "Writer" to detail.writers,
            "Stars" to detail.cast,
        ).filter { it.second.isNotEmpty() }
        if (creditGroups.isNotEmpty()) {
            item(key = "credits") {
                MediaDetailCard("Credits", nextSlot()) {
                    creditGroups.forEach { (heading, people) ->
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        CreditList(people) { credit -> vm.openFilmography(detail.kind, credit.name, credit.url) }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }

        if (detail.facts.isNotEmpty()) {
            item(key = "facts") {
                MediaDetailCard("Details", nextSlot()) {
                    detail.facts.forEach { (label, value) ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = label,
                                modifier = Modifier.width(104.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(value, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (detail.released.isNotBlank() && detail.facts.none { it.first.contains("Releas", true) || it.first.contains("Premiered", true) }) {
                        Text(
                            text = "Released: ${detail.released}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        } else if (detail.released.isNotBlank() || detail.director.isNotBlank() || detail.writer.isNotBlank()) {
            item(key = "facts") {
                MediaDetailCard("Details", nextSlot()) {
                    listOf(
                        "Released" to detail.released,
                        "Director" to detail.director,
                        "Writer" to detail.writer,
                    ).filter { it.second.isNotBlank() }.forEach { (label, value) ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = label,
                                modifier = Modifier.width(104.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(value, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        if (detail.torrents.isNotEmpty()) {
            item(key = "torrents-title") {
                Text(
                    text = "Torrents (${detail.torrents.size})",
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .staggeredAppear(nextSlot()),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            itemsIndexed(detail.torrents, key = { _, torrent -> torrent.id }) { index, torrent ->
                MediaTorrentCard(
                    torrent = torrent,
                    enabled = !state.busy,
                    onClick = { vm.openTorrent(torrent.id) },
                    modifier = Modifier.staggeredAppear(index),
                )
            }
        }

        if (detail.similar.isNotEmpty()) {
            item(key = "similar-title") {
                Text(
                    text = "Similar Picks",
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .staggeredAppear(nextSlot()),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            item(key = "similar") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(detail.similar, key = { it.id }) { item ->
                        Column(
                            modifier = Modifier
                                .width(118.dp)
                                .bouncyClickable {
                                    vm.openMediaDetail(detail.kind, item.id)
                                },
                        ) {
                            AdaptivePosterFrame(
                                url = item.posterUrl,
                                category = if (detail.kind == Tbd.MediaKind.TV) "TV" else "Movies",
                                seedKey = item.id.ifBlank { item.title },
                                contentDescription = item.title,
                                shape = RoundedCornerShape(16.dp),
                                targetRatio = PosterAspect.PORTRAIT.ratio,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(PosterAspect.PORTRAIT.ratio),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (item.year.isNotBlank()) {
                                Text(
                                    text = item.year,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaParticipateCard(
    detail: MediaDetail,
    state: UiState,
    vm: MainViewModel,
    modifier: Modifier = Modifier,
) {
    val busy = state.mediaBusy
    var rating by remember(detail.id, detail.myRating) {
        mutableFloatStateOf((detail.myRating ?: 50).coerceIn(10, 100).toFloat())
    }
    var selectedList by remember(detail.id) { mutableStateOf("") }
    var newList by remember(detail.id) { mutableStateOf("") }
    LaunchedEffect(detail.watchlists) {
        if (selectedList.isNotBlank() && detail.watchlists.none { it.first == selectedList }) {
            selectedList = ""
        }
    }
    val shown = (rating / 10f).roundToInt().coerceIn(1, 10) * 10

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Rate & watchlist",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = if (detail.myRating != null) {
                    "Your site rating: $shown / 100"
                } else {
                    "Rate this title on TBD: $shown / 100"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Slider(
                value = rating,
                onValueChange = { rating = it },
                valueRange = 10f..100f,
                steps = 8,
                enabled = busy.isBlank(),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (detail.myRating != null) {
                        "Saved rating ${detail.myRating}. Move the slider to change it."
                    } else {
                        "10 = worst, 100 = best"
                    },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = { vm.rateMediaTitle(shown) },
                    enabled = busy.isBlank(),
                    shape = TbdPillShape,
                ) {
                    if (busy == "media-rate:${detail.id}") {
                        ExpressiveLoader(size = 14.dp, contained = false)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        when {
                            busy == "media-rate:${detail.id}" -> "Saving..."
                            detail.myRating != null -> "Update rating"
                            else -> "Save rating"
                        },
                    )
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 2.dp))

            Text(
                text = "Add to watchlist",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (detail.watchlists.isNotEmpty()) {
                Text(
                    text = "Pick an existing watchlist, or type a new name below:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(detail.watchlists, key = { it.first }) { (listId, name) ->
                        FilterChip(
                            selected = selectedList == listId,
                            onClick = {
                                selectedList = if (selectedList == listId) "" else listId
                                if (selectedList.isNotBlank()) newList = ""
                            },
                            label = { Text(name) },
                            enabled = busy.isBlank(),
                        )
                    }
                }
            }
            OutlinedTextField(
                value = newList,
                onValueChange = { value ->
                    newList = value
                    if (value.isNotBlank()) selectedList = ""
                },
                label = {
                    Text(
                        if (detail.watchlists.isEmpty()) "New watchlist name"
                        else "Or create a new watchlist"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
                enabled = busy.isBlank(),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "New watchlists are created private; manage them on the Watchlists screen.",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { vm.addMediaToWatchlist(detail.icId, selectedList, newList.trim()) },
                    enabled = busy.isBlank() && (selectedList.isNotBlank() || newList.isNotBlank()),
                    shape = TbdPillShape,
                ) {
                    if (busy == "media-wl:${detail.id}") {
                        ExpressiveLoader(size = 14.dp, contained = false)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(if (busy == "media-wl:${detail.id}") "Adding..." else "Add")
                }
            }
        }
    }
}

@Composable
private fun RatingChip(rating: MediaRating) {
    val uri = LocalUriHandler.current
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(enabled = rating.url.isNotBlank()) {
                runCatching { uri.openUri(rating.url) }
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = rating.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = rating.value,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun CreditList(people: List<MediaCredit>, onOpen: (MediaCredit) -> Unit) {
    Column {
        people.forEach { person ->
            val clickable = person.url.isNotBlank()
            Text(
                text = person.name,
                style = MaterialTheme.typography.bodySmall,
                color = if (clickable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (clickable) Modifier.clickable { onOpen(person) } else Modifier,
                    )
                    .padding(vertical = 5.dp),
            )
        }
    }
}

@Composable
private fun MediaTorrentCard(
    torrent: MediaTorrent,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .bouncyClickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (torrent.type.isNotBlank()) {
                    Badge(torrent.type, MaterialTheme.colorScheme.secondaryContainer)
                    Spacer(Modifier.width(6.dp))
                }
                if (torrent.freeleech) {
                    Badge("FREELEECH", MaterialTheme.colorScheme.primaryContainer)
                    Spacer(Modifier.width(6.dp))
                }
                if (torrent.internal) {
                    Badge("INTERNAL", MaterialTheme.colorScheme.tertiaryContainer)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = torrent.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = listOfNotNull(
                    torrent.size.takeIf { it.isNotBlank() },
                    "S ${torrent.seeders}",
                    "L ${torrent.leechers}",
                    "C ${torrent.completed}",
                ).joinToString("  ·  "),
                style = MaterialTheme.typography.bodySmall.tnum(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (torrent.uploader.isNotBlank() || torrent.added.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = listOfNotNull(
                        torrent.uploader.takeIf { it.isNotBlank() },
                        torrent.added.takeIf { it.isNotBlank() },
                    ).joinToString("  ·  "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MediaDetailCard(title: String, slot: Int, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().staggeredAppear(slot),
        shape = TbdInnerShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            content()
        }
    }
}

// ---------------------------------------------------------------- filmography

@Composable
fun FilmographyScreen(state: UiState, vm: MainViewModel) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = state.filmographyTitle.ifBlank { "Filmography" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        when {
            state.filmographyLoading && state.filmographyItems.isEmpty() -> LoadingScreen("Loading titles…")
            state.filmographyItems.isEmpty() -> Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = state.error ?: "No titles found for this person.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = { vm.loadFilmography(reset = true) }) { Text("Retry") }
            }
            else -> BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 960.dp -> 3
                    maxWidth >= 600.dp -> 2
                    else -> 1
                }
                LazyColumn(
                    state = rememberScrollToTopListState(),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (columns <= 1) {
                        itemsIndexed(state.filmographyItems, key = { _, item -> item.id }) { index, item ->
                            MediaCard(
                                item = item,
                                onClick = {
                                    vm.openMediaDetail(item.kind, item.id, keepFilmography = true)
                                },
                                modifier = Modifier.staggeredAppear(index),
                            )
                        }
                    } else {
                        val rows = state.filmographyItems.chunked(columns)
                        itemsIndexed(rows, key = { _, row -> "fr-${row.first().id}" }) { rowIndex, row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                row.forEach { item ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        MediaCard(
                                            item = item,
                                            onClick = {
                                                vm.openMediaDetail(item.kind, item.id, keepFilmography = true)
                                            },
                                            modifier = Modifier.staggeredAppear(rowIndex),
                                        )
                                    }
                                }
                                repeat(columns - row.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            TextButton(
                                onClick = { vm.loadFilmography(reset = false) },
                                enabled = state.filmographyHasNext && !state.filmographyLoading,
                            ) {
                                Text(if (state.filmographyHasNext) "Load next page" else "End of list")
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- watchlists

@Composable
fun WatchlistsScreen(state: UiState, vm: MainViewModel) {
    val uri = LocalUriHandler.current
    val label = if (state.watchlistKind == Tbd.MediaKind.MOVIE) "Movie" else "TV Series"
    var showCreate by remember { mutableStateOf(false) }
    LaunchedEffect(state.watchlistVersion) {
        if (state.watchlistVersion > 0) showCreate = false
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Watchlists",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "$label watchlists - create & manage",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FilterChip(
                selected = state.watchlistKind == Tbd.MediaKind.MOVIE,
                onClick = { if (state.watchlistKind != Tbd.MediaKind.MOVIE) vm.openWatchlists(Tbd.MediaKind.MOVIE) },
                label = { Text("Movies") },
            )
            Spacer(Modifier.width(6.dp))
            FilterChip(
                selected = state.watchlistKind == Tbd.MediaKind.TV,
                onClick = { if (state.watchlistKind != Tbd.MediaKind.TV) vm.openWatchlists(Tbd.MediaKind.TV) },
                label = { Text("TV") },
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { showCreate = true },
                enabled = !state.watchlistCreating,
            ) { Text("New watchlist") }
            Spacer(Modifier.weight(1f))
            if (state.watchlistsOffline) {
                OfflineChip()
                Spacer(Modifier.width(6.dp))
            }
            TextButton(
                onClick = {
                    runCatching { uri.openUri(Tbd.watchlistsUrl(state.watchlistKind)) }
                },
            ) { Text("Manage on site") }
        }
        when {
            state.watchlistsLoading && state.watchlists == null -> LoadingScreen("Loading watchlists…")
            state.watchlists == null -> Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = state.error ?: "Could not load watchlists.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = vm::retryWatchlists) { Text("Retry") }
            }
            state.watchlists.orEmpty().isEmpty() -> Box(
                Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No $label watchlists yet. Tap New watchlist to create one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            else -> LazyColumn(
                state = rememberScrollToTopListState(),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                state.watchlists.orEmpty().forEachIndexed { listIndex, list ->
                    item(key = "wl-${listIndex}-${list.name}") {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${list.name} (${list.items.size})",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (list.id.isNotBlank()) {
                                TextButton(
                                    onClick = {
                                        runCatching {
                                            uri.openUri("${Tbd.WATCHLISTS_PAGE}?module=show&id=${list.id}")
                                        }
                                    },
                                ) { Text("Open on site") }
                            }
                        }
                    }
                    if (list.items.isEmpty()) {
                        item(key = "wl-empty-$listIndex") {
                            Text(
                                text = "This watchlist is empty.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        itemsIndexed(
                            list.items,
                            key = { index, item -> "wl-$listIndex-$index-${item.id}" },
                        ) { index, item ->
                            MediaCard(
                                item = item.copy(kind = state.watchlistKind),
                                onClick = {
                                    vm.openMediaDetail(state.watchlistKind, item.id)
                                },
                                modifier = Modifier.staggeredAppear(index),
                            )
                        }
                    }
                }
            }
        }
    }
    if (showCreate) {
        var name by remember { mutableStateOf("") }
        var privacy by remember { mutableStateOf("private") }
        AlertDialog(
            onDismissRequest = { if (!state.watchlistCreating) showCreate = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("New $label watchlist", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Create a watchlist for ${label.lowercase()} titles. Private lists are only visible to you; public lists can be seen by other members.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Watchlist name") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.watchlistCreating,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = privacy == "private",
                            onClick = { privacy = "private" },
                            label = { Text("Private") },
                            enabled = !state.watchlistCreating,
                        )
                        FilterChip(
                            selected = privacy == "public",
                            onClick = { privacy = "public" },
                            label = { Text("Public") },
                            enabled = !state.watchlistCreating,
                        )
                    }
                    if (state.watchlistCreating) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ExpressiveLoader(size = 16.dp, contained = false)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Creating watchlist...",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.createWatchlist(name.trim(), privacy) },
                    enabled = name.isNotBlank() && !state.watchlistCreating,
                    shape = TbdPillShape,
                ) { Text(if (state.watchlistCreating) "Creating..." else "Create") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCreate = false },
                    enabled = !state.watchlistCreating,
                    shape = TbdPillShape,
                ) { Text("Cancel") }
            },
        )
    }
}

// ---------------------------------------------------------------- featured archive

@Composable
fun FeaturedScreen(state: UiState, vm: MainViewModel) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Featured Torrents",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            FilterChip(
                selected = !state.featuredPrevious,
                onClick = { vm.setFeaturedPrevious(false) },
                label = { Text("Current queue") },
            )
            Spacer(Modifier.width(6.dp))
            FilterChip(
                selected = state.featuredPrevious,
                onClick = { vm.setFeaturedPrevious(true) },
                label = { Text("Previously featured") },
            )
        }
        when {
            state.featuredLoading && state.featured == null -> LoadingScreen("Loading featured torrents…")
            state.featured == null -> Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = state.error ?: "Could not load featured torrents.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = vm::retryFeatured) { Text("Retry") }
            }
            state.featured.orEmpty().isEmpty() -> Box(
                Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Nothing in this archive right now.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            else -> LazyColumn(
                state = rememberScrollToTopListState(),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val itemsList = state.featured.orEmpty()
                itemsIndexed(
                    itemsList,
                    key = { index, item -> "${item.id}-$index" },
                ) { index, item ->
                    FeaturedRow(
                        item = item,
                        enabled = !state.busy,
                        shape = segmentedCardShape(index, itemsList.size, outer = 24.dp, inner = 6.dp),
                        onClick = { vm.openTorrent(item.id) },
                        modifier = Modifier.staggeredAppear(index),
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedRow(
    item: FeaturedTorrent,
    enabled: Boolean,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(22.dp),
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .bouncyClickable(enabled = enabled, onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = listOfNotNull(
                    item.addedBy.takeIf { it.isNotBlank() }?.let { "by $it" },
                    item.addedOn.takeIf { it.isNotBlank() },
                )
                if (meta.isNotEmpty()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = meta.joinToString("  ·  "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
