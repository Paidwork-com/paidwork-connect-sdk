package com.paidwork.connect;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;

public class LinkTest {
    @Test
    public void links() throws Exception {
        String spec = new String(Files.readAllBytes(Paths.get("../spec/vectors.json")), StandardCharsets.UTF_8);
        JsonArray links = JsonParser.parseString(spec).getAsJsonObject().getAsJsonArray("links");
        assertTrue(links.size() > 10);
        for (JsonElement e : links) {
            JsonObject l = e.getAsJsonObject();
            String app = l.get("app").getAsString();
            String player = l.get("player").getAsString();
            if (l.get("url").isJsonNull()) {
                assertThrows(l.toString(), IllegalArgumentException.class, () -> PaidworkConnect.link(app, player));
            } else {
                assertEquals(l.get("url").getAsString(), PaidworkConnect.link(app, player));
                assertEquals(l.get("url").getAsString().replace("/connect/", "/wall/"), PaidworkConnect.offerwallLink(app, player));
            }
        }
    }
}
