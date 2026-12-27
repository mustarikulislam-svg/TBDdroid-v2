package com.torrentbd.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.torrentbd.app.TbdImages

/**
 * Exact 100x100 SVG path definitions ported pixel-for-pixel from MaterialShapes.tsx
 * in the web preview so every organic badge, avatar, and stat watermark matches identically.
 */
enum class OrganicShape(val svgPath: String) {
    SOFT_BURST(
        "M50 3 C57 3 60 12 67 14 C74 16 82 11 87 17 C92 23 87 31 89 38 C91 45 98 48 98 55 " +
            "C98 62 90 65 88 72 C86 79 90 87 84 92 C78 97 70 91 63 93 C56 95 53 98 46 98 " +
            "C39 98 36 91 29 89 C22 87 14 92 9 86 C4 80 10 72 8 65 C6 58 2 55 2 48 " +
            "C2 41 9 38 11 31 C13 24 9 16 15 11 C21 6 29 12 36 10 C43 8 43 3 50 3 Z",
    ),
    COOKIE_7(
        "M50 4 C60 4 65 13 74 16 C83 19 92 17 95 27 C98 37 90 45 90 54 C90 63 96 72 90 81 " +
            "C84 90 74 87 65 91 C56 95 49 98 40 94 C31 90 22 92 15 84 C8 76 13 66 10 56 " +
            "C7 46 3 38 8 28 C13 18 23 20 32 15 C41 10 40 4 50 4 Z",
    ),
    SCALLOP(
        "M50 2 C56 2 59 8 65 9 C71 10 76 6 81 10 C86 14 85 20 89 25 C93 30 98 33 98 39 " +
            "C98 45 94 49 94 55 C94 61 98 66 95 72 C92 78 86 78 82 83 C78 88 76 94 70 96 " +
            "C64 98 59 94 53 94 C47 94 42 98 36 96 C30 94 28 88 23 84 C18 80 12 79 9 73 " +
            "C6 67 10 62 9 56 C8 50 2 46 3 40 C4 34 9 31 12 25 C15 19 14 13 20 9 " +
            "C26 5 31 9 37 8 C43 7 44 2 50 2 Z",
    ),
    CLOVER(
        "M28 8 C41 8 47 18 50 23 C53 18 59 8 72 8 C85 8 92 17 92 29 C92 41 82 47 77 50 " +
            "C82 53 92 59 92 71 C92 83 85 92 72 92 C59 92 53 82 50 77 C47 82 41 92 28 92 " +
            "C15 92 8 83 8 71 C8 59 18 53 23 50 C18 47 8 41 8 29 C8 17 15 8 28 8 Z",
    ),
    ARCH(
        "M12 52 C12 22 29 6 50 6 C71 6 88 22 88 52 L88 78 C88 89 79 94 68 94 L32 94 " +
            "C21 94 12 89 12 78 Z",
    ),
    SQUIRCLE(
        "M50 5 C78 5 95 17 95 50 C95 83 78 95 50 95 C22 95 5 83 5 50 C5 17 22 5 50 5 Z",
    ),
    DIAMOND(
        "M43 10 Q50 2 57 10 L90 43 Q98 50 90 57 L57 90 Q50 98 43 90 L10 57 Q2 50 10 43 Z",
    ),
    SLANTED(
        "M24 10 L82 14 Q94 15 91 27 L80 82 Q78 92 66 91 L16 86 Q6 85 9 73 L19 19 Q21 10 24 10 Z",
    ),
}

private val organicPathCache: Map<OrganicShape, Path> by lazy {
    OrganicShape.entries.associateWith { shape ->
        PathParser().parsePathString(shape.svgPath).toPath()
    }
}

/** Compose [Shape] clip using the exact Material 3 Expressive SVG contours from the preview. */
class OrganicClipShape(private val shape: OrganicShape) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val src = organicPathCache.getValue(shape)
        val out = Path().apply {
            addPath(src)
            val m = Matrix()
            m.scale(size.width / 100f, size.height / 100f)
            transform(m)
        }
        return Outline.Generic(out)
    }
}

/** Draws the exact Material 3 Expressive organic SVG contour behind optional content. */
@Composable
fun OrganicShapeView(
    shape: OrganicShape,
    color: Color,
    modifier: Modifier = Modifier,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    val path = remember(shape) { organicPathCache.getValue(shape) }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            scale(
                scaleX = size.width / 100f,
                scaleY = size.height / 100f,
                pivot = Offset.Zero,
            ) {
                drawPath(path = path, color = color)
            }
        }
        if (content != null) {
            content()
        }
    }
}

/** Exact Compose port of ExpressiveAvatar in MaterialShapes.tsx (clipped to scallop/softBurst/squircle). */
@Composable
fun ExpressiveAvatar(
    label: String,
    imageUrl: String = "",
    size: Dp = 40.dp,
    shape: OrganicShape = OrganicShape.SCALLOP,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier,
) {
    val clipShape = remember(shape) { OrganicClipShape(shape) }
    val initial = remember(label) {
        label.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(clipShape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            color = contentColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.40f).sp,
        )
        if (imageUrl.isNotBlank() && !LocalDataSaver.current) {
            val context = LocalContext.current
            val request = remember(context, imageUrl) {
                ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = request,
                imageLoader = TbdImages.loader(context),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

data class ConnectedOption<T>(
    val value: T,
    val label: String,
    val icon: ImageVector? = null,
    val badge: Int = 0,
)

/**
 * Pixel-accurate port of our preview's ConnectedButtonGroup:
 * soft tonal outer track, connected inner corners that morph to full pill when selected,
 * with optional count badges.
 */
@Composable
fun <T> ExpressiveConnectedGroup(
    options: List<ConnectedOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    val reduced = rememberReducedMotion()
    val containerModifier = modifier
        .clip(TbdPillShape)
        .background(scheme.surfaceContainerHigh)
        .then(if (scrollable) Modifier.horizontalScroll(rememberScrollState()) else Modifier)
        .padding(4.dp)

    Row(
        modifier = containerModifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = option.value == selected
            val isFirst = index == 0
            val isLast = index == options.lastIndex
            val bg by animateColorAsState(
                targetValue = if (isSelected) scheme.primary else Color.Transparent,
                animationSpec = if (reduced) snap() else TbdMotion.effects(),
                label = "connBg",
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant,
                animationSpec = if (reduced) snap() else TbdMotion.effects(),
                label = "connFg",
            )
            val startR by animateDpAsState(
                targetValue = if (isSelected || isFirst) 20.dp else 7.dp,
                animationSpec = if (reduced) snap() else TbdMotion.expressiveSpatialFast(),
                label = "connStartR",
            )
            val endR by animateDpAsState(
                targetValue = if (isSelected || isLast) 20.dp else 7.dp,
                animationSpec = if (reduced) snap() else TbdMotion.expressiveSpatialFast(),
                label = "connEndR",
            )
            val shape = RoundedCornerShape(
                topStart = startR,
                bottomStart = startR,
                topEnd = endR,
                bottomEnd = endR,
            )
            Row(
                modifier = Modifier
                    .then(if (scrollable) Modifier else Modifier.weight(1f))
                    .height(36.dp)
                    .clip(shape)
                    .background(bg)
                    .clickable {
                        if (isSelected) view.tickHaptic() else view.toggleHaptic()
                        onSelect(option.value)
                    }
                    .padding(horizontal = if (scrollable) 15.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (option.icon != null) {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        letterSpacing = if (isSelected) 0.15.sp else 0.sp,
                    ),
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = fg,
                    maxLines = 1,
                    softWrap = false,
                )
                if (option.badge > 0) {
                    Spacer(Modifier.width(5.dp))
                    Box(
                        modifier = Modifier
                            .widthIn(min = 20.dp)
                            .heightIn(min = 18.dp)
                            .clip(TbdPillShape)
                            .background(
                                if (isSelected) scheme.onPrimary.copy(alpha = 0.22f)
                                else scheme.surfaceContainerLowest,
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (option.badge > 99) "99+" else option.badge.toString(),
                            style = MaterialTheme.typography.labelSmall.tnum(),
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            color = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/** Exact port of SettingsView.tsx ExpressiveToggle (thick pill switch with checkmark thumb). */
@Composable
fun ExpressivePillSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    val reduced = rememberReducedMotion()
    val trackBg by animateColorAsState(
        targetValue = if (checked) scheme.primary else scheme.surfaceContainerHighest,
        animationSpec = if (reduced) snap() else TbdMotion.effects(),
        label = "swTrack",
    )
    val thumbSize by animateDpAsState(
        targetValue = if (checked) 24.dp else 16.dp,
        animationSpec = if (reduced) snap() else spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "swThumb",
    )
    val alignBias by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reduced) snap() else spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "swPos",
    )
    val borderMod = if (checked) {
        Modifier
    } else {
        Modifier.border(1.5.dp, scheme.outline, TbdPillShape)
    }

    Box(
        modifier = modifier
            .width(54.dp)
            .height(32.dp)
            .clip(TbdPillShape)
            .background(trackBg)
            .then(borderMod)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                view.toggleHaptic()
                onCheckedChange(!checked)
            }
            .padding(4.dp),
    ) {
        val offsetX = (22.dp * alignBias) + (if (checked) 0.dp else 3.dp)
        Box(
            modifier = Modifier
                .padding(start = offsetX)
                .size(thumbSize)
                .align(Alignment.CenterStart)
                .clip(CircleShape)
                .background(if (checked) scheme.onPrimary else scheme.outline),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

/**
 * Material 3 Expressive segmented tonal list shape:
 * outer edges carry generous [outer] corners, inner stacked joints tighten to [inner] corners,
 * creating cohesive grouped cards when separated by a small 2.dp gap.
 */
fun segmentedCardShape(
    index: Int,
    count: Int,
    outer: Dp = 24.dp,
    inner: Dp = 6.dp,
): RoundedCornerShape {
    val safeCount = count.coerceAtLeast(1)
    val top = if (index == 0) outer else inner
    val bottom = if (index >= safeCount - 1) outer else inner
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}
