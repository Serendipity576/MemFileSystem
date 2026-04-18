package fs;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import fs.node.DirectoryNode;
import fs.node.FileNode;
import fs.node.Node;
import fs.node.SizeContext;
import util.PathUtil;

public class MemFs {
    private Node root;

    public void init() {
        root = DirectoryNode.root();
    }

    public void mkdir(String path) {
        String normalizedPath = PathUtil.normalize(path);
        if ("/".equals(normalizedPath)) {
            throw new FsException("invalid path: /");
        }

        String parentPath = PathUtil.parentPath(path);
        String fileName = PathUtil.fileName(path);
        Node parentNode = resolve(parentPath);

        if (parentNode.isDirectory() == false) {
            throw new FsException("invalid parent path:" + parentPath);
        }

        DirectoryNode parentDir = (DirectoryNode) parentNode;
        DirectoryNode child = new DirectoryNode(fileName, parentDir);
        parentDir.addChild(child);
    }

    public void ls(String path) {
        Node node = resolve(path);
        List<Node> children = new ArrayList<>(node.list());
        children.sort(Comparator.comparing(Node::name));

        for (Node n : children) {
            System.out.println(n.name());
        }
    }

    public void touch(String path, long size) {
        if (size < 0) {
            throw new FsException("invalid file size: " + size);
        }

        String normalizedPath = PathUtil.normalize(path);
        if ("/".equals(normalizedPath)) {
            throw new FsException("invalid path: /");
        }

        String parentPath = PathUtil.parentPath(path);
        String fileName = PathUtil.fileName(path);
        Node parentNode = resolve(parentPath);

        if (parentNode.isDirectory() == false) {
            throw new FsException("invalid parent path:" + parentPath);
        }

        DirectoryNode parentDir = (DirectoryNode) parentNode;
        Optional<Node> existing = parentDir.child(fileName);

        if (existing.isPresent()) {
            Node node = existing.get();

            if (node.isDirectory()) {
                parentDir.removeChild(fileName);
                FileNode newFile = new FileNode(fileName, parentDir, size);
                parentDir.addChild(newFile);
                return;
            }

            FileNode file = (FileNode) node;
            file.touch(size);
            return;
        }

        FileNode newFile = new FileNode(fileName, parentDir, size);
        parentDir.addChild(newFile);
    }

    public void info(String path) {
        info(path, true);
    }

    public void info(String path, boolean followLinks) {
        Node node = resolve(path);

        System.out.println(node.size(new SizeContext(followLinks)));
    }

    public void tree(String path) {
        Node start = resolve(path);
        printTree(start, "", true, true);
    }

    private void printTree(Node node, String prefix, boolean isLast, boolean isRootLine) {
        String branch = isRootLine ? "" : (isLast ? "`-- " : "|-- ");
        System.out.println(prefix + branch + renderTreeLabel(node, isRootLine));

        if (node.isDirectory() == false) {
            return;
        }

        List<Node> children = new ArrayList<>(node.list());
        children.sort(Comparator.comparing(Node::name));

        String nextPrefix;
        if (isRootLine) {
            nextPrefix = "";
        } else {
            nextPrefix = prefix + (isLast ? "    " : "|   ");
        }

        for (int i = 0; i < children.size(); i++) {
            Node child = children.get(i);
            boolean childIsLast = (i == children.size() - 1);
            printTree(child, nextPrefix, childIsLast, false);
        }
    }

    private String renderTreeLabel(Node node, boolean isRootLine) {
        if (node.isFile()) {
            return node.name() + " (" + node.size(new SizeContext(true)) + ")";
        }

        if (node.parent() == null) {
            return "/";
        }

        if (isRootLine) {
            return node.path() + "/";
        }

        return node.name() + "/";
    }

    private Node resolve(String path) {
        String normalizedPath = PathUtil.normalize(path);

        Node current = root;
        String[] parts = normalizedPath.split("/");
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }

            if (current.isDirectory() == false) {
                throw new FsException("not a directory in path: " + path);
            }
            Node child = ((DirectoryNode) current)
                    .child(part)
                    .orElseThrow(() -> new FsException("path not found: " + normalizedPath));
            current = child;
        }
        return current;
    }

    public static class FsException extends RuntimeException {
        public FsException(String message) {
            super(message);
        }
    }
}