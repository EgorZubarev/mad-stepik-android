package com.example.mad.texteditor

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private fun type(text: String) {
        onView(withId(R.id.editText)).perform(typeText(text))
    }

    private fun press(buttonId: Int) {
        onView(withId(buttonId)).perform(click())
    }

    private fun assertText(viewId: Int, expected: String) {
        onView(withId(viewId)).check(matches(withText(expected)))
    }

    private fun assertWords(expected: Int) = assertText(R.id.stats_view, expected.toString())

    private fun assertUnsaved() = assertText(R.id.unsaved_changes_view, "Unsaved changes")

    private fun assertSaved() = assertText(R.id.unsaved_changes_view, "All changes saved")

    @Test
    fun initialState() {
        assertText(R.id.editText, "")
        assertWords(0)
        assertSaved()
    }

    @Test
    fun onCreate() {
        type("Hello World!!!")
        assertWords(2)
        assertUnsaved()
    }

    @Test
    fun savedChanges() {
        type("Hello World!!!")
        assertWords(2)
        press(R.id.save_button)
        assertSaved()
    }

    @Test
    fun unsavedChanges() {
        type("Hello World!!!")
        assertWords(2)
        press(R.id.save_button)
        type("Hello World!!!!")
        assertUnsaved()
    }

    @Test
    fun loadChanges() {
        type("Hello World!!!")
        assertWords(2)
        press(R.id.save_button)
        type("Hello World!!!!")
        assertUnsaved()
        press(R.id.load_button)
        assertText(R.id.editText, "Hello World!!!")
        assertSaved()
    }

    @Test
    fun statChanges() {
        type("Hello World!!!")
        assertWords(2)
        type(" Hello cruel World!!!")
        assertWords(5)
        press(R.id.clear_button)
        type("Hello!!!")
        assertWords(1)
    }

    @Test
    fun clearTest() {
        type("Hello World!!!")
        press(R.id.clear_button)
        assertText(R.id.editText, "")
        type("World!!!")
        press(R.id.clear_button)
        assertText(R.id.editText, "")
    }

    @Test
    fun reloadTest() {
        type("Hello World!!!")
        press(R.id.save_button)
        assertSaved()
        press(R.id.clear_button)
        type("Hello Cruel World!!!")
        assertUnsaved()
        press(R.id.save_button)
        assertSaved()
        press(R.id.clear_button)
        type("!!!")
        assertUnsaved()
        press(R.id.load_button)
        assertText(R.id.editText, "Hello Cruel World!!!")
    }

    @Test
    fun stressStatsTest() {
        type("Hello?World,fsda,qwer&reqw*fdsa!!!")
        press(R.id.save_button)
        assertSaved()
        assertWords(6)
    }

    @Test
    fun stressStatsTestRussian() {
        onView(withId(R.id.editText)).perform(
            replaceText("Не сразу Москва строилась, но строилась быстро. Всё будет очень хорошо, правда?")
        )
        press(R.id.save_button)
        assertSaved()
        assertWords(12)
    }

    @Test
    fun stateSurvivesRecreation() {
        type("Hello World!!!")
        press(R.id.save_button)
        type(" More")
        activityRule.scenario.recreate()
        assertText(R.id.editText, "Hello World!!! More")
        assertWords(3)
        assertUnsaved()
        press(R.id.load_button)
        assertText(R.id.editText, "Hello World!!!")
        assertSaved()
    }
}
