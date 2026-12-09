package org.test.esdp.util;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.regex.Pattern;

public final class VideoUrls {

    private static final Pattern YOUTUBE_ID = Pattern.compile("[A-Za-z0-9_-]{11}");
    private static final Pattern VIMEO_ID = Pattern.compile("[0-9]{1,15}");
    private static final Pattern VIMEO_HASH = Pattern.compile("[0-9a-fA-F]{1,32}");

    private VideoUrls() {
    }

    public static boolean isAllowed(String url) {
        return url == null || url.isBlank() || normalize(url) != null;
    }

    public static String normalize(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }

        URI uri;
        try {
            uri = new URI(url.trim());
        } catch (URISyntaxException e) {
            return null;
        }

        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                || uri.getUserInfo() != null || uri.getPort() != -1) {
            return null;
        }

        String host = uri.getHost().toLowerCase(Locale.ROOT);
        if (host.startsWith("www.")) {
            host = host.substring(4);
        }

        String[] parts = pathParts(uri.getRawPath());

        if (host.equals("youtu.be")) {
            return parts.length == 1 ? youtube("https://www.youtube.com", parts[0]) : null;
        }

        if (host.equals("youtube.com") || host.equals("m.youtube.com")) {
            if (parts.length == 1 && parts[0].equals("watch")) {
                return youtube("https://www.youtube.com", queryParam(uri.getRawQuery(), "v"));
            }
            if (parts.length == 2 && (parts[0].equals("embed") || parts[0].equals("shorts") || parts[0].equals("live"))) {
                return youtube("https://www.youtube.com", parts[1]);
            }
            return null;
        }

        if (host.equals("youtube-nocookie.com")) {
            if (parts.length == 2 && parts[0].equals("embed")) {
                return youtube("https://www.youtube-nocookie.com", parts[1]);
            }
            return null;
        }

        if (host.equals("player.vimeo.com")) {
            if (parts.length == 2 && parts[0].equals("video")) {
                return vimeo(parts[1], queryParam(uri.getRawQuery(), "h"));
            }
            return null;
        }

        if (host.equals("vimeo.com")) {
            if (parts.length == 1) {
                return vimeo(parts[0], queryParam(uri.getRawQuery(), "h"));
            }
            if (parts.length == 2 && VIMEO_HASH.matcher(parts[1]).matches()) {
                return vimeo(parts[0], parts[1]);
            }
            return null;
        }

        return null;
    }

    private static String youtube(String base, String id) {
        if (id == null || !YOUTUBE_ID.matcher(id).matches()) {
            return null;
        }
        return base + "/embed/" + id;
    }

    private static String vimeo(String id, String hash) {
        if (!VIMEO_ID.matcher(id).matches()) {
            return null;
        }
        String result = "https://player.vimeo.com/video/" + id;
        if (hash != null && VIMEO_HASH.matcher(hash).matches()) {
            result += "?h=" + hash;
        }
        return result;
    }

    private static String[] pathParts(String path) {
        if (path == null) {
            return new String[0];
        }
        String trimmed = path;
        while (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        if (trimmed.isEmpty()) {
            return new String[0];
        }
        return trimmed.split("/");
    }

    private static String queryParam(String query, String name) {
        if (query == null) {
            return null;
        }
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && pair.substring(0, eq).equals(name)) {
                return pair.substring(eq + 1);
            }
        }
        return null;
    }
}
