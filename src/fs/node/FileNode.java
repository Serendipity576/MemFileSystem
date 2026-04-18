package fs.node;

import java.util.List;

public class FileNode extends AbstractNode {
    long size;

    public FileNode(String name, DirectoryNode parent, long size) {
        super(name, parent);
        this.size = size;
    }

    public void touch(long size) {
        this.size = size;
    }

    @Override
    public NodeType type() {
        return NodeType.FILE;
    }

    @Override
    public long size(SizeContext ctx) {
        if (ctx == null) {
            return size;
        }

        if (!ctx.markVisited(this)) {
            return 0L;
        }

        return size;
    }

    @Override
    public List<Node> list() {
        return List.of(this);
    }
}
