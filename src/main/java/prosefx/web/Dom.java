package prosefx.web;

import org.teavm.jso.JSBody;
import org.teavm.jso.dom.xml.Node;

/** What TeaVM's own classes do not have: the selection, and which node holds or follows which. */
final class Dom {
    private Dom() {}

    @JSBody(params = {"a", "b"}, script = "return a !== b && a.contains(b);")
    static native boolean contains(Node a, Node b);

    @JSBody(params = {"a", "b"}, script = "return (a.compareDocumentPosition(b) & 4) !== 0;")
    static native boolean follows(Node a, Node b);

    @JSBody(script = "return getSelection().anchorNode;")
    static native Node anchorNode();

    @JSBody(script = "return getSelection().anchorOffset;")
    static native int anchorOffset();

    @JSBody(script = "return getSelection().focusNode;")
    static native Node focusNode();

    @JSBody(script = "return getSelection().focusOffset;")
    static native int focusOffset();

    @JSBody(params = {"a", "ao", "b", "bo"}, script = "getSelection().setBaseAndExtent(a, ao, b, bo);")
    static native void select(Node a, int ao, Node b, int bo);
}
