package io.github.dkpush.starter.push;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public record PushMessage(String id, String type, String title, String body, String action,
                          Map<String, String> data) {
    public PushMessage {
        data = Collections.unmodifiableMap(new HashMap<>(data));
    }
}
