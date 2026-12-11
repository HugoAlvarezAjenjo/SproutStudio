package es.hugoalvarezajenjo.sproutstudio.domain.plantuml

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/** Pure editing helpers; everything here is unit-testable without UI. */
object EditOps {

    const val INDENT = "  "

    private val opensBlock = Regex(
        """(\{\s*$)|^\s*(alt|else|opt|loop|par|break|critical|group|box|if|elseif|while|repeat|fork|split|partition|switch|case|note(?!.*:)|legend|package|namespace|rectangle|node|state|together)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val closesBlock = Regex("""^\s*(\}|end\b|endif|endwhile|end fork|end split|endswitch|end note|endlegend|end box|else\b|elseif\b)""", RegexOption.IGNORE_CASE)


    /**
     * Enter: if the current line is a block closer (`end`, `}`, `else`…) first pull it back one
     * level, then keep the line's indent and add one level after a block opener. Between `{` and
     * `}` the closing brace moves to its own line at the opener's level, and the caret stays on
     * the indented line in between.
     */
    fun newline(v: TextFieldValue): TextFieldValue {
        val dedented = dedentCloser(v)
        val text = dedented.text
        val caret = dedented.selection.min
        val ls = TextLines.startAt(text, caret)
        val beforeCaret = text.substring(ls, caret)
        val indent = beforeCaret.takeWhile { it == ' ' || it == '\t' }
        val extra = if (opensBlock.containsMatchIn(beforeCaret)) INDENT else ""
        val end = dedented.selection.max
        val gap = text.substring(end, TextLines.endAt(text, end)).takeWhile { it == ' ' || it == '\t' }
        if (beforeCaret.trimEnd().endsWith('{') && text.startsWith("}", end + gap.length)) {
            val body = "\n" + indent + extra
            val newText = text.substring(0, caret) + body + "\n" + indent + text.substring(end + gap.length)
            return TextFieldValue(newText, TextRange(caret + body.length))
        }
        return replaceSelection(dedented, "\n" + indent + extra)
    }

    /** If the line up to the caret is a closer and is indented, remove one indent level. */
    fun dedentCloser(v: TextFieldValue): TextFieldValue {
        val text = v.text
        val caret = v.selection.min
        val ls = TextLines.startAt(text, caret)
        val line = text.substring(ls, caret)
        if (!line.startsWith(INDENT) || !closesBlock.containsMatchIn(line)) return v
        // A closer sits at its opener's level: the previous line's level if that line is the
        // opener itself, otherwise one level less than the block body.
        val prev = text.substring(0, ls).trimEnd('\n').substringAfterLast('\n')
        val prevIndent = prev.takeWhile { it == ' ' }.length
        val expected = if (opensBlock.containsMatchIn(prev)) prevIndent else (prevIndent - INDENT.length).coerceAtLeast(0)
        val ownIndent = line.takeWhile { it == ' ' }.length
        if (ownIndent <= expected) return v
        val newText = text.substring(0, ls) + line.removePrefix(INDENT) + text.substring(caret)
        return TextFieldValue(newText, TextRange(caret - INDENT.length))
    }

    fun indent(v: TextFieldValue): TextFieldValue {
        if (v.selection.collapsed) return replaceSelection(v, INDENT)
        return mapLines(v) { INDENT + it }
    }

    fun outdent(v: TextFieldValue): TextFieldValue = mapLines(v) { line ->
        when {
            line.startsWith(INDENT) -> line.removePrefix(INDENT)
            line.startsWith("\t") || line.startsWith(" ") -> line.substring(1)
            else -> line
        }
    }

    /** Cmd+/ : toggle PlantUML line comments (`'`). */
    fun toggleComment(v: TextFieldValue): TextFieldValue {
        val (s, e) = selectedLineRange(v)
        val lines = v.text.substring(s, e).split('\n')
        val allCommented = lines.filter { it.isNotBlank() }.all { it.trimStart().startsWith("'") }
        return mapLines(v) { line ->
            if (line.isBlank()) line
            else if (allCommented) {
                val i = line.indexOf('\'')
                line.removeRange(i, if (line.getOrNull(i + 1) == ' ') i + 2 else i + 1)
            } else {
                val ind = line.takeWhile { it == ' ' || it == '\t' }
                "$ind' ${line.substring(ind.length)}"
            }
        }
    }

    /** Cmd+D : duplicate the current line(s) below. */
    fun duplicateLines(v: TextFieldValue): TextFieldValue {
        val (s, e) = selectedLineRange(v)
        val block = v.text.substring(s, e)
        val newText = v.text.substring(0, e) + "\n" + block + v.text.substring(e)
        val shift = block.length + 1
        return TextFieldValue(newText, TextRange(v.selection.start + shift, v.selection.end + shift))
    }

    fun selectLine(text: String, line: Int): TextRange {
        var start = 0
        repeat((line - 1).coerceAtLeast(0)) {
            val nl = text.indexOf('\n', start)
            if (nl < 0) return TextRange(text.length)
            start = nl + 1
        }
        return TextRange(start, TextLines.endAt(text, start))
    }

    /** Start of the first and end of the last line the selection touches (a trailing `\n` doesn't count). */
    internal fun selectedLineRange(v: TextFieldValue): Pair<Int, Int> {
        val text = v.text
        val s = TextLines.startAt(text, v.selection.min)
        val endPos = if (!v.selection.collapsed && v.selection.max > 0 && text.getOrNull(v.selection.max - 1) == '\n') v.selection.max - 1 else v.selection.max
        return s to TextLines.endAt(text, endPos.coerceAtLeast(s))
    }

    private fun mapLines(v: TextFieldValue, f: (String) -> String): TextFieldValue {
        val (s, e) = selectedLineRange(v)
        val old = v.text.substring(s, e)
        val lines = old.split('\n')
        val mapped = lines.map(f)
        val newBlock = mapped.joinToString("\n")
        val newText = v.text.substring(0, s) + newBlock + v.text.substring(e)
        val firstDelta = mapped.first().length - lines.first().length
        return if (v.selection.collapsed) {
            TextFieldValue(newText, TextRange((v.selection.start + firstDelta).coerceIn(s, s + newBlock.length)))
        } else {
            TextFieldValue(newText, TextRange(s, s + newBlock.length))
        }
    }

    /** A snippet put into a text: the new value, with its first hole selected, and every hole ([Snippet]). */
    data class Placed(val value: TextFieldValue, val stops: List<TextRange>)

    /** Inserts snippet [body] at the caret, on its own line. */
    fun insertSnippet(v: TextFieldValue, body: String): Placed {
        val s = Snippet.parse(body)
        val at = v.selection.min
        val prefix = if (at > 0 && v.text[at - 1] != '\n') "\n" else ""
        val t = v.text.substring(0, at) + prefix + s.text + v.text.substring(v.selection.max)
        return placed(t, s.stopsAt(at + prefix.length), end = at + prefix.length + s.text.length)
    }

    /**
     * Inserts a gallery template. A whole-diagram template dropped into a blank document becomes
     * its entire content; otherwise (a block, or a non-empty document) it goes in at the caret.
     */
    fun insertTemplate(v: TextFieldValue, template: Template): Placed {
        if (template.whole && v.text.isBlank()) {
            val s = Snippet.parse(template.body)
            return placed(s.text, s.stops, end = s.text.length)
        }
        return insertSnippet(v, template.body)
    }

    private fun placed(text: String, stops: List<TextRange>, end: Int) =
        Placed(TextFieldValue(text, stops.firstOrNull() ?: TextRange(end)), stops)

    private fun replaceSelection(v: TextFieldValue, insert: String): TextFieldValue {
        val t = v.text.substring(0, v.selection.min) + insert + v.text.substring(v.selection.max)
        return TextFieldValue(t, TextRange(v.selection.min + insert.length))
    }
}
