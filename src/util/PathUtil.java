package util;

public final class PathUtil {
    private PathUtil() {
    }

    private static String normalize(String path) {
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("path is empty");
        }

        path = path.replaceAll("/+", "/");

        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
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
            return "/";
        }

        int lastSlash = path.lastIndexOf('/');
        return path.substring(lastSlash + 1);
    }

}
