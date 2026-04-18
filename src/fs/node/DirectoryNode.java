package fs.node;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DirectoryNode extends AbstractNode {
    private final Map<String, Node> children = new LinkedHashMap<>();

    public DirectoryNode(String name, DirectoryNode parent) {
        super(name, parent);
    }

    public static DirectoryNode root() {
        return new DirectoryNode("/", null);
    }

    @Override
    public NodeType type() {
        return NodeType.DIRECTORY;
    }

    @Override
    public long size(SizeContext ctx) {
        if (ctx == null) {
            ctx = new SizeContext();
        }

        if (!ctx.markVisited(this)) {
            return 0L;
        }

        long total = 0L;
        for (Node child : children.values()) {
            if (child.isLink() && !ctx.followLinks()) {
                continue;
            }
            total += child.size(ctx);
        }
        return total;
    }

    @Override
    public List<Node> list() {
        return new ArrayList<>(children());
    }

    public Collection<Node> children() {
        return children.values();
    }

    public Optional<Node> child(String name) {
        return Optional.ofNullable(children.get(name));
    }

    public boolean hasChild(String name) {
        return children.containsKey(name);
    }

    public void addChild(Node child) {
        if (hasChild(child.name())) {
            throw new DuplicateChildException("duplicate child: " + child.name());
        }
        children.put(child.name(), child);
    }

    public class DuplicateChildException extends RuntimeException {
        public DuplicateChildException(String message) {
            super(message);
        }
    }

    public Optional<Node> removeChild(String name) {
        return Optional.ofNullable(children.remove(name));
    }
}