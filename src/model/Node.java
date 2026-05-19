package model;

public interface Node {
    String name();

    String path();

    DirectoryNode parent();

    NodeType type();

    default long size() {
        return size(new SizeContext());
    }

    long size(SizeContext ctx);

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
