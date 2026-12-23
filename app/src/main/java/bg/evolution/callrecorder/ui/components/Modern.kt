package bg.evolution.callrecorder.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import bg.evolution.callrecorder.R
import bg.evolution.callrecorder.ui.theme.LocalExtraColors

/** Corner radius of cards and list groups everywhere in the app. */
val CardRadius = 28.dp

/** A card on the page: white in light themes, raised grey in dark ones. */
@Composable
fun AppCard(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(CardRadius), content: @Composable () -> Unit) {
    Surface(
        color = LocalExtraColors.current.card,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = shape,
        modifier = modifier.fillMaxWidth(),
        content = content,
    )
}

/** The top bars blend into the page and turn into a card once something scrolls under them. */
@Composable
fun appBarColors(): TopAppBarColors = TopAppBarDefaults.topAppBarColors(
    containerColor = MaterialTheme.colorScheme.background,
    scrolledContainerColor = LocalExtraColors.current.card,
)

/** The one-line top bar of every inner screen. */
@Composable
fun AppTopBar(
    title: String,
    onBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.action_back)) }
        },
        actions = actions,
        colors = appBarColors(),
        scrollBehavior = scrollBehavior,
    )
}

/**
 * The app's main switch as a round power key. It animates only at the moment it is pressed:
 * nothing keeps moving (and using battery) while the screen is just open.
 */
@Composable
fun PowerButton(
    on: Boolean,
    onToggle: (Boolean) -> Unit,
    container: Color,
    content: Color,
    halo: Color,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
) {
    val haptics = LocalHapticFeedback.current
    val label = stringResource(R.string.set_auto_record)
    val wave = remember { Animatable(1f) }
    var shown by remember { mutableStateOf(on) }
    LaunchedEffect(on) {
        if (shown != on) {
            shown = on
            wave.snapTo(0f)
            wave.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
    }
    val bg by animateColorAsState(container, label = "powerBg")
    val fg by animateColorAsState(content, label = "powerFg")
    Box(
        modifier
            .size(size)
            .drawBehind {
                val r = this.size.minDimension / 2
                drawCircle(halo.copy(alpha = 0.16f), r)
                val p = wave.value
                if (p < 1f) drawCircle(halo.copy(alpha = (1f - p) * 0.55f), r * (0.75f + 0.55f * p), style = Stroke(3.dp.toPx()))
            }
            .toggleable(
                value = on,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = size / 2),
                role = Role.Switch,
            ) {
                haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                onToggle(it)
            }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(size * 0.76f).background(bg, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.PowerSettingsNew, null, tint = fg, modifier = Modifier.size(size * 0.38f))
        }
    }
}

// ---- shared elements: the caller's picture travels from the list into the player -----------------

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransition = staticCompositionLocalOf<SharedTransitionScope?> { null }
val LocalScreenTransition = compositionLocalOf<AnimatedVisibilityScope?> { null }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedAvatar(recordingId: Long): Modifier {
    val shared = LocalSharedTransition.current ?: return this
    val screen = LocalScreenTransition.current ?: return this
    return with(shared) {
        this@sharedAvatar.sharedBounds(rememberSharedContentState("avatar-$recordingId"), screen)
    }
}
