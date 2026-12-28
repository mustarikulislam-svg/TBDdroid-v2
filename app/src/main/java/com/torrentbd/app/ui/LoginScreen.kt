package com.torrentbd.app.ui

import android.os.Build
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.Tbd
import com.torrentbd.app.UiState
import kotlinx.coroutines.delay

/**
 * Real TorrentBD sign-in inside a WebView so reCAPTCHA v3, Cloudflare Turnstile,
 * and email verification work natively on-device. Seamless edge-to-edge chrome.
 */
@Composable
fun LoginScreen(state: UiState, vm: MainViewModel) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme

    val isDarkSurface = scheme.background.luminance() < 0.5f
    val webBgArgb = scheme.surfaceContainerLowest.toArgb()

    val webView = remember {
        WebView(context).apply {
            setBackgroundColor(webBgArgb)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.userAgentString = WebSettings.getDefaultUserAgent(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                runCatching { settings.isAlgorithmicDarkeningAllowed = isDarkSurface }
            }
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            webViewClient = WebViewClient()
            loadUrl(Tbd.LOGIN_PAGE)
        }
    }

    LaunchedEffect(webBgArgb, isDarkSurface) {
        webView.setBackgroundColor(webBgArgb)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { webView.settings.isAlgorithmicDarkeningAllowed = isDarkSurface }
        }
    }

    DisposableEffect(Unit) {
        onDispose { runCatching { webView.stopLoading() } }
    }

    val baseline = remember { Tbd.sessionCookie() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            if (state.signedIn || state.verifying) continue
            val now = Tbd.sessionCookie()
            if (now.isNotEmpty() && now != baseline) {
                vm.verifyLogin(manual = false)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .imePadding(),
    ) {
        // Seamless M3 Expressive header flowing under the transparent status bar
        Surface(
            color = scheme.surfaceContainerLow,
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TbdFlowMark(size = 36.dp)
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Sign in to TorrentBD",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface,
                        )
                        Text(
                            text = "Complete the check & login below to connect your live account",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = {
                            view.tickHaptic()
                            webView.reload()
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(scheme.surfaceContainerHigh),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Reload login page",
                            tint = scheme.onSurface,
                        )
                    }
                }

                (state.error ?: state.authMessage)?.let { message ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (state.error != null) scheme.errorContainer else scheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (state.error != null) scheme.onErrorContainer else scheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        // Rounded WebView container for the real torrentbd.net login page
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, scheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { webView },
            )
        }

        // Floating pill status bar over transparent navigation bar
        Surface(
            color = scheme.surfaceContainer,
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 2.dp,
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.verifying) {
                    ExpressiveLoader(size = 24.dp, contained = false)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Verifying sign-in…",
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.onSurface,
                    )
                } else {
                    Text(
                        "Waiting for site login",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        view.confirmHaptic()
                        vm.verifyLogin(manual = true)
                    },
                    enabled = !state.verifying,
                    shape = TbdPillShape,
                    modifier = Modifier.height(42.dp),
                ) {
                    Text("Continue")
                }
            }
        }
    }
}
