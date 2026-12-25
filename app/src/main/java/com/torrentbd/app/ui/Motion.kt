package com.torrentbd.app.ui

import android.content.ContentResolver
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material 3 Expressive motion tokens, expressed with the stable spring API available on
 * this Compose version.
 *
 * Spatial motion moves or resizes a surface and may gently overshoot; effects motion
 * (colour, alpha, elevation) never overshoots, so fades and tints stay calm. Expressive
 * springs are bouncier than standard ones and are spent on hero moments like the bottom
 * navigation pill, the card deck and page entrances. Reduced-motion users get snap()
 * instead at every call site.
 */
object TbdMotion {
    const val FAST_MS = 160
    const val DEFAULT_MS = 260
    const val SLOW_MS = 400

    /** Expressive spatial spring: visible, friendly overshoot. */
    fun <T> expressiveSpatial(
        dampingRatio: Float = 0.64f,
        stiffness: Float = Spring.StiffnessMediumLow,
    ): SpringSpec<T> = spring(dampingRatio = dampingRatio, stiffness = stiffness)

    /** Faster expressive spatial spring for press and selection feedback. */
    fun <T> expressiveSpatialFast(): SpringSpec<T> =
        spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMedium)

    /** Slower expressive spatial spring for large surfaces, cards and pane transitions. */
    fun <T> expressiveSpatialSlow(): SpringSpec<T> =
        spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow)

    /** Standard spatial spring: smooth, no noticeable bounce, for utility transitions. */
    fun <T> standardSpatial(): SpringSpec<T> =
        spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)

    /** Effects spring: critically damped so colours and alpha never overshoot. */
    fun <T> effects(
        stiffness: Float = Spring.StiffnessMediumLow,
    ): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = stiffness)

    /** Soft settle used when a cancelled gesture springs back. */
    fun <T> settle(): SpringSpec<T> =
        spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
}

/**
 * System animator scale, read the same way Android's own window animations read it.
 * A scale of 0 means "remove animations" is on, so decorative motion should become an
 * immediate state change and utility motion becomes a short cross-fade.
 */
private fun animatorScale(resolver: ContentResolver): Float =
    runCatching {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)

@Composable
fun rememberReducedMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    var scale by remember { mutableFloatStateOf(animatorScale(resolver)) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                scale = animatorScale(resolver)
            }
        }
        runCatching {
            resolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                observer,
            )
        }
        onDispose { runCatching { resolver.unregisterContentObserver(observer) } }
    }
    return scale == 0f
}

/**
 * Springy press feedback for surfaces that open something. The surface dips to
 * [pressScale] with an expressive spring while pressed, then returns with a slight
 * overshoot, and a crisp tick confirms the tap. The normal ripple still communicates
 * the touch target. Set [haptic] to false where a parent or action already supplies
 * its own stronger feedback.
 */
@Composable
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressScale: Float = 0.968f,
    haptic: Boolean = true,
    onClick: () -> Unit,
): Modifier {
    val reduced = rememberReducedMotion()
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduced) pressScale else 1f,
        animationSpec = if (reduced) snap() else spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "pressScale",
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = {
                if (haptic) view.tickHaptic()
                onClick()
            },
        )
}

/**
 * Kept for call-site compatibility with the 0.10/0.11 screens. Material 3 Expressive lists
 * do not fade rows in and out as they scroll; lazy lists recycle their items, so a
 * per-item entrance animation replayed every time a row entered the viewport. Screen-level
 * motion is handled by the shared-axis transition in MainActivity instead.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun Modifier.staggeredAppear(index: Int = 0): Modifier = this

/**
 * Material 3 Expressive contained loading indicator: a rounded tonal container holding a
 * continuously rotating organic contour that smoothly morphs across four distinct shapes
 * (7-lobe cookie -> 4-lobe clover -> 9-lobe soft burst -> 5-lobe scallop).
 * Reduced-motion users get the resting cookie silhouette.
 */
@Composable
fun ExpressiveLoader(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    color: Color = Color.Unspecified,
    contained: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val indicator = if (color == Color.Unspecified) scheme.primary else color
    val container = if (color == Color.Unspecified) {
        scheme.primaryContainer
    } else {
        color.copy(alpha = 0.16f)
    }
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (contained) {
                    Modifier.clip(RoundedCornerShape(percent = 38)).background(container)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        ExpressiveMorph(
            color = indicator,
            modifier = Modifier.size(if (contained) size * 0.68f else size),
        )
    }
}

@Composable
internal fun ExpressiveMorph(color: Color, modifier: Modifier) {
    if (rememberReducedMotion()) {
        LoadingMorph(modifier, color, rotation = 0f, shapePhase = 0f)
        return
    }
    val transition = rememberInfiniteTransition(label = "expressiveLoader")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "loaderRotation",
    )
    val shapePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "loaderShapePhase",
    )
    LoadingMorph(modifier, color, rotation = rotation, shapePhase = shapePhase)
}

@Composable
internal fun LoadingMorph(modifier: Modifier, color: Color, rotation: Float, shapePhase: Float) {
    Canvas(modifier) {
        val radius = size.minDimension / 2f
        val samples = 96
        val stage = shapePhase.toInt() % 4
        val nextStage = (stage + 1) % 4
        val rawT = shapePhase - shapePhase.toInt()
        val t = FastOutSlowInEasing.transform(rawT.coerceIn(0f, 1f))
        val spin = Math.toRadians(rotation.toDouble())
        val path = Path()
        for (i in 0 until samples) {
            val theta = (i.toDouble() / samples) * (2.0 * Math.PI)
            val r0 = morphShapeRadius(theta, stage)
            val r1 = morphShapeRadius(theta, nextStage)
            val r = (r0 + (r1 - r0) * t) * radius * 0.96f
            val angle = theta + spin
            val x = center.x + (cos(angle) * r).toFloat()
            val y = center.y + (sin(angle) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color)
    }
}

private fun morphShapeRadius(theta: Double, stage: Int): Float = when (stage) {
    // 7-lobe cookie
    0 -> (0.86 + 0.14 * cos(7.0 * theta)).toFloat()
    // 4-lobe clover
    1 -> (0.74 + 0.26 * cos(4.0 * theta)).toFloat()
    // 9-lobe soft burst
    2 -> (0.88 + 0.12 * cos(9.0 * theta)).toFloat()
    // 5-lobe scallop
    else -> (0.80 + 0.20 * cos(5.0 * theta)).toFloat()
}

private fun midpointOf(a: Offset, b: Offset): Offset =
    Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)
