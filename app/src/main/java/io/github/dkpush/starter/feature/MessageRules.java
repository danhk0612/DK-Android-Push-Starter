package io.github.dkpush.starter.feature;

import io.github.dkpush.starter.push.PushMessage;
import java.util.Map;
import java.util.UUID;

/** Fork here for payload key mappings, templates and the default tap action. */
public final class MessageRules {
    public interface Text {
        String appName();
        String updateTitle();
        String updateBody(String item);
    }
    private MessageRules() {}

    public static PushMessage decode(Map<String,String> data, String transportId,
                                     String notificationTitle, String notificationBody, Text text) {
        String type = first(data.get("type"), "notice");
        String title = first(data.get("title"), notificationTitle);
        String body = first(data.get("body"), notificationBody);
        if ("update".equals(type) && present(data.get("item"))) {
            title = first(title, text.updateTitle());
            body = first(body, text.updateBody(data.get("item")));
        }
        if (!present(title) && !present(body)) return null;
        String id = first(data.get("id"), transportId);
        return new PushMessage(present(id) ? id : UUID.randomUUID().toString(), type,
            first(title, text.appName()), first(body, ""), first(data.get("action"), "open_message"), data);
    }

    private static boolean present(String s) { return s != null && !s.trim().isEmpty(); }
    private static String first(String value, String fallback) { return present(value) ? value : fallback; }
}
