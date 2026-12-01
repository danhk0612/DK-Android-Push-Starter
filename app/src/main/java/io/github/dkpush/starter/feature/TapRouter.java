package io.github.dkpush.starter.feature;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import java.util.HashMap;
import java.util.Map;
import io.github.dkpush.starter.push.Notifications;
import io.github.dkpush.starter.push.PushMessage;

/** Launcher extras are untrusted. Only dispatch explicit, display-only actions. */
public final class TapRouter {
    private TapRouter() {}

    public static PushMessage messageToOpen(Context c, Intent intent) {
        boolean local = Notifications.OPEN.equals(intent.getAction());
        Bundle extras = local ? intent.getBundleExtra(Notifications.PAYLOAD) : intent.getExtras();
        if (extras == null) return null;
        Map<String,String> data = new HashMap<>();
        for (String key : extras.keySet()) {
            Object value = extras.get(key);
            if (value instanceof String && !key.startsWith("google.") && !key.startsWith("gcm.")) {
                data.put(key, (String) value);
            }
        }
        PushMessage message;
        if (local) {
            String id = intent.getStringExtra("id");
            String title = intent.getStringExtra("title");
            if (id == null || title == null) return null;
            message = new PushMessage(id, intent.getStringExtra("type"), title,
                intent.getStringExtra("body"), intent.getStringExtra("action"), data);
        } else {
            message = AppMessages.decode(c, data, intent.getStringExtra("google.message_id"), null, null);
        }
        return message != null && "open_message".equals(message.action()) ? message : null;
    }
}
