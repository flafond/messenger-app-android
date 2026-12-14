package org.mesibo.messenger.screens;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.allOf;

import androidx.test.espresso.ViewInteraction;

/**
 * The welcome screen shown on a fresh install (mesibo uihelper's WelcomeActivity, configured by
 * UIManager.launchWelcome). Ids come from the SDK's layout, mesibo_welcome.xml.
 */
public class WelcomeScreen {

    // set by the app in UIManager.launchWelcome
    public static final String TITLE = "Messaging & Calls in your apps";
    public static final String GET_STARTED = "Get Started";
    public static final String GITHUB_URL = "https://github.com/mesibo";

    private final ViewInteraction title = onView(withId(com.mesibo.uihelper.R.id.title));
    private final ViewInteraction getStartedButton = onView(withId(com.mesibo.uihelper.R.id.button));
    private final ViewInteraction gitHubButton = onView(withId(com.mesibo.uihelper.R.id.github));

    public WelcomeScreen assertDisplayed() {
        title.check(matches(allOf(isDisplayed(), withText(TITLE))));
        getStartedButton.check(matches(allOf(isDisplayed(), withText(GET_STARTED))));
        return this;
    }

    public LoginScreen tapGetStarted() {
        getStartedButton.perform(click());
        return new LoginScreen();
    }

    /** Opens GITHUB_URL in a browser; stub ACTION_VIEW with Espresso-Intents in tests. */
    public WelcomeScreen tapGitHub() {
        gitHubButton.perform(click());
        return this;
    }
}
