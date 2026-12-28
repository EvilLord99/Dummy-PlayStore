package com.android.vending;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Minimal handler for common market:// intents so apps that open store links
 * do not crash with ActivityNotFoundException on custom ROMs without GApps.
 *
 * Strictly validates parameters and only forwards to https://play.google.com/store/...
 * in the default browser, then immediately finishes.
 */
public class MarketIntentActivity extends Activity {

    private static final Pattern VALID_PACKAGE_NAME =
            Pattern.compile("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+$");

    private static final Pattern VALID_COLLECTION_SEGMENT =
            Pattern.compile("^[A-Za-z0-9_-]{1,100}$");

    private static final Set<String> ALLOWED_CATEGORIES =
            new HashSet<>(Arrays.asList("apps", "books", "movies", "music"));

    private static final int MAX_QUERY_LENGTH = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Uri data = getIntent() != null ? getIntent().getData() : null;
        Uri webUri = buildSafeWebUri(data);

        if (webUri != null) {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, webUri)
                    .addCategory(Intent.CATEGORY_BROWSABLE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            try {
                startActivity(browserIntent);
            } catch (ActivityNotFoundException ignored) {
                Toast.makeText(
                        this,
                        "No browser available to open Play Store link.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        } else {
            Toast.makeText(
                    this,
                    "Dummy Play Store stub: unsupported store link.",
                    Toast.LENGTH_SHORT
            ).show();
        }

        finish();
    }

    private Uri buildSafeWebUri(Uri data) {
        if (data == null || !"market".equalsIgnoreCase(data.getScheme())) {
            return null;
        }

        String host = data.getHost();
        if (host == null) {
            return null;
        }

        switch (host.toLowerCase(Locale.ROOT)) {
            case "details":
                return handleDetails(data);
            case "search":
                return handleSearch(data);
            case "developer":
                return handleDeveloper(data);
            case "apps":
                return handleApps(data);
            case "webstoreredirect":
                return handleWebStoreRedirect(data);
            default:
                return null;
        }
    }

    private Uri handleDetails(Uri data) {
        String packageId = data.getQueryParameter("id");
        if (packageId == null || !VALID_PACKAGE_NAME.matcher(packageId).matches()) {
            return null;
        }
        return new Uri.Builder()
                .scheme("https")
                .authority("play.google.com")
                .appendPath("store")
                .appendPath("apps")
                .appendPath("details")
                .appendQueryParameter("id", packageId)
                .build();
    }

    private Uri handleSearch(Uri data) {
        String query = data.getQueryParameter("q");
        if (query == null) {
            return null;
        }
        String trimmed = query.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_QUERY_LENGTH) {
            return null;
        }

        String category = data.getQueryParameter("c");
        String safeCategory = (category != null && ALLOWED_CATEGORIES.contains(category.toLowerCase(Locale.ROOT)))
                ? category.toLowerCase(Locale.ROOT)
                : "apps";

        return new Uri.Builder()
                .scheme("https")
                .authority("play.google.com")
                .appendPath("store")
                .appendPath("search")
                .appendQueryParameter("q", trimmed)
                .appendQueryParameter("c", safeCategory)
                .build();
    }

    private Uri handleDeveloper(Uri data) {
        String developer = data.getQueryParameter("id");
        if (developer == null) {
            return null;
        }
        String trimmed = developer.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_QUERY_LENGTH) {
            return null;
        }
        return new Uri.Builder()
                .scheme("https")
                .authority("play.google.com")
                .appendPath("store")
                .appendPath("apps")
                .appendPath("developer")
                .appendQueryParameter("id", trimmed)
                .build();
    }

    private Uri handleApps(Uri data) {
        Uri.Builder builder = new Uri.Builder()
                .scheme("https")
                .authority("play.google.com")
                .appendPath("store")
                .appendPath("apps");

        List<String> segments = data.getPathSegments();
        if (segments.size() == 2 && "collection".equalsIgnoreCase(segments.get(0))) {
            String collection = segments.get(1);
            if (!VALID_COLLECTION_SEGMENT.matcher(collection).matches()) {
                return null;
            }
            builder.appendPath("collection").appendPath(collection);
        } else if (!segments.isEmpty()) {
            return null;
        }

        return builder.build();
    }

    private Uri handleWebStoreRedirect(Uri data) {
        String rawTarget = data.getQueryParameter("uri");
        if (rawTarget == null) {
            return null;
        }
        String trimmed = rawTarget.trim();
        if (trimmed.isEmpty() || trimmed.contains("\\")) {
            return null;
        }

        Uri target = Uri.parse(trimmed);
        String scheme = target.getScheme();
        String host = target.getHost();
        String path = target.getPath();

        if (!"https".equalsIgnoreCase(scheme)
                || !"play.google.com".equalsIgnoreCase(host)
                || target.getUserInfo() != null
                || path == null
                || !path.startsWith("/store/")) {
            return null;
        }

        return target;
    }
}
