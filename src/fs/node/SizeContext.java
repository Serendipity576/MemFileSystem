package fs.node;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public final class SizeContext {
    private final Set<Node> visited;
    private final boolean followLinks;

    public SizeContext() {
        this(true);
    }

    public SizeContext(boolean followLinks) {
        this.visited = Collections.newSetFromMap(new IdentityHashMap<>());
        this.followLinks = followLinks;
    }

    public boolean followLinks() {
        return followLinks;
    }

    public boolean markVisited(Node node) {
        return visited.add(node);
    }

}
