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
        return size;
    }

    @Override
    public List<Node> list() {
        return List.of(this);
    }
}
