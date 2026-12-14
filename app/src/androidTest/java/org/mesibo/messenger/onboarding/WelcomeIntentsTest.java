package org.mesibo.messenger.onboarding;

import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.Intents.intending;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasData;

import static org.hamcrest.Matchers.allOf;

import android.app.Activity;
import android.app.Instrumentation.ActivityResult;
import android.content.Intent;

import androidx.test.espresso.intent.rule.IntentsRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.mesibo.uihelper.LoginActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mesibo.messenger.screens.WelcomeScreen;
import org.mesibo.messenger.util.AppLauncher;

/**
 * What the welcome screen launches, checked with Espresso-Intents. IntentsRule records every
 * intent the app sends while a test runs; intending() stubs the ones that would leave the app.
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class WelcomeIntentsTest {

    // runs before @Before, so intents are recorded from the app's launch on
    @Rule
    public final IntentsRule intents = new IntentsRule();

    private final WelcomeScreen welcome = new WelcomeScreen();

    @Before
    public void launchApp() {
        // nothing in these tests should open a browser
        intending(hasAction(Intent.ACTION_VIEW))
                .respondWith(new ActivityResult(Activity.RESULT_OK, null));
        AppLauncher.launch();
        welcome.assertDisplayed();
    }

    @Test
    public void getStarted_launchesLoginActivity() {
        welcome.tapGetStarted();

        intended(hasComponent(LoginActivity.class.getName()));
    }

    @Test
    public void gitHub_opensMesiboGitHubInBrowser() {
        welcome.tapGitHub();

        intended(allOf(hasAction(Intent.ACTION_VIEW), hasData(WelcomeScreen.GITHUB_URL)));
        // the browser was stubbed, so the welcome screen is still the one in view
        welcome.assertDisplayed();
    }
}
