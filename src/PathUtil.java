public final class PathUtil {
    private PathUtil() {
    }

    public static String normalize(String path) {
        checkPath(path);
        return path;
    }

    public static void checkPath(String path) {
        if (path == null || path.isEmpty() || path.charAt(0) != '/') {
            throw new IllegalArgumentException("path must be absolute");
        }

        if (path.contains("//")) {
            throw new IllegalArgumentException("path must not contain consecutive slashes");
        }

        if (path.length() > 1 && path.endsWith("/")) {
            throw new IllegalArgumentException("path must not end with slash");
        }

        String[] parts = path.split("/");
        for (String part : parts) {
            if (".".equals(part) || "..".equals(part)) {
                throw new IllegalArgumentException("path must not contain dot segments");
            }
        }
    }

    public static String parentPath(String path) {
        checkPath(path);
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
        checkPath(path);
        path = normalize(path);

        if ("/".equals(path)) {
            return "/";
        }

        int lastSlash = path.lastIndexOf('/');
        return path.substring(lastSlash + 1);
    }

}
