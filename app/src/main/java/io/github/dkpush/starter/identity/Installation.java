package io.github.dkpush.starter.identity;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Objects;
import java.util.UUID;
import io.github.dkpush.starter.server.Registration;
import io.github.dkpush.starter.server.SyncWorker;

/** Single app process. Revision guards stale workers after a token or account change. */
public final class Installation {
    private static final String FILE = "installation";
    private Installation() {}

    public static SharedPreferences preferences(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    private static void persist(SharedPreferences.Editor change) {
        if (!change.commit()) throw new IllegalStateException("Could not persist installation state");
    }

    public static synchronized long revision(Context c) {
        return preferences(c).getLong("revision", 0);
    }

    public static synchronized void tokenChanged(Context c, String token) {
        SharedPreferences p = preferences(c);
        if (!token.equals(p.getString("token", null))) {
            persist(p.edit().putString("token", token).putLong("revision", revision(c) + 1)
                .putString("status", "pending"));
        }
    }

    /** Call after committing the app's login/logout session. Null unbinds the member. */
    public static synchronized void setMember(Context c, String memberId) {
        SharedPreferences p = preferences(c);
        if (!Objects.equals(memberId, p.getString("member", null))) {
            persist(p.edit().putString("member", memberId).putLong("revision", revision(c) + 1)
                .putString("status", "pending"));
        }
        SyncWorker.enqueue(c);
    }

    public static synchronized Registration snapshot(Context c, long expected, String token) {
        if (revision(c) != expected) return null;
        tokenChanged(c, token);
        SharedPreferences p = preferences(c);
        String id = p.getString("installation", null);
        if (id == null) {
            id = UUID.randomUUID().toString();
            persist(p.edit().putString("installation", id));
        }
        return new Registration(c.getPackageName(), id, token, p.getString("member", null),
            p.getString("serverId", null), revision(c));
    }

    public static synchronized void finish(Context c, long expected, String status, String serverId) {
        if (revision(c) != expected) return;
        SharedPreferences.Editor editor = preferences(c).edit().putString("status", status);
        if (serverId != null) editor.putString("serverId", serverId);
        persist(editor);
    }
}
