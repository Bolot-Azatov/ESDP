package org.test.esdp.util;

import java.util.Locale;
import java.util.regex.Pattern;

public final class StorageKeys {

    private static final Pattern SAFE_KEY =
            Pattern.compile("[A-Za-z0-9_-][A-Za-z0-9._-]*(/[A-Za-z0-9_-][A-Za-z0-9._-]*)*");

    private static final int MAX_LENGTH = 255;

    private StorageKeys() {
    }

    public static String normalize(String path) {
        if (path == null) {
            return null;
        }

        String key = path.trim();

        if (key.startsWith("/uploads/")) {
            key = key.substring("/uploads/".length());
        }

        if (key.isEmpty() || key.length() > MAX_LENGTH || !SAFE_KEY.matcher(key).matches()) {
            return null;
        }

        for (String part : key.split("/")) {
            if (part.equals(".") || part.equals("..")) {
                return null;
            }
        }

        return key;
    }

    public static String extension(String key) {
        int slash = key.lastIndexOf('/');
        int dot = key.lastIndexOf('.');
        if (dot <= slash + 1) {
            return "";
        }
        return key.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    public static String fileName(String key) {
        return key.substring(key.lastIndexOf('/') + 1);
    }

    public static String contentType(String key) {
        String extension = extension(key);
        if (extension.equals("pdf")) {
            return "application/pdf";
        }
        if (extension.equals("png")) {
            return "image/png";
        }
        if (extension.equals("jpg") || extension.equals("jpeg")) {
            return "image/jpeg";
        }
        if (extension.equals("webp")) {
            return "image/webp";
        }
        return "application/octet-stream";
    }
}
