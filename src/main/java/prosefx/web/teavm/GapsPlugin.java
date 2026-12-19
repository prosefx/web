package prosefx.web.teavm;

import org.teavm.classlib.impl.JCLPlugin;
import org.teavm.model.*;
import org.teavm.model.emit.ProgramEmitter;
import org.teavm.vm.spi.*;

/**
 * Runs inside TeaVM's compiler and fills what TeaVM 0.17 lacks for prosefx; prosefx itself is not changed. Kotlin calls java.lang.Integer "Int"; TeaVM 0.17 leaves Kotlin's table of names out and answers
 * "Integer", and prosemirror-kotlin checks the types of attributes by these names. This puts Kotlin's names back.
 */
@After(JCLPlugin.class)
public final class GapsPlugin implements TeaVMPlugin {
    @Override
    public void install(TeaVMHost host) { host.add(new Names());
        host.add(new Matchers()); }

    static final class Names implements ClassHolderTransformer {
        @Override
        public void transformClass(ClassHolder cls, ClassHolderTransformerContext context) {
            if (!cls.getName().equals("kotlin.jvm.internal.ClassReference$Companion")) return;
            for (var m : cls.getMethods()) if (m.getName().equals("getClassSimpleName")) {
                var pe = ProgramEmitter.create(m, context.getHierarchy());
                pe.invoke(KotlinNames.class, "simple", String.class, pe.var(1, Class.class)).returnValue();
            }
        }
    }

    /** Adds the missing methods to Matcher, each a call of the one in Regex. */
    static final class Matchers implements ClassHolderTransformer {
        @Override
        public void transformClass(ClassHolder cls, ClassHolderTransformerContext context) {
            if (!cls.getName().equals("java.util.regex.Matcher")) return;
            add(cls, context, "results", java.util.stream.Stream.class);
            add(cls, context, "replaceAll", String.class, java.util.function.Function.class);
        }

        static void add(ClassHolder cls, ClassHolderTransformerContext context, String name, Class<?> returns, Class<?>... params) {
            var types = java.util.stream.Stream.concat(java.util.Arrays.stream(params), java.util.stream.Stream.of(returns)).toArray(Class<?>[]::new);
            var d = new MethodDescriptor(name, types);
            if (cls.getMethod(d) != null) return;
            var m = new MethodHolder(d);
            m.setLevel(AccessLevel.PUBLIC);
            cls.addMethod(m);
            var pe = ProgramEmitter.create(m, context.getHierarchy());
            var self = pe.var(0, ValueType.object("java.util.regex.Matcher"));
            (params.length == 0 ? pe.invoke(Regex.class, name, returns, self) : pe.invoke(Regex.class, name, returns, self, pe.var(1, params[0]))).returnValue();
        }
    }
}
