package com.android.vending;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.util.regex.Pattern;

/**
 * Minimal handler for market://details?id=<package> intents so apps that
 * open store links do not crash with ActivityNotFoundException.
 *
 * Strictly forwards validated package IDs to the web Play Store listing
 * in the default browser and immediately finishes.
 */
public class MarketIntentActivity extends Activity {

    private static final Pattern VALID_PACKAGE_NAME =
            Pattern.compile("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Uri data = getIntent() != null ? getIntent().getData() : null;
        if (data != null && "market".equals(data.getScheme()) && "details".equals(data.getHost())) {
            String packageId = data.getQueryParameter("id");
            if (packageId != null && VALID_PACKAGE_NAME.matcher(packageId).matches()) {
                Uri webUri = new Uri.Builder()
                        .scheme("https")
                        .authority("play.google.com")
                        .appendPath("store")
                        .appendPath("apps")
                        .appendPath("details")
                        .appendQueryParameter("id", packageId)
                        .build();

                Intent browserIntent = new Intent(Intent.ACTION_VIEW, webUri)
                        .addCategory(Intent.CATEGORY_BROWSABLE)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                try {
                    startActivity(browserIntent);
                    finish();
                    return;
                } catch (ActivityNotFoundException ignored) {
                    Toast.makeText(
                            this,
                            "No browser available to open Play Store link.",
                            Toast.LENGTH_SHORT
                    ).show();
                    finish();
                    return;
                }
            }
        }

        Toast.makeText(
                this,
                "Dummy Play Store stub: unsupported store link.",
                Toast.LENGTH_SHORT
        ).show();
        finish();
    }
}
