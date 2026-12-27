package com.paidwork.connect;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import java.util.regex.Pattern;

/** Opens the page where a person connects a Paidwork account, and your offerwall. Your server learns the result. */
public final class PaidworkConnect {
    private static final Pattern APP = Pattern.compile("[a-z0-9-]{2,40}");
    private static final Pattern PLAYER = Pattern.compile("[A-Za-z0-9_.:-]{1,100}");

    private PaidworkConnect() {}

    /**
     * The address of the connect page.
     *
     * @param app your app's name in the link, from Connect in the Paidwork Ads dashboard
     * @param player your own ID of the person: letters, digits and _ . : - (1-100). Never a name or an email.
     * @throws IllegalArgumentException when app or player cannot be used
     */
    public static String link(String app, String player) {
        return link("connect", app, player);
    }

    /** The address of your offerwall, with the same rules as {@link #link(String, String)}. */
    public static String offerwallLink(String app, String player) {
        return link("wall", app, player);
    }

    private static String link(String page, String app, String player) {
        if (app == null || !APP.matcher(app).matches()) {
            throw new IllegalArgumentException("app: copy it from your link, for example \"blockfox\"");
        }
        if (player == null || !PLAYER.matcher(player).matches()) {
            throw new IllegalArgumentException("player: use 1-100 letters, digits and _ . : -");
        }
        return "https://www.paidwork.com/" + page + "/" + app + "?player=" + player;
    }

    /**
     * Opens the connect page in the browser.
     *
     * @return false when the phone has no browser
     */
    public static boolean open(Context context, String app, String player) {
        return browse(context, link(app, player));
    }

    /**
     * Opens your offerwall in the browser.
     *
     * @return false when the phone has no browser
     */
    public static boolean openOfferwall(Context context, String app, String player) {
        return browse(context, offerwallLink(app, player));
    }

    private static boolean browse(Context context, String link) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
        if (!(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        try {
            context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException e) {
            return false;
        }
    }
}
