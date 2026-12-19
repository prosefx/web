package prosefx.web.teavm.classlib.java.util;

import java.util.Objects;

/** java.util.StringJoiner, which TeaVM 0.17 does not have. */
public final class TStringJoiner {
    final String between, before, after;
    StringBuilder text;
    String empty;

    public TStringJoiner(CharSequence between) { this(between, "", ""); }

    public TStringJoiner(CharSequence between, CharSequence before, CharSequence after) {
        this.between = between.toString();
        this.before = before.toString();
        this.after = after.toString();
    }

    public TStringJoiner setEmptyValue(CharSequence empty) {
        this.empty = Objects.requireNonNull(empty).toString();
        return this;
    }

    public TStringJoiner add(CharSequence more) {
        text = text == null ? new StringBuilder() : text.append(between);
        text.append(more);
        return this;
    }

    public int length() { return toString().length(); }

    @Override
    public String toString() { return text == null && empty != null ? empty : before + (text == null ? "" : text) + after; }
}
