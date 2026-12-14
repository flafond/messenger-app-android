package org.mesibo.messenger.onboarding;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mesibo.messenger.screens.WelcomeScreen;
import org.mesibo.messenger.util.AppLauncher;

/**
 * First run of the app, before sign-in. App data is cleared before each test
 * (clearPackageData in app/build.gradle), so the app always starts signed out.
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class OnboardingTest {

    @Before
    public void launchApp() {
        AppLauncher.launch();
    }

    @Test
    public void freshInstall_showsWelcomeScreen() {
        new WelcomeScreen().assertDisplayed();
    }

    @Test
    public void getStarted_opensPhoneLogin() {
        new WelcomeScreen()
                .assertDisplayed()
                .tapGetStarted()
                .assertPhoneStepDisplayed();
    }
}
