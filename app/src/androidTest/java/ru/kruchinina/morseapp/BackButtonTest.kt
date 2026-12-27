package ru.kruchinina.morseapp

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackButtonTest {
    @get:Rule
    val rule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun backFromEveryScreen() {
        for (button in listOf(R.id.btnTranslator, R.id.btnReference, R.id.btnAbout)) {
            onView(withId(button)).perform(click())
            onView(withId(R.id.btnBack)).perform(click())
            onView(withId(button)).check(matches(isDisplayed()))
        }
    }
}
