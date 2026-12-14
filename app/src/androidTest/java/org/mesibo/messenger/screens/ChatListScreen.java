package org.mesibo.messenger.screens;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.openActionBarOverflowOrOptionsMenu;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.espresso.ViewInteraction;
import androidx.test.platform.app.InstrumentationRegistry;

/**
 * The chat list: mesibo ui's user list (mesibo_fragment_userlist.xml), a RecyclerView. The SDK
 * fills it on its own background thread, which Espresso cannot wait for, so tests don't look for
 * particular rows (that was flaky).
 */
public class ChatListScreen {

    public static final String MENU_SETTINGS = "Settings"; // app's res/menu/messaging_activity_menu.xml

    private final ViewInteraction list = onView(withId(com.mesibo.messaging.R.id.mesibo_list));

    public ChatListScreen assertDisplayed() {
        list.check(matches(isDisplayed()));
        // signed in, so the welcome screen was never shown
        onView(withText(WelcomeScreen.GET_STARTED)).check(doesNotExist());
        return this;
    }

    public SettingsScreen openSettings() {
        openActionBarOverflowOrOptionsMenu(InstrumentationRegistry.getInstrumentation().getTargetContext());
        onView(withText(MENU_SETTINGS)).perform(click());
        return new SettingsScreen();
    }
}
