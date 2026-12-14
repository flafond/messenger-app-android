package org.mesibo.messenger.signedin;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;
import androidx.test.rule.GrantPermissionRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mesibo.messenger.screens.ChatListScreen;
import org.mesibo.messenger.util.AppLauncher;
import org.mesibo.messenger.util.TestSession;

/**
 * The chat list, signed in as the console test user (skipped when none is configured). The app is
 * started from its launcher, so these also cover the signed-in route through StartUpActivity
 * (permissions, then the chat list instead of the welcome screen).
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class ChatListTest {

    // granted up front, so StartUpActivity's permission requests show no system dialogs
    @Rule
    public final GrantPermissionRule permissions = GrantPermissionRule.grant(TestSession.startupPermissions());

    private final ChatListScreen chatList = new ChatListScreen();

    @Before
    public void launchSignedIn() {
        TestSession.signIn();
        AppLauncher.launch();
    }

    @Test
    public void signedInLaunch_showsChatListNotWelcome() {
        chatList.assertDisplayed();
    }

    @Test
    public void menu_opensSettings() {
        chatList.assertDisplayed()
                .openSettings()
                .assertDisplayed(TestSession.SELF_NAME);
    }
}
