package io.github.dkpush.starter.push;

import android.Manifest;
import android.app.*;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import io.github.dkpush.starter.R;
import io.github.dkpush.starter.feature.MainActivity;

public final class Notifications {
    public static final String OPEN = "io.github.dkpush.starter.OPEN";
    public static final String PAYLOAD = "message_data";
    private Notifications() {}

    public static void createChannel(Context c) {
        NotificationChannel channel = new NotificationChannel(c.getString(R.string.channel_id),
            c.getString(R.string.channel_name), NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(c.getString(R.string.channel_description));
        c.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    public static boolean enabled(Context c) {
        NotificationManager manager = c.getSystemService(NotificationManager.class);
        NotificationChannel channel = manager.getNotificationChannel(c.getString(R.string.channel_id));
        return manager.areNotificationsEnabled() && channel != null
            && channel.getImportance() != NotificationManager.IMPORTANCE_NONE;
    }

    public static void show(Context c, PushMessage m) {
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) return;
        if (!enabled(c)) return;
        Bundle data = new Bundle();
        m.data().forEach(data::putString);
        Intent open = new Intent(c, MainActivity.class).setAction(OPEN)
            .setData(new Uri.Builder().scheme("dkpush").authority(c.getPackageName()).appendPath(m.id()).build())
            .putExtra(PAYLOAD, data).putExtra("id", m.id()).putExtra("title", m.title())
            .putExtra("body", m.body()).putExtra("type", m.type()).putExtra("action", m.action())
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent tap = PendingIntent.getActivity(c, 0, open,
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification notice = new Notification.Builder(c, c.getString(R.string.channel_id))
            .setSmallIcon(R.drawable.ic_push).setColor(c.getColor(R.color.accent))
            .setContentTitle(m.title()).setContentText(m.body())
            .setStyle(new Notification.BigTextStyle().bigText(m.body()))
            .setVisibility(Notification.VISIBILITY_PRIVATE).setAutoCancel(true).setContentIntent(tap).build();
        c.getSystemService(NotificationManager.class).notify(m.id(), 1, notice);
    }
}
