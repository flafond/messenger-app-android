package org.mesibo.messenger.util;

import android.view.View;
import android.widget.AdapterView;

import androidx.test.espresso.matcher.BoundedMatcher;

import org.hamcrest.Description;
import org.hamcrest.Matcher;

/** Matchers for AdapterViews (ListView, Spinner, ...), whose rows are data, not child views. */
public final class AdapterViewMatchers {

    private AdapterViewMatchers() {
    }

    /**
     * The adapter holds exactly this many items. Counting the AdapterView's children would only
     * count the rows currently laid out on screen.
     */
    public static Matcher<View> withAdapterCount(final int expected) {
        return new BoundedMatcher<View, AdapterView>(AdapterView.class) {
            @Override
            public void describeTo(Description description) {
                description.appendText("AdapterView with adapter item count: ").appendValue(expected);
            }

            @Override
            protected boolean matchesSafely(AdapterView view) {
                return view.getAdapter() != null && view.getAdapter().getCount() == expected;
            }
        };
    }
}
