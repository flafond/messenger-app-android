package org.mesibo.messenger.screens;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.allOf;
import static org.mesibo.messenger.util.TextInputLayoutMatchers.hasError;
import static org.mesibo.messenger.util.TextInputLayoutMatchers.hasNoError;

import androidx.test.espresso.ViewInteraction;

/**
 * The phone login (registration) screen: mesibo uihelper's LoginActivity. It has two steps in one
 * layout (mesibo_login.xml): the phone step, then the verification-code step, whose views are
 * in the hierarchy but GONE until the phone number is submitted.
 *
 * Submitting a non-empty number calls the real backend (SampleAPI.login), so tests only submit
 * input that the screen rejects locally.
 */
public class LoginScreen {

    // MesiboLoginOptions defaults (the app does not override them)
    public static final String PHONE_TITLE = "Enter your phone number";
    public static final String PHONE_BUTTON = "Continue";
    public static final String INVALID_PHONE = "Please enter a valid phone number";

    private final ViewInteraction title = onView(withId(com.mesibo.uihelper.R.id.title));
    private final ViewInteraction countryField = onView(withId(com.mesibo.uihelper.R.id.country));
    private final ViewInteraction phoneLayout = onView(withId(com.mesibo.uihelper.R.id.phone_layout));
    private final ViewInteraction phoneField = onView(withId(com.mesibo.uihelper.R.id.phone));
    private final ViewInteraction codeLayout = onView(withId(com.mesibo.uihelper.R.id.code_layout));
    private final ViewInteraction button = onView(withId(com.mesibo.uihelper.R.id.button));

    public LoginScreen assertPhoneStepDisplayed() {
        title.check(matches(allOf(isDisplayed(), withText(PHONE_TITLE))));
        phoneField.check(matches(isDisplayed()));
        button.check(matches(allOf(isDisplayed(), withText(PHONE_BUTTON))));

        // present in the hierarchy but not displayed: the code step comes later
        codeLayout.check(matches(withEffectiveVisibility(GONE)));
        // not in the hierarchy at all: the welcome screen is no longer the one in view
        onView(withText(WelcomeScreen.GET_STARTED)).check(doesNotExist());
        return this;
    }

    public LoginScreen enterPhone(String phone) {
        phoneField.perform(clearText(), typeText(phone), closeSoftKeyboard());
        return this;
    }

    public LoginScreen tapContinue() {
        button.perform(click());
        return this;
    }

    public CountryPickerDialog openCountryPicker() {
        countryField.perform(click());
        return new CountryPickerDialog().assertDisplayed();
    }

    /** The country field shows the dialing code, e.g. "+263". */
    public LoginScreen assertCountryCode(int code) {
        countryField.check(matches(withText("+" + code)));
        return this;
    }

    public LoginScreen assertPhoneError(String error) {
        phoneLayout.check(matches(hasError(error)));
        return this;
    }

    public LoginScreen assertNoPhoneError() {
        phoneLayout.check(matches(hasNoError()));
        return this;
    }
}
