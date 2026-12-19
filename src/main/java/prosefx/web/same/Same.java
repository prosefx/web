package prosefx.web.same;

import static prosefx.core.commands.Commands.*;

import java.util.*;
import prosefx.core.commands.Command;
import prosefx.core.editor.EditorModel;
import prosefx.core.pm.Pm;
import prosefx.markdown.*;

/** The same editing session on the JVM and as JavaScript: what it prints has to be the same, letter for letter. */
public final class Same {
    static final List<String> OUT = new ArrayList<>();
    static EditorModel editor;

    static void show(String what) {
        var s = editor.state().getSelection();
        OUT.add("--- " + what + " [" + s.getFrom() + "," + s.getTo() + "]\n" + Markdown.write(editor.state().getDoc()) + "\n" + Tree.of(editor.state().getDoc()));
    }

    /** prosefx's lossless reader and writer: a text with everything, read, edited in one place, written. */
    static void lossless() {
        var text = "---\ntitle: x\n---\n# Title `code`\n\n* one\n\t* two **b** _i_\n1. first\n2. second\n\n```java\nvar x = 1;\n```\n>> a comment\n\nlast line without an end [link](https://example.org)";
        OUT.add("--- lossless: untouched " + Lossless.write(Lossless.read(text)).equals(text));
        editor = new EditorModel(Lossless.read(text));
        type(" and *more*");
        OUT.add(Lossless.write(editor.state().getDoc()));
        show("after the lossless reader");
    }

    static void type(String text) { text.codePoints().forEach(c -> editor.type(Character.toString(c))); }
    static void run(Command c, int times) { for (var i = 0; i < times; i++) editor.run(c); }

    static void session() {
        editor = new EditorModel(Markdown.read("First *paragraph*, with a [link](https://example.org).\n\n- one\n- two\n"));
        show("read from Markdown");
        editor.load(Markdown.read(""));
        type("# Typed heading");
        run(enter, 1);
        type("Text with **bold** and _italic_ and `code`.");
        show("input rules for a heading and marks");
        run(enter, 1);
        type("- one");
        run(enter, 1);
        type("two");
        run(indent, 1);
        show("a list, the second item under the first");
        run(enter, 2);
        run(outdent, 1);
        type("after");
        show("out of the list");
        var doc = editor.state().getDoc();
        editor.select(Pm.text(doc, 2, 7));
        run(italic, 1);
        run(bold, 1);
        show("marks on a selection");
        run(undo, 1);
        show("undone");
        run(redo, 1);
        show("done again");
        run(backspace, 1);
        show("the selection deleted");
    }

    /** The same numbers everywhere; java.util.Random with a seed gives other ones under TeaVM than on the JVM. */
    static final class Dice {
        long x;
        Dice(long seed) { x = seed; }
        int nextInt(int n) { x = x * 6364136223846793005L + 1442695040888963407L; return (int) ((x >>> 33) % n); }
    }

    /** Anything an editor can be asked to do, at random places; the seed makes it the same everywhere. */
    static void random(int steps) {
        var r = new Dice(20261219);
        var commands = List.of(enter, backspace, delete, indent, outdent, bold, italic, bulletList, orderedList, cycleHeading, hardBreak, clearFormatting, undo, redo);
        var words = List.of("a", "Java ", "# ", "- ", "1. ", "**x** ", "_y_ ", "नमस्ते ", "😀", "`c` ", "\"q\" ");
        var applied = 0;
        for (var i = 0; i < steps; i++) {
            var size = editor.state().getDoc().getContent().getSize();
            if (r.nextInt(4) == 0) {
                var doc = editor.state().getDoc();
                var at = r.nextInt(size + 1);
                editor.select(Pm.between(doc.resolve(at), doc.resolve(Math.min(size, at + (r.nextInt(3) == 0 ? r.nextInt(12) : 0)))));
            }
            if (size > 1500) editor.load(Markdown.read("start again"));
            else if (r.nextInt(2) == 0) type(words.get(r.nextInt(words.size())));
            else if (editor.run(commands.get(r.nextInt(commands.size())))) applied++;
            if (i % 250 == 0) {
                show("random step " + i);
                OUT.add("lossless: " + Lossless.write(Lossless.read(Lossless.write(editor.state().getDoc()))));
            }
        }
        editor.state().getDoc().check();
        show(applied + " random commands applied");
    }

    static String ascii(String s) {
        var out = new StringBuilder();
        for (var c : s.toCharArray()) out.append(c < 127 ? String.valueOf(c) : "{" + Integer.toHexString(c) + "}");
        return out.toString();
    }

    public static void main(String[] args) {
        session();
        random(3000);
        lossless();
        OUT.forEach(s -> System.out.println(ascii(s)));
    }
}
