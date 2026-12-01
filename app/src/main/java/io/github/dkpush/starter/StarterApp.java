package io.github.dkpush.starter;

import android.app.Application;
import android.content.Context;
import com.google.firebase.FirebaseApp;
import java.net.MalformedURLException;
import java.net.URL;
import io.github.dkpush.starter.push.Notifications;
import io.github.dkpush.starter.server.*;

public class StarterApp extends Application {
    @Override public void onCreate() {
        super.onCreate();
        Notifications.createChannel(this);
    }

    public static boolean firebaseReady(Context c) {
        return FirebaseApp.initializeApp(c) != null;
    }

    /** Fork boundary for a different backend protocol or session-aware contract. */
    public RegistrationClient registrationClient() throws MalformedURLException {
        return new HttpRegistration(new URL(getString(R.string.registration_url)), new ServerContract());
    }
}
