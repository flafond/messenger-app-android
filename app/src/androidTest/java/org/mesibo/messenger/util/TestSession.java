package org.mesibo.messenger.util;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import android.Manifest;
import android.content.Context;
import android.os.Build;
import android.text.TextUtils;

import androidx.test.platform.app.InstrumentationRegistry;

import com.mesibo.api.Mesibo;
import com.mesibo.api.MesiboSelfProfile;
import com.mesibo.uihelper.MesiboPermissions;

import org.mesibo.messenger.AppConfig;
import org.mesibo.messenger.SampleAPI;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A signed-in session for tests, without going through the login screen (which would need the
 * real backend and a verification code).
 *
 * The session belongs to a test user created in the mesibo console; its token is passed in as an
 * instrumentation argument (mesiboToken), which app/build.gradle reads from local.properties.
 * Without it, signed-in tests are skipped.
 *
 * Each test still starts from a fresh install (Test Orchestrator + clearPackageData), so the app
 * process has started signed out; signIn() then does what the app does after a real login.
 */
public final class TestSession {

    /** Set as the test user's name, so the tests don't depend on what the console holds. */
    public static final String SELF_NAME = "Espresso Tester";

    private static final String ARG_TOKEN = "mesiboToken";

    private TestSession() {
    }

    /** Skips the calling test (and the rest of its class's setup) when no test user is configured. */
    public static void assumeConfigured() {
        assumeTrue("No mesibo test user: set mesibo.testToken in local.properties"
                        + " (see CLAUDE.md, Tests). Signed-in tests are skipped.",
                !TextUtils.isEmpty(arg(ARG_TOKEN)));
    }

    /**
     * Signs in as the test user: the same steps as SampleAPI.parseResponse after a successful
     * login (save the token, then reset and start mesibo), run on the main thread like the app.
     */
    public static void signIn() {
        assumeConfigured();
        final boolean[] started = {false};
        runOnMainSync(() -> {
            AppConfig.getConfig().token = arg(ARG_TOKEN);
            AppConfig.save();
            Mesibo.reset();
            started[0] = SampleAPI.startMesibo(true);
        });
        assertTrue("mesibo did not start: is mesibo.testToken valid for app id org.mesibo.messenger?",
                started[0]);

        // asserted here, on the test thread: an assertion failing on the main thread would crash
        // the app instead of failing the test
        final MesiboSelfProfile[] self = {null};
        runOnMainSync(() -> self[0] = Mesibo.getSelfProfile());
        assertNotNull("No self profile after signing in", self[0]);
        runOnMainSync(() -> {
            self[0].setName(SELF_NAME);
            self[0].save();
        });
        skipFullScreenCallPrompt();
    }

    /**
     * Runtime permissions the signed-in start asks for (UIManager.requestPermissions), so they can
     * be granted up front with GrantPermissionRule instead of tapping system dialogs.
     */
    public static String[] startupPermissions() {
        List<String> permissions = new ArrayList<>(Arrays.asList(MesiboPermissions.requiredPermissions()));
        if (Build.VERSION.SDK_INT >= 33)
            permissions.add(Manifest.permission.POST_NOTIFICATIONS);
        return permissions.toArray(new String[0]);
    }

    /** The one-time "Show incoming calls" dialog in UIManager.requestFullScreenCalls. */
    private static void skipFullScreenCallPrompt() {
        targetContext().getSharedPreferences("mesibo_prompts", Context.MODE_PRIVATE)
                .edit().putBoolean("fullscreen_calls_asked", true).commit();
    }

    private static String arg(String name) {
        return InstrumentationRegistry.getArguments().getString(name);
    }

    private static void runOnMainSync(Runnable r) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(r);
    }

    private static Context targetContext() {
        return InstrumentationRegistry.getInstrumentation().getTargetContext();
    }
}
