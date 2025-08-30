package khw315.diceritain

import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.IdlingRegistry
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import khw315.diceritain.ui.detail.DetailActivity
import khw315.diceritain.ui.auth.login.LoginActivity
import khw315.diceritain.utils.EspressoIdlingResource
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumentation tests covering the login flow and navigation to detail stories.
 */
@LargeTest
@RunWith(AndroidJUnit4::class)
class LoginActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(LoginActivity::class.java)

    @Before
    fun setUp() {
        IdlingRegistry.getInstance().register(EspressoIdlingResource.countingIdlingResource)
    }

    @After
    fun tearDown() {
        IdlingRegistry.getInstance().unregister(EspressoIdlingResource.countingIdlingResource)
    }

    @Test
    fun login_and_logout_flow() {
        performLogin()

        // Check if RecyclerView is displayed and can scroll.
        onView(withId(R.id.rvStory))
            .check(matches(isDisplayed()))
            .perform(RecyclerViewActions.scrollToPosition<RecyclerView.ViewHolder>(10))

        // Navigate to settings and log out.
        onView(withId(R.id.navigation_settings)).perform(click())
        onView(withId(R.id.button_logout))
            .check(matches(isDisplayed()))
            .perform(click())

        // After logout the login screen should be visible again.
        onView(withId(R.id.loginButton)).check(matches(isDisplayed()))
    }

    @Test
    fun load_detail_story_Success() {
        performLogin()

        // Check if RecyclerView is displayed and click the first item to open detail.
        Intents.init()
        onView(withId(R.id.rvStory)).perform(
            RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(0, click())
        )
        intended(hasComponent(DetailActivity::class.java.name))
    }

    /**
     * Performs the login flow using the hardcoded credentials.
     */
    private fun performLogin() {
        // Input Email and Password.
        onView(withId(R.id.ed_login_email)).perform(
            typeText(TEST_EMAIL),
            closeSoftKeyboard()
        )
        onView(withId(R.id.ed_login_password)).perform(
            replaceText(TEST_PASSWORD),
            closeSoftKeyboard()
        )

        // Verify input and proceed with login.
        onView(withId(R.id.ed_login_email)).check(matches(withText(TEST_EMAIL)))
        onView(withId(R.id.ed_login_password)).check(matches(withText(TEST_PASSWORD)))

        onView(withId(R.id.loginButton)).perform(click())
        onView(withText(R.string.next))
            .check(matches(isDisplayed()))
            .perform(click())
    }

    companion object {
        private const val TEST_EMAIL = "test@fafr.my"
        private const val TEST_PASSWORD = "Password123"
    }
}

