package model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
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
        if (!ctx.visit(this)) {
            return 0L;
        }

        long total = 0L;
        for (Node child : children.values()) {
            total += child.size(ctx);
        }
        return total;
    }

    public Collection<Node> children() {
        return new ArrayList<>(children.values());
    }

    public Optional<Node> child(String name) {
        return Optional.ofNullable(children.get(name));
    }

    public void putChild(Node child) {
        children.put(child.name(), child);
    }

    public void removeChild(String name) {
        children.remove(name);
    }
}
