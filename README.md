# prosefx web

The [prosefx](https://github.com/prosefx) editor in a browser.

prosefx is an editor for the desktop, in Java. Its core stands on [prosemirror-kotlin](https://github.com/atlassian-labs/prosemirror-kotlin) by Atlassian (Apache License 2.0), a Kotlin port of [ProseMirror](https://prosemirror.net) by Marijn Haverbeke (MIT), which was written for the web. Here it is back on the web: `prosefx-core` and `prosefx-markdown` 0.1.0 as they are on Maven Central, untouched, compiled to JavaScript by [TeaVM](https://teavm.org). prosefx is an independent project and is not affiliated with ProseMirror or Atlassian.

![prosefx in Chrome: the editor on the left, the same document as Markdown on the right](docs/screenshot.png)

## Try it

JDK 25 and Maven.

```sh
mvn package
jwebserver -p 8000        # comes with the JDK; then open http://localhost:8000
```

The Markdown on the right is written by prosefx's lossless writer at every change, and can be edited too.

## The same on both sides

`test/same.sh` runs one program twice, on the JVM and as JavaScript: an editing session, 3,000 random edits, and the lossless Markdown reader and writer. It prints every document, 986 lines in all, and they are identical.

`test/type-into-chrome.mjs` types into the page with real key events: nested lists, input rules, marks, selecting by keys, undo, text in Devanagari, emoji.

## What is in here

- `prosefx.web`, 400 lines: the view. It draws the document and turns what the browser reports (`beforeinput`, keys, the selection) into prosefx's commands. What an edit does is decided in `prosefx-core`.
- `prosefx.web.teavm`, 140 lines: what TeaVM 0.17 lacks for prosefx. Kotlin's names for Java's classes (`Int` for `Integer`), `java.util.StringJoiner`, and two methods of `java.util.regex.Matcher`.

The script is 1.3 MB, 340 KB compressed.

## Status

A first version that shows it can be done, not a release. Not tried: phones, and languages typed through an input method, such as Chinese and Japanese. Tables and pictures are drawn only roughly.

## Licence

Apache-2.0, see [LICENSE](LICENSE) and [NOTICE](NOTICE).
