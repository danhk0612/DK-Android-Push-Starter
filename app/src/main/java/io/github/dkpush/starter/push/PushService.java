package io.github.dkpush.starter.push;

import androidx.annotation.NonNull;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import io.github.dkpush.starter.feature.AppMessages;
import io.github.dkpush.starter.identity.Installation;
import io.github.dkpush.starter.server.SyncWorker;

public final class PushService extends FirebaseMessagingService {
    @Override public void onNewToken(@NonNull String token) {
        Installation.tokenChanged(this, token);
        SyncWorker.enqueue(this);
    }

    @Override public void onMessageReceived(@NonNull RemoteMessage raw) {
        RemoteMessage.Notification n = raw.getNotification();
        PushMessage message = AppMessages.decode(this, raw.getData(), raw.getMessageId(),
            n == null ? null : n.getTitle(), n == null ? null : n.getBody());
        if (message != null) Notifications.show(this, message);
    }
}
