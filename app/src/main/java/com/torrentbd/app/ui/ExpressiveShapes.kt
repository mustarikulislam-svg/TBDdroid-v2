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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

enum class OrganicShape(val lobes: Int, val innerRatio: Float) {
    SOFT_BURST(lobes = 9, innerRatio = 0.84f),
    COOKIE_7(lobes = 7, innerRatio = 0.80f),
    SCALLOP(lobes = 12, innerRatio = 0.88f),
    CLOVER(lobes = 4, innerRatio = 0.62f),
}

/** Draws an organic Material 3 Expressive scalloped/burst/clover shape behind optional content. */
@Composable
fun OrganicShapeView(
    shape: OrganicShape,
    color: Color,
    modifier: Modifier = Modifier,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val count = shape.lobes * 2
            val outer = r
            val inner = r * shape.innerRatio
            val pts = ArrayList<Offset>(count)
            for (i in 0 until count) {
                val angle = i * (2.0 * Math.PI / count) - Math.PI / 2.0
                val rad = if (i % 2 == 0) outer else inner
                pts.add(
                    Offset(
                        x = center.x + (cos(angle) * rad).toFloat(),
                        y = center.y + (sin(angle) * rad).toFloat(),
                    ),
                )
            }
            val path = Path()
            val start = Offset(
                (pts[count - 1].x + pts[0].x) / 2f,
                (pts[count - 1].y + pts[0].y) / 2f,
            )
            path.moveTo(start.x, start.y)
            for (i in 0 until count) {
                val curr = pts[i]
                val next = pts[(i + 1) % count]
                path.quadraticBezierTo(
                    curr.x,
                    curr.y,
                    (curr.x + next.x) / 2f,
                    (curr.y + next.y) / 2f,
                )
            }
            path.close()
            drawPath(path, color)
        }
        if (content != null) {
            content()
        }
    }
}

data class ConnectedOption<T>(
    val value: T,
    val label: String,
    val icon: ImageVector? = null,
)

/**
 * Pixel-accurate port of our preview's ConnectedButtonGroup:
 * soft tonal outer track, connected inner corners that morph to full pill when selected.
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
            val startR = if (isSelected || isFirst) 20.dp else 8.dp
            val endR = if (isSelected || isLast) 20.dp else 8.dp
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
                    .padding(horizontal = if (scrollable) 16.dp else 10.dp),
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
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = fg,
                    maxLines = 1,
                    softWrap = false,
                )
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
