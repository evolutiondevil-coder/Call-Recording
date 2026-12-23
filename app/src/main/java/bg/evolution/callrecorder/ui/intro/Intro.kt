package bg.evolution.callrecorder.ui.intro

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bg.evolution.callrecorder.R
import bg.evolution.callrecorder.ui.components.AppLogo
import bg.evolution.callrecorder.update.UpdateState
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** How long the start animation lasts (it is also the time given to the update check). */
const val INTRO_MS = 2_000L

/**
 * The start animation: the logo springs in with a calm pulse behind it while the app checks
 * GitHub for a new version. Calls [onFinished] after [INTRO_MS].
 */
@Composable
fun IntroScreen(update: UpdateState, checking: Boolean, onFinished: () -> Unit) {
    val logoScale = remember { Animatable(0.6f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val exit = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        launch { logoAlpha.animateTo(1f, tween(380)) }
        launch { logoScale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow)) }
        launch {
            delay(350)
            textAlpha.animateTo(1f, tween(450))
        }
        delay(INTRO_MS - 300)
        exit.animateTo(0f, tween(300, easing = FastOutSlowInEasing))
        onFinished()
    }

    val pulse = rememberInfiniteTransition(label = "pulse")
    val ring by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "ring")
    val wave by pulse.animateFloat(0f, 2 * PI.toFloat(), infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "wave")
    val primary = MaterialTheme.colorScheme.primary

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = exit.value }
            .background(
                Brush.radialGradient(
                    listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), MaterialTheme.colorScheme.background),
                    radius = 1400f,
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
                // Two rings spreading out like sound.
                Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = logoAlpha.value }) {
                    listOf(ring, (ring + 0.5f) % 1f).forEach { p ->
                        drawCircle(
                            color = primary.copy(alpha = (1f - p) * 0.35f),
                            radius = size.minDimension / 2 * (0.5f + 0.5f * p),
                            style = Stroke(width = 3.dp.toPx()),
                        )
                    }
                }
                AppLogo(
                    120.dp,
                    Modifier.graphicsLayer {
                        scaleX = logoScale.value; scaleY = logoScale.value; alpha = logoAlpha.value
                    },
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.graphicsLayer { alpha = textAlpha.value },
            )
            Spacer(Modifier.height(18.dp))
            // A small moving sound wave.
            Canvas(Modifier.width(120.dp).height(28.dp).graphicsLayer { alpha = textAlpha.value }) {
                val bars = 15
                val step = size.width / bars
                for (i in 0 until bars) {
                    val v = 0.25f + 0.75f * ((sin(wave + i * 0.55f) + 1f) / 2f)
                    val h = size.height * v
                    drawLine(
                        primary,
                        Offset(i * step + step / 2, (size.height - h) / 2),
                        Offset(i * step + step / 2, (size.height + h) / 2),
                        strokeWidth = step * 0.5f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    )
                }
            }
        }
        val status = when {
            update is UpdateState.Downloading || update is UpdateState.ReadyToInstall -> stringResource(R.string.intro_update_found)
            update is UpdateState.UpToDate -> stringResource(R.string.intro_up_to_date)
            checking -> stringResource(R.string.intro_checking)
            else -> null
        }
        if (status != null) {
            Row(
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 40.dp).graphicsLayer { alpha = textAlpha.value },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val icon = when (update) {
                    is UpdateState.UpToDate -> Icons.Rounded.CheckCircle
                    is UpdateState.Downloading, is UpdateState.ReadyToInstall -> Icons.Rounded.NewReleases
                    else -> Icons.Rounded.SystemUpdate
                }
                Icon(icon, null, tint = primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(status, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** "A new version is available. Install it now?" — with download progress until it's ready. */
@Composable
fun UpdatePromptDialog(state: UpdateState, onInstall: () -> Unit, onLater: () -> Unit) {
    val release = when (state) {
        is UpdateState.Downloading -> state.release
        is UpdateState.ReadyToInstall -> state.release
        else -> return
    }
    AlertDialog(
        onDismissRequest = onLater,
        icon = { Icon(Icons.Rounded.SystemUpdate, null) },
        title = { Text(stringResource(R.string.update_prompt_title), textAlign = TextAlign.Center) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.update_prompt_text, release.version))
                if (state is UpdateState.Downloading) {
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(progress = { state.progress }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(R.string.update_downloading, (state.progress * 100).toInt()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onInstall, enabled = state is UpdateState.ReadyToInstall) {
                Text(stringResource(R.string.action_install))
            }
        },
        dismissButton = { TextButton(onClick = onLater) { Text(stringResource(R.string.action_later)) } },
    )
}
