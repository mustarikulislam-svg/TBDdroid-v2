package com.torrentbd.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.torrentbd.app.InstallStage
import com.torrentbd.app.UpdateInfo
import com.torrentbd.app.UpdateInstallState
import com.torrentbd.app.UpdateInstaller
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
        Canvas(Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val lobes = 9
            val count = lobes * 2
            val outer = r * 1.0f
            val inner = r * 0.84f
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
            val start = Offset((pts[count - 1].x + pts[0].x) / 2f, (pts[count - 1].y + pts[0].y) / 2f)
            path.moveTo(start.x, start.y)
            for (i in 0 until count) {
                val c = pts[i]
                val n = pts[(i + 1) % count]
                path.quadraticBezierTo(c.x, c.y, (c.x + n.x) / 2f, (c.y + n.y) / 2f)
            }
            path.close()
            drawPath(path, containerColor)
        }
        Icon(
            imageVector = Icons.Outlined.Explore,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

/** Update Available dialog — immediately dismissed when Install update is clicked. */
@Composable
fun UpdateNotice(
    release: UpdateInfo,
    onInstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    val uri = LocalUriHandler.current
    val view = LocalView.current
    val hasApk = release.apkUrl.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp),
                )
            }
        },
        title = {
            Text(
                text = "TBD Flow ${release.tag.ifBlank { "v${release.version}" }}",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (hasApk) "Signed Android APK" else "GitHub Release",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (release.apkSize > 0L) {
                        Text(
                            text = "• ${UpdateInstaller.formatBytes(release.apkSize)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (release.notes.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = release.notes.take(1500),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp),
                            maxLines = 12,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Text(
                    text = "Your sign-in session, settings, and saved .torrent files stay intact.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                shape = TbdPillShape,
                onClick = {
                    view.confirmHaptic()
                    if (hasApk) {
                        onInstall()
                    } else {
                        if (release.url.isNotBlank()) runCatching { uri.openUri(release.url) }
                        onDismiss()
                    }
                },
            ) {
                Icon(
                    imageVector = Icons.Outlined.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(if (hasApk) "Install update" else "Open release")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Later")
            }
        },
    )
}

/**
 * Simple inline Material 3 Expressive update progress card used inside Settings
 * and as a compact non-intrusive bottom card while downloading outside Settings.
 */
@Composable
fun InlineUpdateProgressCard(
    state: UpdateInstallState,
    onRetry: () -> Unit,
    onGrantPermission: () -> Unit,
    onInstallApk: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val release = state.release ?: return
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val reduced = rememberReducedMotion()
    val animatedProgress by animateFloatAsState(
        targetValue = state.progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "inlineApkProgress",
    )
    val spin = rememberInfiniteTransition(label = "inlineUpdateStripe")
    val stripeShift by spin.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "stripeShift",
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainerHigh,
        tonalElevation = 3.dp,
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(24.dp)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when (state.stage) {
                                InstallStage.ERROR -> scheme.errorContainer
                                InstallStage.NEEDS_PERMISSION -> scheme.tertiaryContainer
                                else -> scheme.primaryContainer
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    when (state.stage) {
                        InstallStage.ERROR -> Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = scheme.onErrorContainer,
                            modifier = Modifier.size(20.dp),
                        )
                        InstallStage.NEEDS_PERMISSION -> Icon(
                            imageVector = Icons.Outlined.Security,
                            contentDescription = null,
                            tint = scheme.onTertiaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                        InstallStage.READY -> Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            tint = scheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                        else -> ExpressiveLoader(
                            size = 20.dp,
                            color = scheme.onPrimaryContainer,
                            contained = false,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (state.stage) {
                            InstallStage.DOWNLOADING -> "Downloading ${release.tag.ifBlank { "v${release.version}" }}"
                            InstallStage.VERIFYING -> "Verifying update…"
                            InstallStage.PREPARING -> "Preparing installer…"
                            InstallStage.READY -> "Update ready to install"
                            InstallStage.NEEDS_PERMISSION -> "Allow app installs"
                            InstallStage.ERROR -> "Update failed"
                            InstallStage.IDLE -> ""
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = when (state.stage) {
                            InstallStage.DOWNLOADING -> {
                                if (state.totalBytes > 0L) {
                                    "${UpdateInstaller.formatBytes(state.bytesRead)} / ${UpdateInstaller.formatBytes(state.totalBytes)}"
                                } else {
                                    "${UpdateInstaller.formatBytes(state.bytesRead)} downloaded"
                                }
                            }
                            InstallStage.VERIFYING -> "Checking APK integrity…"
                            InstallStage.PREPARING -> "Opening Android package installer…"
                            InstallStage.READY -> release.apkName.ifBlank { "TBD-Flow-${release.version}.apk" }
                            InstallStage.NEEDS_PERMISSION -> "Grant permission to install updates"
                            InstallStage.ERROR -> state.error ?: "Download could not complete."
                            InstallStage.IDLE -> ""
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (state.stage != InstallStage.DOWNLOADING && state.stage != InstallStage.VERIFYING) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Dismiss",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                } else {
                    Text(
                        text = "${(animatedProgress * 100f).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = scheme.primary,
                    )
                }
            }

            if (state.stage == InstallStage.DOWNLOADING || state.stage == InstallStage.VERIFYING || state.stage == InstallStage.PREPARING) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(TbdPillShape)
                        .background(scheme.surfaceContainerLowest),
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val fillW = size.width * animatedProgress
                        if (fillW > 2f) {
                            drawLine(
                                color = scheme.primary,
                                start = Offset(0f, size.height / 2f),
                                end = Offset(fillW, size.height / 2f),
                                strokeWidth = size.height,
                                cap = StrokeCap.Round,
                            )
                            if (state.stage == InstallStage.DOWNLOADING && !reduced) {
                                val stripeStep = 22.dp.toPx()
                                val offset = stripeShift * stripeStep
                                var x = -stripeStep + offset
                                while (x < fillW) {
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.25f),
                                        start = Offset(x, size.height),
                                        end = Offset(x + stripeStep * 0.45f, 0f),
                                        strokeWidth = 4.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                    x += stripeStep
                                }
                            }
                        }
                    }
                }
            }

            when (state.stage) {
                InstallStage.READY -> {
                    Button(
                        onClick = {
                            view.confirmHaptic()
                            onInstallApk()
                        },
                        shape = TbdPillShape,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Outlined.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Install APK", fontWeight = FontWeight.Bold)
                    }
                }
                InstallStage.NEEDS_PERMISSION -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                view.confirmHaptic()
                                onGrantPermission()
                            },
                            shape = TbdPillShape,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Allow installs", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onInstallApk,
                            shape = TbdPillShape,
                        ) {
                            Text("Install")
                        }
                    }
                }
                InstallStage.ERROR -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                view.confirmHaptic()
                                onRetry()
                            },
                            shape = TbdPillShape,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Retry")
                        }
                        OutlinedButton(
                            onClick = onClose,
                            shape = TbdPillShape,
                        ) {
                            Text("Close")
                        }
                    }
                }
                else -> Unit
            }
        }
    }
}
