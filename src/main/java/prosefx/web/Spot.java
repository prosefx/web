package prosefx.web;

import static prosefx.web.Dom.*;

import org.teavm.jso.dom.xml.Node;

/** A place on the page, and the same place in the document. */
record Spot(Node dom, int offset) {
    /** Where a position of the document is on the page. */
    static Spot of(Drawn d, int pos) {
        if (d.node.isTextblock()) return inText(d, pos);
        var at = 0;
        for (var c : d.children) {
            var size = c.node.getNodeSize();
            if (pos > at && pos < at + size) return of(c, pos - at - 1);
            at += size;
        }
        return new Spot(d.content, 0);
    }

    private static Spot inText(Drawn d, int pos) {
        for (var p : d.pieces) if (p.text() && pos >= p.at() && pos <= p.at() + p.size()) return new Spot(p.dom(), pos - p.at());
        for (var p : d.pieces) if (!p.text() && pos == p.at()) return new Spot(p.dom().getParentNode(), index(p.dom()));
        return d.pieces.isEmpty() ? new Spot(d.content, 0) : new Spot(d.pieces.getLast().dom().getParentNode(), index(d.pieces.getLast().dom()) + 1);
    }

    /** The position of this place in the document, -1 when it is outside. */
    int position(Drawn d) {
        if (d.node.isTextblock()) return d.dom == dom || contains(d.dom, dom) ? inText(d) : -1;
        var at = 0;
        for (var c : d.children) {
            if (c.dom == dom || contains(c.dom, dom)) {
                var inside = position(c);
                return inside < 0 ? at : at + 1 + inside;
            }
            at += c.node.getNodeSize();
        }
        return -1;
    }

    private int inText(Drawn d) {
        var end = 0;
        for (var p : d.pieces) {
            if (p.dom() == dom) return p.text() ? p.at() + offset : p.at();
            if (before(p.dom())) return p.at();
            end = p.at() + p.size();
        }
        return end;
    }

    /** Whether this place, given as "before child number offset", comes before a node. */
    private boolean before(Node n) {
        var child = dom.getChildNodes().item(offset);
        return child != null && (child == n || contains(child, n) || follows(child, n));
    }

    static int index(Node n) {
        var i = 0;
        for (var p = n.getPreviousSibling(); p != null; p = p.getPreviousSibling()) i++;
        return i;
    }

    static Spot anchor() { return new Spot(anchorNode(), anchorOffset()); }
    static Spot focus() { return new Spot(focusNode(), focusOffset()); }

    static void select(Spot anchor, Spot head) {
        if (!anchor.equals(anchor()) || !head.equals(focus())) Dom.select(anchor.dom, anchor.offset, head.dom, head.offset);
    }
}
