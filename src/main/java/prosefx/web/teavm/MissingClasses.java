package prosefx.web.teavm;

import org.teavm.extension.spi.substitution.SimpleSubstitutionPolicy;
import org.teavm.extension.spi.substitution.SubstitutionSink;

/** Where TeaVM finds the JDK classes it does not have itself: java.util.StringJoiner is classlib.java.util.TStringJoiner here. */
public final class MissingClasses extends SimpleSubstitutionPolicy {
    @Override
    public void contribute(SubstitutionSink sink) { sink.selectClasses(inPackage("java", true)).packagePrefix("prosefx.web.teavm.classlib.").simpleNamePrefix("T"); }
}
