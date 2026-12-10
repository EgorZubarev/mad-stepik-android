package com.example.mad.tictactoe

import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isPlatformPopup
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.CoreMatchers.allOf
import org.hamcrest.CoreMatchers.instanceOf
import org.hamcrest.CoreMatchers.`is`
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private fun choose(spinnerId: Int, value: String) {
        onView(withId(spinnerId)).perform(click())
        onData(allOf(`is`(instanceOf(String::class.java)), `is`(value)))
            .inRoot(isPlatformPopup())
            .perform(click())
    }

    private fun fill(vararg rows: String) {
        rows.joinToString("").forEachIndexed { index, ch ->
            if (ch != '.') choose(MainActivity.SPINNER_IDS[index], ch.toString())
        }
    }

    private fun assertStatus(expected: String) {
        onView(withId(R.id.status)).check(matches(withText(expected)))
    }

    @Test
    fun initial() = assertStatus("")

    @Test
    fun oneX() {
        choose(R.id.spinner11, "X")
        assertStatus("")
    }

    @Test
    fun twoX() {
        choose(R.id.spinner11, "X")
        choose(R.id.spinner12, "X")
        assertStatus("Invalid")
    }

    @Test
    fun wonX() {
        fill("X0X", "0X0", "X0X")
        assertStatus("X won")
    }

    @Test
    fun won0() {
        fill("00X", "0X0", "0XX")
        assertStatus("0 won")
    }

    @Test
    fun draw() {
        fill("00X", "XX0", "0X0")
        assertStatus("Draw")
    }

    @Test
    fun clearingCellRecalculatesStatus() {
        choose(R.id.spinner11, "X")
        choose(R.id.spinner12, "X")
        assertStatus("Invalid")
        choose(R.id.spinner12, "")
        assertStatus("")
    }

    @Test
    fun boardAndStatusSurviveRecreation() {
        fill("X0X", "0X0", "X0X")
        activityRule.scenario.recreate()
        assertStatus("X won")
    }
}
