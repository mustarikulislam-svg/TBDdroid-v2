package com.torrentbd.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FitScreen
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.torrentbd.app.DetailSection
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.Tbd
import com.torrentbd.app.TbdImages
import com.torrentbd.app.TorrentDetail
import com.torrentbd.app.UiState

/**
 * Pixel-accurate Kotlin/Compose port of TorrentDetailModal.tsx wired to 100% live TorrentBD data:
 *  - 16:9 blurred/tinted hero artwork backdrop + poster thumbnail + title & IMDb pill
 *  - 2x2 mono stats tonal card (Size / Swarm / Completed / Category), uploader avatar row & Download pill
 *  - Flowing Participate bar (Bookmark, Thank, Rep+, Gift SB, Reseed, Report) + TBD Score slider
 *  - 2-column ratings tiles, Story & Description, single grouped collapsible MediaInfo card
 *  - Screenshot pager + pinch-zoom lightbox, BBCode composer + rounded comment cards, Files card
 */
@Composable
fun TorrentDetailScreen(detail: TorrentDetail?, state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    val dismissTorrent = LocalDismissTorrent.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background),
    ) {
        // Centered modal sheet drag handle bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(TbdPillShape)
                    .background(scheme.outlineVariant.copy(alpha = 0.55f)),
            )
        }

        when {
            detail == null && state.torrentDetailLoading -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(scheme.surfaceContainerHigh)
                            .clickable {
                                view.tickHaptic()
                                dismissTorrent?.invoke() ?: vm.closeTorrent()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = scheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                LoadingScreen("Loading torrent…")
            }

            detail == null -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(scheme.surfaceContainerHigh)
                            .clickable {
                                view.tickHaptic()
                                dismissTorrent?.invoke() ?: vm.closeTorrent()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = scheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = state.error ?: "Could not load this torrent.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = vm::retryTorrent, shape = TbdPillShape) { Text("Retry") }
                }
            }

            else -> TorrentDetailContent(detail, state, vm)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.TorrentDetailContent(detail: TorrentDetail, state: UiState, vm: MainViewModel) {
    val scheme = MaterialTheme.colorScheme
    val sem = LocalSemanticColors.current
    val clipboard = LocalClipboardManager.current
    val uri = LocalUriHandler.current
    val view = LocalView.current
    val dismissTorrent = LocalDismissTorrent.current
    val downloading = state.busy && state.downloadingId == detail.downloadId
    val rawSections: List<DetailSection> = detail.sections.ifEmpty {
        if (detail.info.isEmpty()) emptyList()
        else listOf(DetailSection("Details", detail.info))
    }
    var viewerIndex by remember { mutableStateOf<Int?>(null) }
    var posterViewerOpen by remember(detail.id) { mutableStateOf(false) }
    var visibleComments by remember(detail.id) { mutableStateOf(6) }
    var dlMenuOpen by remember(detail.id) { mutableStateOf(false) }
    var expandedMediaTitle by remember(detail.id) {
        mutableStateOf(detail.mediaInfo.firstOrNull()?.title.orEmpty())
    }

    val allMetaRows = remember(detail) {
        buildList {
            addAll(detail.info)
            addAll(detail.facts)
            detail.sections.forEach { addAll(it.rows) }
        }
    }
    val sizeStat = remember(detail, allMetaRows) {
        detail.sizeText.ifBlank { findDetailRow(allMetaRows, "size").orEmpty() }
            .substringBefore("·")
            .substringBefore("•")
            .trim()
            .ifBlank { null }
    }
    val seedersStat = remember(detail, allMetaRows) {
        detail.seeders?.toString() ?: findDetailRow(allMetaRows, "seeder")
    }
    val leechersStat = remember(detail, allMetaRows) {
        detail.leechers?.toString() ?: findDetailRow(allMetaRows, "leecher")
    }
    val completedStat = remember(detail, allMetaRows) {
        detail.completed?.let { "%,d".format(it) }
            ?: findDetailRow(allMetaRows, "completed")
            ?: findDetailRow(allMetaRows, "snatch")
            ?: findDetailRow(allMetaRows, "times")
    }
    val categoryStat = remember(detail, allMetaRows) {
        detail.category.ifBlank {
            findDetailRow(allMetaRows, "category") ?: findDetailRow(allMetaRows, "type").orEmpty()
        }.ifBlank { null }
    }
    val addedStat = remember(allMetaRows) {
        findDetailRow(allMetaRows, "added")
            ?: findDetailRow(allMetaRows, "uploaded")
    }
    val validRatings = remember(detail.ratings) {
        detail.ratings.filter { (_, value) -> isMeaningfulRating(value) }
    }
    val validFacts = remember(detail.facts) {
        detail.facts
            .filter { (_, value) -> isMeaningfulMeta(value) }
            .map { (k, v) -> k to dedupeListValue(k, v) }
    }
    val sections = remember(rawSections) {
        val dupKeys = setOf("size", "category", "type", "uploaded", "added", "stats", "swarm", "completed", "seeders", "leechers")
        rawSections.mapNotNull { sec ->
            val cleaned = sec.rows
                .filter { (k, v) ->
                    isMeaningfulMeta(v) && k.trim().lowercase() !in dupKeys
                }
                .map { (k, v) -> k to dedupeListValue(k, v) }
            if (cleaned.isEmpty()) null else DetailSection(sec.title, cleaned)
        }
    }
    val resolvedPoster = detail.posterUrl.ifBlank { state.posterCache[detail.id].orEmpty() }

    var slot = 0
    fun nextSlot(): Int = slot++

    // Pinned Sticky Header matching preview screenshots (title, category · added, circular X close button)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 18.dp, top = 8.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = detail.title,
                style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 29.sp),
                fontWeight = FontWeight.ExtraBold,
                color = scheme.onBackground,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            val subtitle = listOfNotNull(categoryStat, addedStat).joinToString(" · ")
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(scheme.surfaceContainerHigh)
                .clickable {
                    view.tickHaptic()
                    dismissTorrent?.invoke() ?: vm.closeTorrent()
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Close",
                tint = scheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }
    }
    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.25f))

    LazyColumn(
        state = rememberScrollToTopListState(),
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .background(scheme.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // 1. Cinematic blurred-backdrop hero with crisp uncropped adaptive 2:3 poster
        item(key = "hero-artwork") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredAppear(nextSlot()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                val posterAspect = resolvePosterAspect(categoryStat.orEmpty())
                val posterShape = RoundedCornerShape(18.dp)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .clickable(enabled = resolvedPoster.isNotBlank()) {
                            view.detentHaptic()
                            posterViewerOpen = true
                        },
                ) {
                    val splitHero = maxWidth >= 520.dp
                    BlurredPosterBackdrop(
                        url = resolvedPoster,
                        category = categoryStat.orEmpty(),
                        seedKey = detail.id.ifBlank { detail.title },
                        scrimAlphaTop = 0.24f,
                        scrimAlphaMid = 0.44f,
                        scrimAlphaBottom = 0.86f,
                        modifier = Modifier.matchParentSize(),
                    )

                    if (splitHero) {
                        val heroThumbH = when (posterAspect) {
                            PosterAspect.PORTRAIT -> 240.dp
                            PosterAspect.SQUARE -> 196.dp
                            PosterAspect.LANDSCAPE -> 172.dp
                        }
                        val heroThumbW = when (posterAspect) {
                            PosterAspect.PORTRAIT -> 160.dp
                            PosterAspect.SQUARE -> 196.dp
                            PosterAspect.LANDSCAPE -> 228.dp
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AdaptivePosterFrame(
                                url = resolvedPoster,
                                category = categoryStat.orEmpty(),
                                seedKey = detail.id.ifBlank { detail.title },
                                contentDescription = detail.title,
                                shape = posterShape,
                                targetRatio = posterAspect.ratio,
                                rimHighlight = true,
                                modifier = Modifier.size(width = heroThumbW, height = heroThumbH),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (detail.freeleech) {
                                        Surface(
                                            shape = TbdPillShape,
                                            color = scheme.tertiaryContainer.copy(alpha = 0.94f),
                                            contentColor = scheme.onTertiaryContainer,
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.AutoAwesome,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(13.dp),
                                                )
                                                Text(
                                                    text = "Freeleech",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                    }
                                    if (state.torrentDetailOffline) {
                                        OfflineChip()
                                    }
                                }
                                Text(
                                    text = listOfNotNull(categoryStat, addedStat).joinToString(" · "),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = detail.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (resolvedPoster.isNotBlank()) {
                                    Surface(
                                        shape = TbdPillShape,
                                        color = Color.Black.copy(alpha = 0.48f),
                                        contentColor = Color.White,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Fullscreen,
                                                contentDescription = "View full thumbnail",
                                                modifier = Modifier.size(15.dp),
                                            )
                                            Text(
                                                text = "View full poster",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val heroThumbH = when (posterAspect) {
                            PosterAspect.PORTRAIT -> 264.dp
                            PosterAspect.SQUARE -> 208.dp
                            PosterAspect.LANDSCAPE -> 186.dp
                        }
                        val heroThumbW = when (posterAspect) {
                            PosterAspect.PORTRAIT -> 176.dp
                            PosterAspect.SQUARE -> 208.dp
                            PosterAspect.LANDSCAPE -> 248.dp
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 20.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            AdaptivePosterFrame(
                                url = resolvedPoster,
                                category = categoryStat.orEmpty(),
                                seedKey = detail.id.ifBlank { detail.title },
                                contentDescription = detail.title,
                                shape = posterShape,
                                targetRatio = posterAspect.ratio,
                                rimHighlight = true,
                                modifier = Modifier.size(width = heroThumbW, height = heroThumbH),
                            )
                        }
                        if (detail.freeleech) {
                            Surface(
                                shape = TbdPillShape,
                                color = scheme.tertiaryContainer.copy(alpha = 0.94f),
                                contentColor = scheme.onTertiaryContainer,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = "Freeleech",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                        if (state.torrentDetailOffline) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp),
                            ) {
                                OfflineChip()
                            }
                        }
                        if (resolvedPoster.isNotBlank()) {
                            Surface(
                                shape = TbdPillShape,
                                color = Color.Black.copy(alpha = 0.56f),
                                contentColor = Color.White,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Fullscreen,
                                        contentDescription = "View full thumbnail",
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "View",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
                if (posterViewerOpen && resolvedPoster.isNotBlank()) {
                    TorrentPosterLightbox(
                        url = resolvedPoster,
                        title = detail.title,
                        subtitle = listOfNotNull(categoryStat, addedStat).joinToString(" · "),
                        onDismiss = { posterViewerOpen = false },
                        onSave = { vm.saveImage(resolvedPoster) },
                        onCopyUrl = {
                            clipboard.setText(AnnotatedString(resolvedPoster))
                        },
                        onOpenExternal = {
                            runCatching { uri.openUri(resolvedPoster) }
                        },
                    )
                }

                // 2. Rounded-[26dp] Stats & Split Download Card (exact match to preview)
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = scheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            DetailStatCell(
                                label = "Size",
                                value = sizeStat ?: "—",
                                modifier = Modifier.weight(1f),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Swarm",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant,
                                )
                                if (seedersStat != null || leechersStat != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = seedersStat ?: "0",
                                            style = MaterialTheme.typography.titleLarge.tnum(),
                                            fontFamily = DisplayFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = sem.success,
                                        )
                                        Text(
                                            text = " / ",
                                            style = MaterialTheme.typography.titleLarge.tnum(),
                                            fontFamily = DisplayFontFamily,
                                            color = scheme.onSurfaceVariant.copy(alpha = 0.55f),
                                        )
                                        Text(
                                            text = leechersStat ?: "0",
                                            style = MaterialTheme.typography.titleLarge.tnum(),
                                            fontFamily = DisplayFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = scheme.onSurface,
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "—",
                                        style = MaterialTheme.typography.titleLarge.tnum(),
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = scheme.onSurface,
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            DetailStatCell(
                                label = "Completed",
                                value = completedStat ?: "—",
                                modifier = Modifier.weight(1f),
                            )
                            val fourthLabel = when {
                                (detail.seedbonusGifted ?: 0) > 0 -> "SB Gifted"
                                (detail.views ?: 0) > 0 -> "Views"
                                else -> "Category"
                            }
                            val fourthValue = when {
                                (detail.seedbonusGifted ?: 0) > 0 -> "%,d".format(detail.seedbonusGifted)
                                (detail.views ?: 0) > 0 -> "%,d".format(detail.views)
                                else -> categoryStat ?: "Release"
                            }
                            DetailStatCell(
                                label = fourthLabel,
                                value = fourthValue,
                                valueColor = scheme.tertiary,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.25f))

                        detail.uploader?.let { uploader ->
                            val line = buildAnnotatedString {
                                withStyle(SpanStyle(color = scheme.onSurfaceVariant)) {
                                    append("Uploaded by ")
                                }
                                withStyle(SpanStyle(color = scheme.onSurface, fontWeight = FontWeight.Bold)) {
                                    append(uploader.name)
                                }
                                if (uploader.rank.isNotBlank()) {
                                    withStyle(SpanStyle(color = scheme.onSurfaceVariant)) {
                                        append(" · ${uploader.rank}")
                                    }
                                }
                                if (uploader.reputation.isNotBlank()) {
                                    withStyle(SpanStyle(color = scheme.onSurfaceVariant)) {
                                        append(" · Rep ${uploader.reputation}")
                                    }
                                }
                            }
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .then(
                                        if (uploader.userId.isNotBlank() && !uploader.anonymous) {
                                            Modifier.clickable {
                                                view.tickHaptic()
                                                vm.openUser(uploader.userId)
                                            }
                                        } else Modifier,
                                    )
                                    .padding(vertical = 2.dp),
                            )
                        }

                        // Material 3 Expressive Split Download Button (morphing corners + rotating chevron)
                        val dlInteraction = remember { MutableInteractionSource() }
                        val dlOuterCorner = rememberPressCorner(dlInteraction, resting = 26.dp, pressed = 14.dp)
                        val splitReduced = rememberReducedMotion()
                        val chevronRotation by animateFloatAsState(
                            targetValue = if (dlMenuOpen) 180f else 0f,
                            animationSpec = if (splitReduced) snap() else TbdMotion.expressiveSpatialFast(),
                            label = "splitChevron",
                        )
                        val trailCorner by animateDpAsState(
                            targetValue = if (dlMenuOpen) 25.dp else 6.dp,
                            animationSpec = if (splitReduced) snap() else TbdMotion.expressiveSpatialFast(),
                            label = "splitTrailCorner",
                        )
                        val trailShape = RoundedCornerShape(
                            topStart = trailCorner,
                            bottomStart = trailCorner,
                            topEnd = 26.dp,
                            bottomEnd = 26.dp,
                        )
                        val leadShape = RoundedCornerShape(
                            topStart = dlOuterCorner,
                            bottomStart = dlOuterCorner,
                            topEnd = 6.dp,
                            bottomEnd = 6.dp,
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = leadShape,
                                    color = scheme.primaryContainer,
                                    contentColor = scheme.onPrimaryContainer,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .clip(leadShape)
                                        .clickable(
                                            interactionSource = dlInteraction,
                                            indication = androidx.compose.foundation.LocalIndication.current,
                                            enabled = !state.busy,
                                        ) {
                                            view.confirmHaptic()
                                            vm.download(detail.downloadId, detail.title)
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (downloading) {
                                            ExpressiveLoader(size = 18.dp, color = scheme.onPrimaryContainer, contained = false)
                                        } else {
                                            Icon(
                                                imageVector = Icons.Outlined.Download,
                                                contentDescription = null,
                                                tint = scheme.onPrimaryContainer,
                                                modifier = Modifier.size(19.dp),
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (downloading) "Working…" else "Download .torrent",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = scheme.onPrimaryContainer,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                                Surface(
                                    shape = trailShape,
                                    color = if (dlMenuOpen) scheme.primary else scheme.primaryContainer,
                                    contentColor = if (dlMenuOpen) scheme.onPrimary else scheme.onPrimaryContainer,
                                    modifier = Modifier
                                        .size(width = 52.dp, height = 50.dp)
                                        .clip(trailShape)
                                        .clickable {
                                            view.detentHaptic()
                                            dlMenuOpen = !dlMenuOpen
                                        },
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.KeyboardArrowDown,
                                            contentDescription = "More download options",
                                            modifier = Modifier
                                                .size(22.dp)
                                                .rotate(chevronRotation),
                                        )
                                    }
                                }
                            }
                            DropdownMenu(
                                expanded = dlMenuOpen,
                                onDismissRequest = { dlMenuOpen = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Download .torrent") },
                                    leadingIcon = { Icon(Icons.Outlined.Download, null) },
                                    onClick = {
                                        dlMenuOpen = false
                                        view.confirmHaptic()
                                        vm.download(detail.downloadId, detail.title)
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Copy release title") },
                                    leadingIcon = { Icon(Icons.Outlined.ContentCopy, null) },
                                    onClick = {
                                        dlMenuOpen = false
                                        view.tickHaptic()
                                        clipboard.setText(AnnotatedString(detail.title))
                                    },
                                )
                                if (detail.trailerUrl.isNotBlank()) {
                                    DropdownMenuItem(
                                        text = { Text("Play trailer") },
                                        leadingIcon = { Icon(Icons.Outlined.PlayArrow, null) },
                                        onClick = {
                                            dlMenuOpen = false
                                            view.tickHaptic()
                                            runCatching { uri.openUri(detail.trailerUrl) }
                                        },
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Open on site") },
                                    leadingIcon = { Icon(Icons.Outlined.OpenInNew, null) },
                                    onClick = {
                                        dlMenuOpen = false
                                        view.tickHaptic()
                                        runCatching { uri.openUri(Tbd.torrentDetailUrl(detail.id)) }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Participate Action Bar
        item(key = "actions") {
            TorrentActionsCard(detail, state, vm)
        }

        // 4. Ratings 2-Column Tonal Tiles (filtered to drop N/A values)
        if (validRatings.isNotEmpty()) {
            item(key = "ratings") {
                Column(
                    modifier = Modifier.fillMaxWidth().staggeredAppear(nextSlot()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Ratings",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                    validRatings.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { (label, value) ->
                                val link = detail.ratingLinks[label].orEmpty()
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = scheme.surfaceContainer,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable(enabled = link.isNotBlank()) {
                                            view.tickHaptic()
                                            runCatching { uri.openUri(link) }
                                        },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = scheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = value,
                                            style = MaterialTheme.typography.titleLarge.tnum(),
                                            fontFamily = DisplayFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = scheme.onSurface,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 5. Story / Description
        if (detail.plot.isNotBlank() || detail.description.isNotBlank()) {
            item(key = "overview") {
                DetailCard(title = "Overview", slot = nextSlot()) {
                    if (detail.plot.isNotBlank()) {
                        Text(
                            text = detail.plot,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 22.sp,
                            color = scheme.onSurface,
                        )
                    }
                    if (detail.description.isNotBlank()) {
                        Text(
                            text = detail.description,
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 20.sp,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (validFacts.isNotEmpty()) {
            item(key = "facts") {
                DetailCard(title = "About", slot = nextSlot()) {
                    validFacts.forEach { (label, value) ->
                        DetailRow(label = label, value = value)
                    }
                }
            }
        }

        items(sections.size, key = { "section-$it" }) { index ->
            val section = sections[index]
            DetailCard(title = section.title, slot = nextSlot()) {
                section.rows.forEach { (label, value) ->
                    DetailRow(label = label, value = value)
                }
            }
        }

        // 6. Single Grouped Collapsible MediaInfo Card (matches TorrentDetailModal.tsx:295-331)
        if (detail.mediaInfo.isNotEmpty()) {
            item(key = "mediainfo") {
                Column(
                    modifier = Modifier.fillMaxWidth().staggeredAppear(nextSlot()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "MediaInfo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = scheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.fillMaxWidth()) {
                            detail.mediaInfo.forEachIndexed { idx, grp ->
                                val open = expandedMediaTitle == grp.title
                                val rotation by animateFloatAsState(
                                    targetValue = if (open) 180f else 0f,
                                    label = "miChevron",
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            view.tickHaptic()
                                            expandedMediaTitle = if (open) "" else grp.title
                                        }
                                        .padding(horizontal = 20.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = grp.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = scheme.onSurface,
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.ExpandMore,
                                        contentDescription = if (open) "Collapse" else "Expand",
                                        tint = scheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp).rotate(rotation),
                                    )
                                }
                                AnimatedVisibility(visible = open) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        grp.rows.forEach { (label, value) ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.Top,
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = scheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(end = 12.dp),
                                                )
                                                Text(
                                                    text = value,
                                                    style = MaterialTheme.typography.bodySmall.tnum(),
                                                    color = scheme.onSurface,
                                                    textAlign = TextAlign.End,
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                    }
                                }
                                if (idx < detail.mediaInfo.lastIndex) {
                                    HorizontalDivider(
                                        color = scheme.outlineVariant.copy(alpha = 0.28f),
                                        modifier = Modifier.padding(horizontal = 20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Screenshots Pager + Lightbox
        if (detail.screenshots.isNotEmpty()) {
            item(key = "screenshots") {
                Column(
                    modifier = Modifier.fillMaxWidth().staggeredAppear(nextSlot()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Screenshots (${detail.screenshots.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                    val pagerState = rememberPagerState(pageCount = { detail.screenshots.size })
                    Box(Modifier.fillMaxWidth()) {
                        HorizontalPager(
                            state = pagerState,
                            pageSpacing = 10.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) { page ->
                            ScreenshotImage(
                                url = detail.screenshots[page],
                                contentDescription = "Screenshot ${page + 1}",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { viewerIndex = page },
                            )
                        }
                        Surface(
                            shape = TbdPillShape,
                            color = Color.Black.copy(alpha = 0.62f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp),
                        ) {
                            Text(
                                text = "${pagerState.currentPage + 1} / ${detail.screenshots.size}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.tnum(),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        // 8. Files Card
        if (detail.files.isNotEmpty()) {
            item(key = "files-card") {
                Column(
                    modifier = Modifier.fillMaxWidth().staggeredAppear(nextSlot()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Files (${detail.files.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = scheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.fillMaxWidth()) {
                            detail.files.forEachIndexed { idx, pair ->
                                val cleanPath = pair.first.replace(" / ", "/").replace(Regex("\\s*/\\s*"), "/")
                                val fileName = cleanPath.substringAfterLast('/')
                                val folder = cleanPath.substringBeforeLast('/', "").takeIf { it.isNotBlank() && it != fileName }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        if (folder != null) {
                                            Text(
                                                text = folder,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = scheme.onSurfaceVariant.copy(alpha = 0.72f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            text = fileName,
                                            style = MaterialTheme.typography.bodySmall.tnum(),
                                            color = scheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = pair.second,
                                        style = MaterialTheme.typography.labelSmall.tnum(),
                                        color = scheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                                if (idx < detail.files.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 18.dp),
                                        color = scheme.outlineVariant.copy(alpha = 0.25f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 9. Comments Composer + Header
        item(key = "comments-header") {
            Column(
                modifier = Modifier.fillMaxWidth().staggeredAppear(nextSlot()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Comments" + (state.commentsTotal?.let { " ($it)" }
                            ?: state.comments.takeIf { it.isNotEmpty() }?.let { " (${it.size})" }
                            ?: " (0)"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = scheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(Modifier.padding(16.dp)) {
                        TorrentCommentComposer(detail.id, state, vm)
                    }
                }
                if (state.commentsLoading && state.comments.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ExpressiveLoader(size = 18.dp, contained = false)
                        Text(
                            text = "Loading comments…",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                } else if (state.comments.isEmpty()) {
                    Text(
                        text = "No comments yet. Be the first to share a note.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 10. Rounded-[22dp] Tonal Comment Cards (matches preview screenshot)
        itemsIndexed(
            state.comments.take(visibleComments),
            key = { index, comment -> "comment-$index-${comment.id}-${comment.author}" },
        ) { _, comment ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = scheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth().staggeredAppear(nextSlot()),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val headerLine = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = if (comment.userId.isNotBlank()) scheme.onSurface else scheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                ),
                            ) {
                                append(comment.author)
                            }
                            if (comment.rank.isNotBlank()) {
                                withStyle(SpanStyle(color = scheme.onSurfaceVariant)) {
                                    append(" · ${comment.rank}")
                                }
                            }
                            if (comment.time.isNotBlank()) {
                                withStyle(SpanStyle(color = scheme.onSurfaceVariant)) {
                                    append(" · ${comment.time}")
                                }
                            }
                        }
                        Text(
                            text = headerLine,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (comment.userId.isNotBlank()) {
                                        Modifier.clickable {
                                            view.tickHaptic()
                                            vm.openUser(comment.userId)
                                        }
                                    } else Modifier,
                                ),
                        )
                    }
                    if (comment.body.isNotBlank()) {
                        Text(
                            text = comment.body,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 22.sp,
                            color = scheme.onSurface.copy(alpha = 0.92f),
                        )
                    }
                }
            }
        }

        if (state.comments.isNotEmpty() || state.commentsHasNext) {
            item(key = "comments-footer") {
                val hiddenLoaded = state.comments.size > visibleComments
                val remaining = (state.commentsTotal ?: state.comments.size) - minOf(visibleComments, state.comments.size)
                val canLoadMore = state.commentsHasNext
                if (state.commentsLoading) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ExpressiveLoader(size = 18.dp, contained = false)
                    }
                } else if (hiddenLoaded || canLoadMore) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Start,
                    ) {
                        FilledTonalButton(
                            onClick = {
                                visibleComments += 6
                                if (!hiddenLoaded && canLoadMore) vm.loadMoreComments()
                            },
                            shape = TbdPillShape,
                        ) {
                            Text(
                                text = if (remaining > 0) "Show more comments ($remaining)"
                                else "Show more comments",
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }

    viewerIndex?.let { index ->
        if (detail.screenshots.isNotEmpty()) {
            ScreenshotViewer(
                urls = detail.screenshots,
                initialIndex = index.coerceIn(0, detail.screenshots.lastIndex),
                onDismiss = { viewerIndex = null },
                onSave = vm::saveImage,
            )
        }
    }
}

@Composable
private fun DetailStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.tnum(),
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Full-screen screenshot pager with pinch zoom and a save button. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ScreenshotViewer(
    urls: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { urls.size })
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 5f)
        offset = if (scale > 1f) offset + panChange else Offset.Zero
    }
    LaunchedEffect(pagerState.currentPage) {
        scale = 1f
        offset = Offset.Zero
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .transformable(transformState),
                    contentAlignment = Alignment.Center,
                ) {
                    ScreenshotImage(
                        url = urls[page],
                        contentDescription = "Screenshot ${page + 1}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offset.x
                                translationY = offset.y
                            },
                    )
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = TbdPillShape,
                    color = Color.Black.copy(alpha = 0.58f),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${urls.size}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.tnum(),
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                        IconButton(onClick = { onSave(urls[pagerState.currentPage]) }) {
                            Icon(Icons.Outlined.SaveAlt, contentDescription = "Save image", tint = Color.White)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenshotImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (url.isBlank() || LocalDataSaver.current) {
            Text(
                text = if (url.isBlank()) "No image" else "Data saver is on",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            val request = remember(context, url) {
                ImageRequest.Builder(context).data(url).crossfade(true).build()
            }
            SubcomposeAsyncImage(
                model = request,
                imageLoader = TbdImages.loader(context),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            ) {
                when (painter.state) {
                    is AsyncImagePainter.State.Loading -> ExpressiveLoader(
                        size = 18.dp,
                        contained = false,
                    )
                    is AsyncImagePainter.State.Error -> Text(
                        text = "Couldn't load image",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    else -> SubcomposeAsyncImageContent()
                }
            }
        }
    }
}

@Composable
private fun ImdbRatingBadge(rating: String, url: String) {
    val uri = LocalUriHandler.current
    val view = LocalView.current
    Surface(
        shape = TbdPillShape,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = Modifier
            .clip(TbdPillShape)
            .clickable(enabled = url.isNotBlank()) {
                view.tickHaptic()
                runCatching { uri.openUri(url) }
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.StarOutline,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "IMDb $rating",
                style = MaterialTheme.typography.labelMedium.tnum(),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun DetailCard(
    title: String,
    slot: Int,
    action: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.25f), RoundedCornerShape(26.dp))
            .staggeredAppear(slot),
        shape = RoundedCornerShape(26.dp),
        color = scheme.surfaceContainerLowest,
        contentColor = scheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                action?.invoke()
            }
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            text = label,
            modifier = Modifier.width(104.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun findDetailRow(rows: List<Pair<String, String>>, keyword: String): String? {
    return rows.firstOrNull { (k, v) ->
        v.isNotBlank() && k.contains(keyword, ignoreCase = true)
    }?.second
}

private fun isMeaningfulMeta(raw: String): Boolean {
    val clean = raw.trim()
    if (clean.isEmpty()) return false
    return when (clean.lowercase()) {
        "n/a", "na", "-", "--", "—", "none", "unknown", "null", "tba" -> false
        else -> true
    }
}

private fun isMeaningfulRating(raw: String): Boolean {
    if (!isMeaningfulMeta(raw)) return false
    return raw.any { it.isDigit() }
}

private fun dedupeListValue(key: String, raw: String): String {
    val isListKey = key.contains("lang", ignoreCase = true) ||
        key.contains("audio", ignoreCase = true) ||
        key.contains("sub", ignoreCase = true) ||
        key.contains("genre", ignoreCase = true)
    if (!isListKey || !raw.contains(',')) return raw.trim()
    val seen = LinkedHashSet<String>()
    raw.split(',').forEach { token ->
        val clean = token.trim()
        if (clean.isNotEmpty() && isMeaningfulMeta(clean)) {
            seen.add(clean)
        }
    }
    return seen.joinToString(", ")
}

/**
 * Gallery-grade full-screen thumbnail viewer for torrent posters:
 *  - Atmospheric blurred backdrop matching the poster palette
 *  - Pinch-to-zoom (1x–4x), pan, double-tap zoom toggle, drag-down-to-dismiss when unzoomed
 *  - Single tap toggles floating top & bottom toolbars
 *  - Quick Save, Copy URL, Fit/Fill mode toggle, and Open in browser actions
 */
@Composable
private fun TorrentPosterLightbox(
    url: String,
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onCopyUrl: () -> Unit,
    onOpenExternal: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val reduced = rememberReducedMotion()

    var showChrome by remember { mutableStateOf(true) }
    var fillMode by remember { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }
    val dismissOffsetY = remember { Animatable(0f) }

    val imageRequest = remember(context, url) {
        ImageRequest.Builder(context)
            .data(url)
            .crossfade(true)
            .build()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val dismissFrac = (dismissOffsetY.value / 560f).coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f * (1f - dismissFrac * 0.55f))),
        ) {
            // Subtle blurred atmospheric backdrop behind the sharp poster
            AsyncImage(
                model = imageRequest,
                imageLoader = TbdImages.loader(context),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.32f * (1f - dismissFrac) }
                    .then(
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                            Modifier.blur(32.dp)
                        } else Modifier,
                    ),
            )

            // Interactive zoomable / dismissable poster canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            isDragging = true
                            do {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                            } while (event.changes.any { it.pressed })
                            isDragging = false
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { showChrome = !showChrome },
                            onDoubleTap = {
                                view.detentHaptic()
                                if (scale > 1.25f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.5f
                                    showChrome = false
                                }
                            },
                        )
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                            if (newScale > 1.02f) {
                                scale = newScale
                                val maxPanX = (size.width * (newScale - 1f)) * 0.5f
                                val maxPanY = (size.height * (newScale - 1f)) * 0.5f
                                offset = Offset(
                                    x = (offset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                    y = (offset.y + pan.y).coerceIn(-maxPanY, maxPanY),
                                )
                            } else {
                                scale = 1f
                                offset = Offset.Zero
                                if (pan.y > 0f || dismissOffsetY.value > 0f) {
                                    scope.launch {
                                        dismissOffsetY.snapTo((dismissOffsetY.value + pan.y).coerceAtLeast(0f))
                                    }
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                SubcomposeAsyncImage(
                    model = imageRequest,
                    imageLoader = TbdImages.loader(context),
                    contentDescription = title,
                    contentScale = if (fillMode) ContentScale.Crop else ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = offset.x
                            translationY = offset.y + dismissOffsetY.value
                            val s = scale * (1f - dismissFrac * 0.12f)
                            scaleX = s
                            scaleY = s
                        },
                ) {
                    when (painter.state) {
                        is AsyncImagePainter.State.Loading -> ExpressiveLoader(size = 44.dp, color = Color.White)
                        is AsyncImagePainter.State.Error -> Text(
                            text = "Could not load thumbnail",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                        else -> SubcomposeAsyncImageContent()
                    }
                }
            }

            // Spring back or dismiss smoothly once the user lifts their finger
            LaunchedEffect(isDragging) {
                if (!isDragging && dismissOffsetY.value > 0f) {
                    if (dismissOffsetY.value > 260f) {
                        view.tickHaptic()
                        onDismiss()
                    } else {
                        dismissOffsetY.animateTo(
                            targetValue = 0f,
                            animationSpec = if (reduced) snap() else TbdMotion.expressiveSpatial(
                                dampingRatio = 0.78f,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        )
                    }
                }
            }

            // Floating Top Bar (auto-hides on single tap)
            AnimatedVisibility(
                visible = showChrome,
                enter = if (reduced) fadeIn() else fadeIn(),
                exit = if (reduced) fadeOut() else fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Black.copy(alpha = 0.56f),
                        contentColor = Color.White,
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.56f),
                        contentColor = Color.White,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable {
                                view.tickHaptic()
                                onDismiss()
                            },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close thumbnail viewer",
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            // Floating Bottom Expressive Pill Toolbar
            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 22.dp, start = 16.dp, end = 16.dp),
            ) {
                Surface(
                    shape = TbdPillShape,
                    color = Color(0xFF171A21).copy(alpha = 0.88f),
                    contentColor = Color.White,
                    shadowElevation = 10.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        LightboxToolbarButton(
                            icon = Icons.Outlined.SaveAlt,
                            label = "Save",
                            onClick = {
                                view.confirmHaptic()
                                onSave()
                            },
                        )
                        LightboxToolbarButton(
                            icon = Icons.Outlined.ContentCopy,
                            label = "Copy",
                            onClick = {
                                view.tickHaptic()
                                onCopyUrl()
                            },
                        )
                        LightboxToolbarButton(
                            icon = if (fillMode) Icons.Outlined.FitScreen else Icons.Outlined.Fullscreen,
                            label = if (fillMode) "Fit" else "Fill",
                            onClick = {
                                view.toggleHaptic()
                                fillMode = !fillMode
                                scale = 1f
                                offset = Offset.Zero
                            },
                        )
                        LightboxToolbarButton(
                            icon = Icons.Outlined.OpenInNew,
                            label = "Open",
                            onClick = {
                                view.tickHaptic()
                                onOpenExternal()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LightboxToolbarButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(TbdPillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1,
            softWrap = false,
        )
    }
}
