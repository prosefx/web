package prosefx.web.same;

import com.atlassian.prosemirror.model.*;
import java.util.*;

/** A document as text: every node, its attributes by name, its marks in their order. */
final class Tree {
    private Tree() {}

    static String of(Node n) {
        var out = new StringBuilder(n.isText() ? "'" + n.getText() + "'" : n.getType().getName());
        if (!n.getAttrs().isEmpty()) out.append(new TreeMap<>(n.getAttrs()));
        for (var m : n.getMarks()) out.append(" ^").append(m.getType().getName()).append(m.getAttrs().isEmpty() ? "" : new TreeMap<>(m.getAttrs()));
        if (n.getChildCount() == 0) return out.toString();
        for (var i = 0; i < n.getChildCount(); i++) out.append(i == 0 ? "(" : ", ").append(of(n.child(i)));
        return out.append(")").toString();
    }
}
