package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActivityType
import com.example.data.CampusFitRepository
import com.example.data.DEFAULT_DAILY_GOAL_MINUTES
import com.example.data.DateUtils
import com.example.data.MinutesValidationResult
import com.example.data.validateWholeMinutes
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusFitTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CampusFitTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var repository: CampusFitRepository
    private var fakeNowMillis: Long = 0L

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(CampusFitRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        repository = CampusFitRepository(context)
        fakeNowMillis = Calendar.getInstance(TimeZone.getDefault()).apply {
            set(2026, Calendar.DECEMBER, 31, 10, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun `initial state starts empty with 30 minute goal and 7 zero days`() {
        val vm = CampusFitViewModel(repository) { fakeNowMillis }
        val state = vm.uiState.value

        assertEquals(DEFAULT_DAILY_GOAL_MINUTES, state.dailyGoalMinutes)
        assertEquals(0, state.todayActiveMinutes)
        assertEquals(0, state.todayWaterMl)
        assertTrue(state.todayEntries.isEmpty())
        assertEquals(7, state.weekDays.size)
        assertEquals(0, state.weekTotalMinutes)
        assertTrue(state.weekDays.all { it.totalMinutes == 0 })
        assertFalse(state.canUndoWaterToday)
    }

    @Test
    fun `walking 12 plus badminton 18 reaches 30 and deleting walk leaves 18`() {
        val vm = CampusFitViewModel(repository) { fakeNowMillis }

        val walkResult = vm.logActivity(ActivityType.WALKING, "12")
        assertTrue(walkResult is MinutesValidationResult.Valid)
        fakeNowMillis += 60_000L
        val badmintonResult = vm.logActivity(ActivityType.BADMINTON, "18")
        assertTrue(badmintonResult is MinutesValidationResult.Valid)

        val afterAdd = vm.uiState.value
        assertEquals(30, afterAdd.todayActiveMinutes)
        assertEquals(1.0f, afterAdd.progressFraction, 0.0001f)
        assertEquals(2, afterAdd.todayEntries.size)

        val walkEntry = afterAdd.todayEntries.first { it.type == ActivityType.WALKING }
        vm.deleteActivity(walkEntry.id)

        val afterDelete = vm.uiState.value
        assertEquals(18, afterDelete.todayActiveMinutes)
        assertEquals(0.6f, afterDelete.progressFraction, 0.0001f)
        assertEquals(1, afterDelete.todayEntries.size)
        assertEquals(ActivityType.BADMINTON, afterDelete.todayEntries.first().type)

        // Undo delete restores walk entry and total returns to 30
        vm.undoDeleteActivity()
        assertEquals(30, vm.uiState.value.todayActiveMinutes)
        assertEquals(2, vm.uiState.value.todayEntries.size)
    }

    @Test
    fun `two water taps then undo leaves 250 mL`() {
        val vm = CampusFitViewModel(repository) { fakeNowMillis }

        vm.addWater()
        vm.addWater()
        assertEquals(500, vm.uiState.value.todayWaterMl)
        assertEquals(2, vm.uiState.value.todayWaterCount)

        vm.undoLastWaterToday()
        assertEquals(250, vm.uiState.value.todayWaterMl)
        assertEquals(1, vm.uiState.value.todayWaterCount)

        vm.undoLastWaterToday()
        assertEquals(0, vm.uiState.value.todayWaterMl)
        assertFalse(vm.uiState.value.canUndoWaterToday)

        // Extra undo does nothing and never goes negative
        vm.undoLastWaterToday()
        assertEquals(0, vm.uiState.value.todayWaterMl)
    }

    @Test
    fun `active total above goal shows actual total while ring caps at 100 percent`() {
        val vm = CampusFitViewModel(repository) { fakeNowMillis }
        vm.logActivity(ActivityType.GYM, "45")

        val state = vm.uiState.value
        assertEquals(45, state.todayActiveMinutes)
        assertEquals(30, state.dailyGoalMinutes)
        assertEquals(1.0f, state.progressFraction, 0.0001f)
    }

    @Test
    fun `whole minute validator accepts 1 to 1440 and rejects invalid inputs`() {
        assertEquals(MinutesValidationResult.Valid(1), validateWholeMinutes("1"))
        assertEquals(MinutesValidationResult.Valid(1440), validateWholeMinutes("1440"))
        assertEquals(MinutesValidationResult.Valid(15), validateWholeMinutes(" 15 "))

        assertEquals(MinutesValidationResult.Empty, validateWholeMinutes(""))
        assertEquals(MinutesValidationResult.Empty, validateWholeMinutes("   "))
        assertEquals(MinutesValidationResult.NotWholeNumber, validateWholeMinutes("12.5"))
        assertEquals(MinutesValidationResult.NotWholeNumber, validateWholeMinutes("-5"))
        assertEquals(MinutesValidationResult.NotWholeNumber, validateWholeMinutes("10m"))
        assertEquals(MinutesValidationResult.OutOfRange, validateWholeMinutes("0"))
        assertEquals(MinutesValidationResult.OutOfRange, validateWholeMinutes("1441"))
        assertEquals(MinutesValidationResult.OutOfRange, validateWholeMinutes("99999999999"))
    }

    @Test
    fun `data persists across ViewModel recreation and clears on confirmed clear`() {
        val vm1 = CampusFitViewModel(repository) { fakeNowMillis }
        vm1.updateDailyGoal("45")
        vm1.logActivity(ActivityType.CYCLING, "20")
        vm1.addWater()

        // Simulate app relaunch / rotation with a fresh ViewModel reading SharedPreferences
        val vm2 = CampusFitViewModel(CampusFitRepository(context)) { fakeNowMillis }
        assertEquals(45, vm2.uiState.value.dailyGoalMinutes)
        assertEquals(20, vm2.uiState.value.todayActiveMinutes)
        assertEquals(250, vm2.uiState.value.todayWaterMl)

        vm2.clearAllData()
        val vm3 = CampusFitViewModel(CampusFitRepository(context)) { fakeNowMillis }
        assertEquals(DEFAULT_DAILY_GOAL_MINUTES, vm3.uiState.value.dailyGoalMinutes)
        assertEquals(0, vm3.uiState.value.todayActiveMinutes)
        assertEquals(0, vm3.uiState.value.todayWaterMl)
        assertTrue(vm3.uiState.value.todayEntries.isEmpty())
    }

    @Test
    fun `midnight date refresh rolls today forward while keeping yesterday in week view`() {
        val vm = CampusFitViewModel(repository) { fakeNowMillis }
        val day1Key = DateUtils.toDateKey(fakeNowMillis)
        vm.logActivity(ActivityType.WALKING, "15")
        vm.addWater()

        // Advance clock to next local calendar day
        val nextDay = Calendar.getInstance(TimeZone.getDefault()).apply {
            timeInMillis = fakeNowMillis
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 5)
        }
        fakeNowMillis = nextDay.timeInMillis
        val refreshed = vm.refreshDateIfNeeded()
        assertTrue(refreshed)

        val state = vm.uiState.value
        assertEquals(0, state.todayActiveMinutes)
        assertEquals(0, state.todayWaterMl)
        assertEquals(15, state.weekTotalMinutes)
        val yesterday = state.weekDays.first { it.dateKey == day1Key }
        assertEquals(15, yesterday.totalMinutes)
        assertEquals(250, yesterday.totalWaterMl)
        // Undo water today must NOT remove yesterday's drink
        vm.undoLastWaterToday()
        assertEquals(250, vm.uiState.value.weekDays.first { it.dateKey == day1Key }.totalWaterMl)
    }

    @Test
    fun `compose UI journey logs 12 walk plus 18 badminton, deletes walk, water twice then undo`() {
        val vm = CampusFitViewModel(repository) { fakeNowMillis }
        composeTestRule.setContent {
            CampusFitTheme {
                CampusFitApp(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()

        // Log 12 minutes walking
        composeTestRule.onNodeWithTag("today_scroll_list")
            .performScrollToNode(hasTestTag("log_activity_button"))
        composeTestRule.onNodeWithTag("log_activity_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("activity_chip_walking").performClick()
        composeTestRule.onNodeWithTag("minutes_input").performTextInput("12")
        composeTestRule.onNodeWithTag("save_activity_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(12, vm.uiState.value.todayActiveMinutes)

        // Log 18 minutes badminton -> total 30
        composeTestRule.onNodeWithTag("today_scroll_list")
            .performScrollToNode(hasTestTag("log_activity_button"))
        composeTestRule.onNodeWithTag("log_activity_button").performClick()
        composeTestRule.waitForIdle()
        // First test invalid inline input stays open
        composeTestRule.onNodeWithTag("minutes_input").performTextInput("0")
        composeTestRule.onNodeWithTag("save_activity_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("minutes_error_text", useUnmergedTree = true).assertIsDisplayed()

        // Now save valid 18 badminton
        composeTestRule.onNodeWithTag("activity_chip_badminton").performClick()
        composeTestRule.onNodeWithTag("minutes_input").performTextClearance()
        composeTestRule.onNodeWithTag("minutes_input").performTextInput("18")
        composeTestRule.onNodeWithTag("save_activity_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("today_scroll_list")
            .performScrollToNode(hasTestTag("activity_progress_ring"))
        composeTestRule.onNodeWithText("30 / 30 min", substring = false).assertIsDisplayed()
        composeTestRule.onNodeWithText("Goal reached", substring = false).assertIsDisplayed()

        // Delete the walk entry -> leaves 18, test Snackbar Undo -> restores 30
        val walkEntry = vm.uiState.value.todayEntries.first { it.type == ActivityType.WALKING }
        composeTestRule.onNodeWithTag("today_scroll_list")
            .performScrollToNode(hasTestTag("activity_entry_row_walking_12"))
        composeTestRule.onNodeWithTag("delete_entry_${walkEntry.id}").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(
            hasText("Undo") and hasClickAction() and !hasTestTag("undo_water_button"),
        ).performClick()
        composeTestRule.waitForIdle()
        assertEquals(30, vm.uiState.value.todayActiveMinutes)

        // Delete the walk entry again and let Snackbar dismiss -> leaves 18
        val walkEntryAgain = vm.uiState.value.todayEntries.first { it.type == ActivityType.WALKING }
        composeTestRule.onNodeWithTag("today_scroll_list")
            .performScrollToNode(hasTestTag("activity_entry_row_walking_12"))
        composeTestRule.onNodeWithTag("delete_entry_${walkEntryAgain.id}").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(12_000L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("today_scroll_list")
            .performScrollToNode(hasTestTag("activity_progress_ring"))
        composeTestRule.onNodeWithText("18 / 30 min", substring = false).assertIsDisplayed()

        // Tap +250 mL twice then Undo -> leaves 250 mL
        composeTestRule.onNodeWithTag("today_scroll_list")
            .performScrollToNode(hasTestTag("add_water_button"))
        composeTestRule.onNodeWithTag("add_water_button").performClick()
        composeTestRule.onNodeWithTag("add_water_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("today_water_total").assertTextEquals("500 mL")

        composeTestRule.onNodeWithTag("undo_water_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("today_water_total").assertTextEquals("250 mL")

        // Switch to Week tab -> shows 18 min weekly total and selected day water 250 mL
        composeTestRule.onNodeWithTag("nav_tab_week").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("week_total_value").assertIsDisplayed().assertTextEquals("18 min")
        composeTestRule.onNodeWithTag("week_scroll_list")
            .performScrollToNode(hasTestTag("week_selected_day_card"))
        composeTestRule.onNodeWithText("Water: 250 mL", substring = false).assertIsDisplayed()
    }
}
