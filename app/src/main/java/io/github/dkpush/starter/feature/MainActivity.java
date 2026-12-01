package io.github.dkpush.starter.feature;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.WindowInsets;
import android.widget.TextView;
import io.github.dkpush.starter.R;
import io.github.dkpush.starter.StarterApp;
import io.github.dkpush.starter.identity.Installation;
import io.github.dkpush.starter.push.Notifications;
import io.github.dkpush.starter.push.PushMessage;
import io.github.dkpush.starter.server.SyncWorker;

public final class MainActivity extends Activity {
    private final SharedPreferences.OnSharedPreferenceChangeListener observer = (prefs, key) -> render();

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.main);
        if (Build.VERSION.SDK_INT >= 35) {
            findViewById(R.id.page).setOnApplyWindowInsetsListener((v, insets) -> {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return insets;
            });
        }
        findViewById(R.id.manage).setOnClickListener(v -> managePermission());
        findViewById(R.id.sync).setOnClickListener(v -> SyncWorker.enqueue(this));
        showTap(getIntent());
        if (saved == null) SyncWorker.enqueue(this);
    }

    @Override protected void onResume() {
        super.onResume();
        Installation.preferences(this).registerOnSharedPreferenceChangeListener(observer);
        render();
    }
    @Override protected void onPause() {
        Installation.preferences(this).unregisterOnSharedPreferenceChangeListener(observer);
        super.onPause();
    }
    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        showTap(intent);
    }

    private void showTap(Intent intent) {
        PushMessage m = TapRouter.messageToOpen(this, intent);
        TextView detail = findViewById(R.id.detail);
        detail.setVisibility(m == null ? View.GONE : View.VISIBLE);
        if (m != null) detail.setText(getString(R.string.opened, m.title(), m.body()));
    }

    private void managePermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
                && (!getPreferences(MODE_PRIVATE).getBoolean("asked", false)
                || shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS))) {
            getPreferences(MODE_PRIVATE).edit().putBoolean("asked", true).apply();
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            return;
        }
        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
        startActivity(intent);
    }

    private String row(int label, int value) {
        return getString(R.string.row, getString(label), getString(value));
    }

    private void render() {
        SharedPreferences p = Installation.preferences(this);
        boolean firebase = StarterApp.firebaseReady(this);
        int server = switch (p.getString("status", "pending")) {
            case "registered" -> R.string.registered;
            case "retry" -> R.string.retry;
            case "rejected" -> R.string.rejected;
            default -> R.string.waiting;
        };
        if (getString(R.string.registration_url).isEmpty()) server = R.string.unconfigured;
        ((TextView)findViewById(R.id.status)).setText(String.join("\n",
            row(R.string.firebase, firebase ? R.string.configured : R.string.unconfigured),
            row(R.string.token, p.contains("token") ? R.string.available : R.string.waiting),
            row(R.string.server, server),
            row(R.string.permission, Notifications.enabled(this) ? R.string.allowed : R.string.blocked)));
        findViewById(R.id.sync).setEnabled(firebase);
    }
}
