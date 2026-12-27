package ru.kruchinina.morseapp

import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TranslatorScreenTest {
    @get:Rule
    val rule = ActivityScenarioRule(TranslatorActivity::class.java)

    private fun translate(text: String) {
        onView(withId(R.id.etInput)).perform(replaceText(text))
        closeSoftKeyboard()
        onView(withId(R.id.btnTranslate)).perform(scrollTo(), click())
    }

    @Test
    fun textToMorse() {
        translate("Привет мир")
        onView(withId(R.id.tvResult)).check(matches(withText(".--. .-. .. .-- . - / -- .. .-.")))
    }

    @Test
    fun morseToText() {
        translate("... --- ...")
        onView(withId(R.id.tvResult)).check(matches(withText("СОС")))
        onView(withId(R.id.rbEnglish)).perform(scrollTo(), click())
        onView(withId(R.id.btnTranslate)).perform(scrollTo(), click())
        onView(withId(R.id.tvResult)).check(matches(withText("SOS")))
    }

    @Test
    fun emptyInput() {
        translate("   ")
        onView(withId(R.id.tvMessage)).check(matches(withText(R.string.empty_input)))
    }

    @Test
    fun unknownSymbols() {
        translate("цена 5 $")
        onView(withId(R.id.tvMessage)).check(matches(withText("Нет в азбуке: $")))
    }

    @Test
    fun soundWithoutCode() {
        translate("$")
        onView(withId(R.id.btnSound)).perform(scrollTo(), click())
        onView(withId(R.id.btnVibration)).perform(scrollTo(), click())
        onView(withId(R.id.tvMessage)).check(matches(withText(R.string.nothing_to_play)))
    }

    @Test
    fun resultSurvivesRotation() {
        translate("да")
        rule.scenario.recreate()
        onView(withId(R.id.tvResult)).check(matches(withText("-.. .-")))
    }
}
