package org.mesibo.messenger.onboarding;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mesibo.messenger.screens.CountryPickerDialog;
import org.mesibo.messenger.screens.LoginScreen;
import org.mesibo.messenger.util.AppLauncher;

/**
 * The login screen's country picker: the app's one AdapterView (a ListView in a dialog), so the
 * place onData() is used. Picking a country changes only local state; nothing is sent.
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class LoginCountryPickerTest {

    private final LoginScreen login = new LoginScreen();

    @Before
    public void openLogin() {
        AppLauncher.launchToLogin();
        login.assertPhoneStepDisplayed();
    }

    @Test
    public void chooseCountryOffScreen_setsItsDialingCode() {
        // the last row: onData() scrolls the list to it
        login.openCountryPicker()
                .choose("Zimbabwe")
                .assertCountryCode(263);

        CountryPickerDialog.assertClosed();
    }

    @Test
    public void search_filtersListToMatchingCountries() {
        login.openCountryPicker()
                .search("Japan")
                .assertCount(1)
                .assertListed("Japan")
                .choose("Japan")
                .assertCountryCode(81);
    }
}
