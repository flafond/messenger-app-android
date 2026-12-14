package org.mesibo.messenger.util;

import android.content.Context;
import android.content.Intent;

import androidx.test.platform.app.InstrumentationRegistry;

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

    public static void launch() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (intent == null)
            throw new IllegalStateException("No launcher activity for " + context.getPackageName());
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }
}
