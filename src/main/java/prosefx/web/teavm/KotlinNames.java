package prosefx.web.teavm;

import java.util.Map;

/** What Kotlin calls the classes it shares with Java; the rest have the same simple name in both. */
public final class KotlinNames {
    static final Map<String, String> NAMES = Map.ofEntries(Map.entry("java.lang.Integer", "Int"), Map.entry("int", "Int"), Map.entry("java.lang.Character", "Char"), Map.entry("char", "Char"),
            Map.entry("java.lang.Object", "Any"), Map.entry("boolean", "Boolean"), Map.entry("byte", "Byte"), Map.entry("short", "Short"), Map.entry("long", "Long"), Map.entry("float", "Float"), Map.entry("double", "Double"),
            Map.entry("java.util.Map$Entry", "Entry"));

    private KotlinNames() {}

    public static String simple(Class<?> c) {
        if (c.isArray()) return c.getComponentType().isPrimitive() ? simple(c.getComponentType()) + "Array" : "Array";
        return NAMES.getOrDefault(c.getName(), c.getSimpleName());
    }
}
