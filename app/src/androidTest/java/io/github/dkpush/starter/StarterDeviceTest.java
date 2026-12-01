package io.github.dkpush.starter;

import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import io.github.dkpush.starter.feature.TapRouter;
import io.github.dkpush.starter.identity.Installation;
import io.github.dkpush.starter.push.*;
import io.github.dkpush.starter.server.Registration;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** Run on a fresh configuration-free debug install. All identifiers below are test fixtures. */
@RunWith(AndroidJUnit4.class)
public class StarterDeviceTest {
    private final Context c = InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Test public void starterWithoutFirebaseHasChannel() {
        assertFalse(StarterApp.firebaseReady(c));
        assertNotNull(c.getSystemService(NotificationManager.class).getNotificationChannel(c.getString(R.string.channel_id)));
    }
    @Test public void accountSwitchRotationAndLogoutPreserveInstallationAndRejectOldResult() {
        Installation.setMember(c,null);
        Registration guest = Installation.snapshot(c,Installation.revision(c),"fixture-1");
        Installation.finish(c,guest.revision(),"registered","issued");
        Installation.setMember(c,"example");
        assertNull(Installation.snapshot(c,guest.revision(),"old"));
        Registration member = Installation.snapshot(c,Installation.revision(c),"fixture-2");
        assertEquals(guest.installationId(),member.installationId());
        assertEquals("issued",member.serverId());
        assertEquals("example",member.memberId());
        assertTrue(member.revision() > guest.revision());
        Installation.finish(c,guest.revision(),"registered","wrong");
        Installation.setMember(c,null);
        Registration logout = Installation.snapshot(c,Installation.revision(c),"fixture-2");
        assertNull(logout.memberId());
        assertEquals("issued",logout.serverId());
    }
    @Test public void postingAndReplacingOneMessageUsesOneNotification() throws Exception {
        NotificationManager manager = c.getSystemService(NotificationManager.class);
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            InstrumentationRegistry.getInstrumentation().getUiAutomation()
                .grantRuntimePermission(c.getPackageName(), android.Manifest.permission.POST_NOTIFICATIONS);
        }
        String id = "device-notification";
        try {
            for (String title : new String[]{"First", "Replacement"}) {
                Notifications.show(c, new PushMessage(id, "notice", title, "Body", "open_message",
                    java.util.Collections.emptyMap()));
            }
            android.service.notification.StatusBarNotification[] active = {};
            for (int attempt = 0; attempt < 30; attempt++) {
                active = manager.getActiveNotifications();
                if (active.length == 1 && "Replacement".contentEquals(
                        active[0].getNotification().extras.getCharSequence(android.app.Notification.EXTRA_TITLE, ""))) break;
                Thread.sleep(100);
            }
            assertEquals(1,active.length);
            assertEquals(id,active[0].getTag());
            assertEquals("Replacement",active[0].getNotification().extras.getString(android.app.Notification.EXTRA_TITLE));
            assertNotNull(active[0].getNotification().contentIntent);
        } finally {
            manager.cancel(id,1);
        }
    }
    @Test public void launcherDisplaysMixedMessageAndReturnsHomeForUnknownAction() {
        Intent launch = new Intent(c, io.github.dkpush.starter.feature.MainActivity.class)
            .setAction(Intent.ACTION_MAIN).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra("body", "Mixed test body").putExtra("id", "example");
        try (androidx.test.core.app.ActivityScenario<io.github.dkpush.starter.feature.MainActivity> scenario =
                 androidx.test.core.app.ActivityScenario.launch(launch)) {
            scenario.onActivity(activity -> {
                android.widget.TextView detail = activity.findViewById(R.id.detail);
                assertTrue(detail.getText().toString().contains("Mixed test body"));
                activity.startActivity(new Intent(activity, activity.getClass())
                    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("body","unused").putExtra("action","unknown"));
            });
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(activity -> assertEquals(android.view.View.GONE,
                activity.findViewById(R.id.detail).getVisibility()));
        }
    }
    @Test public void localAndSystemClicksUseSameSafeAction() {
        Intent system = new Intent(Intent.ACTION_MAIN).putExtra("body","system data").putExtra("id","42");
        assertEquals("42",TapRouter.messageToOpen(c,system).id());
        assertNull(TapRouter.messageToOpen(c,system.putExtra("action","unknown")));
        Intent local = new Intent(Notifications.OPEN).putExtra(Notifications.PAYLOAD,new Bundle())
            .putExtra("action","open_message").putExtra("title","Local").putExtra("id","local-id");
        assertEquals("local-id",TapRouter.messageToOpen(c,local).id());
        assertNull(TapRouter.messageToOpen(c,new Intent(Intent.ACTION_MAIN)));
    }
}
