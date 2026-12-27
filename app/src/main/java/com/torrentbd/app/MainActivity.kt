package com.torrentbd.app

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.webkit.CookieManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.torrentbd.app.ui.BonusBreakdownScreen
import com.torrentbd.app.ui.BonusHistoryScreen
import com.torrentbd.app.ui.BookmarksScreen
import com.torrentbd.app.ui.BrowseScreen
import com.torrentbd.app.ui.DownloadHistoryScreen
import com.torrentbd.app.ui.ForumBoardScreen
import com.torrentbd.app.ui.ForumTopicScreen
import com.torrentbd.app.ui.FeaturedScreen
import com.torrentbd.app.ui.FilmographyScreen
import com.torrentbd.app.ui.LoadingScreen
import com.torrentbd.app.ui.LocalDataSaver
import com.torrentbd.app.ui.LocalDismissTorrent
import com.torrentbd.app.ui.LoginScreen
import com.torrentbd.app.ui.MailboxScreen
import com.torrentbd.app.ui.MediaDetailScreen
import com.torrentbd.app.ui.MyDownloadsScreen
import com.torrentbd.app.ui.NotificationsScreen
import com.torrentbd.app.ui.NoticeBanner
import com.torrentbd.app.ui.ExpressivePullToRefresh
import com.torrentbd.app.ui.ScrollToTopHost
import com.torrentbd.app.ui.ProfileScreen
import com.torrentbd.app.ui.ReferenceArticleScreen
import com.torrentbd.app.ui.ReferenceScreen
import com.torrentbd.app.ui.RequestDetailScreen
import com.torrentbd.app.ui.RequestsScreen
import com.torrentbd.app.ui.ReseedScreen
import com.torrentbd.app.ui.SettingsScreen
import com.torrentbd.app.ui.TbdHeroShape
import com.torrentbd.app.ui.TbdMotion
import com.torrentbd.app.ui.TbdPillShape
import com.torrentbd.app.ui.TbdTheme
import com.torrentbd.app.ui.TeamsScreen
import com.torrentbd.app.ui.TorrentDetailScreen
import com.torrentbd.app.ui.TbdFlowMark
import com.torrentbd.app.ui.CommunityScreen
import com.torrentbd.app.ui.DiscoverScreen
import com.torrentbd.app.ui.VaultScreen
import com.torrentbd.app.ui.UserClassesScreen
import com.torrentbd.app.ui.WatchlistsScreen
import com.torrentbd.app.ui.confirmHaptic
import com.torrentbd.app.ui.detentHaptic
import com.torrentbd.app.ui.rememberReducedMotion
import com.torrentbd.app.ui.tickHaptic
import com.torrentbd.app.ui.toggleHaptic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : FragmentActivity() {
    private var incomingIntent by mutableStateOf<Intent?>(null)
    private var appVm: MainViewModel? = null

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        incomingIntent = if (savedInstanceState == null) intent else null
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )
        CookieManager.getInstance().setAcceptCookie(true)
        setContent {
            val vm: MainViewModel = viewModel()
            appVm = vm
            val systemDark = isSystemInDarkTheme()
            val dark = when (vm.state.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // Keep system bars 100% transparent & edge-to-edge with crisp icon contrast.
            SideEffect {
                val barStyle = if (dark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isStatusBarContrastEnforced = false
                    window.isNavigationBarContrastEnforced = false
                }
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(
                    baseDensity.density,
                    baseDensity.fontScale * vm.state.fontScale,
                ),
            ) {
                TbdTheme(
                    dark = dark,
                    dynamic = vm.state.dynamicColor,
                    amoled = vm.state.amoledDark,
                    palette = vm.state.palette,
                ) {
                    CompositionLocalProvider(LocalDataSaver provides vm.state.dataSaver) {
                        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                            AppRoot(vm, incomingIntent)
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        incomingIntent = intent
    }

    override fun onStart() {
        super.onStart()
        appVm?.onAppForegrounded()
    }

    override fun onStop() {
        super.onStop()
        appVm?.onAppBackgrounded()
    }
}

private data class Tab(
    val labelRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

private val TABS = listOf(
    Tab(R.string.nav_exclusives, Icons.Outlined.LocalFireDepartment),
    Tab(R.string.nav_search, Icons.Outlined.Search),
    Tab(R.string.nav_forums, Icons.Outlined.ChatBubbleOutline),
    Tab(R.string.nav_torrents, Icons.Outlined.Shield),
    Tab(R.string.nav_settings, Icons.Outlined.Settings),
)

/**
 * What is on screen right now, carrying the payload the outgoing screen needs while its
 * exit transition is still running. [routeKey] keeps refreshes of the same screen still.
 */
private sealed interface Route {
    data class Tab(val index: Int) : Route
    data object Profile : Route
    data class Member(val id: String) : Route
    data class Torrent(val detail: TorrentDetail?, val id: String) : Route
    data class Board(val board: ForumBoard?, val id: String) : Route
    data class Topic(val topic: ForumTopicPage?, val id: String) : Route
    data class Media(val detail: MediaDetail?, val id: String, val kind: Tbd.MediaKind) : Route
    data object Filmography : Route
    data object Watchlists : Route
    data object Featured : Route
    data class Over(val overlay: Overlay) : Route
}

private fun routeKey(route: Route): String = when (route) {
    is Route.Tab -> "tab:${route.index}"
    Route.Profile -> "profile"
    is Route.Member -> "member:${route.id}"
    is Route.Torrent -> "torrent:${route.id}"
    is Route.Board -> "board:${route.id}"
    is Route.Topic -> "topic:${route.id}"
    is Route.Media -> "media:${route.kind.name}:${route.id}"
    Route.Filmography -> "filmography"
    Route.Watchlists -> "watchlists"
    Route.Featured -> "featured"
    is Route.Over -> "overlay:${route.overlay}"
}

/**
 * The screen the pending back action reveals. The view model derives routes from the open
 * ids, so the destination underneath a detail screen is fully known while the predictive
 * back gesture is still running; that lets the real previous screen sit behind the one
 * sliding away, as in Material 3 Expressive predictive back.
 */
private fun peekRouteFor(route: Route, state: UiState): Route? = when (route) {
    is Route.Torrent -> when {
        state.forumTopicId.isNotBlank() -> Route.Topic(state.forumTopic, state.forumTopicId)
        state.forumId.isNotBlank() -> Route.Board(state.forumBoard, state.forumId)
        state.mediaDetailId.isNotBlank() ->
            Route.Media(state.mediaDetail, state.mediaDetailId, state.mediaDetailKind)
        state.overlay != null -> Route.Over(state.overlay)
        state.showProfile -> Route.Profile
        else -> Route.Tab(state.tab)
    }
    is Route.Topic -> when {
        state.forumId.isNotBlank() -> Route.Board(state.forumBoard, state.forumId)
        state.overlay != null -> Route.Over(state.overlay)
        state.showProfile -> Route.Profile
        else -> Route.Tab(state.tab)
    }
    is Route.Media -> when {
        state.watchlistsOpen -> Route.Watchlists
        state.filmographyOpen -> Route.Filmography
        state.overlay != null -> Route.Over(state.overlay)
        state.showProfile -> Route.Profile
        else -> Route.Tab(state.tab)
    }
    is Route.Over -> when (val overlay = route.overlay) {
        is Overlay.ReferenceArticle -> Route.Over(Overlay.Reference(overlay.kind))
        is Overlay.RequestDetail -> Route.Over(Overlay.Requests)
        else -> if (state.showProfile) Route.Profile else Route.Tab(state.tab)
    }
    Route.Filmography ->
        if (state.mediaDetailId.isNotBlank()) {
            Route.Media(state.mediaDetail, state.mediaDetailId, state.mediaDetailKind)
        } else if (state.showProfile) Route.Profile else Route.Tab(state.tab)
    is Route.Member -> when {
        state.torrentDetailId.isNotBlank() ->
            Route.Torrent(state.torrentDetail, state.torrentDetailId)
        state.forumTopicId.isNotBlank() -> Route.Topic(state.forumTopic, state.forumTopicId)
        state.forumId.isNotBlank() -> Route.Board(state.forumBoard, state.forumId)
        state.mediaDetailId.isNotBlank() && !state.filmographyActive ->
            Route.Media(state.mediaDetail, state.mediaDetailId, state.mediaDetailKind)
        state.filmographyOpen -> Route.Filmography
        state.watchlistsOpen -> Route.Watchlists
        state.featuredOpen -> Route.Featured
        state.overlay != null -> Route.Over(state.overlay)
        state.showProfile -> Route.Profile
        else -> Route.Tab(state.tab)
    }
    Route.Profile -> Route.Tab(state.tab)
    is Route.Board, Route.Watchlists, Route.Featured ->
        if (state.showProfile) Route.Profile else Route.Tab(state.tab)
    is Route.Tab -> null
}

/** What pulling down on a route should reload, and which loading flag owns the indicator. */
private data class RefreshSpec(
    val refreshing: Boolean,
    val onRefresh: () -> Unit,
)

/**
 * Pull-to-refresh is intentionally scoped to live feeds and dynamic lists only.
 * Detail sheets, chat threads, static guides/references, local downloads, and Settings
 * return null so pull-to-refresh never fights their scrolling or gestures.
 */
private fun refreshSpecFor(route: Route, state: UiState, vm: MainViewModel): RefreshSpec? = when (route) {
    is Route.Tab -> when (route.index) {
        0 -> RefreshSpec(state.exclusivesLoading || state.homeLoading) {
            vm.loadExclusives(force = true)
            vm.loadHomeTorrents(reset = true, keepContent = true)
        }
        1 -> RefreshSpec(state.busy) { vm.search(reset = true, keepContent = true) }
        2 -> if (!state.hideBottomBar) {
            RefreshSpec(state.forumsLoading || state.mailboxLoading) {
                vm.loadForums(force = true)
                vm.loadMailbox(force = true)
            }
        } else null
        3 -> when (state.vaultTab) {
            0 -> RefreshSpec(state.profileLoading || state.hnrLoading) {
                vm.loadProfile(force = true)
                vm.loadHnr()
            }
            1 -> RefreshSpec(state.activityLoading) { vm.loadActivityFull() }
            2 -> RefreshSpec(state.hnrLoading) { vm.loadHnr() }
            3 -> RefreshSpec(state.seedbonusLoading) { vm.loadSeedbonus() }
            4 -> RefreshSpec(state.bookmarksLoading || state.downloadHistoryLoading) {
                vm.loadBookmarks(force = true)
                vm.loadDownloadHistory(reset = true, keepContent = true)
            }
            else -> null // Guide tab (5) is static reference documentation.
        }
        else -> null // Settings tab (4).
    }
    is Route.Filmography -> RefreshSpec(state.filmographyLoading) {
        vm.loadFilmography(reset = true, keepContent = true)
    }
    Route.Watchlists -> RefreshSpec(state.watchlistsLoading) {
        vm.openWatchlists(state.watchlistKind, keepContent = true)
    }
    Route.Featured -> RefreshSpec(state.featuredLoading) {
        vm.openFeatured(state.featuredPrevious, keepContent = true)
    }
    is Route.Over -> when (route.overlay) {
        Overlay.Bookmarks -> RefreshSpec(state.bookmarksLoading) { vm.loadBookmarks(force = true) }
        Overlay.DownloadHistory -> RefreshSpec(state.downloadHistoryLoading) {
            vm.loadDownloadHistory(reset = true, keepContent = true)
        }
        Overlay.Activity -> RefreshSpec(state.activityLoading) { vm.loadActivityFull() }
        Overlay.Notifications -> RefreshSpec(state.notificationsLoading) { vm.loadNotifications() }
        Overlay.Requests -> RefreshSpec(state.requestsLoading) {
            vm.loadRequests(reset = true, keepContent = true)
        }
        Overlay.Reseed -> RefreshSpec(state.reseedLoading) {
            vm.loadReseed(reset = true, keepContent = true)
        }
        Overlay.Seedbonus -> RefreshSpec(state.seedbonusLoading) { vm.loadSeedbonus() }
        Overlay.BonusHistory -> RefreshSpec(state.bonusHistoryLoading) {
            vm.loadBonusHistory(reset = true, keepContent = true)
        }
        Overlay.Hnr -> RefreshSpec(state.hnrLoading) { vm.loadHnr() }
        Overlay.Mailbox -> if (!state.hideBottomBar) {
            RefreshSpec(state.mailboxLoading) { vm.loadMailbox(force = true) }
        } else null
        Overlay.BonusBreakdown,
        is Overlay.Reference,
        is Overlay.ReferenceArticle,
        is Overlay.RequestDetail,
        Overlay.UserClasses,
        Overlay.Teams,
        Overlay.MyDownloads,
        -> null
    }
    Route.Profile,
    is Route.Member,
    is Route.Torrent,
    is Route.Topic,
    is Route.Board,
    is Route.Media,
    -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppRoot(vm: MainViewModel, incomingIntent: Intent?) {
    val state = vm.state
    val reduced = rememberReducedMotion()
    // Keeps each screen's rememberSaveable state (list position, pager page, ...) alive
    // while a detail route is on top, so pressing back lands exactly where the user left.
    val saveableStates = rememberSaveableStateHolder()

    LaunchedEffect(incomingIntent) {
        vm.handleShareIntent(incomingIntent)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> vm.onStoragePermissionResult(granted) }

    LaunchedEffect(state.storagePermissionRequest) {
        if (state.storagePermissionRequest) {
            vm.consumeStoragePermissionRequest()
            permissionLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> vm.onNotificationPermissionResult(granted) }

    LaunchedEffect(state.notificationPermissionRequest) {
        if (state.notificationPermissionRequest) {
            vm.consumeNotificationPermissionRequest()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            } else {
                vm.setBackgroundChecks(true)
            }
        }
    }

    when {
        state.checking -> LoadingScreen("Checking your session…")

        !state.signedIn || state.showAuth -> LoginScreen(state = state, vm = vm)

        state.appLocked -> LockScreen(state = state, vm = vm)

        else -> SignedInApp(
            state = state,
            vm = vm,
            reduced = reduced,
            saveableStates = saveableStates,
        )
    }
}

/** Gates the signed-in UI only; the login WebView is never covered by this screen. */
@Composable
private fun LockScreen(state: UiState, vm: MainViewModel) {
    val context = LocalContext.current
    val activity = (context as? FragmentActivity)
        ?: (LocaleHelper.findActivity(context) as? FragmentActivity)
    var prompting by remember { mutableStateOf(false) }

    fun unlock() {
        if (prompting) return
        if (activity == null) {
            vm.unlockApp()
            return
        }
        prompting = true
        AppLock.prompt(
            activity = activity,
            onSuccess = {
                prompting = false
                vm.unlockApp()
            },
            onError = { message ->
                prompting = false
                vm.setAppLockError(message)
            },
        )
    }

    LaunchedEffect(Unit) {
        if (state.appLockEnabled) unlock()
    }

    val view = LocalView.current
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = TbdHeroShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                tonalElevation = 2.dp,
                modifier = Modifier.size(108.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = stringResource(R.string.lock_icon_description),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(48.dp),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = stringResource(R.string.lock_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.lock_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.appLockError?.let { message ->
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Button(
                onClick = {
                    view.confirmHaptic()
                    unlock()
                },
                modifier = Modifier.heightIn(min = 52.dp),
            ) {
                Text(stringResource(R.string.lock_unlock))
            }
            Spacer(Modifier.height(6.dp))
            TextButton(
                onClick = {
                    view.tickHaptic()
                    vm.signOut()
                },
            ) {
                Text(stringResource(R.string.lock_sign_out))
            }
        }
    }
}

private fun currentRoute(state: UiState): Route {
    val overlay = state.overlay
    return when {
        // A member profile is a detail route pushed over the torrent/search it came from.
        state.viewingUserId.isNotBlank() -> Route.Member(state.viewingUserId)
        state.torrentDetailId.isNotBlank() ->
            Route.Torrent(state.torrentDetail, state.torrentDetailId)
        state.forumTopicId.isNotBlank() ->
            Route.Topic(state.forumTopic, state.forumTopicId)
        state.forumId.isNotBlank() ->
            Route.Board(state.forumBoard, state.forumId)
        state.mediaDetailId.isNotBlank() && !state.filmographyActive ->
            Route.Media(state.mediaDetail, state.mediaDetailId, state.mediaDetailKind)
        state.filmographyOpen -> Route.Filmography
        state.watchlistsOpen -> Route.Watchlists
        state.featuredOpen -> Route.Featured
        overlay != null -> Route.Over(overlay)
        state.showProfile -> Route.Profile
        else -> Route.Tab(state.tab)
    }
}

private fun goBackFor(route: Route, vm: MainViewModel): (() -> Unit)? = when (route) {
    Route.Profile, is Route.Member -> vm::closeProfile
    is Route.Torrent -> vm::closeTorrent
    is Route.Topic -> vm::closeForumTopic
    is Route.Board -> vm::closeForumBoard
    is Route.Media -> vm::closeMediaDetail
    Route.Filmography -> vm::closeFilmography
    Route.Watchlists -> vm::closeWatchlists
    Route.Featured -> vm::closeFeatured
    is Route.Over -> vm::closeOverlay
    is Route.Tab -> null
}

/**
 * Every open detail page above the tab, oldest first. Each one stays composed while a
 * deeper page is on top, so going back reveals the real previous page (with its real
 * scroll position and loaded content) instead of a fresh copy that starts at the top.
 */
private fun detailChain(route: Route, state: UiState): List<Route> {
    if (route is Route.Tab) return emptyList()
    val chain = mutableListOf<Route>()
    var current: Route = route
    while (current !is Route.Tab && chain.size < 8) {
        chain += current
        current = peekRouteFor(current, state) ?: break
    }
    chain.reverse()
    return chain
}

@Composable
private fun SignedInApp(
    state: UiState,
    vm: MainViewModel,
    reduced: Boolean,
    saveableStates: SaveableStateHolder,
) {
    val route = currentRoute(state)
    val chain = detailChain(route, state)
    val goBack = goBackFor(route, vm)

    val backProgress = remember { Animatable(0f) }
    var gestureKey by remember { mutableStateOf<String?>(null) }
    var dismissingSheet by remember { mutableStateOf(false) }
    val uiScope = rememberCoroutineScope()
    val stopSpring = spring<Float>(
        dampingRatio = 0.84f,
        stiffness = Spring.StiffnessMediumLow,
    )
    val routeKeyNow by rememberUpdatedState(routeKey(route))
    val goBackNow by rememberUpdatedState(goBack)

    fun dismissTorrentAnimated(targetKey: String, onDone: () -> Unit) {
        if (dismissingSheet) return
        if (reduced) {
            onDone()
            return
        }
        dismissingSheet = true
        gestureKey = targetKey
        uiScope.launch {
            try {
                val remaining = (1f - backProgress.value).coerceIn(0f, 1f)
                backProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = (remaining * 260f).toInt().coerceAtLeast(110),
                        easing = FastOutSlowInEasing,
                    ),
                )
                onDone()
            } finally {
                dismissingSheet = false
            }
        }
    }

    // Success notices behave like snackbars: they dismiss themselves after a few seconds.
    LaunchedEffect(state.info) {
        val message = state.info
        if (message != null) {
            delay(6000L)
            vm.dismissInfo(message)
        }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
    ) {
        val wide = maxWidth >= 600.dp
        val widePane = wide && state.tab in 1..3 && (
            route is Route.Torrent || route is Route.Topic ||
                route is Route.Board || route is Route.Media
            )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !widePane) {
            PredictiveBackHandler(enabled = goBack != null) { progress ->
                gestureKey = routeKeyNow
                try {
                    progress.collect { event ->
                        backProgress.snapTo(event.progress.coerceIn(0f, 1f))
                    }
                    // Committed: finish sliding the current card off to the right, then pop it.
                    // The page underneath was never disposed, so it is already exactly as the
                    // user left it; no transition or reload is replayed on the way back.
                    if (!reduced && backProgress.value < 1f) {
                        val remaining = 1f - backProgress.value
                        backProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = (remaining * 220f).toInt().coerceAtLeast(70),
                                easing = FastOutSlowInEasing,
                            ),
                        )
                    }
                    goBackNow?.invoke()
                } catch (cancelled: CancellationException) {
                    // Released early (or interrupted by a new gesture): the screen must still
                    // spring back, so finish the animation outside the cancelled context.
                    withContext(NonCancellable) {
                        backProgress.animateTo(0f, stopSpring)
                    }
                    gestureKey = null
                    throw cancelled
                }
            }
        } else {
            // Tablet two-pane (and pre-Android 13): animate sheet close on mobile, instant pop on tablet.
            BackHandler(enabled = goBack != null) {
                if (!widePane && route is Route.Torrent) {
                    dismissTorrentAnimated(routeKeyNow) { goBackNow?.invoke() }
                } else {
                    goBack?.invoke()
                }
            }
        }
        LaunchedEffect(routeKey(route)) {
            backProgress.snapTo(0f)
            gestureKey = null
            dismissingSheet = false
        }

        Box(Modifier.fillMaxSize()) {
            val hasTorrentSheet = !widePane && route is Route.Torrent
            val backdropBlurDp = if (hasTorrentSheet && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val dismissAmt = if (gestureKey == routeKeyNow) backProgress.value.coerceIn(0f, 1f) else 0f
                ((1f - dismissAmt) * 18f).toInt().dp
            } else {
                0.dp
            }
            val backdropBlurMod = if (backdropBlurDp > 0.dp) {
                Modifier.blur(backdropBlurDp)
            } else {
                Modifier
            }
            Row(Modifier.fillMaxSize()) {
                if (wide) {
                    ExpressiveNavRail(
                        selected = state.tab,
                        unreadCount = state.unreadCount,
                        hnrCount = state.hnr?.items?.size ?: 0,
                        onSelect = vm::selectTab,
                        modifier = Modifier.then(backdropBlurMod),
                    )
                }
                // The tab layer is always composed, so returning from a detail page reveals
                // the list at its stored position instead of a fresh copy at the top. On a
                // tablet, a list tab shares the screen with the open detail pane.
                Box(
                    modifier = Modifier
                        .weight(if (widePane) 0.42f else 1f)
                        .fillMaxSize()
                        .then(backdropBlurMod),
                ) {
                    TabLayer(
                        state = state,
                        vm = vm,
                        reduced = reduced,
                        saveableStates = saveableStates,
                        compact = widePane,
                        showNavBar = !wide,
                    )
                }
                if (widePane) {
                    Surface(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxSize()
                            .padding(start = 6.dp, top = 4.dp, bottom = 4.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 1.dp,
                        shadowElevation = 2.dp,
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            chain.forEachIndexed { index, layerRoute ->
                                val isTop = index == chain.lastIndex
                                key("pane-" + routeKey(layerRoute)) {
                                    DetailLayer(
                                        route = layerRoute,
                                        state = state,
                                        vm = vm,
                                        reduced = reduced,
                                        saveableStates = saveableStates,
                                        paneMode = true,
                                        blurredBehind = false,
                                        cardProgress = { 0f },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!widePane) {
                // Detail pages stack on top of the tab (and of each other), each in its own
                // SaveableStateProvider. The previous page is live underneath while the top
                // card is dragged away in a predictive-back gesture.
                chain.forEachIndexed { index, layerRoute ->
                    val isTop = index == chain.lastIndex
                    val layerKey = routeKey(layerRoute)
                    key(layerKey) {
                        DetailLayer(
                            route = layerRoute,
                            state = state,
                            vm = vm,
                            reduced = reduced,
                            saveableStates = saveableStates,
                            paneMode = false,
                            blurredBehind = !isTop && hasTorrentSheet,
                            backdropBlurDp = if (!isTop && hasTorrentSheet) backdropBlurDp else 0.dp,
                            onDismissSheet = {
                                val backAction = goBackFor(layerRoute, vm)
                                if (backAction != null) {
                                    dismissTorrentAnimated(layerKey, backAction)
                                }
                            },
                            onSheetDrag = { deltaFraction ->
                                if (!dismissingSheet && isTop) {
                                    gestureKey = layerKey
                                    val next = (backProgress.value + deltaFraction).coerceIn(0f, 1f)
                                    uiScope.launch(start = CoroutineStart.UNDISPATCHED) {
                                        backProgress.snapTo(next)
                                    }
                                }
                            },
                            onSheetDragEnd = { velocityPx ->
                                if (!dismissingSheet && isTop) {
                                    val backAction = goBackFor(layerRoute, vm)
                                    if ((backProgress.value > 0.22f || velocityPx > 900f) && backAction != null) {
                                        dismissTorrentAnimated(layerKey, backAction)
                                    } else {
                                        uiScope.launch {
                                            backProgress.animateTo(0f, stopSpring)
                                            gestureKey = null
                                        }
                                    }
                                }
                            },
                            // Read the progress in the draw layer so a back gesture never
                            // recomposes the screens on every frame.
                            cardProgress = {
                                if (isTop && gestureKey == layerKey) {
                                    backProgress.value.coerceIn(0f, 1f)
                                } else {
                                    0f
                                }
                            },
                        )
                    }
                }
            }

            // Floating over the layer body instead of taking layout space, so showing or
            // dismissing a notice never pushes the screen contents around.
            NoticeBanner(
                error = state.error,
                info = state.info,
                onDismiss = vm::dismissMessage,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 68.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabLayer(
    state: UiState,
    vm: MainViewModel,
    reduced: Boolean,
    saveableStates: SaveableStateHolder,
    compact: Boolean = false,
    showNavBar: Boolean = true,
) {
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val showBottomBar = showNavBar && !state.hideBottomBar && !imeVisible

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TbdTopBar(
                showBack = false,
                reduced = reduced,
                onBack = {},
                state = state,
                vm = vm,
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .padding(top = padding.calculateTopPadding())
                    .fillMaxSize()
                    .imePadding(),
            ) {
            AnimatedContent(
                targetState = state.tab,
                contentKey = { it },
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    if (reduced) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        val forward = targetState > initialState
                        val enter = slideInHorizontally(
                            animationSpec = TbdMotion.expressiveSpatial(
                                dampingRatio = 0.68f,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                            initialOffsetX = { width ->
                                if (forward) width / 7 else -width / 7
                            },
                        ) + fadeIn(tween(TbdMotion.DEFAULT_MS)) + scaleIn(
                            animationSpec = TbdMotion.expressiveSpatial(),
                            initialScale = 0.97f,
                        )
                        val exit = slideOutHorizontally(
                            animationSpec = tween(
                                durationMillis = TbdMotion.DEFAULT_MS,
                                easing = FastOutSlowInEasing,
                            ),
                            targetOffsetX = { width ->
                                if (forward) -width / 20 else width / 20
                            },
                        ) + fadeOut(tween(TbdMotion.FAST_MS)) + scaleOut(
                            animationSpec = tween(TbdMotion.FAST_MS),
                            targetScale = 0.98f,
                        )
                        enter togetherWith exit
                    }
                },
                label = "tabTransition",
            ) { tabIndex ->
                saveableStates.SaveableStateProvider("tab:$tabIndex") {
                    ScrollToTopHost(
                        modifier = Modifier.fillMaxSize(),
                        bottomOffset = if (showBottomBar) 104.dp else 24.dp,
                    ) {
                        RouteBody(route = Route.Tab(tabIndex), state = state, vm = vm)
                    }
                }
            }
            }
            AnimatedVisibility(
                visible = showBottomBar,
                enter = if (reduced) EnterTransition.None else fadeIn(tween(150)) + scaleIn(TbdMotion.standardSpatial(), initialScale = 0.92f),
                exit = if (reduced) ExitTransition.None else fadeOut(tween(100)) + scaleOut(tween(100), targetScale = 0.92f),
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.45f to MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                                1f to MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                            ),
                        ),
                ) {
                    ExpressiveBottomBar(
                        selected = state.tab,
                        compact = compact,
                        unreadCount = state.unreadCount,
                        hnrCount = state.hnr?.items?.size ?: 0,
                        onSelect = vm::selectTab,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailLayer(
    route: Route,
    state: UiState,
    vm: MainViewModel,
    reduced: Boolean,
    saveableStates: SaveableStateHolder,
    paneMode: Boolean,
    blurredBehind: Boolean = false,
    backdropBlurDp: Dp = 0.dp,
    onDismissSheet: () -> Unit = {},
    onSheetDrag: (Float) -> Unit = {},
    onSheetDragEnd: (Float) -> Unit = {},
    cardProgress: () -> Float,
) {
    val isTorrentSheet = route is Route.Torrent && !paneMode
    val layerBlurMod = if (blurredBehind && backdropBlurDp > 0.dp && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(backdropBlurDp)
    } else {
        Modifier
    }

    if (isTorrentSheet) {
        saveableStates.SaveableStateProvider(routeKey(route)) {
            val sheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            // Single source of truth for sheet entrance (1f -> 0f), never nested AnimatedVisibility.
            val sheetEnter = remember { Animatable(if (reduced) 0f else 1f) }
            LaunchedEffect(Unit) {
                if (!reduced) {
                    sheetEnter.animateTo(
                        targetValue = 0f,
                        animationSpec = TbdMotion.expressiveSpatial(
                            dampingRatio = 0.86f,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    )
                } else {
                    sheetEnter.snapTo(0f)
                }
            }
            var sheetHeightPx by remember { mutableFloatStateOf(1f) }
            val dragState = rememberDraggableState { delta ->
                if (sheetHeightPx > 1f) onSheetDrag(delta / sheetHeightPx)
            }

            Box(modifier = Modifier.fillMaxSize()) {
                // Dimmed scrim synced strictly with both sheet entrance and dismiss progress.
                val scrimInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val enterAmt = 1f - sheetEnter.value.coerceIn(0f, 1f)
                            val dismissAmt = cardProgress().coerceIn(0f, 1f)
                            alpha = (enterAmt * (1f - dismissAmt)).coerceIn(0f, 1f)
                        }
                        .background(Color.Black.copy(alpha = 0.54f))
                        .clickable(
                            interactionSource = scrimInteraction,
                            indication = null,
                            onClick = onDismissSheet,
                        ),
                )
                Surface(
                    shape = sheetShape,
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 2.dp,
                    shadowElevation = 16.dp,
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(top = 36.dp)
                        .onSizeChanged { if (it.height > 0) sheetHeightPx = it.height.toFloat() }
                        .graphicsLayer {
                            val enterOffset = sheetEnter.value
                            val dismiss = cardProgress().coerceIn(0f, 1f)
                            val totalOffset = (enterOffset + dismiss).coerceAtLeast(0f)
                            translationY = totalOffset * size.height
                            val enterScale = 1f - enterOffset.coerceIn(0f, 1f) * 0.05f
                            val scale = enterScale * (1f - dismiss * 0.03f)
                            scaleX = scale
                            scaleY = scale
                            shape = sheetShape
                            clip = true
                        }
                        .imePadding(),
                ) {
                    Box(Modifier.fillMaxSize().navigationBarsPadding()) {
                        CompositionLocalProvider(LocalDismissTorrent provides onDismissSheet) {
                            RouteBody(route = route, state = state, vm = vm)
                        }
                        // Dedicated drag-to-dismiss touch strip across the sheet handle bar so
                        // pulling down works smoothly without fighting the inner LazyColumn scroll.
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .align(Alignment.TopCenter)
                                .draggable(
                                    state = dragState,
                                    orientation = Orientation.Vertical,
                                    onDragStopped = { velocity -> onSheetDragEnd(velocity) },
                                ),
                        )
                    }
                }
            }
        }
        return
    }

    // One entrance per layer: only a page that was just pushed plays the Expressive
    // slide-in. A page that was already on the stack (now underneath) never replays it.
    val visible = remember { MutableTransitionState(false) }
    visible.targetState = true
    val enter = when {
        reduced -> EnterTransition.None
        paneMode -> fadeIn(tween(TbdMotion.DEFAULT_MS)) + scaleIn(
            animationSpec = TbdMotion.expressiveSpatial(),
            initialScale = 0.98f,
        )
        else -> slideInHorizontally(
            animationSpec = TbdMotion.expressiveSpatial(
                dampingRatio = 0.72f,
                stiffness = Spring.StiffnessMediumLow,
            ),
            initialOffsetX = { width -> width / 7 },
        ) + fadeIn(tween(TbdMotion.DEFAULT_MS)) + scaleIn(
            animationSpec = TbdMotion.expressiveSpatial(),
            initialScale = 0.97f,
        )
    }
    AnimatedVisibility(
        visibleState = visible,
        enter = enter,
        exit = ExitTransition.None,
        modifier = Modifier.fillMaxSize().then(layerBlurMod),
    ) {
        saveableStates.SaveableStateProvider(routeKey(route)) {
            Scaffold(
                containerColor = if (paneMode) {
                    MaterialTheme.colorScheme.surfaceContainerLow
                } else {
                    MaterialTheme.colorScheme.background
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val progress = cardProgress().coerceIn(0f, 1f)
                        val scale = 1f - progress * 0.08f
                        scaleX = scale
                        scaleY = scale
                        // Slide the whole card clear to the right as the finger moves, so
                        // the live previous page underneath is genuinely revealed.
                        translationX = progress * size.width
                        shape = RoundedCornerShape((progress * 32f).dp)
                        clip = true
                        shadowElevation = progress * 18.dp.toPx()
                    },
                topBar = {
                    TbdTopBar(
                        showBack = true,
                        reduced = reduced,
                        onBack = { goBackFor(route, vm)?.invoke() },
                        state = state,
                        vm = vm,
                    )
                },
            ) { padding ->
                Box(Modifier.padding(padding).fillMaxSize().imePadding()) {
                    ScrollToTopHost(modifier = Modifier.fillMaxSize(), bottomOffset = 24.dp) {
                        RouteBody(route = route, state = state, vm = vm)
                    }
                }
            }
        }
    }
}

/** A route body wrapped in pull-to-refresh when the route supports reloading. */
@Composable
private fun RouteBody(route: Route, state: UiState, vm: MainViewModel) {
    val refresh = refreshSpecFor(route, state, vm)
    if (refresh != null) {
        ExpressivePullToRefresh(
            refreshing = refresh.refreshing,
            onRefresh = refresh.onRefresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            RouteContent(route = route, state = state, vm = vm)
        }
    } else {
        RouteContent(route = route, state = state, vm = vm)
    }
}

/** The body of a route, shared by the live screen and the predictive-back peek. */
@Composable
private fun RouteContent(route: Route, state: UiState, vm: MainViewModel) {
    when (route) {
        Route.Profile -> VaultScreen(state, vm)
        is Route.Member -> ProfileScreen(state, vm)
        is Route.Torrent -> TorrentDetailScreen(route.detail, state, vm)
        is Route.Topic -> ForumTopicScreen(state, vm, route.topic)
        is Route.Board -> ForumBoardScreen(state, vm, route.board)
        is Route.Media -> MediaDetailScreen(route.detail, state, vm)
        Route.Filmography -> FilmographyScreen(state, vm)
        Route.Watchlists -> WatchlistsScreen(state, vm)
        Route.Featured -> FeaturedScreen(state, vm)
        is Route.Over -> OverlayContent(route.overlay, state, vm)
        is Route.Tab -> when (route.index) {
            0 -> DiscoverScreen(state, vm)
            1 -> BrowseScreen(state, vm)
            2 -> CommunityScreen(state, vm)
            3 -> VaultScreen(state, vm)
            else -> SettingsScreen(state, vm)
        }
    }
}

/** Body for every 0.11.0 "Personal" / reference overlay screen. */
@Composable
private fun OverlayContent(overlay: Overlay, state: UiState, vm: MainViewModel) {
    when (overlay) {
        Overlay.Bookmarks -> BookmarksScreen(state, vm)
        Overlay.DownloadHistory -> DownloadHistoryScreen(state, vm)
        Overlay.Activity -> VaultScreen(state, vm)
        Overlay.Notifications -> NotificationsScreen(state, vm)
        Overlay.Requests -> RequestsScreen(state, vm)
        is Overlay.RequestDetail -> RequestDetailScreen(state, vm)
        Overlay.Reseed -> ReseedScreen(state, vm)
        Overlay.Seedbonus -> VaultScreen(state, vm)
        Overlay.BonusHistory -> BonusHistoryScreen(state, vm)
        Overlay.BonusBreakdown -> BonusBreakdownScreen(state, vm)
        Overlay.Hnr -> VaultScreen(state, vm)
        is Overlay.Reference -> ReferenceScreen(state, vm)
        is Overlay.ReferenceArticle -> ReferenceArticleScreen(state, vm)
        Overlay.UserClasses -> UserClassesScreen(state, vm)
        Overlay.Teams -> TeamsScreen(state, vm)
        Overlay.Mailbox -> MailboxScreen(state, vm)
        Overlay.MyDownloads -> MyDownloadsScreen(state, vm)
    }
}

/**
 * M3 Expressive floating navigation bar. It lives in a tonal rounded container inset
 * from the screen edges, and the selected tab grows into an inline icon + label pill
 * while the others stay compact icons. The pill colour, width and label animate with
 * expressive springs; a tick and a small press dip confirm each switch. On a two-pane
 * layout it collapses to five equal icon targets so it fits the narrow list column.
 */
@Composable
private fun ExpressiveBottomBar(
    selected: Int,
    compact: Boolean,
    unreadCount: Int,
    hnrCount: Int,
    onSelect: (Int) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val reduced = rememberReducedMotion()
    val view = LocalView.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = TbdPillShape,
            color = scheme.surfaceContainerLowest.copy(alpha = 0.96f),
            contentColor = scheme.onSurface,
            tonalElevation = 2.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.35f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TABS.forEachIndexed { index, tab ->
                    val isSelected = selected == index
                    val badge = when (index) {
                        2 -> unreadCount
                        3 -> hnrCount
                        else -> 0
                    }
                    val container by animateColorAsState(
                        targetValue = if (isSelected) scheme.primaryContainer else Color.Transparent,
                        animationSpec = if (reduced) snap() else TbdMotion.effects(),
                        label = "pillNavBg",
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                        animationSpec = if (reduced) snap() else TbdMotion.effects(),
                        label = "pillNavFg",
                    )
                    val label = stringResource(tab.labelRes)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(TbdPillShape)
                            .background(container)
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                onClick = {
                                    if (isSelected) view.tickHaptic() else view.detentHaptic()
                                    onSelect(index)
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = label,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp),
                            )
                            if (badge > 0) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 6.dp, y = (-5).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(scheme.tertiary)
                                        .border(1.5.dp, scheme.surfaceContainerLowest, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (badge > 9) "9+" else badge.toString(),
                                        fontSize = 9.sp,
                                        lineHeight = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = scheme.onTertiary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact Material 3 Expressive vertical navigation rail for tablets & wide landscapes.
 */
@Composable
private fun ExpressiveNavRail(
    selected: Int,
    unreadCount: Int,
    hnrCount: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val reduced = rememberReducedMotion()
    val view = LocalView.current
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .width(78.dp),
        color = scheme.surfaceContainerLowest.copy(alpha = 0.96f),
        contentColor = scheme.onSurface,
        tonalElevation = 1.dp,
    ) {
        Row(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(vertical = 14.dp, horizontal = 10.dp)
                    .selectableGroup(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            ) {
                TABS.forEachIndexed { index, tab ->
                    val isSelected = selected == index
                    val badge = when (index) {
                        2 -> unreadCount
                        3 -> hnrCount
                        else -> 0
                    }
                    val container by animateColorAsState(
                        targetValue = if (isSelected) scheme.primaryContainer else Color.Transparent,
                        animationSpec = if (reduced) snap() else TbdMotion.effects(),
                        label = "railNavBg",
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                        animationSpec = if (reduced) snap() else TbdMotion.effects(),
                        label = "railNavFg",
                    )
                    val label = stringResource(tab.labelRes)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(TbdPillShape)
                            .background(container)
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                onClick = {
                                    if (isSelected) view.tickHaptic() else view.detentHaptic()
                                    onSelect(index)
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = label,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp),
                            )
                            if (badge > 0) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 6.dp, y = (-5).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(scheme.tertiary)
                                        .border(1.5.dp, scheme.surfaceContainerLowest, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (badge > 9) "9+" else badge.toString(),
                                        fontSize = 9.sp,
                                        lineHeight = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = scheme.onTertiary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(scheme.outlineVariant.copy(alpha = 0.22f)),
            )
        }
    }
}

/**
 * Pixel-accurate top bar matching Screenshot_20261224-130741:
 *  - Seamless flat header under transparent status bar
 *  - Left: TbdFlowMark + bold "TBD Flow" wordmark (or crisp circular Back button)
 *  - Right: Bell notifications icon (with unread badge) + quick Light/Dark toggle
 */
@Composable
private fun TbdTopBar(
    showBack: Boolean,
    reduced: Boolean,
    onBack: () -> Unit,
    state: UiState,
    vm: MainViewModel,
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val systemDark = isSystemInDarkTheme()
    val isDark = when (state.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = scheme.surfaceContainerLowest.copy(alpha = 0.94f),
        contentColor = scheme.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .height(52.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showBack) {
                    IconButton(
                        onClick = {
                            view.detentHaptic()
                            onBack()
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(scheme.surfaceContainerHigh),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = scheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                } else {
                    TbdFlowMark(size = 30.dp)
                    Spacer(Modifier.width(10.dp))
                }

                Text(
                    text = "TBD Flow",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onSurface,
                )

                Spacer(Modifier.weight(1f))

                // Bell notifications button with unread badge
                Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    IconButton(
                        onClick = {
                            view.tickHaptic()
                            vm.openNotifications()
                        },
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsNone,
                            contentDescription = "Notifications",
                            tint = scheme.onSurface,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    if (state.unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 3.dp, end = 3.dp)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(scheme.tertiary)
                                .border(1.5.dp, scheme.surfaceContainerLowest, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (state.unreadCount > 9) "9+" else state.unreadCount.toString(),
                                fontSize = 9.sp,
                                lineHeight = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = scheme.onTertiary,
                            )
                        }
                    }
                }

                Spacer(Modifier.width(2.dp))

                // Quick Light/Dark toggle
                IconButton(
                    onClick = {
                        view.toggleHaptic()
                        vm.setThemeMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                    },
                    modifier = Modifier.size(38.dp),
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = "Toggle theme",
                        tint = scheme.onSurface,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to scheme.outlineVariant.copy(alpha = 0.20f),
                            1f to Color.Transparent,
                        ),
                    ),
            )
        }
    }
}
