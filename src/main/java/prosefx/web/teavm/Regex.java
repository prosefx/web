package prosefx.web.teavm;

import java.util.ArrayList;
import java.util.function.Function;
import java.util.regex.*;
import java.util.stream.Stream;

/** Two methods of Matcher that TeaVM 0.17 does not have. */
public final class Regex {
    private Regex() {}

    public static Stream<MatchResult> results(Matcher m) {
        m.reset();
        var out = new ArrayList<MatchResult>();
        while (m.find()) out.add(m.toMatchResult());
        return out.stream();
    }

    public static String replaceAll(Matcher m, Function<MatchResult, String> to) {
        m.reset();
        var out = new StringBuffer();
        while (m.find()) m.appendReplacement(out, to.apply(m));
        return m.appendTail(out).toString();
    }
}
