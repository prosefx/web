#!/bin/bash
# The same editing session on the JVM and as JavaScript: what both print has to be the same, letter for letter. Needs Maven, JDK 25 and bun (or node).
cd "$(dirname "$0")/.." || exit 1
mvn -q -B package -Dmain.class=prosefx.web.same.Same -Djs.name=same.js -Dminify=false || exit 1
mvn -q -B dependency:build-classpath -Dmdep.outputFile=target/cp.txt || exit 1
case "$(uname -s)" in MINGW* | MSYS* | CYGWIN*) sep=';' ;; *) sep=':' ;; esac
java -cp "target/classes$sep$(cat target/cp.txt)" prosefx.web.same.Same | tr -d '\r' > target/jvm.txt
"${JS:-bun}" test/run-same.mjs | tr -d '\r' > target/js.txt
cmp target/jvm.txt target/js.txt && [ -s target/js.txt ] && echo "the same: $(wc -l < target/js.txt) lines"
