package com.torrentbd.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.drop

/**
 * Route-level controller for the floating "back to top" action. The host owns the button
 * and the scroll distance; scrollable children register themselves with
 * [rememberScrollToTopListState] / [rememberScrollToTopScrollState].
 */
class ScrollToTopController internal constructor() {
    internal var requests by mutableIntStateOf(0)
    internal var atTop by mutableStateOf(false)

    fun scrollToTop() {
        requests++
    }
}

val LocalScrollToTop = staticCompositionLocalOf<ScrollToTopController?> { null }

/**
 * Hosts a Material 3 Expressive organic jump-to-top button over a route.
 * Pass [bottomOffset] = `104.dp` on tabbed screens so it clears the floating bottom bar,
 * and `24.dp` on full-screen detail routes with no bottom bar.
 */
@Composable
fun ScrollToTopHost(
    modifier: Modifier = Modifier,
    bottomOffset: Dp = 104.dp,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val reduced = rememberReducedMotion()
    val view = LocalView.current
    val threshold = with(density) { 560.dp.toPx() }
    var scrolled by rememberSaveable { mutableFloatStateOf(0f) }
    val controller = remember { ScrollToTopController() }

    LaunchedEffect(controller) {
        snapshotFlow { controller.atTop }.collect { if (it) scrolled = 0f }
    }

    val connection = remember(threshold) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (consumed.y != 0f) {
                    scrolled = (scrolled - consumed.y).coerceAtLeast(0f)
                }
                return Offset.Zero
            }
        }
    }

    val show = scrolled >= threshold && !controller.atTop
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = if (reduced) snap() else spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "jumpTopScale",
    )
    val pressRotate by animateFloatAsState(
        targetValue = if (pressed) -12f else 0f,
        animationSpec = if (reduced) snap() else spring(
            dampingRatio = 0.6f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "jumpTopRotate",
    )
    val organicShape = remember { OrganicClipShape(OrganicShape.COOKIE_7) }
    val scheme = MaterialTheme.colorScheme

    CompositionLocalProvider(LocalScrollToTop provides controller) {
        Box(modifier.nestedScroll(connection)) {
            content()
            AnimatedVisibility(
                visible = show,
                enter = if (reduced) {
                    EnterTransition.None
                } else {
                    fadeIn(tween(180)) + scaleIn(
                        animationSpec = spring(
                            dampingRatio = 0.58f,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                        initialScale = 0.65f,
                    )
                },
                exit = if (reduced) {
                    ExitTransition.None
                } else {
                    fadeOut(tween(140)) + scaleOut(
                        animationSpec = tween(140),
                        targetScale = 0.72f,
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 18.dp, bottom = bottomOffset),
            ) {
                Surface(
                    shape = organicShape,
                    color = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(50.dp)
                        .graphicsLayer {
                            scaleX = pressScale
                            scaleY = pressScale
                            rotationZ = pressRotate
                        }
                        .semantics { contentDescription = "Scroll to top" }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Button,
                            onClick = {
                                view.confirmHaptic()
                                scrolled = 0f
                                controller.scrollToTop()
                            },
                        ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowUp,
                            contentDescription = null,
                            tint = scheme.onPrimaryContainer,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
        }
    }
}

/** [rememberLazyListState] that also answers the host's scroll-to-top button. */
@Composable
fun rememberScrollToTopListState(): LazyListState {
    val state = rememberLazyListState()
    val controller = LocalScrollToTop.current
    ScrollToTopSync(
        controller = controller,
        atTop = { state.firstVisibleItemIndex == 0 && state.firstVisibleItemScrollOffset == 0 },
        scrollToTop = { state.glideToTop() },
    )
    return state
}

/** [rememberScrollState] that also answers the host's scroll-to-top button. */
@Composable
fun rememberScrollToTopScrollState(): ScrollState {
    val state = rememberScrollState()
    val controller = LocalScrollToTop.current
    ScrollToTopSync(
        controller = controller,
        atTop = { state.value == 0 },
        scrollToTop = { state.glideToTop() },
    )
    return state
}

private suspend fun LazyListState.glideToTop() {
    if (firstVisibleItemIndex == 0 && firstVisibleItemScrollOffset == 0) return
    if (firstVisibleItemIndex > 12) {
        scrollToItem(12)
    }
    val visible = layoutInfo.visibleItemsInfo
    val average = if (visible.isEmpty()) {
        0f
    } else {
        visible.sumOf { it.size }.toFloat() / visible.size
    }
    val distance = firstVisibleItemIndex * average + firstVisibleItemScrollOffset
    if (distance > 0f) {
        val duration = (distance / 7.5f).toInt().coerceIn(240, 560)
        runCatching {
            animateScrollBy(-distance, tween(durationMillis = duration, easing = FastOutSlowInEasing))
        }
    }
    if (firstVisibleItemIndex > 0 || firstVisibleItemScrollOffset > 0) {
        animateScrollToItem(0)
    }
}

private suspend fun ScrollState.glideToTop() {
    if (value <= 0) return
    val duration = (value / 7.5f).toInt().coerceIn(280, 680)
    animateScrollTo(0, tween(durationMillis = duration, easing = FastOutSlowInEasing))
}

@Composable
private fun ScrollToTopSync(
    controller: ScrollToTopController?,
    atTop: () -> Boolean,
    scrollToTop: suspend () -> Unit,
) {
    if (controller == null) return
    LaunchedEffect(controller) {
        snapshotFlow(atTop).collect { controller.atTop = it }
    }
    LaunchedEffect(controller) {
        snapshotFlow { controller.requests }.drop(1).collect {
            scrollToTop()
        }
    }
}
