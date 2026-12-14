package org.mesibo.messenger.screens;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withHint;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.startsWith;
import static org.mesibo.messenger.util.AdapterViewMatchers.withAdapterCount;

import android.widget.ListView;

import androidx.test.espresso.DataInteraction;
import androidx.test.espresso.ViewInteraction;

/**
 * The country picker that the login screen's country field opens (mesibo uihelper's CountryPicker):
 * an AlertDialog holding a search field and a ListView backed by an ArrayAdapter of Strings, one
 * per country, formatted "Name  +code" (e.g. "Zimbabwe  +263").
 *
 * Rows are reached with onData(), which matches the adapter's data and scrolls the row into view
 * itself, so a country far down the list needs no manual scrolling. onView() would only see the
 * rows that happen to be on screen.
 */
public class CountryPickerDialog {

    // MesiboLoginOptions defaults (the app does not override them)
    public static final String TITLE = "Select country";
    public static final String SEARCH_HINT = "Search";

    public CountryPickerDialog assertDisplayed() {
        onView(withText(TITLE)).inRoot(isDialog()).check(matches(isDisplayed()));
        return this;
    }

    public CountryPickerDialog search(String query) {
        onView(withHint(SEARCH_HINT)).inRoot(isDialog())
                .perform(typeText(query), closeSoftKeyboard());
        return this;
    }

    /** Taps the row for this country; the dialog closes and the login screen gets "+code". */
    public LoginScreen choose(String countryName) {
        country(countryName).perform(click());
        return new LoginScreen();
    }

    public CountryPickerDialog assertListed(String countryName) {
        country(countryName).check(matches(isDisplayed()));
        return this;
    }

    /** How many rows the (possibly filtered) list holds. */
    public CountryPickerDialog assertCount(int count) {
        countryList().check(matches(withAdapterCount(count)));
        return this;
    }

    /** The dialog is gone from every window, not just hidden. */
    public static void assertClosed() {
        onView(withText(TITLE)).check(doesNotExist());
    }

    private static DataInteraction country(String countryName) {
        // the adapter holds Strings: match the data, not the row view
        return onData(allOf(instanceOf(String.class), startsWith(countryName + " ")))
                .inAdapterView(isAssignableFrom(ListView.class))
                .inRoot(isDialog());
    }

    private static ViewInteraction countryList() {
        return onView(isAssignableFrom(ListView.class)).inRoot(isDialog());
    }
}
