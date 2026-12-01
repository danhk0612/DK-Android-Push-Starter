package io.github.dkpush.starter;

import io.github.dkpush.starter.server.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.json.*;
import org.junit.Test;
import static org.junit.Assert.*;

/** Exercises the real HTTP adapter with an in-memory URL connection. No network or account. */
public class RegistrationTest {
    private static final class Exchange extends HttpURLConnection {
        final ByteArrayOutputStream sent = new ByteArrayOutputStream();
        int status = 200;
        String response = "{\"registrationId\":\"issued\"}";
        boolean closed;
        Exchange() throws Exception { super(new URL("https://example.invalid/register")); }
        public void connect() {}
        public void disconnect() { closed = true; }
        public boolean usingProxy() { return false; }
        public int getResponseCode() { return status; }
        public OutputStream getOutputStream() { return sent; }
        public InputStream getInputStream() {
            return new ByteArrayInputStream(response.getBytes(StandardCharsets.UTF_8));
        }
    }
    private final Exchange io = new Exchange();
    private final URL url = new URL(null,"https://example.invalid/register",new URLStreamHandler() {
        protected URLConnection openConnection(URL u) { return io; }
    });
    public RegistrationTest() throws Exception {}
    private Registration request(String member) { return new Registration("app","install","fixture",member,null,7); }

    @Test public void guestUpsertUsesExplicitNullAndRevision() throws Exception {
        assertEquals("issued",new HttpRegistration(url,new ServerContract()).register(request(null)));
        JSONObject body = new JSONObject(io.sent.toString("UTF-8"));
        assertTrue(body.has("memberId") && body.isNull("memberId"));
        assertEquals(7,body.getLong("revision"));
        assertEquals("PUT",io.getRequestMethod());
        assertFalse(io.getInstanceFollowRedirects());
        assertTrue(io.closed);
    }
    @Test public void forkCanChangeMethodAuthAndBothSchemas() throws Exception {
        ServerContract fork = new ServerContract() {
            public String method() { return "POST"; }
            public Map<String,String> headers(Registration r) { return Map.of("X-Test-Session","sample"); }
            public JSONObject body(Registration r) throws JSONException {
                return new JSONObject().put("account", r.memberId()).put("device_token", r.token());
            }
            public String serverId(String response) throws JSONException { return new JSONObject(response).getString("key"); }
        };
        io.response = "{\"key\":\"fork-id\"}";
        assertEquals("fork-id",new HttpRegistration(url,fork).register(request("test-member")));
        assertEquals("POST",io.getRequestMethod());
        assertEquals("sample",io.getRequestProperty("X-Test-Session"));
        assertEquals("test-member",new JSONObject(io.sent.toString("UTF-8")).getString("account"));
    }
    @Test public void transientAndPermanentErrorsAreDistinct() {
        for (int status : new int[]{301,400,401,408,429,503}) {
            io.status = status;
            HttpRegistration.HttpError e = assertThrows(HttpRegistration.HttpError.class,
                () -> new HttpRegistration(url,new ServerContract()).register(request(null)));
            assertEquals(status == 408 || status == 429 || status == 503, e.retryable());
        }
    }
    @Test public void invalidSuccessDoesNotConfirmRegistration() {
        for (String response : new String[]{"", "{}", "{\"registrationId\":null}", "{\"registrationId\":2}"}) {
            io.response = response;
            assertThrows(JSONException.class, () -> new HttpRegistration(url,new ServerContract()).register(request(null)));
        }
    }
    @Test public void rejectsCleartext() throws Exception {
        URL insecure = new URL("http://example.invalid");
        assertThrows(IllegalArgumentException.class, () -> new HttpRegistration(insecure,new ServerContract()));
    }
}
