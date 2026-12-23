package bg.evolution.callrecorder.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import bg.evolution.callrecorder.AppGraph
import bg.evolution.callrecorder.core.AudioFormat
import bg.evolution.callrecorder.core.CallDirection
import bg.evolution.callrecorder.core.CallSource
import bg.evolution.callrecorder.data.db.Recording
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Walks through the real activity: start animation, list, player and back, settings. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "bg-w360dp-h800dp-xhdpi")
class AppFlowTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val outDir = File("build/screenshots").apply { mkdirs() }

    @Before
    fun seed() = runBlocking<Unit>(Dispatchers.IO) {
        val graph = AppGraph.get(context)
        graph.settings.resetAll()
        graph.settings.setOnboardingDone(true)
        graph.database.clearAllTables()
        graph.repository.insert(
            Recording(
                uri = "file:///none/1.m4a", fileName = "1.m4a", format = AudioFormat.M4A, sizeBytes = 2_400_000,
                startedAt = System.currentTimeMillis() - 60_000, durationMs = 312_000, source = CallSource.VOIP,
                appPackage = "com.viber.voip", direction = CallDirection.INCOMING, contactName = "Мария Иванова",
                waveform = ByteArray(600) { (it % 200).toByte() },
            ),
        )
    }

    private fun shot(scenario: ActivityScenario<MainActivity>, name: String) = scenario.onActivity { a ->
        val v = a.window.decorView
        val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(bmp))
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun waitForText(text: String) = compose.waitUntil(20_000) {
        compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
    }

    @Test
    fun introThenListThenPlayerAndBack() {
        val intent = Intent(context, MainActivity::class.java).setAction(Intent.ACTION_MAIN)
        ActivityScenario.launch<MainActivity>(intent).use { scenario ->
            waitForText("Записи")
            waitForText("Мария Иванова")
            compose.mainClock.autoAdvance = false
            compose.onNodeWithText("Мария Иванова", substring = true).performClick()
            // Let the player load, then look at the middle of the transition.
            repeat(12) { i ->
                compose.mainClock.advanceTimeBy(32)
                Thread.sleep(30)
                if (i in setOf(4, 7)) shot(scenario, "30-transition-$i")
            }
            compose.mainClock.autoAdvance = true
            waitForText("Изрязване")
            compose.waitForIdle()
            shot(scenario, "31-flow-player")
            compose.onNodeWithContentDescription("Назад").performClick()
            waitForText("Записи")
            compose.onNodeWithContentDescription("Настройки").performClick()
            waitForText("Главен ключ")
            compose.waitForIdle()
            shot(scenario, "32-flow-settings")
        }
    }
}
