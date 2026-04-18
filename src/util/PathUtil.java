package util;

import java.util.ArrayDeque;
import java.util.Deque;

public final class PathUtil {
    private PathUtil() {
    }

    public static String normalize(String path) {
        if (path == null) {
            throw new IllegalArgumentException("path is empty");
        }

        path = path.trim();
        if (path.isEmpty()) {
            throw new IllegalArgumentException("path is empty");
        }

        while (path.startsWith("./")) {
            path = path.substring(2);
        }

        if (".".equals(path)) {
            return "/";
        }

        if (!path.startsWith("/")) {
            path = "/" + path;
        }

        String[] parts = path.split("/+");
        Deque<String> normalizedParts = new ArrayDeque<>();

        for (String part : parts) {
            if (part.isEmpty() || ".".equals(part)) {
                continue;
            }
            if ("..".equals(part)) {
                if (!normalizedParts.isEmpty()) {
                    normalizedParts.removeLast();
                }
                continue;
            }
            normalizedParts.addLast(part);
        }

        if (normalizedParts.isEmpty()) {
            return "/";
        }

        return "/" + String.join("/", normalizedParts);
    }

    public static String validateStrictAbsolutePath(String path) {
        if (path == null) {
            throw new IllegalArgumentException("path is empty");
        }

        path = path.trim();
        if (path.isEmpty()) {
            throw new IllegalArgumentException("path is empty");
        }

        if (!path.startsWith("/")) {
            throw new IllegalArgumentException("path must be absolute: " + path);
        }

        if (path.length() > 1 && path.endsWith("/")) {
            throw new IllegalArgumentException("path must not end with /: " + path);
        }

        if (path.contains("//")) {
            throw new IllegalArgumentException("path must not contain //: " + path);
        }

        String[] parts = path.split("/");
        for (int i = 1; i < parts.length; i++) {
            String part = parts[i];
            if (part.isEmpty()) {
                throw new IllegalArgumentException("invalid path segment: " + path);
            }
            if (".".equals(part) || "..".equals(part)) {
                throw new IllegalArgumentException("path must not contain . or ..: " + path);
            }
        }

        return path;
    }

    public static String parentPath(String path) {
        path = normalize(path);

        if ("/".equals(path)) {
            return "/";
        }

        int lastSlash = path.lastIndexOf('/');
        if (lastSlash == 0) {
            return "/";
        }
        return path.substring(0, lastSlash);
    }

    public static String fileName(String path) {
        path = normalize(path);

        if ("/".equals(path)) {
            throw new IllegalArgumentException("path has no file name: /");
        }

        int lastSlash = path.lastIndexOf('/');
        return path.substring(lastSlash + 1);
    }
}