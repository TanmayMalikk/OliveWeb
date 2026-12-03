package com.olive.app

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Looper
import androidx.lifecycle.ViewModelProvider
import androidx.work.Configuration
import androidx.work.WorkManager
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.olive.app.data.account.AccountRole
import com.olive.app.data.account.CoverType
import com.olive.app.notification.OliveNotificationManager
import com.olive.app.support.TestAndroidKeyStore
import com.olive.app.ui.users.shared.navigation.SessionScreen
import com.olive.app.ui.users.shared.navigation.SessionViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.security.Security

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w412dp-h915dp")
class OliveActivityLifecycleDeepTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private var keysHandle: AutoCloseable? = null

    @Before
    fun setUp() {
        Security.removeProvider("AndroidKeyStore")
        keysHandle = TestAndroidKeyStore.install()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId("1:123:android:abc")
                    .setApiKey("test-key")
                    .setProjectId("test-proj")
                    .build(),
            )
        }
        runCatching { WorkManager.getInstance(context) }.onFailure {
            WorkManager.initialize(context, Configuration.Builder().build())
        }
    }

    @After
    fun tearDown() {
        keysHandle?.close()
        Security.removeProvider("AndroidKeyStore")
    }

    @Test
    fun helperPredicatesAndLauncherWorkCorrectly() {
        assertTrue(shouldBlankRecentPreview(protectionEnabled = true, sensitive = true))
        assertFalse(shouldBlankRecentPreview(protectionEnabled = true, sensitive = false))
        assertFalse(shouldBlankRecentPreview(protectionEnabled = false, sensitive = true))

        assertTrue(shouldApplyTaskIdentity(null, CoverType.FITNESS, AccountRole.USER))
        assertFalse(shouldApplyTaskIdentity(CoverType.NEWS to AccountRole.USER, CoverType.NEWS, AccountRole.USER))
        assertTrue(shouldApplyTaskIdentity(CoverType.NEWS to AccountRole.USER, CoverType.FITNESS, AccountRole.USER))

        assertTrue(shouldRequestNotifications(enabled = true, asked = false, granted = false))
        assertFalse(shouldRequestNotifications(enabled = true, asked = true, granted = false))
        assertFalse(shouldRequestNotifications(enabled = true, asked = false, granted = true))

        assertTrue(shouldOpenLocationSettings(asked = true, fineRationale = false, coarseRationale = false))
        assertFalse(shouldOpenLocationSettings(asked = false, fineRationale = false, coarseRationale = false))
        assertFalse(shouldOpenLocationSettings(asked = true, fineRationale = true, coarseRationale = false))

        val launcher = Robolectric.buildActivity(OliveLauncher::class.java).setup()
        assertTrue(launcher.get().isFinishing)
    }

    @Test
    fun aCoverSavedAfterOnStopUpdatesTheLauncherAlias() {
        val controller = Robolectric.buildActivity(OliveActivity::class.java).setup()
        val activity = controller.get()
        val state = ViewModelProvider(activity)[SessionViewModel::class.java].runtime.state
        state.screen = SessionScreen.Cover
        val fitness = ComponentName(activity, "${activity.packageName}.FitnessLauncher")
        val news = ComponentName(activity, "${activity.packageName}.NewsLauncher")
        val manager = activity.packageManager
        controller.pause().stop()
        try {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, manager.getComponentEnabledSetting(fitness))

            state.coverType = CoverType.NEWS
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, manager.getComponentEnabledSetting(fitness))
            assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, manager.getComponentEnabledSetting(news))
        } finally {
            controller.destroy()
        }
    }

    @Test
    fun oliveActivityLifecycleCreatesTransitionsAndTearsDownCleanly() {
        val intent = Intent(context, OliveActivity::class.java)
            .putExtra(OliveNotificationManager.EXTRA_INCOMING_CALL_ID, "call-1")
            .putExtra(OliveNotificationManager.EXTRA_INCOMING_CALL_CALLER_ID, "caller-1")
            .putExtra(OliveNotificationManager.EXTRA_INCOMING_CALL_NAME, "Sam")

        val controller = Robolectric.buildActivity(OliveActivity::class.java, intent)
            .create()
            .start()
            .resume()
        val activity = controller.get()
        activity.onUserInteraction()
        activity.onUserLeaveHint()
        controller.newIntent(Intent(context, OliveActivity::class.java))
        controller.pause().stop().destroy()
    }

    @Test
    fun enablingScreenshotBlockerProtectsSafeAppAndScreenshotQuickExitsToCover() {
        val controller = Robolectric.buildActivity(OliveActivity::class.java).setup()
        val activity = controller.get()
        try {
            val vm = ViewModelProvider(activity)[SessionViewModel::class.java]
            val loadDeadline = System.nanoTime() + 5_000_000_000L
            while (vm.busy && System.nanoTime() < loadDeadline) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                Thread.sleep(5)
            }
            val uid = "user-1"
            vm.runtime.enrollment = com.olive.app.security.DeviceEnrollment(uid, "", AccountRole.USER)
            vm.runtime.state.accountRole = AccountRole.USER
            vm.runtime.pinAuthorizedUid = uid
            vm.runtime.pinAuthorizedEpoch = vm.runtime.epoch
            vm.runtime.state.screen = SessionScreen.Safe
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            assertEquals(SessionScreen.Safe, vm.screen)

            com.olive.app.security.ScreenCapturePreferences.setEnabled(activity, uid, true)
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            val secureFlag = android.view.WindowManager.LayoutParams.FLAG_SECURE
            assertTrue(
                "flags=${activity.window.attributes.flags} enabled=${com.olive.app.security.ScreenCapturePreferences.enabled(activity, vm.coverAccountId)} coverAccountId=${vm.coverAccountId} screen=${vm.screen} sensitive=${vm.sensitive} busy=${vm.busy} blackout=${vm.privacyBlackout}",
                (activity.window.attributes.flags and secureFlag) != 0,
            )

            vm.captureDetected("Screenshot")
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            assertEquals(SessionScreen.Cover, vm.screen)
            assertFalse(vm.privacyBlackout)
            assertTrue((activity.window.attributes.flags and secureFlag) == 0)
        } finally {
            com.olive.app.security.ScreenCapturePreferences.store(activity).edit().clear().commit()
            controller.destroy()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
        }
    }
}
