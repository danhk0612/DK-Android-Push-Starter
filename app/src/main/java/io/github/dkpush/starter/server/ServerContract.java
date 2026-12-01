package io.github.dkpush.starter.server;

import org.json.JSONException;
import org.json.JSONObject;
import java.util.Collections;
import java.util.Map;

/** Customize the wire contract here. Supply session-derived authorization headers in a fork. */
public class ServerContract {
    public String method() { return "PUT"; }

    public Map<String, String> headers(Registration request) {
        return Collections.emptyMap();
    }

    public JSONObject body(Registration r) throws JSONException {
        return new JSONObject().put("appId", r.appId()).put("installationId", r.installationId())
            .put("fcmToken", r.token()).put("revision", r.revision())
            .put("memberId", r.memberId() == null ? JSONObject.NULL : r.memberId())
            .put("registrationId", r.serverId() == null ? JSONObject.NULL : r.serverId());
    }

    public String serverId(String response) throws JSONException {
        Object id = new JSONObject(response).get("registrationId");
        if (!(id instanceof String) || ((String) id).trim().isEmpty()) {
            throw new JSONException("Expected a nonempty registrationId");
        }
        return (String) id;
    }
}
