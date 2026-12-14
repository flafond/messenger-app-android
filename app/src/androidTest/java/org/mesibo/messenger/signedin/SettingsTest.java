package org.mesibo.messenger.signedin;

import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.Intents.intending;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasData;

import static org.hamcrest.Matchers.allOf;

import android.app.Activity;
import android.app.Instrumentation.ActivityResult;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.rule.IntentsRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mesibo.messenger.AppSettings.SettingsActivity;
import org.mesibo.messenger.screens.SettingsScreen;
import org.mesibo.messenger.util.TestSession;

/**
 * The app's Settings screen, signed in as the console test user (skipped when none is configured).
 * SettingsActivity is an ordinary activity, so unlike the StartUp trampoline it is launched
 * directly with ActivityScenario, which can also recreate it.
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class SettingsTest {

    @Rule
    public final IntentsRule intents = new IntentsRule();

    private final SettingsScreen settings = new SettingsScreen();
    private ActivityScenario<SettingsActivity> scenario;

    @Before
    public void openSettingsSignedIn() {
        TestSession.signIn();
        // the privacy policy opens a browser: stub it
        intending(hasAction(Intent.ACTION_VIEW)).respondWith(new ActivityResult(Activity.RESULT_OK, null));

        scenario = ActivityScenario.launch(SettingsActivity.class);
        settings.assertDisplayed(TestSession.SELF_NAME);
    }

    @After
    public void close() {
        if (scenario != null)
            scenario.close();
    }

    @Test
    public void showsDefaults() {
        settings.assertMessageNotifications(true)
                .assertTheme(SettingsScreen.THEME_SYSTEM);
    }

    @Test
    public void messageNotificationsOff_isKeptWhenScreenIsRecreated() {
        settings.toggleMessageNotifications()
                .assertMessageNotifications(false);

        // the switch is set from the saved value when the screen is built again
        scenario.recreate();

        settings.assertMessageNotifications(false);
    }

    @Test
    public void chooseTheme_showsChosenTheme() {
        settings.chooseTheme(SettingsScreen.THEME_DARK)
                .assertTheme(SettingsScreen.THEME_DARK);
    }

    @Test
    public void logout_asksFirst_andCancelKeepsSettingsOpen() {
        settings.tapLogout()
                .assertLogoutConfirmationShown()
                .cancelLogout()
                .assertDisplayed(TestSession.SELF_NAME);
    }

    @Test
    public void about_replacesSettings_andBackReturns() {
        settings.openAbout()
                .backFromAbout()
                .assertDisplayed(TestSession.SELF_NAME);
    }

    @Test
    public void privacyPolicy_opensInBrowser() {
        settings.tapPrivacyPolicy();

        intended(allOf(hasAction(Intent.ACTION_VIEW), hasData(SettingsScreen.PRIVACY_URL)));
    }
}
