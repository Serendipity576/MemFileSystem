package model;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public class SizeContext {
    private final Set<Node> visited = Collections.newSetFromMap(new IdentityHashMap<>());

    public boolean visit(Node node) {
        return visited.add(node);
    }
}
