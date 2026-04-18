package fs;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import fs.node.DirectoryNode;
import fs.node.FileNode;
import fs.node.Node;
import util.PathUtil;

public class MemFs {
    private Node root;

    public void init() {
        root = DirectoryNode.root();
    }

    public void mkdir(String path) {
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
                throw new FsException("path is a directory: " + path);
            }

            FileNode file = (FileNode) node;
            file.touch(size);
            return;
        }

        FileNode newFile = new FileNode(fileName, parentDir, size);
        parentDir.addChild(newFile);
    }

    public void info(String path) {
        Node node = resolve(path);

        System.out.println(node.size(null));
    }

    private Node resolve(String path) {
        if (path == null || path.isEmpty()) {
            throw new FsException("path is empty");
        }

        Node current = root;
        String[] parts = path.split("/");
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }

            if (current.isDirectory() == false) {
                throw new FsException("not a directory in path: " + path);
            }
            Node child = ((DirectoryNode) current)
                    .child(part)
                    .orElseThrow(() -> new FsException("path not found: " + path));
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
