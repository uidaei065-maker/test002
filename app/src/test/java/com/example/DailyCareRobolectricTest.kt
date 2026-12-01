package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.DailyRecordRepository
import com.example.data.DateProvider
import com.example.ui.DailyCareScreen
import com.example.ui.DailyCareUiState
import com.example.ui.DailyCareViewModel
import com.example.ui.MedicationSlot
import com.example.ui.theme.SeniorCareTheme
import java.util.Date
import java.util.concurrent.Executor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DailyCareRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: AppDatabase
    private lateinit var repository: DailyRecordRepository

    private val fixedDateProvider = object : DateProvider {
        override fun todayKey(): String = "2026-12-01"
        override fun formatDisplayDate(date: Date): String = "2026년 12월 1일 (화)"
    }

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val directExecutor = Executor { command -> command.run() }
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(directExecutor)
            .setTransactionExecutor(directExecutor)
            .build()
        repository = DailyRecordRepository(database.dailyRecordDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `medication and water state persists across ViewModel recreation`() = runBlocking {
        val firstViewModel = DailyCareViewModel(repository, fixedDateProvider)
        firstViewModel.onToggleMedication(MedicationSlot.MORNING)
        firstViewModel.onToggleMedication(MedicationSlot.DINNER)
        firstViewModel.onAddWaterCup()
        firstViewModel.onAddWaterCup()
        firstViewModel.onAddWaterCup()

        val saved = repository.observeRecord("2026-12-01").first {
            it.morningTaken && it.dinnerTaken && it.waterCups == 3
        }
        assertTrue(saved.morningTaken)
        assertTrue(!saved.lunchTaken)
        assertTrue(saved.dinnerTaken)
        assertEquals(3, saved.waterCups)

        val reopenedViewModel = DailyCareViewModel(repository, fixedDateProvider)
        val restoredState = reopenedViewModel.uiState.first { it is DailyCareUiState.Ready }
            as DailyCareUiState.Ready
        assertTrue(restoredState.morningTaken)
        assertTrue(!restoredState.lunchTaken)
        assertTrue(restoredState.dinnerTaken)
        assertEquals(3, restoredState.waterCups)
    }

    @Test
    fun `senior UI displays date, toggles medication to completed, and increments water count`() {
        val viewModel = DailyCareViewModel(repository, fixedDateProvider)

        composeTestRule.setContent {
            SeniorCareTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                DailyCareScreen(
                    uiState = uiState,
                    onToggleMedication = viewModel::onToggleMedication,
                    onAddWaterCup = viewModel::onAddWaterCup,
                    onRemoveWaterCup = viewModel::onRemoveWaterCup,
                )
            }
        }

        ShadowLooper.idleMainLooper()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("today_date_text")
            .assertIsDisplayed()
            .assertTextContains("2026년 12월 1일 (화)")

        composeTestRule.onNodeWithTag("med_button_morning").assertIsDisplayed()
        composeTestRule.onNodeWithTag("med_button_lunch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("med_button_dinner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("water_count_text").assertTextContains("0잔")

        // Tap morning medication -> verify 복용 완료
        composeTestRule.onNodeWithTag("med_button_morning").performClick()
        ShadowLooper.idleMainLooper()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("복용 완료").assertIsDisplayed()
        composeTestRule.onNodeWithTag("med_summary_badge").assertTextContains("약 3개 중 1개 복용")

        // Tap water add button twice -> verify 2잔
        composeTestRule.onNodeWithTag("water_add_button").performScrollTo().performClick()
        ShadowLooper.idleMainLooper()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("water_count_text").assertTextContains("1잔")

        composeTestRule.onNodeWithTag("water_add_button").performScrollTo().performClick()
        ShadowLooper.idleMainLooper()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("water_count_text").assertTextContains("2잔")

        // Tap undo button -> verify 1잔
        composeTestRule.onNodeWithTag("water_undo_button").performScrollTo().performClick()
        ShadowLooper.idleMainLooper()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("water_count_text").assertTextContains("1잔")
    }
}
