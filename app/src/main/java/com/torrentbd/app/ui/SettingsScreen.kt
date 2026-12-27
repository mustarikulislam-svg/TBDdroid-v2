package com.torrentbd.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.torrentbd.app.AppLanguage
import com.torrentbd.app.BuildConfig
import com.torrentbd.app.InstallStage
import com.torrentbd.app.LocaleHelper
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.OfflineCache
import com.torrentbd.app.R
import com.torrentbd.app.Tbd
import com.torrentbd.app.ThemeMode
import com.torrentbd.app.UiState
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pixel-accurate Kotlin/Compose port of SettingsView.tsx matching Screenshot_20261224-130741:
 *  - Clean large left-aligned Settings display title + subtitle
 *  - Grouped rounded-[28dp] surface cards
 *  - 2x2 Expressive Palette swatch cards (Cobalt, Botanical, Berry, Ochre)
 *  - Inline pill segmented Light / Dark / System selector
 *  - Thick pill switches with checkmark thumb
 *  - Real GitHub Releases Updates & Releases section
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(state: UiState, vm: MainViewModel) {
    val context = LocalContext.current
    val uri = LocalUriHandler.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val tabLabels = listOf(
        "Discover",
        "Explore",
        "Community",
        "Vault",
        "Settings",
    )

    fun pickLanguage(language: AppLanguage) {
        if (state.language == language) return
        vm.setLanguage(language)
        LocaleHelper.findActivity(context)?.recreate()
    }

    var scaleSlider by remember(state.fontScale) { mutableFloatStateOf(state.fontScale) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .verticalScroll(rememberScrollToTopScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Large display heading matching preview
        Column(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(R.string.nav_settings),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = scheme.onBackground,
            )
            Text(
                text = "Personalize dynamic color palettes, motion, language, and feedback",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
        }

        // ------------------------------------------------------------ Appearance
        SettingsGroupCard(title = stringResource(R.string.settings_appearance)) {
            Text(
                text = "Expressive Palette",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                for (row in ExpressivePalette.entries.chunked(2)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        for (palette in row) {
                            PaletteSwatchCard(
                                palette = palette,
                                selected = !state.dynamicColor && state.palette == palette,
                                onClick = {
                                    view.detentHaptic()
                                    vm.setPalette(palette)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.settings_theme),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Switch between Light, Dark, or match your system preference.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            ExpressiveConnectedGroup(
                options = listOf(
                    ConnectedOption(ThemeMode.LIGHT, "Light", Icons.Outlined.LightMode),
                    ConnectedOption(ThemeMode.DARK, "Dark", Icons.Outlined.DarkMode),
                    ConnectedOption(ThemeMode.SYSTEM, "System", Icons.Outlined.BrightnessAuto),
                ),
                selected = state.themeMode,
                onSelect = { vm.setThemeMode(it) },
                modifier = Modifier.fillMaxWidth(),
            )

            SettingsRowDivider()
            SettingsToggleRow(
                title = "AMOLED Pure Black",
                description = "Use pure black surfaces when Dark theme is active.",
                checked = state.amoledDark,
                onCheckedChange = vm::setAmoledDark,
            )
            SettingsRowDivider()
            SettingsToggleRow(
                title = stringResource(R.string.settings_dynamic_color),
                description = stringResource(R.string.settings_dynamic_color_desc),
                checked = state.dynamicColor,
                onCheckedChange = vm::setDynamicColor,
            )
            SettingsRowDivider()
            Text(
                text = stringResource(R.string.settings_language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "App interface labels in English or বাংলা.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            ExpressiveConnectedGroup(
                options = listOf(
                    ConnectedOption(AppLanguage.ENGLISH, "English"),
                    ConnectedOption(AppLanguage.BENGALI, "বাংলা"),
                    ConnectedOption(AppLanguage.SYSTEM, "System"),
                ),
                selected = state.language,
                onSelect = { pickLanguage(it) },
                modifier = Modifier.fillMaxWidth(),
            )

            SettingsRowDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_text_size),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${(scaleSlider * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary,
                )
            }
            Slider(
                value = scaleSlider,
                onValueChange = { scaleSlider = it },
                onValueChangeFinished = { vm.setFontScale(scaleSlider) },
                valueRange = 0.85f..1.25f,
                steps = 7,
            )
        }

        // ------------------------------------------------------------ Behaviour
        SettingsGroupCard(title = stringResource(R.string.settings_behaviour)) {
            SettingsToggleRow(
                title = stringResource(R.string.settings_data_saver),
                description = stringResource(R.string.settings_data_saver_desc),
                checked = state.dataSaver,
                onCheckedChange = vm::setDataSaver,
            )
            SettingsRowDivider()
            SettingsToggleRow(
                title = stringResource(R.string.settings_background_checks),
                description = stringResource(R.string.settings_background_desc),
                checked = state.backgroundChecks,
                onCheckedChange = vm::setBackgroundChecks,
            )
            SettingsRowDivider()
            Text(
                text = stringResource(R.string.settings_start_tab),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                tabLabels.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = state.startTab == idx,
                        onClick = {
                            view.toggleHaptic()
                            vm.setStartTab(idx)
                        },
                        label = { Text(label) },
                    )
                }
            }
            SettingsRowDivider()
            Text(
                text = stringResource(R.string.settings_default_search),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Tbd.SearchScope.entries.forEach { scope ->
                    FilterChip(
                        selected = state.searchScope == scope,
                        onClick = {
                            view.toggleHaptic()
                            vm.setDefaultSearchScope(scope)
                        },
                        label = { Text(scope.label) },
                    )
                }
            }
        }

        // ------------------------------------------------------------ Updates & Releases
        SettingsGroupCard(title = "Updates & Releases") {
            val install = state.updateInstall
            val available = state.updateInfo
            val pct = (install.progress.coerceIn(0f, 1f) * 100f).toInt()
            val subtitle = when {
                install.stage == InstallStage.DOWNLOADING -> "Downloading update… $pct%"
                install.stage == InstallStage.NEEDS_PERMISSION -> "Allow installs from this source to finish"
                install.stage == InstallStage.READY -> "Downloaded · Tap Install to finish"
                install.stage == InstallStage.ERROR -> install.error ?: "Update failed"
                state.updateChecking -> "Checking GitHub releases…"
                available != null -> "${available.tag.ifBlank { "v${available.version}" }} available"
                else -> "Build ${BuildConfig.VERSION_CODE} · Signed GitHub releases"
            }
            val buttonLabel = when {
                install.stage == InstallStage.DOWNLOADING -> "$pct%"
                install.stage == InstallStage.NEEDS_PERMISSION -> "Allow"
                install.stage == InstallStage.READY -> "Install"
                install.stage == InstallStage.ERROR -> "Retry"
                state.updateChecking -> "Checking…"
                available != null && available.apkUrl.isNotBlank() -> "Update"
                else -> "Check"
            }
            val buttonEnabled = !state.updateChecking && install.stage != InstallStage.DOWNLOADING
            val uriHandler = LocalUriHandler.current

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "TBD Flow v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleSmall.tnum(),
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.tnum(),
                        color = if (install.stage == InstallStage.ERROR) scheme.error else scheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = {
                        view.confirmHaptic()
                        when {
                            install.stage == InstallStage.NEEDS_PERMISSION -> vm.openInstallPermissionSettings()
                            install.stage == InstallStage.READY -> vm.installDownloadedApk()
                            install.stage == InstallStage.ERROR -> vm.retryUpdateInstall()
                            available != null && available.apkUrl.isNotBlank() -> vm.startUpdateInstall()
                            available != null && available.url.isNotBlank() -> runCatching { uriHandler.openUri(available.url) }
                            else -> vm.checkForUpdates()
                        }
                    },
                    enabled = buttonEnabled,
                    shape = TbdPillShape,
                ) {
                    when {
                        state.updateChecking || install.stage == InstallStage.DOWNLOADING -> {
                            ExpressiveLoader(size = 16.dp, color = scheme.onPrimary, contained = false)
                            Spacer(Modifier.width(6.dp))
                        }
                        available != null && available.apkUrl.isNotBlank() && install.stage == InstallStage.IDLE -> {
                            Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                        }
                        else -> {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                        }
                    }
                    Text(buttonLabel)
                }
            }
            AnimatedVisibility(
                visible = install.stage == InstallStage.DOWNLOADING,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                    ExpressiveLinearProgress(
                        progress = install.progress,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            val changelogLines = remember(available) {
                when {
                    available == null -> emptyList()
                    available.changelog.isNotEmpty() -> available.changelog
                    available.notes.isNotBlank() -> available.notes.lines()
                        .map { it.trim().removePrefix("•").removePrefix("-").removePrefix("*").trim() }
                        .filter { it.isNotEmpty() }
                        .take(8)
                    else -> emptyList()
                }
            }
            AnimatedVisibility(
                visible = changelogLines.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = scheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "What's new in ${available?.let { it.tag.ifBlank { "v${it.version}" } }.orEmpty()}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = scheme.primary,
                            )
                            if (!available?.publishedAt.isNullOrBlank()) {
                                Text(
                                    text = available?.publishedAt.orEmpty().take(10),
                                    style = MaterialTheme.typography.labelSmall.tnum(),
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                        changelogLines.forEach { line ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.primary,
                                )
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }

        // ------------------------------------------------------------ Privacy & Security
        SettingsGroupCard(title = stringResource(R.string.settings_privacy)) {
            SettingsToggleRow(
                title = stringResource(R.string.settings_app_lock),
                description = stringResource(R.string.settings_app_lock_desc),
                checked = state.appLockEnabled,
                onCheckedChange = vm::setAppLockEnabled,
            )
            SettingsRowDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_clear_cache),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Cached size: ${OfflineCache.formatSize(state.cacheSize)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = {
                        view.detentHaptic()
                        vm.clearCache()
                    },
                    shape = TbdPillShape,
                ) {
                    Icon(Icons.Outlined.DeleteOutline, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Clear")
                }
            }
            SettingsRowDivider()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.settings_session),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.settings_session_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = {
                        view.longPressHaptic()
                        vm.signOut()
                    },
                    shape = TbdPillShape,
                ) {
                    Text(stringResource(R.string.settings_sign_out))
                }
            }
        }

        // ------------------------------------------------------------ About
        SettingsGroupCard(title = stringResource(R.string.settings_about)) {
            Text(
                text = "TBD Flow ${BuildConfig.VERSION_NAME} connects directly to ${Tbd.BASE} using your on-device session cookies. Downloads are limited to .torrent files.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            TextButton(
                onClick = {
                    view.tickHaptic()
                    runCatching { uri.openUri("https://github.com/mustarikulislam-svg/TBDdroid-v2") }
                },
            ) {
                Icon(Icons.Outlined.OpenInNew, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Source & Releases on GitHub")
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(30.dp),
        color = scheme.surfaceContainerLowest,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.25f), RoundedCornerShape(30.dp)),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
            )
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f),
        modifier = Modifier.padding(vertical = 14.dp),
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }
        ExpressivePillSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun PaletteSwatchCard(
    palette: ExpressivePalette,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val label = when (palette) {
        ExpressivePalette.COBALT -> stringResource(R.string.palette_cobalt)
        ExpressivePalette.BOTANICAL -> stringResource(R.string.palette_botanical)
        ExpressivePalette.BERRY -> stringResource(R.string.palette_berry)
        ExpressivePalette.OCHRE -> stringResource(R.string.palette_ochre)
    }
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (selected) scheme.surfaceContainer else scheme.surfaceContainerLow)
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) palette.primarySwatch else scheme.surfaceContainerLow,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(modifier = Modifier.size(60.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                val lobes = 7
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
                drawPath(path, palette.containerSwatch)
                drawCircle(
                    color = palette.primarySwatch,
                    radius = r * 0.25f,
                    center = Offset(center.x - r * 0.28f, center.y),
                )
                drawCircle(
                    color = palette.secondarySwatch,
                    radius = r * 0.25f,
                    center = Offset(center.x + r * 0.28f, center.y),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface,
        )
    }
}
