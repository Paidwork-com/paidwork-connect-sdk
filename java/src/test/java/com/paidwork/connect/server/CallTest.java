package com.paidwork.connect.server;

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
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.Test;

public class CallTest {
    @Test
    public void calls() throws Exception {
        JsonObject spec = JsonParser.parseString(Files.readString(Paths.get("../spec/vectors.json"))).getAsJsonObject();
        String secret = spec.get("secret").getAsString();
        Clock clock = Clock.fixed(Instant.ofEpochSecond(spec.get("now").getAsLong()), ZoneOffset.UTC);
        JsonArray calls = spec.getAsJsonArray("calls");
        assertTrue(calls.size() > 10);
        for (JsonElement e : calls) {
            JsonObject c = e.getAsJsonObject();
            byte[] body = c.get("body").getAsString().getBytes(StandardCharsets.UTF_8);
            String signature = c.get("signature").getAsString();
            String name = c.get("name").getAsString();
            if (c.get("valid").getAsBoolean()) {
                Call call = Call.verify(body, signature, secret, clock);
                assertEquals(name, c.get("event").getAsString(), call.event());
                assertEquals(name, c.get("player").getAsString(), call.player());
                JsonObject f = new JsonObject();
                f.addProperty("id", call.id());
                f.addProperty("coins", call.coins());
                f.addProperty("currency", call.currency());
                f.addProperty("offer", call.offer());
                f.addProperty("offer_id", call.offerId());
                f.addProperty("kind", call.kind());
                f.addProperty("your_share_usd", call.yourShareUsd());
                f.addProperty("country", call.country());
                f.addProperty("amount", call.amount());
                f.addProperty("reverses", call.reverses());
                f.addProperty("test", call.test());
                assertEquals(name, c.getAsJsonObject("fields"), f);
            } else {
                assertThrows(name, InvalidCallException.class, () -> Call.verify(body, signature, secret, clock));
            }
        }
    }

    @Test
    public void noHeaderAndNoSecret() {
        assertThrows(InvalidCallException.class, () -> Call.verify(new byte[0], null, "x"));
        assertThrows(IllegalArgumentException.class, () -> Call.verify(new byte[0], null, ""));
    }
}
