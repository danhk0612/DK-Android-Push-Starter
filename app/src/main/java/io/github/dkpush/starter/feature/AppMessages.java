package io.github.dkpush.starter.feature;

import android.content.Context;
import io.github.dkpush.starter.R;
import io.github.dkpush.starter.push.PushMessage;
import java.util.Map;

public final class AppMessages {
    private AppMessages() {}

    public static PushMessage decode(Context c, Map<String,String> data, String id, String title, String body) {
        return MessageRules.decode(data, id, title, body, new MessageRules.Text() {
            public String appName() { return c.getString(R.string.app_name); }
            public String updateTitle() { return c.getString(R.string.update_title); }
            public String updateBody(String item) { return c.getString(R.string.update_body, item); }
        });
    }
}
