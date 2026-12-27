package com.torrentbd.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/** Soft scalloped organic badge mark used as the TBD Flow brand glyph. */
@Composable
fun TbdFlowMark(
    size: Dp = 36.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Spacer(
            Modifier
                .fillMaxSize()
                .drawWithCache {
                    val r = this.size.minDimension / 2f
                    val cx = this.size.width / 2f
                    val cy = this.size.height / 2f
                    val lobes = 9
                    val count = lobes * 2
                    val outer = r
                    val inner = r * 0.84f
                    val pts = Array(count) { i ->
                        val angle = i * (2.0 * Math.PI / count) - Math.PI / 2.0
                        val rad = if (i % 2 == 0) outer else inner
                        Offset(
                            x = cx + (cos(angle) * rad).toFloat(),
                            y = cy + (sin(angle) * rad).toFloat(),
                        )
                    }
                    val path = Path().apply {
                        val last = pts[count - 1]
                        val first = pts[0]
                        moveTo((last.x + first.x) / 2f, (last.y + first.y) / 2f)
                        for (i in 0 until count) {
                            val c = pts[i]
                            val n = pts[(i + 1) % count]
                            quadraticBezierTo(c.x, c.y, (c.x + n.x) / 2f, (c.y + n.y) / 2f)
                        }
                        close()
                    }
                    onDrawBehind {
                        drawPath(path, containerColor)
                    }
                },
        )
        Icon(
            imageVector = Icons.Outlined.Explore,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}
