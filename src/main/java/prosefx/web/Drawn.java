package prosefx.web;

import com.atlassian.prosemirror.model.Node;
import java.util.*;
import org.teavm.jso.dom.html.HTMLElement;

/** One node of the document as it stands on the page. A node of the document never changes, so the same node keeps its drawing. */
final class Drawn {
    final Node node;
    /** The element for the node, and the one inside it that holds its children. */
    final HTMLElement dom, content;
    /** Blocks inside; empty for a block of text. */
    final List<Drawn> children = new ArrayList<>();
    /** The pieces of a block of text, in order. */
    final List<Piece> pieces = new ArrayList<>();

    /** A text, or something inline that counts as one position. @param at its offset in the block */
    record Piece(org.teavm.jso.dom.xml.Node dom, int at, int size, boolean text) {}

    Drawn(Node node, HTMLElement dom, HTMLElement content) {
        this.node = node;
        this.dom = dom;
        this.content = content;
    }
}
