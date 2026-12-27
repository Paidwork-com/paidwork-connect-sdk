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
    private final String id;
    private final Long coins;
    private final String currency;
    private final String offer;
    private final String offerId;
    private final String kind;
    private final String yourShareUsd;
    private final String country;
    private final String amount;
    private final String reverses;
    private final boolean test;

    private Call(JsonObject json) throws InvalidCallException {
        event = text(json, "event");
        player = text(json, "player");
        app = text(json, "app");
        time = text(json, "time");
        id = optional(json, "id");
        coins = coins(json);
        currency = optional(json, "currency");
        offer = optional(json, "offer");
        offerId = optional(json, "offer_id");
        kind = optional(json, "kind");
        yourShareUsd = optional(json, "your_share_usd");
        country = optional(json, "country");
        amount = optional(json, "amount");
        reverses = optional(json, "reverses");
        JsonElement t = json.get("test");
        test = event.equals("test") || (t != null && t.isJsonPrimitive() && t.getAsJsonPrimitive().isBoolean() && t.getAsBoolean());
        // Coins without their number or their amount cannot be given once.
        if ((event.equals("reward") || event.equals("reversal")) && (id == null || id.isEmpty() || coins == null)) {
            throw new InvalidCallException("unexpected content");
        }
    }

    /**
     * Connect: connected, active or disconnected. Offerwall: reward (add the coins) or reversal (take them back). Both: test.
     * New names may be added: ignore the ones you do not know.
     */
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

    /** Offerwall: the number of the call, the same when it is repeated. Give coins once per id. This and the fields below are null in Connect calls. */
    public String id() {
        return id;
    }

    /** Offerwall: how much of your currency, never negative, also in a reversal. With real money: cents. */
    public Long coins() {
        return coins;
    }

    /** Offerwall: the name of your currency, or USD with real money. */
    public String currency() {
        return currency;
    }

    /** Offerwall: the name of the offer. */
    public String offer() {
        return offer;
    }

    /** Offerwall: the ID of the offer, the same as in the API. Null for surveys. */
    public String offerId() {
        return offerId;
    }

    /** Offerwall: game, survey or task; test for Send a test. */
    public String kind() {
        return kind;
    }

    /** Offerwall: what you earned on this offer in US dollars, before the coins for the person, for example "1.400". */
    public String yourShareUsd() {
        return yourShareUsd;
    }

    /** Offerwall: country of the person as two letters. */
    public String country() {
        return country;
    }

    /** Offerwall with real money: what the person gets in US dollars, for example "0.98". */
    public String amount() {
        return amount;
    }

    /** Offerwall, only in a reversal: the id of the reward that is taken back. */
    public String reverses() {
        return reverses;
    }

    /** True only in test calls. */
    public boolean test() {
        return test;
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

    private static String optional(JsonObject json, String name) throws InvalidCallException {
        JsonElement v = json.get(name);
        return v == null || v.isJsonNull() ? null : text(json, name);
    }

    private static Long coins(JsonObject json) throws InvalidCallException {
        JsonElement v = json.get("coins");
        if (v == null || v.isJsonNull()) {
            return null;
        }
        try {
            if (v.isJsonPrimitive() && v.getAsJsonPrimitive().isNumber()) {
                long n = v.getAsBigDecimal().longValueExact();
                if (n >= 0) {
                    return n;
                }
            }
        } catch (ArithmeticException | NumberFormatException e) {
            // refused below
        }
        throw new InvalidCallException("unexpected content");
    }

    private static String text(JsonObject json, String name) throws InvalidCallException {
        JsonElement v = json.get(name);
        if (v == null || !v.isJsonPrimitive() || !v.getAsJsonPrimitive().isString()) {
            throw new InvalidCallException("unexpected content");
        }
        return v.getAsString();
    }
}
