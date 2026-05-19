package util;

public final class PathUtil {
    private PathUtil() {
    }

    public static String normalize(String path) {
        checkPath(path);

        String[] parts = path.split("/+");
        String[] normalizedParts = new String[parts.length];
        int count = 0;

        for (String part : parts) {
            if (part.isEmpty() || ".".equals(part)) {
                continue;
            }

            if ("..".equals(part)) {
                if (count > 0) {
                    count--;
                }
                continue;
            }

            normalizedParts[count] = part;
            count++;
        }

        if (count == 0) {
            return "/";
        }

        StringBuilder normalized = new StringBuilder();
        for (int i = 0; i < count; i++) {
            normalized.append('/').append(normalizedParts[i]);
        }
        return normalized.toString();
    }

    private static void checkPath(String path) {
        if (path == null || path.isEmpty() || path.charAt(0) != '/') {
            throw new IllegalArgumentException("path must be absolute");
        }
    }

    public static String parentPath(String path) {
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
        if ("/".equals(path)) {
            return "/";
        }

        int lastSlash = path.lastIndexOf('/');
        return path.substring(lastSlash + 1);
    }

}
