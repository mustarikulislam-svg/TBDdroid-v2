package com.torrentbd.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Material 3 Expressive pull-to-refresh with a contained loading indicator.
 *
 * Dragging down from the very top smoothly emerges an elevated tonal container
 * (`48.dp` `CircleShape`, `primaryContainer`) holding an organic morphing polygon
 * (`onPrimaryContainer`) whose rotation and contour morph continuously with drag
 * progress. Releasing past the threshold springs the indicator to rest and runs
 * the continuous morphing loading animation until [refreshing] clears.
 *
 * Only drags that originate at the top edge arm a refresh; any gesture that scrolls
 * content first is ignored for the remainder of that touch.
 */
@Composable
fun ExpressivePullToRefresh(
    refreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    topInset: Dp = 12.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val reduced = rememberReducedMotion()
    val density = LocalDensity.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val thresholdPx = with(density) { 80.dp.toPx() }
    val maxPullPx = with(density) { 136.dp.toPx() }
    val hiddenYPx = with(density) { (-52).dp.toPx() }
    val settleYPx = with(density) { (topInset + 10.dp).toPx() }
    val overPullYPx = with(density) { 22.dp.toPx() }

    val pullPx = remember { Animatable(0f) }
    var contentMoved by remember { mutableStateOf(false) }
    var pulled by remember { mutableStateOf(false) }
    var armed by remember { mutableStateOf(false) }

    val currentOnRefresh by rememberUpdatedState(onRefresh)
    val currentRefreshing by rememberUpdatedState(refreshing)
    val currentReduced by rememberUpdatedState(reduced)

    val connection = remember(enabled, thresholdPx, maxPullPx, view, scope) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!enabled || source != NestedScrollSource.Drag || currentRefreshing) {
                    return Offset.Zero
                }
                val current = pullPx.value
                if (current <= 0f || available.y >= 0f) return Offset.Zero
                val consumed = (-available.y).coerceAtMost(current)
                val next = (current - consumed).coerceAtLeast(0f)
                scope.launch(start = CoroutineStart.UNDISPATCHED) { pullPx.snapTo(next) }
                syncArmed(next)
                return Offset(0f, -consumed)
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (!enabled || source != NestedScrollSource.Drag) return Offset.Zero
                if (consumed.y != 0f) {
                    contentMoved = true
                    return Offset.Zero
                }
                if (currentRefreshing || contentMoved || available.y <= 0f) return Offset.Zero
                val current = pullPx.value
                // Smooth asymptotic rubber-band resistance with zero notched detents.
                val ratio = (current / maxPullPx).coerceIn(0f, 1f)
                val damping = 0.56f * (1f - ratio * 0.68f)
                val next = (current + available.y * damping).coerceIn(0f, maxPullPx)
                scope.launch(start = CoroutineStart.UNDISPATCHED) { pullPx.snapTo(next) }
                syncArmed(next)
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val moved = contentMoved
                val current = pullPx.value
                val shouldRefresh = enabled && !moved && current >= thresholdPx && !currentRefreshing
                contentMoved = false
                if (!enabled) return Velocity.Zero
                if (shouldRefresh) {
                    pulled = true
                    armed = false
                    view.confirmHaptic()
                    currentOnRefresh()
                    settleTo(thresholdPx)
                } else if (current > 0f && !currentRefreshing) {
                    armed = false
                    settleTo(0f)
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                contentMoved = false
                return Velocity.Zero
            }

            private fun syncArmed(value: Float) {
                val nowArmed = value >= thresholdPx
                if (nowArmed != armed) {
                    armed = nowArmed
                    if (nowArmed) view.thresholdActivateHaptic() else view.thresholdDeactivateHaptic()
                }
            }

            private suspend fun settleTo(target: Float) {
                if (currentReduced) {
                    pullPx.snapTo(target)
                } else {
                    pullPx.animateTo(
                        targetValue = target,
                        animationSpec = spring(
                            dampingRatio = if (target > 0f) 0.66f else 0.84f,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    )
                }
            }
        }
    }

    // Park the contained indicator for a refresh this pull triggered, and dismiss cleanly when done.
    LaunchedEffect(refreshing) {
        if (refreshing) {
            if (pulled && pullPx.value < thresholdPx) {
                if (currentReduced) {
                    pullPx.snapTo(thresholdPx)
                } else {
                    pullPx.animateTo(
                        targetValue = thresholdPx,
                        animationSpec = spring(
                            dampingRatio = 0.68f,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    )
                }
            }
        } else if (pulled || pullPx.value > 0f) {
            pulled = false
            armed = false
            if (currentReduced) {
                pullPx.snapTo(0f)
            } else {
                pullPx.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 200),
                )
            }
        }
    }

    // Guard against an ignored refresh call so the indicator never parks indefinitely.
    LaunchedEffect(pulled) {
        if (!pulled) return@LaunchedEffect
        delay(1200)
        if (!currentRefreshing) {
            pulled = false
            armed = false
            if (currentReduced) {
                pullPx.snapTo(0f)
            } else {
                pullPx.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 200),
                )
            }
        }
    }

    val currentPull = pullPx.value
    val isRefreshingNow = refreshing && pulled
    val showIndicator = currentPull > 0.5f || isRefreshingNow

    Box(modifier.clipToBounds().nestedScroll(connection)) {
        content()
        if (showIndicator) {
            val fraction = if (isRefreshingNow) 1f else (currentPull / thresholdPx).coerceIn(0f, 1.7f)
            val baseProgress = fraction.coerceIn(0f, 1f)
            val overPull = (fraction - 1f).coerceIn(0f, 0.7f) / 0.7f
            val indicatorY = hiddenYPx + (settleYPx - hiddenYPx) * baseProgress + overPullYPx * overPull
            val scale = when {
                isRefreshingNow -> 1f
                fraction >= 1f -> 1f + overPull * 0.06f
                else -> 0.38f + 0.62f * baseProgress
            }
            val alpha = if (isRefreshingNow) 1f else (baseProgress * 2.1f).coerceIn(0f, 1f)
            val scheme = MaterialTheme.colorScheme

            Surface(
                shape = CircleShape,
                color = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer,
                tonalElevation = 3.dp,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(48.dp)
                    .graphicsLayer {
                        translationY = indicatorY
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isRefreshingNow) {
                        ExpressiveMorph(
                            color = scheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp),
                        )
                    } else {
                        LoadingMorph(
                            modifier = Modifier.size(28.dp),
                            color = scheme.onPrimaryContainer,
                            rotation = if (reduced) 0f else fraction * 260f,
                            shapePhase = if (reduced) 0f else baseProgress * 3f,
                        )
                    }
                }
            }
        }
    }
}
