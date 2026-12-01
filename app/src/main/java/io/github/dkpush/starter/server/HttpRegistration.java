package io.github.dkpush.starter.server;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.json.JSONException;

public final class HttpRegistration implements RegistrationClient {
    public static final class HttpError extends IOException {
        public final int status;
        HttpError(int status) { super("HTTP " + status); this.status = status; }
        public boolean retryable() { return status == 408 || status == 429 || status >= 500; }
    }

    private final URL endpoint;
    private final ServerContract contract;

    public HttpRegistration(URL endpoint, ServerContract contract) {
        if (!"https".equals(endpoint.getProtocol()) || endpoint.getUserInfo() != null
                || endpoint.getHost().isEmpty() || endpoint.getRef() != null) {
            throw new IllegalArgumentException("Expected an HTTPS registration URL");
        }
        this.endpoint = endpoint;
        this.contract = contract;
    }

    @Override public String register(Registration request) throws IOException, JSONException {
        HttpURLConnection connection = (HttpURLConnection) endpoint.openConnection();
        try {
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestMethod(contract.method());
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");
            for (Map.Entry<String,String> h : contract.headers(request).entrySet()) {
                connection.setRequestProperty(h.getKey(), h.getValue());
            }
            byte[] bytes = contract.body(request).toString().getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(bytes.length);
            try (OutputStream output = connection.getOutputStream()) { output.write(bytes); }
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) throw new HttpError(code);
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream result = new ByteArrayOutputStream();
                byte[] chunk = new byte[2048];
                int count;
                while ((count = input.read(chunk)) != -1) {
                    if (result.size() + count > 65536) throw new JSONException("Response too large");
                    result.write(chunk, 0, count);
                }
                return contract.serverId(new String(result.toByteArray(), StandardCharsets.UTF_8));
            }
        } finally {
            connection.disconnect();
        }
    }
}
