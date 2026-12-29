package com.torrentbd.app.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size as CoilSize
import com.torrentbd.app.TbdImages
import kotlin.math.max

/** Deterministic media poster aspect ratios matching real TorrentBD artwork. */
enum class PosterAspect(val ratio: Float) {
    PORTRAIT(2f / 3f),
    SQUARE(1f),
    LANDSCAPE(4f / 3f),
}

/** Responsive window width classes used across Discover, Detail, Vault, and Media screens. */
enum class WidthClass { COMPACT, MEDIUM, EXPANDED }

fun widthClassFor(maxWidth: Dp): WidthClass = when {
    maxWidth >= 840.dp -> WidthClass.EXPANDED
    maxWidth >= 600.dp -> WidthClass.MEDIUM
    else -> WidthClass.COMPACT
}

/** Maps a TorrentBD category label to its natural cover aspect ratio to prevent scroll jump. */
fun resolvePosterAspect(category: String): PosterAspect {
    val c = category.lowercase()
    return when {
        c.contains("music") || c.contains("audio") || c.contains("soundtrack") ||
            c.contains("ost") || c.contains("flac") || c.contains("mp3") ||
            c.contains("book") || c.contains("ebook") || c.contains("e-book") ||
            c.contains("comic") || c.contains("manga") || c.contains("magazine") ||
            c.contains("podcast") -> PosterAspect.SQUARE
        c.contains("game") || c.contains("software") || c.contains("app") ||
            c.contains("tutorial") || c.contains("course") || c.contains("windows") ||
            c.contains("macos") || c.contains("linux") || c.contains("android") ||
            c.contains("pc") || c.contains("console") -> PosterAspect.LANDSCAPE
        else -> PosterAspect.PORTRAIT
    }
}

/** Computes a fixed-height row thumbnail width that respects natural category aspect without crowding. */
fun rowThumbnailWidth(rowHeight: Dp, aspect: PosterAspect): Dp = when (aspect) {
    PosterAspect.PORTRAIT -> rowHeight * (2f / 3f)
    PosterAspect.SQUARE -> rowHeight
    PosterAspect.LANDSCAPE -> rowHeight * 1.28f
}

/**
 * Atmospheric blurred poster backdrop compatible with Android 8 (API 26) through Android 15+.
 * Uses hardware RenderEffect blur on API 31+ and a tiny downsampled Coil wash on API 26–30.
 */
@Composable
fun BlurredPosterBackdrop(
    url: String,
    category: String,
    seedKey: String,
    modifier: Modifier = Modifier,
    scrimAlphaTop: Float = 0.24f,
    scrimAlphaMid: Float = 0.48f,
    scrimAlphaBottom: Float = 0.86f,
    darkScrim: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val dataSaver = LocalDataSaver.current
    Box(
        modifier = modifier
            .clipToBounds()
            .background(if (darkScrim) Color(0xFF121318) else scheme.surfaceContainerHigh),
    ) {
        if (url.isNotBlank() && !dataSaver) {
            val context = LocalContext.current
            val isModernBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            val request = remember(context, url, isModernBlur) {
                ImageRequest.Builder(context)
                    .data(url)
                    .crossfade(true)
                    .apply {
                        if (!isModernBlur) {
                            size(CoilSize(48, 48))
                        } else {
                            size(CoilSize(320, 320))
                        }
                    }
                    .build()
            }
            AsyncImage(
                model = request,
                imageLoader = TbdImages.loader(context),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = if (isModernBlur) 1.18f else 1.12f
                        scaleY = if (isModernBlur) 1.18f else 1.12f
                    }
                    .then(if (isModernBlur) Modifier.blur(26.dp) else Modifier),
            )
        } else {
            ExpressiveCategoryPoster(
                category = category,
                seedKey = seedKey,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = if (darkScrim) 0.55f else 0.72f },
            )
        }

        val scrimBase = if (darkScrim) Color.Black else scheme.surfaceContainerLowest
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to scrimBase.copy(alpha = scrimAlphaTop),
                        0.48f to scrimBase.copy(alpha = scrimAlphaMid),
                        1f to scrimBase.copy(alpha = scrimAlphaBottom),
                    ),
                ),
        )
    }
}

/**
 * Adaptive poster image that keeps natural 2:3 / 1:1 / 4:3 framing cleanly.
 * If an uploader provides artwork whose orientation strongly mismatches the frame,
 * it automatically switches to Fit over a softly blurred wash instead of slicing off edges.
 */
@Composable
fun AdaptivePosterFrame(
    url: String,
    category: String,
    seedKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    targetRatio: Float = resolvePosterAspect(category).ratio,
    compact: Boolean = false,
    rimHighlight: Boolean = false,
    forceFit: Boolean = false,
    overlay: (@Composable BoxScope.() -> Unit)? = null,
) {
    val dataSaver = LocalDataSaver.current
    var loadedNaturalRatio by remember(url) { mutableStateOf<Float?>(null) }

    val mismatch = remember(loadedNaturalRatio, targetRatio, forceFit) {
        if (forceFit) {
            true
        } else {
            val natural = loadedNaturalRatio
            if (natural == null || natural <= 0f || targetRatio <= 0f) {
                false
            } else {
                max(natural / targetRatio, targetRatio / natural) > 1.48f
            }
        }
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(
                if (rimHighlight) Modifier.border(1.dp, Color.White.copy(alpha = 0.22f), shape)
                else Modifier,
            ),
    ) {
        if (url.isBlank() || dataSaver) {
            ExpressiveCategoryPoster(
                category = category,
                seedKey = seedKey,
                compact = compact,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            if (mismatch) {
                BlurredPosterBackdrop(
                    url = url,
                    category = category,
                    seedKey = seedKey,
                    scrimAlphaTop = 0.14f,
                    scrimAlphaMid = 0.16f,
                    scrimAlphaBottom = 0.24f,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                ExpressiveCategoryPoster(
                    category = category,
                    seedKey = seedKey,
                    compact = compact,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            val context = LocalContext.current
            val request = remember(context, url) {
                ImageRequest.Builder(context)
                    .data(url)
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = request,
                imageLoader = TbdImages.loader(context),
                contentDescription = contentDescription,
                contentScale = if (mismatch) ContentScale.Fit else ContentScale.Crop,
                onSuccess = { state ->
                    val s = state.painter.intrinsicSize
                    if (s.width > 1f && s.height > 1f) {
                        loadedNaturalRatio = s.width / s.height
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
        overlay?.invoke(this)
    }
}
