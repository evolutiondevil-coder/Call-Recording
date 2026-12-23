package bg.evolution.callrecorder.ui

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import bg.evolution.callrecorder.AppGraph
import bg.evolution.callrecorder.core.AppLocale
import bg.evolution.callrecorder.core.ThemeMode
import bg.evolution.callrecorder.ui.components.LocalScreenTransition
import bg.evolution.callrecorder.ui.components.LocalSharedTransition
import bg.evolution.callrecorder.ui.home.HomeScreen
import bg.evolution.callrecorder.ui.home.HomeViewModel
import bg.evolution.callrecorder.ui.intro.IntroScreen
import bg.evolution.callrecorder.ui.intro.UpdatePromptDialog
import bg.evolution.callrecorder.ui.lock.AppLockGate
import bg.evolution.callrecorder.ui.lock.PinFlow
import bg.evolution.callrecorder.ui.lock.PinFlowScreen
import bg.evolution.callrecorder.ui.player.PlayerScreen
import bg.evolution.callrecorder.ui.player.PlayerViewModel
import bg.evolution.callrecorder.ui.settings.AppsScreen
import bg.evolution.callrecorder.ui.settings.SettingsScreen
import bg.evolution.callrecorder.ui.settings.SettingsViewModel
import bg.evolution.callrecorder.ui.setup.Permissions
import bg.evolution.callrecorder.ui.setup.SetupMemory
import bg.evolution.callrecorder.ui.setup.SetupScreen
import bg.evolution.callrecorder.ui.theme.CallRecorderTheme
import bg.evolution.callrecorder.ui.theme.LocalExtraColors
import bg.evolution.callrecorder.update.UpdateState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val openRecording = MutableStateFlow<Long?>(null)
    /** Set after the PIN was forgotten and the phone's screen lock confirmed: choose a new PIN. */
    private val pinReset = MutableStateFlow(false)
    private val openSetup = MutableStateFlow(false)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocale.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val graph = AppGraph.get(this)
        // The start animation only when the app is opened from its icon, not from a notification.
        val introAtStart = savedInstanceState == null && intent?.action == Intent.ACTION_MAIN
        if (savedInstanceState == null) {
            handleIntent(intent)
            graph.updates.checkOnStart()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // With the lock on, the list of recent apps shows no picture of the recordings.
            lifecycleScope.launch {
                graph.lock.config.map { it.enabled }.distinctUntilChanged().collect { setRecentsScreenshotEnabled(!it) }
            }
        }
        setContent {
            val settings by graph.settings.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val dark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                else -> true
            }
            // Status bar icons follow the app's theme, not only the phone's.
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                    // The app draws its own solid bar under the navigation buttons (see SolidNavigationBar).
                    navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                )
                // No grey system veil on top of the app's own bar.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.isNavigationBarContrastEnforced = false
                onDispose {}
            }
            CallRecorderTheme(settings.themeMode, settings.dynamicColor, settings.colorTheme) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                  SolidNavigationBar {
                    var intro by rememberSaveable { mutableStateOf(introAtStart) }
                    var asked by rememberSaveable { mutableStateOf(false) }
                    val update by graph.updates.state.collectAsStateWithLifecycle()
                    val locked by graph.lock.locked.collectAsStateWithLifecycle()
                    if (intro) {
                        IntroScreen(
                            update = update,
                            checking = graph.updates.supported && settings.autoUpdate,
                            onFinished = { intro = false },
                        )
                    } else {
                        AppLockGate(graph.lock, onPinForgotten = { pinReset.value = true }) {
                            AppNavigation(graph, settings.onboardingDone, openRecording, pinReset, openSetup)
                        }
                        // A new version found at start: ask once whether to install it.
                        val found = update is UpdateState.Downloading || update is UpdateState.ReadyToInstall
                        if (found && !asked && !locked) {
                            UpdatePromptDialog(
                                state = update,
                                onInstall = { asked = true; graph.updates.install() },
                                onLater = { asked = true },
                            )
                        }
                    }
                  }
                }
            }
        }
    }

    override fun onStart() {
        AppGraph.get(this).lock.onShown()
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
        val graph = AppGraph.get(this)
        if (graph.settings.current.autoRecord) Permissions.restoreAccessibility(this)
        SetupMemory.remember(this, Permissions.status(this))
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) AppGraph.get(this).lock.onHidden()
    }

    // Every screen the app opens itself (pickers, "save as", sharing, system settings) passes
    // here, so leaving for it doesn't lock the app at once.
    @Deprecated("Deprecated in ComponentActivity")
    @Suppress("DEPRECATION")
    override fun startActivityForResult(intent: Intent, requestCode: Int, options: Bundle?) {
        AppGraph.get(this).lock.onOwnScreenLaunch()
        super.startActivityForResult(intent, requestCode, options)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val id = intent?.getLongExtra(EXTRA_RECORDING_ID, 0L) ?: 0L
        if (id > 0) openRecording.value = id
        if (intent?.getBooleanExtra(EXTRA_OPEN_SETUP, false) == true) openSetup.value = true
    }

    companion object {
        const val EXTRA_RECORDING_ID = "recording_id"
        const val EXTRA_OPEN_SETUP = "open_setup"
    }
}

private object Routes {
    const val ONBOARDING = "onboarding"
    const val SETUP = "setup"
    const val HOME = "home"
    const val PLAYER = "player/{id}"
    const val SETTINGS = "settings"
    const val APPS = "apps"
    const val PIN = "pin/{flow}"
    fun player(id: Long) = "player/$id"
    fun pin(flow: PinFlow) = "pin/${flow.name}"
}

/** Pops only when the screen is fully shown, so a double tap on "back" can't empty the stack. */
private fun NavHostController.safePop() {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) popBackStack()
}

private fun NavHostController.safeNavigate(route: String) {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
        navigate(route) { launchSingleTop = true }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun AppNavigation(
    graph: AppGraph,
    onboardingDone: Boolean,
    openRecording: MutableStateFlow<Long?>,
    pinReset: MutableStateFlow<Boolean>,
    openSetup: MutableStateFlow<Boolean>,
) {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    val start = remember { if (onboardingDone) Routes.HOME else Routes.ONBOARDING }
    val settings by graph.settings.settings.collectAsStateWithLifecycle()
    val pending by openRecording.collectAsStateWithLifecycle()
    val resetPin by pinReset.collectAsStateWithLifecycle()
    val setupRequested by openSetup.collectAsStateWithLifecycle()

    LaunchedEffect(setupRequested) {
        if (!setupRequested) return@LaunchedEffect
        openSetup.value = false
        if (nav.currentDestination?.route != Routes.ONBOARDING) nav.navigate(Routes.SETUP) { launchSingleTop = true }
    }

    LaunchedEffect(resetPin) {
        if (!resetPin) return@LaunchedEffect
        pinReset.value = false
        nav.navigate(Routes.pin(PinFlow.RESET)) { launchSingleTop = true }
    }

    LaunchedEffect(pending) {
        val id = pending ?: return@LaunchedEffect
        openRecording.value = null
        if (nav.currentDestination?.route == Routes.ONBOARDING) {
            scope.launch { graph.settings.setOnboardingDone(true) }
            nav.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
        }
        nav.navigate(Routes.player(id)) { launchSingleTop = true }
    }

    val duration = 320
    SharedTransitionLayout {
    CompositionLocalProvider(LocalSharedTransition provides this) {
    NavHost(
        navController = nav,
        startDestination = start,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(duration, easing = FastOutSlowInEasing)) { it / 6 } +
                fadeIn(tween(duration))
        },
        exitTransition = { fadeOut(tween(duration / 2)) + slideOutHorizontally(tween(duration)) { -it / 10 } },
        popEnterTransition = { fadeIn(tween(duration)) + slideInHorizontally(tween(duration)) { -it / 10 } },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(duration, easing = FastOutSlowInEasing)) { it / 6 } +
                fadeOut(tween(duration / 2))
        },
    ) {
        composable(Routes.ONBOARDING) {
            SetupScreen(
                onboarding = true,
                recordMode = settings.recordMode,
                onRecordMode = { m -> scope.launch { graph.settings.setRecordMode(m) } },
                onDone = {
                    scope.launch { graph.settings.setOnboardingDone(true) }
                    nav.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                },
                onBack = {},
            )
        }
        composable(Routes.SETUP) {
            SetupScreen(
                onboarding = false,
                recordMode = settings.recordMode,
                onRecordMode = { m -> scope.launch { graph.settings.setRecordMode(m) } },
                onDone = nav::safePop,
                onBack = nav::safePop,
            )
        }
        composable(Routes.HOME) {
            val vm = viewModel { HomeViewModel(graph) }
            CompositionLocalProvider(LocalScreenTransition provides this) {
            HomeScreen(
                vm = vm,
                onOpenRecording = { nav.safeNavigate(Routes.player(it)) },
                onOpenSettings = { nav.safeNavigate(Routes.SETTINGS) },
                onOpenSetup = { nav.safeNavigate(Routes.SETUP) },
            )
            }
        }
        composable(Routes.PLAYER, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            val vm = viewModel(key = "player-$id") { PlayerViewModel(graph, id) }
            CompositionLocalProvider(LocalScreenTransition provides this) {
                PlayerScreen(vm, onOpenRecording = { nav.safeNavigate(Routes.player(it)) }, onBack = nav::safePop)
            }
        }
        composable(Routes.SETTINGS) {
            val vm = viewModel { SettingsViewModel(graph) }
            SettingsScreen(
                vm = vm,
                onBack = nav::safePop,
                onOpenApps = { nav.safeNavigate(Routes.APPS) },
                onOpenSetup = { nav.safeNavigate(Routes.SETUP) },
                onOpenPin = { nav.safeNavigate(Routes.pin(it)) },
            )
        }
        composable(Routes.PIN, arguments = listOf(navArgument("flow") { type = NavType.StringType })) { entry ->
            val flow = entry.arguments?.getString("flow")?.let { f -> PinFlow.entries.firstOrNull { it.name == f } } ?: PinFlow.ENABLE
            PinFlowScreen(flow, graph.lock, onFinish = nav::safePop)
        }
        composable(Routes.APPS) {
            val vm = viewModel { SettingsViewModel(graph) }
            AppsScreen(vm, onBack = nav::safePop)
        }
    }
    }
    }
}

/**
 * Keeps the app's screens above the system navigation bar (back / home / recent apps) and
 * paints a solid bar behind those buttons, light or dark with the theme and set off by a thin
 * line, so the buttons are always visible, like in other apps.
 */
@Composable
private fun SolidNavigationBar(content: @Composable () -> Unit) {
    val nav = WindowInsets.navigationBars
    Column(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .windowInsetsPadding(nav.only(WindowInsetsSides.Horizontal))
                .consumeWindowInsets(nav),
        ) { content() }
        Column(Modifier.fillMaxWidth().background(LocalExtraColors.current.card)) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(Modifier.fillMaxWidth().windowInsetsBottomHeight(nav))
        }
    }
}
