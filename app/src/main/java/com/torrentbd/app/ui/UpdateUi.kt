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
 * Full-screen Material 3 Expressive Installer Card shown immediately after the
 * Update Available dialog closes. Downloads the real signed APK from GitHub
 * Releases, verifies it, and opens Android's installer.
 */
@Composable
fun FullScreenUpdateInstaller(
    state: UpdateInstallState,
    onRetry: () -> Unit,
    onGrantPermission: () -> Unit,
    onInstallApk: () -> Unit,
    onClose: () -> Unit,
) {
    val release = state.release ?: return
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val reduced = rememberReducedMotion()
    val animatedProgress by animateFloatAsState(
        targetValue = state.progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "apkProgress",
    )
    val spin = rememberInfiniteTransition(label = "installerAmbient")
    val ambientAngle by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Restart),
        label = "ambientAngle",
    )
    val stripeShift by spin.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "stripeShift",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background),
    ) {
        // Soft ambient organic geometry behind the installer card.
        Canvas(Modifier.fillMaxSize()) {
            val angle = if (reduced) 0f else ambientAngle
            rotate(degrees = angle, pivot = Offset(size.width * 0.9f, size.height * 0.14f)) {
                drawCircle(
                    color = scheme.primaryContainer.copy(alpha = 0.48f),
                    radius = size.minDimension * 0.46f,
                    center = Offset(size.width * 0.9f, size.height * 0.14f),
                )
            }
            rotate(degrees = -angle * 0.6f, pivot = Offset(size.width * 0.1f, size.height * 0.88f)) {
                drawCircle(
                    color = scheme.tertiaryContainer.copy(alpha = 0.42f),
                    radius = size.minDimension * 0.4f,
                    center = Offset(size.width * 0.1f, size.height * 0.88f),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TbdFlowMark(size = 34.dp)
                    Text(
                        text = "TBD Flow Updater",
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onBackground,
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(scheme.surfaceContainerHigh),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = scheme.onSurface,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Surface(
                shape = RoundedCornerShape(36.dp),
                color = scheme.surfaceContainerLow,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, scheme.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(36.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    AnimatedContent(
                        targetState = state.stage,
                        transitionSpec = {
                            (fadeIn(tween(240)) + scaleIn(initialScale = 0.8f)) togetherWith fadeOut(tween(140))
                        },
                        label = "installerHero",
                    ) { stage ->
                        when (stage) {
                            InstallStage.READY -> {
                                TbdFlowMark(
                                    size = 86.dp,
                                    containerColor = scheme.primary,
                                    contentColor = scheme.onPrimary,
                                )
                            }
                            InstallStage.ERROR -> {
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clip(RoundedCornerShape(28.dp))
                                        .background(scheme.errorContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ErrorOutline,
                                        contentDescription = null,
                                        tint = scheme.onErrorContainer,
                                        modifier = Modifier.size(42.dp),
                                    )
                                }
                            }
                            InstallStage.NEEDS_PERMISSION -> {
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clip(RoundedCornerShape(28.dp))
                                        .background(scheme.tertiaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Security,
                                        contentDescription = null,
                                        tint = scheme.onTertiaryContainer,
                                        modifier = Modifier.size(40.dp),
                                    )
                                }
                            }
                            else -> {
                                ExpressiveLoader(size = 84.dp)
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = when (state.stage) {
                                InstallStage.DOWNLOADING -> "Downloading ${release.tag.ifBlank { "v${release.version}" }}"
                                InstallStage.VERIFYING -> "Verifying package…"
                                InstallStage.PREPARING -> "Preparing installer…"
                                InstallStage.READY -> "Ready to install"
                                InstallStage.NEEDS_PERMISSION -> "Allow installs"
                                InstallStage.ERROR -> "Update failed"
                                InstallStage.IDLE -> ""
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = when (state.stage) {
                                InstallStage.DOWNLOADING -> {
                                    if (state.totalBytes > 0L) {
                                        "${UpdateInstaller.formatBytes(state.bytesRead)} of ${UpdateInstaller.formatBytes(state.totalBytes)}"
                                    } else {
                                        "${UpdateInstaller.formatBytes(state.bytesRead)} downloaded"
                                    }
                                }
                                InstallStage.VERIFYING -> "Checking APK integrity before opening Android installer."
                                InstallStage.PREPARING -> "Handing the signed package to Android."
                                InstallStage.READY -> "Tap Install APK if Android didn't open the installer automatically."
                                InstallStage.NEEDS_PERMISSION -> "Grant TBD Flow permission to install updates from GitHub Releases."
                                InstallStage.ERROR -> state.error ?: "Could not complete the download."
                                InstallStage.IDLE -> ""
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }

                    // Thick M3 Expressive striped progress bar
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                                .clip(TbdPillShape)
                                .background(scheme.surfaceContainerHighest),
                        ) {
                            Canvas(Modifier.fillMaxSize()) {
                                val fillW = size.width * animatedProgress
                                if (fillW > 2f) {
                                    drawLine(
                                        color = if (state.stage == InstallStage.ERROR) scheme.error else scheme.primary,
                                        start = Offset(0f, size.height / 2f),
                                        end = Offset(fillW, size.height / 2f),
                                        strokeWidth = size.height,
                                        cap = StrokeCap.Round,
                                    )
                                    if (state.stage == InstallStage.DOWNLOADING && !reduced) {
                                        val stripeStep = 28.dp.toPx()
                                        val offset = stripeShift * stripeStep
                                        var x = -stripeStep + offset
                                        while (x < fillW) {
                                            drawLine(
                                                color = Color.White.copy(alpha = 0.22f),
                                                start = Offset(x, size.height),
                                                end = Offset(x + stripeStep * 0.45f, 0f),
                                                strokeWidth = 6.dp.toPx(),
                                                cap = StrokeCap.Round,
                                            )
                                            x += stripeStep
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = release.apkName.ifBlank { "TBD-Flow-${release.version}.apk" },
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${(animatedProgress * 100f).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = scheme.primary,
                            )
                        }
                    }

                    // 4-step verification progress row
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(scheme.surfaceContainerLowest)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        InstallerStepRow(
                            label = "Download signed APK",
                            done = state.stage != InstallStage.DOWNLOADING && state.stage != InstallStage.ERROR,
                            active = state.stage == InstallStage.DOWNLOADING,
                        )
                        InstallerStepRow(
                            label = "Verify package signature & structure",
                            done = state.stage == InstallStage.PREPARING || state.stage == InstallStage.READY || state.stage == InstallStage.NEEDS_PERMISSION,
                            active = state.stage == InstallStage.VERIFYING,
                        )
                        InstallerStepRow(
                            label = "Prepare Android installer",
                            done = state.stage == InstallStage.READY,
                            active = state.stage == InstallStage.PREPARING || state.stage == InstallStage.NEEDS_PERMISSION,
                        )
                    }

                    // Action buttons per stage
                    when (state.stage) {
                        InstallStage.READY -> {
                            Button(
                                onClick = {
                                    view.confirmHaptic()
                                    onInstallApk()
                                },
                                shape = TbdPillShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                            ) {
                                Icon(Icons.Outlined.InstallMobile, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Install APK", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                        InstallStage.NEEDS_PERMISSION -> {
                            Button(
                                onClick = {
                                    view.confirmHaptic()
                                    onGrantPermission()
                                },
                                shape = TbdPillShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                            ) {
                                Icon(Icons.Outlined.Security, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Open Install Permission", style = MaterialTheme.typography.titleSmall)
                            }
                            OutlinedButton(
                                onClick = onInstallApk,
                                shape = TbdPillShape,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("I allowed it — install now")
                            }
                        }
                        InstallStage.ERROR -> {
                            Button(
                                onClick = {
                                    view.confirmHaptic()
                                    onRetry()
                                },
                                shape = TbdPillShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                            ) {
                                Text("Retry download")
                            }
                        }
                        else -> {
                            OutlinedButton(
                                onClick = onClose,
                                shape = TbdPillShape,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = scheme.onSurfaceVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Hide to background")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            Text(
                text = "Signed releases from mustarikulislam-svg/TBDdroid-v2",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InstallerStepRow(label: String, done: Boolean, active: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(
                    when {
                        done -> scheme.primary
                        active -> scheme.primaryContainer
                        else -> scheme.surfaceContainerHigh
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            when {
                done -> Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(14.dp),
                )
                active -> ExpressiveLoader(size = 14.dp, contained = false)
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (active || done) FontWeight.SemiBold else FontWeight.Normal,
            color = if (done || active) scheme.onSurface else scheme.onSurfaceVariant,
        )
    }
}
