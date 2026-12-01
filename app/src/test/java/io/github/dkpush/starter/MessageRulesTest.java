package io.github.dkpush.starter;

import io.github.dkpush.starter.feature.MessageRules;
import io.github.dkpush.starter.push.PushMessage;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class MessageRulesTest {
    private final MessageRules.Text text = new MessageRules.Text() {
        public String appName() { return "Fork"; }
        public String updateTitle() { return "Update"; }
        public String updateBody(String item) { return "Changed " + item; }
    };
    @Test public void fieldsOverrideNotificationAndKeepExtras() {
        Map<String,String> data = new HashMap<>(Map.of("body","data","id","wire","other","kept"));
        PushMessage m = MessageRules.decode(data,"fcm","system title","system body",text);
        data.clear();
        assertEquals("wire",m.id());
        assertEquals("system title",m.title());
        assertEquals("data",m.body());
        assertEquals("kept",m.data().get("other"));
    }
    @Test public void missingFieldsUseTemplateAndExplicitAction() {
        PushMessage m = MessageRules.decode(Map.of("type","update","item","A","action","home"),
            "transport",null,null,text);
        assertEquals("Changed A",m.body());
        assertEquals("Update",m.title());
        assertEquals("home",m.action());
        assertEquals("transport",m.id());
    }
    @Test public void emptyOrSilentUnknownPayloadHasNoNotification() {
        assertNull(MessageRules.decode(Map.of("type","unknown","title"," "),null,null,null,text));
    }
    @Test public void notificationOnlyAndUnknownTypeHaveUsableDefaults() {
        PushMessage m = MessageRules.decode(Map.of("type","custom"),null,null,"hello",text);
        assertEquals("Fork",m.title());
        assertEquals("open_message",m.action());
        assertNotNull(UUID.fromString(m.id()));
    }
}
