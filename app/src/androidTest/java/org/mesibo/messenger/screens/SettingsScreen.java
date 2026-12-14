package org.mesibo.messenger.screens;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isNotChecked;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.allOf;

import androidx.test.espresso.ViewInteraction;

import org.mesibo.messenger.R;

/**
 * The app's own Settings screen: SettingsActivity hosting BasicSettingsFragment
 * (res/layout/fragment_basic_settings.xml), so its ids are the app's R.id.
 */
public class SettingsScreen {

    public static final String PRIVACY_URL = "https://mesibo.com/terms-of-use/";
    public static final String LOGOUT_TITLE = "Log out?";
    public static final String THEME_TITLE = "Theme";
    public static final String THEME_SYSTEM = "System default";
    public static final String THEME_DARK = "Dark";

    private final ViewInteraction selfName = onView(withId(R.id.set_self_user_name));
    private final ViewInteraction notifyMessages = onView(withId(R.id.set_notify_messages));
    private final ViewInteraction themeRow = onView(withId(R.id.set_theme_layout));
    private final ViewInteraction themeValue = onView(withId(R.id.set_theme_value));

    public SettingsScreen assertDisplayed(String selfUserName) {
        selfName.check(matches(allOf(isDisplayed(), withText(selfUserName))));
        notifyMessages.check(matches(isDisplayed()));
        return this;
    }

    // -- notifications switch --

    public SettingsScreen toggleMessageNotifications() {
        notifyMessages.perform(click());
        return this;
    }

    public SettingsScreen assertMessageNotifications(boolean on) {
        notifyMessages.check(matches(on ? isChecked() : isNotChecked()));
        return this;
    }

    // -- theme: a bottom sheet of plain text rows (MesiboDialogs, sheet = true), not an AdapterView,
    //    so rows are found with onView() in the dialog's window --

    public SettingsScreen chooseTheme(String themeName) {
        themeRow.perform(click());
        onView(withText(THEME_TITLE)).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(themeName)).inRoot(isDialog()).perform(click());
        return this;
    }

    public SettingsScreen assertTheme(String themeName) {
        themeValue.check(matches(withText(themeName)));
        return this;
    }

    // -- logout: confirmation dialog only; confirming would call the backend --

    public SettingsScreen tapLogout() {
        onView(withId(R.id.set_logout_layout)).perform(click());
        return this;
    }

    public SettingsScreen assertLogoutConfirmationShown() {
        onView(withText(LOGOUT_TITLE)).inRoot(isDialog()).check(matches(isDisplayed()));
        return this;
    }

    public SettingsScreen cancelLogout() {
        // the negative button, whatever its label
        onView(withId(android.R.id.button2)).inRoot(isDialog()).perform(click());
        onView(withText(LOGOUT_TITLE)).check(doesNotExist());
        return this;
    }

    // -- links and sub-screens --

    public SettingsScreen tapPrivacyPolicy() {
        onView(withId(R.id.privacy_policy_layout)).perform(click());
        return this;
    }

    public SettingsScreen openAbout() {
        onView(withId(R.id.set_about_layout)).perform(click());
        onView(withId(R.id.version)).check(matches(isDisplayed()));
        // replaced, not just covered: the settings rows left the hierarchy
        selfName.check(doesNotExist());
        return this;
    }

    public SettingsScreen backFromAbout() {
        pressBack();
        onView(withId(R.id.version)).check(doesNotExist());
        return this;
    }
}
