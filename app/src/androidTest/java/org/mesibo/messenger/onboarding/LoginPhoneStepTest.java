package org.mesibo.messenger.onboarding;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mesibo.messenger.screens.LoginScreen;
import org.mesibo.messenger.util.AppLauncher;

/**
 * The phone step of login: checks that run on the device only. Each test starts signed out on the
 * login screen (the app's skip-welcome route).
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class LoginPhoneStepTest {

    private final LoginScreen login = new LoginScreen();

    @Before
    public void openLogin() {
        AppLauncher.launchToLogin();
        login.assertPhoneStepDisplayed();
    }

    @Test
    public void emptyPhone_showsErrorAndStaysOnPhoneStep() {
        login.tapContinue()
                .assertPhoneError(LoginScreen.INVALID_PHONE)
                .assertPhoneStepDisplayed();
    }

    @Test
    public void typingAfterError_clearsError() {
        login.tapContinue()
                .assertPhoneError(LoginScreen.INVALID_PHONE)
                .enterPhone("5550100")
                .assertNoPhoneError();
    }
}
