package bg.evolution.callrecorder.ui

import androidx.test.core.app.ApplicationProvider
import bg.evolution.callrecorder.AppGraph
import bg.evolution.callrecorder.core.AudioFormat
import bg.evolution.callrecorder.core.CallSource
import bg.evolution.callrecorder.data.db.Recording
import bg.evolution.callrecorder.ui.home.HomeFilter
import bg.evolution.callrecorder.ui.home.HomeUiState
import bg.evolution.callrecorder.ui.home.HomeViewModel
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HomeViewModelTest {
    private val graph by lazy { AppGraph.get(ApplicationProvider.getApplicationContext()) }
    private val collecting = CoroutineScope(Dispatchers.Default)
    private lateinit var vm: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        runBlocking(Dispatchers.IO) { graph.database.clearAllTables() }
        vm = HomeViewModel(graph)
        collecting.launch { vm.state.collect {} }
    }

    @After
    fun tearDown() {
        collecting.cancel()
        Dispatchers.resetMain()
    }

    private fun add(name: String, source: CallSource, pkg: String? = null): Long = runBlocking {
        graph.repository.insert(
            Recording(
                uri = "file:///none/$name.m4a", fileName = "$name.m4a", format = AudioFormat.M4A, sizeBytes = 10,
                startedAt = System.currentTimeMillis(), durationMs = 1_000, source = source, appPackage = pkg, contactName = name,
                waveform = ByteArray(2_000),
            ),
        )
    }

    private fun await(check: (HomeUiState) -> Boolean): HomeUiState = runBlocking { withTimeout(20_000) { vm.state.first(check) } }
    private fun names(s: HomeUiState) = s.sections.flatMap { it.items }.map { it.contactName }

    @Test
    fun filtersAndSearchByMessengerName() {
        add("Мария", CallSource.VOIP, "com.viber.voip")
        add("Георги", CallSource.PHONE)
        await { it.totalCount == 2 }
        vm.setFilter(HomeFilter.Phone)
        assertThat(names(await { it.filter == HomeFilter.Phone })).containsExactly("Георги")
        vm.setFilter(HomeFilter.All)
        vm.setQuery("viber")
        assertThat(names(await { s -> names(s).size == 1 && s.filter == HomeFilter.All })).containsExactly("Мария")
    }

    @Test
    fun deletedRecordingsHideAtOnceAndCanComeBackUntilCommitted() {
        val a = add("А", CallSource.PHONE)
        add("Б", CallSource.PHONE)
        await { it.totalCount == 2 }
        val batch = vm.requestDelete(setOf(a))
        assertThat(names(await { it.totalCount == 1 })).containsExactly("Б")
        vm.undoDelete(batch)
        await { it.totalCount == 2 }

        // Leaving the screen commits whatever is still waiting for "Undo".
        vm.requestDelete(setOf(a))
        vm.commitDelete()
        runBlocking { withTimeout(20_000) { graph.repository.recordings.first { it.size == 1 } } }
        assertThat(names(await { it.totalCount == 1 })).containsExactly("Б")
    }
}
