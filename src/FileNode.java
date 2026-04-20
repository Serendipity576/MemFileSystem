import java.util.List;

public class FileNode extends AbstractNode {
    long size;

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
        return size;
    }

    @Override
    public List<Node> list() {
        return List.of(this);
    }

    private void validateSize(long size) {
        if (size < 0) {
            throw new IllegalArgumentException("invalid file size: " + size);
        }
    }
}
