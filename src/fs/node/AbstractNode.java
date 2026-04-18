package fs.node;
public abstract class AbstractNode implements Node {
    private final String name;
    private final DirectoryNode parent;

    protected AbstractNode(String name, DirectoryNode parent) {
        this.name = name;
        this.parent = parent;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public String path() {
        if (parent == null) {
            return "/";
        }

        String parentPath = parent.path();
        if ("/".equals(parentPath)) {
            return parentPath + name;
        }
        return parentPath + "/" + name;
    }

    @Override
    public DirectoryNode parent() {
        return parent;
    }

}
