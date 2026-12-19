package prosefx.web;

import static prosefx.core.commands.Commands.*;
import static prosefx.web.Draw.PAGE;

import java.util.*;
import org.teavm.jso.dom.html.*;
import prosefx.core.commands.Command;
import prosefx.core.editor.EditorModel;
import prosefx.markdown.Lossless;

/** The page: a toolbar, the editor, and its Markdown beside it, which can be edited too. */
public final class Main {
    static EditorModel model;
    static WebView view;
    static final Map<HTMLElement, Command> BUTTONS = new LinkedHashMap<>();

    static void button(String label, Command command) {
        var b = PAGE.createElement("button");
        b.setInnerText(label);
        b.addEventListener("mousedown", e -> e.preventDefault());
        b.addEventListener("click", e -> { model.run(command); view.focus(); });
        PAGE.getElementById("bar").appendChild(b);
        BUTTONS.put(b, command);
    }

    static void show() {
        var doc = model.state().getDoc();
        BUTTONS.forEach((b, command) -> { if (command.applies(model.state())) b.removeAttribute("disabled"); else b.setAttribute("disabled", ""); });
        var markdown = PAGE.getElementById("markdown").<HTMLTextAreaElement>cast();
        if (PAGE.getActiveElement() != markdown) markdown.setValue(Lossless.write(doc));
        var text = doc.textBetween(0, doc.getContent().getSize(), " ", " ").strip();
        PAGE.getElementById("words").setInnerText((text.isEmpty() ? 0 : text.split("\\s+").length) + " words");
    }

    public static void main(String[] args) {
        var markdown = PAGE.getElementById("markdown").<HTMLTextAreaElement>cast();
        model = new EditorModel(Lossless.read(markdown.getValue()));
        view = new WebView(model, PAGE.getElementById("editor"));
        button("Bold", bold);
        button("Italic", italic);
        button("Heading", cycleHeading);
        button("Bullets", bulletList);
        button("Numbers", orderedList);
        button("Indent", indent);
        button("Outdent", outdent);
        button("Undo", undo);
        button("Redo", redo);
        model.onChange((old, now) -> show());
        markdown.addEventListener("input", e -> model.load(Lossless.read(markdown.getValue())));
        markdown.addEventListener("blur", e -> show());
        show();
        view.focus();
    }
}
