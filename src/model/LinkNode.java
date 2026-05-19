package model;

public class LinkNode extends AbstractNode {
    private final Node target;

    public LinkNode(String name, DirectoryNode parent, Node target) {
        super(name, parent);
        if (target == null) {
            throw new IllegalArgumentException("link target must not be null");
        }
        this.target = target;
    }

    public Node target() {
        return target;
    }

    @Override
    public NodeType type() {
        return NodeType.LINK;
    }

    @Override
    public long size(SizeContext ctx) {
        if (!ctx.visit(this)) {
            return 0L;
        }

        return target.size(ctx);
    }
}
