package io.github.dkpush.starter.server;

import java.io.IOException;
import org.json.JSONException;

@FunctionalInterface
public interface RegistrationClient {
    String register(Registration request) throws IOException, JSONException;
}
