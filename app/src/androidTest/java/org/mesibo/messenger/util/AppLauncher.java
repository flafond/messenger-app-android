package org.mesibo.messenger.util;

import android.content.Context;
import android.content.Intent;

import androidx.test.platform.app.InstrumentationRegistry;

import org.mesibo.messenger.StartUpActivity;

/**
 * Starts the app the way the home-screen launcher does.
 *
 * The launcher activity, StartUpActivity, is a trampoline that routes to the next screen and
 * finishes itself, so it is not launched with ActivityScenario (which expects the activity it
 * launched to stay alive). Espresso waits for the screen it routes to, so no sleep is needed.
 */
public final class AppLauncher {

    private AppLauncher() {
    }

    /** Signed out: opens on the welcome screen. */
    public static void launch() {
        start(launcherIntent());
    }

    /**
     * Signed out: opens straight on the login screen, skipping the welcome screen. This is the
     * app's own route after a sign-out (StartUpActivity.SKIPTOUR), so tests of the login screen
     * don't depend on the welcome screen.
     */
    public static void launchToLogin() {
        Intent intent = launcherIntent();
        intent.putExtra(StartUpActivity.SKIPTOUR, true);
        start(intent);
    }

    private static Intent launcherIntent() {
        Context context = targetContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (intent == null)
            throw new IllegalStateException("No launcher activity for " + context.getPackageName());
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return intent;
    }

    private static void start(Intent intent) {
        targetContext().startActivity(intent);
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }

    private static Context targetContext() {
        return InstrumentationRegistry.getInstrumentation().getTargetContext();
    }
}
