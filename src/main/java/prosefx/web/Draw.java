package prosefx.web;

import static prosefx.core.pm.Pm.*;

import com.atlassian.prosemirror.model.*;
import java.util.*;
import org.teavm.jso.dom.html.*;

/** Draws a document: which element stands for which node and mark. */
final class Draw {
    static final HTMLDocument PAGE = HTMLDocument.current();
    static final Map<String, String>
            BLOCKS = Map.ofEntries(Map.entry("paragraph", "p"), Map.entry("bullet_list", "ul"), Map.entry("ordered_list", "ol"), Map.entry("list_item", "li"), Map.entry("blockquote", "blockquote"),
                    Map.entry("horizontal_rule", "hr"), Map.entry("code_block", "pre"), Map.entry("table", "table"), Map.entry("table_row", "tr"), Map.entry("table_cell", "td"), Map.entry("table_header", "th")),
            MARKS = Map.of("strong", "strong", "em", "em", "code", "code", "link", "a", "highlight", "mark", "strike", "s", "footnote", "sup");

    private Draw() {}

    static HTMLElement element(Node n) {
        var name = n.getType().getName();
        if (name.equals("heading")) return PAGE.createElement("h" + intAttr(n, "level"));
        if (name.equals("paragraph") && Boolean.TRUE.equals(attr(n, "verbatim"))) return PAGE.createElement("pre");
        var e = PAGE.createElement(BLOCKS.getOrDefault(name, "div"));
        if (name.equals("ordered_list")) e.setAttribute("start", String.valueOf(intAttr(n, "order")));
        return e;
    }

    /** Draws a node, or takes the old drawing when the node is the very same one. */
    static Drawn node(Node n, Drawn old) {
        if (old != null && old.node == n) return old;
        var e = element(n);
        var d = new Drawn(n, e, e);
        if (n.isTextblock()) text(d); else children(d, old);
        return d;
    }

    static void children(Drawn d, Drawn old) {
        choose(d, old);
        place(d);
    }

    /** The children, each with its old drawing when it is the very same node. */
    static void choose(Drawn d, Drawn old) {
        var before = new IdentityHashMap<Node, Drawn>();
        if (old != null) old.children.forEach(c -> before.put(c.node, c));
        for (var i = 0; i < d.node.getChildCount(); i++) {
            var c = d.node.child(i);
            var same = before.remove(c);
            var near = same != null || old == null || i >= old.children.size() || old.children.get(i).node.getType() != c.getType() ? same : old.children.get(i);
            d.children.add(node(c, near));
        }
    }

    /** Puts the children on the page in their order and touches only what is not there yet. */
    static void place(Drawn d) {
        for (var i = 0; i < d.children.size(); i++) {
            var want = d.children.get(i).dom;
            var there = d.content.getChildNodes().item(i);
            if (there != want) d.content.insertBefore(want, there);
        }
        while (d.content.getChildNodes().getLength() > d.children.size()) d.content.removeChild(d.content.getLastChild());
    }

    static void text(Drawn d) {
        var at = 0;
        for (var i = 0; i < d.node.getChildCount(); i++) {
            var n = d.node.child(i);
            var leaf = n.isText() ? PAGE.createTextNode(n.getText()) : leaf(n);
            d.pieces.add(new Drawn.Piece(leaf, at, n.getNodeSize(), n.isText()));
            d.content.appendChild(marked(n, leaf));
            at += n.getNodeSize();
        }
        // without it an empty block has no height, and a line break at the end no line after it
        if (at == 0 || !d.node.child(d.node.getChildCount() - 1).isText()) d.content.appendChild(PAGE.createElement("br"));
    }

    static HTMLElement leaf(Node n) {
        if (n.getType().getName().equals("hard_break")) return PAGE.createElement("br");
        var e = PAGE.createElement("span");
        e.setAttribute("contenteditable", "false");
        e.setInnerText(n.getType().getName());
        return e;
    }

    static org.teavm.jso.dom.xml.Node marked(Node n, org.teavm.jso.dom.xml.Node inner) {
        for (var i = n.getMarks().size() - 1; i >= 0; i--) {
            var m = n.getMarks().get(i);
            var e = PAGE.createElement(MARKS.getOrDefault(m.getType().getName(), "span"));
            if (m.getAttrs().get("href") instanceof String href && href.matches("(?i)(https?:|mailto:).*")) e.setAttribute("href", href);
            e.appendChild(inner);
            inner = e;
        }
        return inner;
    }
}
