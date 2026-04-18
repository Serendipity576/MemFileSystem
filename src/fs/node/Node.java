package fs.node;

import java.util.List;

public interface Node {
    String name();

    String path();

    DirectoryNode parent();

    NodeType type();

    long size(SizeContext ctx);

    List<Node> list();

    default boolean isFile() {
        return type() == NodeType.FILE;
    }

    default boolean isDirectory() {
        return type() == NodeType.DIRECTORY;
    }

    default boolean isLink() {
        return type() == NodeType.LINK;
    }

}
