package bg.evolution.callrecorder.ui.home

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import bg.evolution.callrecorder.R
import bg.evolution.callrecorder.core.CallDirection
import bg.evolution.callrecorder.core.CallSource
import bg.evolution.callrecorder.core.Formatters
import bg.evolution.callrecorder.core.RecordMode
import bg.evolution.callrecorder.data.db.Recording
import bg.evolution.callrecorder.data.settings.AppSettings
import bg.evolution.callrecorder.detect.VoipApps
import bg.evolution.callrecorder.service.RecorderState
import bg.evolution.callrecorder.ui.components.AppCard
import bg.evolution.callrecorder.ui.components.AppLogo
import bg.evolution.callrecorder.ui.components.CallerAvatar
import bg.evolution.callrecorder.ui.components.CardRadius
import bg.evolution.callrecorder.ui.components.EmptyState
import bg.evolution.callrecorder.ui.components.LevelBars
import bg.evolution.callrecorder.ui.components.PowerButton
import bg.evolution.callrecorder.ui.components.UpdateCard
import bg.evolution.callrecorder.ui.components.appBarColors
import bg.evolution.callrecorder.ui.components.isWorthShowing
import bg.evolution.callrecorder.ui.components.rememberAppIcon
import bg.evolution.callrecorder.ui.components.segmentShape
import bg.evolution.callrecorder.ui.components.sharedAvatar
import bg.evolution.callrecorder.ui.setup.Permissions
import bg.evolution.callrecorder.ui.setup.SetupStatus
import bg.evolution.callrecorder.ui.theme.LocalExtraColors
import bg.evolution.callrecorder.ui.theme.tabular
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    vm: HomeViewModel,
    onOpenRecording: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSetup: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val selection by vm.selection.collectAsStateWithLifecycle()
    val rec by vm.recorderState.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val apps by vm.recordedApps.collectAsStateWithLifecycle()
    val update by vm.updates.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var setup by remember { mutableStateOf(Permissions.status(context)) }
    LifecycleResumeEffect(Unit) {
        setup = Permissions.status(context)
        vm.refresh()
        onPauseOrDispose { }
    }

    val snackbar = remember { SnackbarHostState() }
    // Leaving the screen ends the time for "Undo": delete for real now. Otherwise recordings the
    // user deleted would come back if Android closed the app in the background.
    LifecycleStartEffect(Unit) {
        onStopOrDispose {
            snackbar.currentSnackbarData?.dismiss()
            vm.commitDelete()
        }
    }
    val search = rememberTextFieldState(vm.currentQuery)
    LaunchedEffect(search) { snapshotFlow { search.text.toString() }.collect(vm::setQuery) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val selecting = selection.isNotEmpty()
    BackHandler(selecting) { vm.clearSelection() }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) vm.startManual()
    }
    val startManual = {
        if (Permissions.granted(context, Manifest.permission.RECORD_AUDIO)) vm.startManual()
        else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    val deletedMsg = stringResource(R.string.snack_deleted)
    val undoLabel = stringResource(R.string.action_undo)
    fun delete(ids: Set<Long>) {
        val batch = vm.requestDelete(ids)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(
                message = String.format(Locale.getDefault(), deletedMsg, batch.size),
                actionLabel = undoLabel,
                withDismissAction = true,
            )
            if (result == SnackbarResult.ActionPerformed) vm.undoDelete(batch) else vm.commitDelete(batch)
        }
    }

    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    val timeFormatter = rememberTimeFormatter()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            AnimatedContent(selecting, label = "topbar") { sel ->
                if (sel) {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(onClick = vm::clearSelection) { Icon(Icons.Rounded.Close, stringResource(R.string.action_close)) }
                        },
                        title = { Text(pluralStringResource(R.plurals.selected_count, selection.size, selection.size)) },
                        actions = {
                            IconButton(onClick = vm::selectAll) { Icon(Icons.Rounded.SelectAll, stringResource(R.string.action_select_all)) }
                            IconButton(onClick = {
                                vm.shareIntent(vm.selectedRecordings())?.let { runCatching { context.startActivity(it) } }
                            }) { Icon(Icons.Rounded.Share, stringResource(R.string.action_share)) }
                            IconButton(onClick = { delete(selection) }) {
                                Icon(Icons.Rounded.Delete, stringResource(R.string.action_delete))
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    )
                } else {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppLogo(38.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(stringResource(R.string.home_title), style = MaterialTheme.typography.headlineSmall)
                            }
                        },
                        actions = {
                            if (rec !is RecorderState.Active) {
                                IconButton(onClick = startManual) {
                                    Icon(Icons.Rounded.Mic, stringResource(R.string.action_record_note))
                                }
                            }
                            IconButton(onClick = onOpenSettings) {
                                Icon(Icons.Rounded.Settings, stringResource(R.string.settings_title))
                            }
                        },
                        colors = appBarColors(),
                        scrollBehavior = scrollBehavior,
                    )
                }
            }
        },
        floatingActionButton = {
            // Only a Stop button while recording: a permanent FAB would cover list text.
            // New voice notes are started from the top bar (and from the empty state).
            val showFab = !selecting && rec is RecorderState.Active
            AnimatedVisibility(showFab, enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
                RecordFab(rec, fabExpanded, onStart = startManual, onStop = vm::stopRecording)
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            state = listState,
            // Real padding at the top (not content padding), so the day headers stick below the bar.
            modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()),
            contentPadding = PaddingValues(
                bottom = padding.calculateBottomPadding() + if (rec is RecorderState.Active) 104.dp else 24.dp,
            ),
        ) {
            if (update.isWorthShowing()) {
                item(key = "update") {
                    UpdateCard(update, onInstall = vm.updates::install, onRetry = vm.updates::checkNow, modifier = Modifier.animateItem())
                }
            }
            item(key = "status") {
                StatusCard(
                    rec = rec,
                    level = vm.level,
                    recordedMs = vm::recordedMs,
                    settings = settings,
                    apps = apps,
                    onToggleAuto = vm::setAutoRecord,
                    onStop = vm::stopRecording,
                    onPause = vm::pauseRecording,
                    onResume = vm::resumeRecording,
                    onConfirm = vm::confirmRecording,
                    onDecline = vm::declineRecording,
                )
            }
            if (!setup.allDone) {
                item(key = "setup") { SetupCard(setup, onOpenSetup) }
            }
            if (state.hasAnyRecording) {
                item(key = "stats") { StatsRow(state) }
                item(key = "search") { SearchField(search) }
                if (state.filters.size > 1) {
                    item(key = "filters") { FilterRow(state.filters, state.filter, vm::setFilter) }
                }
            }
            if (!state.loading && state.sections.isEmpty()) {
                item(key = "empty") {
                    if (state.hasAnyRecording) {
                        EmptyState(Icons.Rounded.Search, stringResource(R.string.empty_search_title), stringResource(R.string.empty_search_text))
                    } else {
                        EmptyState(
                            Icons.Rounded.GraphicEq,
                            stringResource(R.string.empty_title),
                            stringResource(R.string.empty_text),
                            showLogo = true,
                            action = if (rec is RecorderState.Active) null else {
                                {
                                    FilledTonalButton(onClick = startManual) {
                                        Icon(Icons.Rounded.Mic, null, Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(stringResource(R.string.action_record_note))
                                    }
                                }
                            },
                        )
                    }
                }
            }
            state.sections.forEach { section ->
                stickyHeader(key = "day-${section.day}", contentType = "day") { DayHeader(section.day) }
                itemsIndexed(section.items, key = { _, r -> r.id }, contentType = { _, _ -> "recording" }) { index, r ->
                    RecordingRow(
                        r = r,
                        index = index,
                        count = section.items.size,
                        time = remember(r.startedAt, timeFormatter) { r.startedAt.asLocal().format(timeFormatter) },
                        selected = r.id in selection,
                        selectionMode = selecting,
                        onClick = { if (selecting) vm.toggleSelection(r.id) else onOpenRecording(r.id) },
                        onLongClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            vm.toggleSelection(r.id)
                        },
                        onToggleFavorite = { vm.toggleFavorite(r) },
                        onDelete = { delete(setOf(r.id)) },
                        modifier = Modifier.animateItem(fadeOutSpec = null),
                    )
                }
            }
        }
    }
}

@Composable
private fun RecordFab(rec: RecorderState, expanded: Boolean, onStart: () -> Unit, onStop: () -> Unit) {
    val extra = LocalExtraColors.current
    if (rec is RecorderState.Active) {
        ExtendedFloatingActionButton(
            onClick = onStop,
            expanded = expanded,
            icon = { Icon(Icons.Rounded.Stop, null) },
            text = { Text(stringResource(R.string.action_stop)) },
            containerColor = extra.record,
            contentColor = extra.onRecord,
        )
    } else {
        ExtendedFloatingActionButton(
            onClick = onStart,
            expanded = expanded,
            icon = { Icon(Icons.Rounded.Mic, null) },
            text = { Text(stringResource(R.string.action_record_now)) },
        )
    }
}

// -------------------------------------------------------------------------------------------
// Status hero card
// -------------------------------------------------------------------------------------------

@Composable
internal fun StatusCard(
    rec: RecorderState,
    level: StateFlow<Float>,
    recordedMs: () -> Long,
    settings: AppSettings,
    apps: List<String>,
    onToggleAuto: (Boolean) -> Unit,
    onStop: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onConfirm: () -> Unit,
    onDecline: () -> Unit,
) {
    val extra = LocalExtraColors.current
    // Switched off, the card loses its colours: one glance tells whether the app is working.
    val lit = settings.autoRecord || rec is RecorderState.Active
    val off = MaterialTheme.colorScheme.surfaceContainerHighest
    val start by animateColorAsState(if (lit) extra.heroStart else off, tween(450), label = "heroStart")
    val end by animateColorAsState(if (lit) extra.heroEnd else off, tween(450), label = "heroEnd")
    val onHero by animateColorAsState(if (lit) extra.onHero else MaterialTheme.colorScheme.onSurface, tween(450), label = "onHero")
    Box(
        Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .drawBehind {
                drawRect(Brush.linearGradient(listOf(start, end)))
                // Two soft lights give the gradient depth.
                if (lit) {
                    drawRect(
                        Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
                            center = Offset(size.width * 0.92f, 0f), radius = size.width * 0.75f,
                        ),
                    )
                    drawRect(
                        Brush.radialGradient(
                            listOf(Color.Black.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(0f, size.height), radius = size.width * 0.8f,
                        ),
                    )
                }
            }
            .padding(20.dp),
    ) {
        AnimatedContent(
            targetState = rec as? RecorderState.Active,
            contentKey = { it != null },
            transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(200)) },
            label = "status",
        ) { active ->
            if (active != null) {
                ActiveStatus(active, level, recordedMs, onHero, onStop, onPause, onResume, onConfirm, onDecline)
            } else {
                IdleStatus(settings, apps, onHero, onToggleAuto)
            }
        }
    }
}

@Composable
private fun IdleStatus(settings: AppSettings, apps: List<String>, onHero: Color, onToggleAuto: (Boolean) -> Unit) {
    val extra = LocalExtraColors.current
    val on = settings.autoRecord
    val phoneLabel = stringResource(R.string.source_phone)
    val sources = if (settings.recordPhoneCalls) listOf(phoneLabel) + apps else apps
    @Composable
    fun Title() = Text(
        stringResource(if (on) R.string.status_auto_on else R.string.status_auto_off),
        style = MaterialTheme.typography.titleLarge, color = onHero,
    )

    @Composable
    fun Hint(modifier: Modifier = Modifier) = Text(
        stringResource(
            when {
                !on -> R.string.status_auto_off_hint
                settings.recordMode == RecordMode.ASK -> R.string.status_auto_ask_hint
                else -> R.string.status_auto_on_hint
            },
        ),
        style = MaterialTheme.typography.bodyMedium.copy(lineBreak = LineBreak.Heading),
        color = onHero.copy(alpha = 0.85f),
        modifier = modifier,
    )

    @Composable
    fun Key() = PowerButton(
        on = on,
        onToggle = onToggleAuto,
        container = if (on) Color.White else MaterialTheme.colorScheme.outline,
        content = if (on) (if (extra.dark) extra.heroEnd else extra.heroStart) else MaterialTheme.colorScheme.surface,
        halo = onHero,
    )

    Column {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            // The longest word of the title must fit beside the key; otherwise (small phone, large
            // text) the title gets the full width, so words are never broken in the middle.
            val beside = maxWidth >= 92.dp + 172.dp * LocalDensity.current.fontScale
            if (beside) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Title()
                        Spacer(Modifier.height(6.dp))
                        Hint()
                    }
                    Spacer(Modifier.width(16.dp))
                    Key()
                }
            } else {
                Column {
                    Title()
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Hint(Modifier.weight(1f))
                        Spacer(Modifier.width(16.dp))
                        Key()
                    }
                }
            }
        }
        AnimatedVisibility(on && sources.isNotEmpty()) {
            val shown = sources.take(8)
            val more = sources.size - shown.size
            // Wraps onto a new line instead of cutting off names like "Facebook".
            FlowRow(
                Modifier.padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                shown.forEach { HeroChip(it, onHero) }
                if (more > 0) HeroChip("+$more", onHero)
            }
        }
    }
}

@Composable
private fun HeroChip(text: String, onHero: Color) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = onHero,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(onHero.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

@Composable
private fun ActiveStatus(
    active: RecorderState.Active,
    level: StateFlow<Float>,
    recordedMs: () -> Long,
    onHero: Color,
    onStop: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onConfirm: () -> Unit,
    onDecline: () -> Unit,
) {
    val extra = LocalExtraColors.current
    val history = remember { FloatArray(44) }
    var tick by remember { mutableIntStateOf(0) }
    var elapsed by remember { mutableStateOf(Formatters.position(recordedMs())) }
    val paused by rememberUpdatedState(active.paused)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(active.sessionId, lifecycle) {
        // Only while the screen is really visible, not for the whole call in the background.
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var smoothed = 0f
            while (true) {
                smoothed = maxOf(level.value, smoothed * 0.6f)
                history.copyInto(history, 0, 1)
                history[history.lastIndex] = if (paused) 0f else smoothed
                tick++
                elapsed = Formatters.position(recordedMs()) // redraws once a second, when the text changes
                delay(70)
            }
        }
    }
    val pulse = rememberInfiniteTransition(label = "pulse")
    val dot = pulse.animateFloat(0.55f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "dot")

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(12.dp)
                    .graphicsLayer { val k = if (paused) 1f else dot.value; scaleX = k; scaleY = k }
                    .clip(CircleShape)
                    .background(if (active.paused) onHero.copy(alpha = 0.5f) else extra.record),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(
                    when {
                        active.awaitingConfirmation -> R.string.status_asking
                        active.paused -> R.string.status_paused
                        else -> R.string.status_recording
                    },
                ),
                style = MaterialTheme.typography.labelLarge, color = onHero,
            )
            Spacer(Modifier.weight(1f))
            Text(
                elapsed,
                style = MaterialTheme.typography.headlineMedium.tabular(),
                color = onHero,
            )
        }
        Spacer(Modifier.height(6.dp))
        val who = active.title ?: stringResource(
            when (active.info.source) {
                CallSource.MANUAL -> R.string.source_manual
                else -> R.string.unknown_caller
            },
        )
        Text(
            listOfNotNull(who, active.appLabel).joinToString(" · "),
            style = MaterialTheme.typography.titleMedium,
            color = onHero.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(14.dp))
        LevelBars(history, { tick }, onHero, Modifier.fillMaxWidth().height(52.dp))
        Spacer(Modifier.height(16.dp))
        if (active.awaitingConfirmation) {
            Text(
                stringResource(R.string.notif_ask_hint),
                style = MaterialTheme.typography.bodySmall,
                color = onHero.copy(alpha = 0.85f),
            )
            Spacer(Modifier.height(12.dp))
            HeroButtons(
                onHero = onHero,
                secondaryIcon = Icons.Rounded.Close,
                secondaryText = stringResource(R.string.action_dont_record),
                onSecondary = onDecline,
                primaryIcon = Icons.Rounded.FiberManualRecord,
                primaryText = stringResource(R.string.action_record),
                onPrimary = onConfirm,
            )
            return@Column
        }
        HeroButtons(
            onHero = onHero,
            secondaryIcon = if (active.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
            secondaryText = stringResource(if (active.paused) R.string.action_resume else R.string.action_pause),
            onSecondary = if (active.paused) onResume else onPause,
            primaryIcon = Icons.Rounded.Stop,
            primaryText = stringResource(R.string.action_stop_save),
            onPrimary = onStop,
        )
    }
}

/**
 * Two buttons side by side, or stacked when the card is too narrow for both labels:
 * labels are never wrapped or cut in the middle of a word.
 */
@Composable
private fun HeroButtons(
    onHero: Color,
    secondaryIcon: androidx.compose.ui.graphics.vector.ImageVector,
    secondaryText: String,
    onSecondary: () -> Unit,
    primaryIcon: androidx.compose.ui.graphics.vector.ImageVector,
    primaryText: String,
    onPrimary: () -> Unit,
) {
    val extra = LocalExtraColors.current
    @Composable
    fun Label(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
        Icon(icon, null, Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, maxLines = 1, softWrap = false)
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val sideBySide = maxWidth >= 320.dp
        val secondary: @Composable (Modifier) -> Unit = { m ->
            FilledTonalButton(
                onClick = onSecondary,
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = onHero.copy(alpha = 0.18f), contentColor = onHero),
                modifier = m,
            ) { Label(secondaryIcon, secondaryText) }
        }
        val primary: @Composable (Modifier) -> Unit = { m ->
            Button(
                onClick = onPrimary,
                colors = ButtonDefaults.buttonColors(containerColor = extra.record, contentColor = extra.onRecord),
                modifier = m,
            ) { Label(primaryIcon, primaryText) }
        }
        if (sideBySide) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                secondary(Modifier.weight(1f))
                primary(Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                primary(Modifier.fillMaxWidth())
                secondary(Modifier.fillMaxWidth())
            }
        }
    }
}

// -------------------------------------------------------------------------------------------
// Setup reminder, stats, search, filters
// -------------------------------------------------------------------------------------------

@Composable
private fun SetupCard(setup: SetupStatus, onOpenSetup: () -> Unit) {
    val essential = setup.essentialMissing > 0
    val bg = if (essential) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer
    val fg = if (essential) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
    Surface(
        onClick = onOpenSetup,
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.WarningAmber, null)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(if (essential) R.string.setup_card_essential else R.string.setup_card_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    pluralStringResource(R.plurals.setup_steps_left, setup.missingCount, setup.missingCount),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(stringResource(R.string.action_fix), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun StatsRow(state: HomeUiState) {
    AppCard(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Row(Modifier.padding(vertical = 14.dp).height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            Stat(state.totalCount.toString(), pluralStringResource(R.plurals.recordings_count_label, state.totalCount), Modifier.weight(1f))
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Stat(totalDuration(state.totalDurationMs), stringResource(R.string.stat_duration), Modifier.weight(1f))
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Stat(Formatters.fileSize(state.totalSize), stringResource(R.string.stat_storage), Modifier.weight(1f))
        }
    }
}

/** "45 сек", "21 мин", "3 ч 05 мин" — a total, not a clock time. */
@Composable
private fun totalDuration(ms: Long): String {
    val totalMin = ms / 60_000
    return when {
        totalMin >= 60 -> stringResource(R.string.duration_hm, totalMin / 60, totalMin % 60)
        totalMin >= 1 -> stringResource(R.string.duration_m, totalMin)
        else -> stringResource(R.string.duration_s, ms / 1000)
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Column(modifier.padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        // Long values ("12 ч 45 мин") shrink to fit instead of being cut off.
        BasicText(
            value,
            style = MaterialTheme.typography.titleMedium.copy(
                color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            ),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = MaterialTheme.typography.titleMedium.fontSize),
        )
        Text(
            label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SearchField(state: TextFieldState) {
    val keyboard = LocalSoftwareKeyboardController.current
    Surface(
        color = LocalExtraColors.current.card,
        shape = CircleShape,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth().height(52.dp),
    ) {
        Row(Modifier.padding(start = 18.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            BasicTextField(
                state = state,
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                onKeyboardAction = { keyboard?.hide() },
                decorator = { field ->
                    Box {
                        if (state.text.isEmpty()) {
                            Text(
                                stringResource(R.string.search_hint),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        field()
                    }
                },
                modifier = Modifier.weight(1f),
            )
            if (state.text.isNotEmpty()) {
                IconButton(onClick = { state.clearText() }) { Icon(Icons.Rounded.Close, stringResource(R.string.action_clear)) }
            }
        }
    }
}

@Composable
private fun FilterRow(filters: List<HomeFilter>, selected: HomeFilter, onSelect: (HomeFilter) -> Unit) {
    val context = LocalContext.current
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 4.dp),
    ) {
        items(filters, key = { it.toString() }) { f ->
            val label = when (f) {
                HomeFilter.All -> stringResource(R.string.filter_all)
                HomeFilter.Favorites -> stringResource(R.string.filter_favorites)
                HomeFilter.Phone -> stringResource(R.string.source_phone)
                HomeFilter.Manual -> stringResource(R.string.filter_manual)
                is HomeFilter.App -> VoipApps.label(context, f.packageName) ?: f.packageName
            }
            FilterChip(
                selected = f == selected,
                onClick = { onSelect(f) },
                label = { Text(label) },
                shape = CircleShape,
                border = null,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = LocalExtraColors.current.card,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                ),
                leadingIcon = {
                    when (f) {
                        HomeFilter.All -> if (f == selected) Icon(Icons.Rounded.Check, null, Modifier.size(FilterChipDefaults.IconSize))
                        HomeFilter.Favorites -> Icon(Icons.Rounded.Star, null, Modifier.size(FilterChipDefaults.IconSize))
                        HomeFilter.Phone -> Icon(Icons.Rounded.Call, null, Modifier.size(FilterChipDefaults.IconSize))
                        HomeFilter.Manual -> Icon(Icons.Rounded.Mic, null, Modifier.size(FilterChipDefaults.IconSize))
                        is HomeFilter.App -> rememberAppIcon(f.packageName)?.let {
                            Image(it, null, Modifier.size(FilterChipDefaults.IconSize).clip(CircleShape))
                        }
                    }
                },
            )
        }
    }
}

// -------------------------------------------------------------------------------------------
// List
// -------------------------------------------------------------------------------------------

@Composable
private fun DayHeader(day: LocalDate) {
    val today = LocalDate.now()
    val label = when (day) {
        today -> stringResource(R.string.day_today)
        today.minusDays(1) -> stringResource(R.string.day_yesterday)
        else -> {
            val pattern = if (day.year == today.year) "EEEE, d MMMM" else "d MMMM yyyy"
            day.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
                .replaceFirstChar { it.titlecase(Locale.getDefault()) }
        }
    }
    Text(
        label,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(start = 28.dp, end = 28.dp, top = 14.dp, bottom = 8.dp),
    )
}

private fun Long.asLocal() = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault())

@Composable
private fun rememberTimeFormatter(): DateTimeFormatter {
    val context = LocalContext.current
    val is24h = android.text.format.DateFormat.is24HourFormat(context)
    return remember(is24h) { DateTimeFormatter.ofPattern(if (is24h) "HH:mm" else "h:mm a", Locale.getDefault()) }
}

fun Recording.displayTitle(unknown: String, manual: String): String =
    title ?: if (source == CallSource.MANUAL) manual else unknown

@Composable
private fun RecordingRow(
    r: Recording,
    index: Int,
    count: Int,
    time: String,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val shape = segmentShape(index, count, outer = CardRadius, inner = 8.dp)
    val dismiss = rememberSwipeToDismissBoxState()
    LaunchedEffect(dismiss.currentValue) {
        if (dismiss.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onDelete()
            // The swipe state is saved per list key; reset it so that "Undo" brings the row back intact.
            dismiss.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }
    val containerColor by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.secondaryContainer else LocalExtraColors.current.card,
        label = "rowColor",
    )
    SwipeToDismissBox(
        state = dismiss,
        enableDismissFromStartToEnd = false,
        gesturesEnabled = !selectionMode,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 1.5.dp),
        backgroundContent = {
            Box(
                Modifier.fillMaxSize().clip(shape).background(MaterialTheme.colorScheme.errorContainer).padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(Icons.Rounded.Delete, stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.onErrorContainer)
            }
        },
    ) {
        Surface(
            color = containerColor,
            shape = shape,
            modifier = Modifier.fillMaxWidth().clip(shape).combinedClickable(onClick = onClick, onLongClick = onLongClick),
        ) {
            Row(Modifier.padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box {
                    CallerAvatar(r.contactName, r.source, r.appPackage, Modifier.sharedAvatar(r.id), ring = containerColor)
                    androidx.compose.animation.AnimatedVisibility(selected, enter = scaleIn(), exit = scaleOut()) {
                        Box(
                            Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onPrimary) }
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    val name = r.displayTitle(stringResource(R.string.unknown_caller), stringResource(R.string.source_manual))
                    val unheard = stringResource(R.string.not_listened)
                    val accent = MaterialTheme.colorScheme.primary
                    Text(
                        buildAnnotatedString {
                            append(name)
                            // The "new" dot follows the last word, also when the name takes two lines.
                            if (!r.listened) withStyle(SpanStyle(color = accent, fontSize = 0.7.em)) { append("\u00A0\u00A0\u25CF") }
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (!r.listened) FontWeight.Bold else FontWeight.Medium,
                        // Long names continue on the next line instead of being cut off.
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { if (!r.listened) stateDescription = unheard },
                    )
                    Spacer(Modifier.height(3.dp))
                    Row {
                        DirectionIcon(r.direction, r.source, Modifier.padding(top = 1.dp))
                        val parts = listOfNotNull(
                            time,
                            Formatters.duration(r.durationMs),
                            if (r.source == CallSource.VOIP) VoipApps.label(context, r.appPackage) else null,
                        )
                        Text(
                            // Breaks only between the parts, never inside "Google Meet".
                            parts.joinToString(" · ") { it.replace(' ', '\u00A0') },
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (r.silent) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Rounded.WarningAmber, stringResource(R.string.silent_warning), tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                IconButton(onClick = onToggleFavorite, enabled = !selectionMode) {
                    Icon(
                        if (r.favorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        stringResource(if (r.favorite) R.string.action_unfavorite else R.string.action_favorite),
                        tint = if (r.favorite) Color(0xFFFFB300) else MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }
    }
}

@Composable
fun DirectionIcon(direction: CallDirection, source: CallSource, modifier: Modifier = Modifier) {
    val extra = LocalExtraColors.current
    val (icon, tint) = when {
        source == CallSource.MANUAL -> Icons.Rounded.Mic to MaterialTheme.colorScheme.onSurfaceVariant
        direction == CallDirection.INCOMING -> Icons.AutoMirrored.Rounded.CallReceived to extra.incoming
        direction == CallDirection.OUTGOING -> Icons.AutoMirrored.Rounded.CallMade to extra.outgoing
        else -> Icons.Rounded.Call to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Icon(icon, null, tint = tint, modifier = modifier.size(16.dp))
    Spacer(Modifier.width(6.dp))
}
