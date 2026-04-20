import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MemFs {
    private Node root;

    public void init() {
        root = DirectoryNode.root();
    }

    public void mkdir(String path) {
        path = PathUtil.normalize(path);
        if ("/".equals(path)) {
            return;
        }

        String parentPath = PathUtil.parentPath(path);
        String fileName = PathUtil.fileName(path);
        Node parentNode = resolve(parentPath);
        
        if (parentNode.isDirectory() == false) {
            throw new FsException("invalid parent path:" + path);
        }
        
        DirectoryNode parentDir = (DirectoryNode) parentNode;
        DirectoryNode child = new DirectoryNode(fileName, parentDir);
        parentDir.putChild(child);
    }

    public void ls(String path) {
        path = PathUtil.normalize(path);
        Node node = resolve(path);
        List<Node> children = new ArrayList<>(node.list());
        children.sort(Comparator.comparing(Node::name));

        for (Node n : children) {
            System.out.println(n.name());
        }
    }

    public void touch(String path, long size) {
        path = PathUtil.normalize(path);
        if ("/".equals(path)) {
            return;
        }

        String parentPath = PathUtil.parentPath(path);
        String fileName = PathUtil.fileName(path);
        Node parentNode = resolve(parentPath);

        if (parentNode.isDirectory() == false) {
            throw new FsException("invalid parent path:" + path);
        }

        DirectoryNode parentDir = (DirectoryNode) parentNode;
        FileNode newFile = new FileNode(fileName, parentDir, size);
        parentDir.putChild(newFile);
    }

    public void info(String path) {
        path = PathUtil.normalize(path);
        Node node = resolve(path);

        System.out.println(node.size(null));
    }

    private Node resolve(String path) {
        path = PathUtil.normalize(path);

        Node current = root;
        String[] parts =  path.split("/");
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }

            if (current.isDirectory() == false) {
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

    public static class FsException extends RuntimeException {
        public FsException(String message) {
            super(message);
        }
    }
}
