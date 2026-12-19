package prosefx.web;

import static prosefx.core.commands.Commands.*;

import java.util.Map;
import org.teavm.jso.JSObject;
import org.teavm.jso.core.JSArray;
import org.teavm.jso.dom.events.*;
import org.teavm.jso.dom.html.*;
import prosefx.core.commands.Command;
import prosefx.core.editor.EditorModel;
import prosefx.core.pm.Pm;
import prosefx.markdown.Markdown;
import teavmfans.ts2jso.runtime.Js;

/** prosefx's editor on a page. It draws the document and turns what the browser reports into prosefx's commands; what an edit does is decided there. */
final class WebView {
    /** What the browser calls an edit, and the command for it. */
    static final Map<String, Command> EDITS = Map.of("insertParagraph", enter, "insertLineBreak", hardBreak, "deleteContentBackward", backspace, "deleteContentForward", delete,
            "formatBold", bold, "formatItalic", italic, "historyUndo", undo, "historyRedo", redo, "deleteByCut", backspace, "insertUnorderedList", bulletList);
    static final Map<String, Command> KEYS = Map.of("b", bold, "i", italic, "z", undo, "y", redo, "Z", redo);

    final EditorModel model;
    final HTMLElement dom;
    Drawn drawn;
    boolean composing;

    WebView(EditorModel model, HTMLElement dom) {
        this.model = model;
        this.dom = dom;
        dom.setAttribute("contenteditable", "true");
        dom.setAttribute("spellcheck", "false");
        model.onChange((old, now) -> show());
        dom.addEventListener("beforeinput", this::input);
        dom.addEventListener("keydown", this::key);
        dom.addEventListener("paste", this::paste);
        dom.addEventListener("compositionstart", e -> composing = true);
        dom.addEventListener("compositionend", this::composed);
        Draw.PAGE.addEventListener("selectionchange", e -> { if (!composing && focused()) readSelection(); });
        show();
    }

    boolean focused() { return Draw.PAGE.getActiveElement() == dom; }

    void show() {
        var now = new Drawn(model.state().getDoc(), dom, dom);
        Draw.children(now, drawn);
        drawn = now;
        if (focused()) writeSelection();
    }

    void focus() {
        dom.focus();
        writeSelection();
    }

    void writeSelection() {
        var s = model.state().getSelection();
        Spot.select(Spot.of(drawn, s.getAnchor()), Spot.of(drawn, s.getHead()));
    }

    /** Takes over where the person has put the caret. */
    void readSelection() {
        if (Dom.anchorNode() == null) return;
        select(Spot.anchor().position(drawn), Spot.focus().position(drawn));
    }

    void select(int anchor, int head) {
        var s = model.state().getSelection();
        if (anchor < 0 || head < 0 || anchor == s.getAnchor() && head == s.getHead()) return;
        var doc = model.state().getDoc();
        model.select(Pm.between(doc.resolve(anchor), doc.resolve(head)));
    }

    void input(Event e) {
        var type = Js.str(Js.get(e, "inputType"));
        if (type.equals("insertCompositionText")) return;
        e.preventDefault();
        readSelection();
        var command = EDITS.get(type);
        if (command != null) { model.run(command); return; }
        reach(e);
        if (type.startsWith("delete")) model.run(backspace);
        else if (type.startsWith("insert") && Js.str(Js.get(e, "data")) != null) model.type(Js.str(Js.get(e, "data")));
    }

    /** A word deleted or replaced by a spelling suggestion: the browser says which part it means. */
    void reach(Event e) {
        JSArray<JSObject> ranges = Js.call(e, "getTargetRanges");
        if (ranges.getLength() == 0) return;
        var r = ranges.get(0);
        select(new Spot(Js.get(r, "startContainer"), Js.integer(Js.get(r, "startOffset"))).position(drawn), new Spot(Js.get(r, "endContainer"), Js.integer(Js.get(r, "endOffset"))).position(drawn));
    }

    void key(Event event) {
        var e = (KeyboardEvent) event;
        var command = e.isCtrlKey() || e.isMetaKey() ? KEYS.get(e.getKey()) : e.getKey().equals("Tab") ? e.isShiftKey() ? outdent : indent : null;
        if (command == null) return;
        e.preventDefault();
        readSelection();
        model.run(command);
    }

    void paste(Event e) {
        e.preventDefault();
        readSelection();
        var text = Js.str(Js.call(Js.get(e, "clipboardData"), "getData", Js.of("text/plain")));
        if (text == null || text.isEmpty()) return;
        var content = Markdown.read(text).getContent();
        var open = content.getFirstChild().isTextblock() ? 1 : 0;
        model.dispatch(model.state().getTr().replaceSelection(Pm.slice(content, open, content.getLastChild().isTextblock() ? 1 : 0)));
    }

    /** An input method has changed the page by itself: draw it anew as the document has it, then type the result. */
    void composed(Event e) {
        composing = false;
        var text = Js.str(Js.get(e, "data"));
        drawn = null;
        show();
        if (text != null && !text.isEmpty()) model.type(text);
    }
}
