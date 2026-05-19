package core;

import model.DirectoryNode;
import model.FileNode;
import model.LinkNode;
import model.Node;
import model.SizeContext;
import util.PathUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

public class MemFs {
    private DirectoryNode root;

    public MemFs() {
        init();
    }

    public void init() {
        root = DirectoryNode.root();
    }

    public void mkdir(String path) {
        path = PathUtil.normalize(path);
        if ("/".equals(path)) {
            throw new FsException("illegal path: " + path);
        }

        DirectoryNode parent = resolveParentDirectory(path);
        String directoryName = PathUtil.fileName(path);
        Optional<Node> existing = parent.child(directoryName);
        if (existing.isPresent() && existing.get().isDirectory()) {
            return;
        }

        parent.putChild(new DirectoryNode(directoryName, parent));
    }

    public void touch(String path, long size) {
        path = PathUtil.normalize(path);
        if ("/".equals(path)) {
            throw new FsException("illegal path: " + path);
        }

        DirectoryNode parent = resolveParentDirectory(path);
        String fileName = PathUtil.fileName(path);
        FileNode file = new FileNode(fileName, parent, size);
        parent.putChild(file);
    }

    public List<String> ls(String path) {
        path = PathUtil.normalize(path);
        Node node = resolve(path);
        List<Node> nodes = listableNodes(node);
        nodes.sort(Comparator.comparing(Node::name));

        List<String> names = new ArrayList<>();
        for (Node child : nodes) {
            names.add(child.name());
        }
        return names;
    }

    public long info(String path) {
        path = PathUtil.normalize(path);
        Node node = resolve(path);

        return node.size(new SizeContext());
    }

    public List<String> find(String path, String name) {
        path = PathUtil.normalize(path);
        Node node = resolve(path);

        Set<String> matches = new TreeSet<>();
        Set<DirectoryNode> expandedDirectories = Collections.newSetFromMap(new IdentityHashMap<>());
        findMatches(node, name, matches, expandedDirectories);
        return new ArrayList<>(matches);
    }

    public void rm(String path) {
        path = PathUtil.normalize(path);
        if ("/".equals(path)) {
            throw new FsException("can not remove: " + path);
        }

        DirectoryNode parent = resolveParentDirectory(path);
        String fileName = PathUtil.fileName(path);
        Optional<Node> target = parent.child(fileName);
        if (target.isEmpty()) {
            return;
        }

        Node node = target.get();
        if (node.isDirectory() && !((DirectoryNode) node).children().isEmpty()) {
            return;
        }

        parent.removeChild(fileName);
    }

    public void link(String srcPath, String dstPath) {
        srcPath = PathUtil.normalize(srcPath);
        dstPath = PathUtil.normalize(dstPath);

        if ("/".equals(dstPath)) {
            throw new FsException("illegal dstPath: " + dstPath);
        }

        DirectoryNode parent = resolveParentDirectory(dstPath);
        Node src = resolve(srcPath);
        String linkName = PathUtil.fileName(dstPath);
        LinkNode node = new LinkNode(linkName, parent, src);
        parent.putChild(node);
    }

    private Node resolve(String path) {
        Node current = root;
        String[] parts = path.split("/");
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }

            current = followLinks(current);
            if (!current.isDirectory()) {
                throw new FsException("not a directory in path: " + path);
            }

            Optional<Node> existing = ((DirectoryNode) current).child(part);
            if (existing.isPresent()) {
                Node child = existing.get();
                current = child;
            } else {
                throw new FsException("file not exist:" + path);
            }
        }
        return current;
    }

    private DirectoryNode resolveParentDirectory(String path) {
        Node parent = followLinks(resolve(PathUtil.parentPath(path)));
        if (!parent.isDirectory()) {
            throw new FsException("invalid parent path:" + path);
        }

        return (DirectoryNode) parent;
    }

    private List<Node> listableNodes(Node node) {
        if (node.isLink()) {
            Node target = followLinks(((LinkNode) node).target());
            if (target.isDirectory()) {
                return new ArrayList<>(((DirectoryNode) target).children());
            }

            List<Node> nodes = new ArrayList<>();
            nodes.add(node);
            return nodes;
        }

        if (node.isDirectory()) {
            return new ArrayList<>(((DirectoryNode) node).children());
        }

        List<Node> nodes = new ArrayList<>();
        nodes.add(node);
        return nodes;
    }

    private Node followLinks(Node node) {
        Set<Node> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        while (node.isLink()) {
            if (!seen.add(node)) {
                throw new FsException("link cycle");
            }
            node = ((LinkNode) node).target();
        }
        return node;
    }

    private void findMatches(
            Node node,
            String name,
            Set<String> matches,
            Set<DirectoryNode> expandedDirectories
    ) {
        if (node.name().equals(name)) {
            matches.add(node.path());
        }

        if (node.isLink()) {
            Node target = ((LinkNode) node).target();
            if (target.isDirectory()) {
                findMatches(target, name, matches, expandedDirectories);
            }
            return;
        }

        if (node.isDirectory()) {
            findDirectoryMatches((DirectoryNode) node, name, matches, expandedDirectories);
        }
    }

    private void findDirectoryMatches(
            DirectoryNode directory,
            String name,
            Set<String> matches,
            Set<DirectoryNode> expandedDirectories
    ) {
        if (!expandedDirectories.add(directory)) {
            return;
        }

        for (Node child : directory.children()) {
            findMatches(child, name, matches, expandedDirectories);
        }
    }

    public static class FsException extends RuntimeException {
        public FsException(String message) {
            super(message);
        }
    }
}
