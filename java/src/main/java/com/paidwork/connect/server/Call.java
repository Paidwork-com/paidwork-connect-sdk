package com.paidwork.connect.server;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** What happened to one person of your app. */
public final class Call {
    private static final Pattern SIGNATURE = Pattern.compile("t=([0-9]{1,12}),v1=([a-f0-9]{64})");
    private static final long TOLERANCE = 300;

    private final String event;
    private final String player;
    private final String app;
    private final String time;

    private Call(JsonObject json) throws InvalidCallException {
        event = text(json, "event");
        player = text(json, "player");
        app = text(json, "app");
        time = text(json, "time");
    }

    /** connected, active, disconnected or test. New names may be added: ignore the ones you do not know. */
    public String event() {
        return event;
    }

    /** Your own ID of the person, as you put it in the link. */
    public String player() {
        return player;
    }

    /** Your app's name in the link. */
    public String app() {
        return app;
    }

    /** When it happened, ISO 8601. */
    public String time() {
        return time;
    }

    /**
     * Checks a call from Paidwork.
     *
     * @param body the raw request body
     * @param signature the Paidwork-Signature header, may be null
     * @param secret your app's secret
     * @throws InvalidCallException when the call must not be trusted
     */
    public static Call verify(byte[] body, String signature, String secret) throws InvalidCallException {
        return verify(body, signature, secret, Clock.systemUTC());
    }

    static Call verify(byte[] body, String signature, String secret, Clock clock) throws InvalidCallException {
        if (secret == null || secret.isEmpty()) {
            throw new IllegalArgumentException("secret is empty");
        }
        Matcher m = SIGNATURE.matcher(signature == null ? "" : signature);
        if (!m.matches()) {
            throw new InvalidCallException("missing or malformed signature");
        }
        if (Math.abs(clock.instant().getEpochSecond() - Long.parseLong(m.group(1))) > TOLERANCE) {
            throw new InvalidCallException("too old");
        }
        byte[] expected;
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            mac.update((m.group(1) + ".").getBytes(StandardCharsets.US_ASCII));
            expected = mac.doFinal(body);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
        StringBuilder hex = new StringBuilder(64);
        for (byte b : expected) {
            hex.append(Character.forDigit(b >> 4 & 15, 16)).append(Character.forDigit(b & 15, 16));
        }
        if (!MessageDigest.isEqual(hex.toString().getBytes(StandardCharsets.US_ASCII), m.group(2).getBytes(StandardCharsets.US_ASCII))) {
            throw new InvalidCallException("wrong signature");
        }
        JsonElement json;
        try {
            json = JsonParser.parseString(new String(body, StandardCharsets.UTF_8));
        } catch (JsonParseException e) {
            throw new InvalidCallException("not JSON");
        }
        if (!json.isJsonObject()) {
            throw new InvalidCallException("unexpected content");
        }
        return new Call(json.getAsJsonObject());
    }

    private static String text(JsonObject json, String name) throws InvalidCallException {
        JsonElement v = json.get(name);
        if (v == null || !v.isJsonPrimitive() || !v.getAsJsonPrimitive().isString()) {
            throw new InvalidCallException("unexpected content");
        }
        return v.getAsString();
    }
}
