package org.mesibo.messenger.util;

import android.view.View;

import androidx.annotation.Nullable;
import androidx.test.espresso.matcher.BoundedMatcher;

import com.google.android.material.textfield.TextInputLayout;

import org.hamcrest.Description;
import org.hamcrest.Matcher;

import java.util.Objects;

/**
 * Matchers for Material's TextInputLayout. Espresso's hasErrorText() only reads EditText.getError(),
 * but a TextInputLayout shows its error itself (setError on the layout), so it needs its own matcher.
 */
public final class TextInputLayoutMatchers {

    private TextInputLayoutMatchers() {
    }

    /** The layout shows exactly this error text. */
    public static Matcher<View> hasError(final String expected) {
        return new BoundedMatcher<View, TextInputLayout>(TextInputLayout.class) {
            @Override
            public void describeTo(Description description) {
                description.appendText("TextInputLayout with error: ").appendValue(expected);
            }

            @Override
            protected boolean matchesSafely(TextInputLayout layout) {
                return Objects.equals(expected, text(layout.getError()));
            }
        };
    }

    /** The layout shows no error. */
    public static Matcher<View> hasNoError() {
        return new BoundedMatcher<View, TextInputLayout>(TextInputLayout.class) {
            @Override
            public void describeTo(Description description) {
                description.appendText("TextInputLayout with no error");
            }

            @Override
            protected boolean matchesSafely(TextInputLayout layout) {
                CharSequence error = layout.getError();
                return error == null || error.length() == 0;
            }
        };
    }

    @Nullable
    private static String text(@Nullable CharSequence s) {
        return s == null ? null : s.toString();
    }
}
