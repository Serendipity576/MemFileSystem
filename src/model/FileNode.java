package model;

public class FileNode extends AbstractNode {
    private long size;

    public FileNode(String name, DirectoryNode parent, long size) {
        super(name, parent);
        validateSize(size);
        this.size = size;
    }

    public void touch(long size) {
        validateSize(size);
        this.size = size;
    }

    @Override
    public NodeType type() {
        return NodeType.FILE;
    }

    @Override
    public long size(SizeContext ctx) {
        if (!ctx.visit(this)) {
            return 0L;
        }

        return size;
    }

    private static void validateSize(long size) {
        if (size < 0) {
            throw new IllegalArgumentException("invalid file size: " + size);
        }
    }
}
