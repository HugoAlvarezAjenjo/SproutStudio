package es.hugoalvarezajenjo.sproutstudio.domain.plantuml

import androidx.compose.ui.text.TextRange

/**
 * Extend Selection: the next larger piece of code around [TextRange] `sel`, from the word to the
 * line, the inside of a block, the whole block (a `{ }`, an `alt … end`, a note, a diagram) and
 * finally the whole text. Null when there is nothing larger.
 */
object ExpandSelection {

    fun expand(text: String, sel: TextRange): TextRange? =
        candidates(text, sel).filter { it.min <= sel.min && it.max >= sel.max && it.length > sel.length }
            .minByOrNull { it.length }

    private fun candidates(text: String, sel: TextRange): List<TextRange> {
        val starts = TextLines.starts(text)
        fun lineStart(line: Int) = starts[line]
        fun lineEnd(line: Int) = TextLines.end(text, starts, line)
        /** Lines [from]..[to] without the indent of the first one. */
        fun lines(from: Int, to: Int): TextRange? {
            if (from > to) return null
            var s = lineStart(from)
            val e = lineEnd(to)
            while (s < e && text[s].isWhitespace()) s++
            return if (s < e) TextRange(s, e) else null
        }
        val first = TextLines.of(starts, sel.min)
        val last = TextLines.of(starts, sel.max)
        val out = ArrayList<TextRange>()
        word(text, sel)?.let(out::add)
        lines(first, last)?.let(out::add)
        for (r in Folding.regions(text)) {
            lines(r.startLine + 1, r.endLine - 1)?.let(out::add)
            lines(r.startLine, r.endLine)?.let(out::add)
        }
        out += TextRange(0, text.length)
        return out
    }

    private fun isWordChar(c: Char) = c.isLetterOrDigit() || c == '_' || c == '$'

    /** The word the selection sits in, when it is inside one. */
    private fun word(text: String, sel: TextRange): TextRange? {
        var s = sel.min
        var e = sel.max
        if (text.substring(s, e).any { !isWordChar(it) }) return null
        while (s > 0 && isWordChar(text[s - 1])) s--
        while (e < text.length && isWordChar(text[e])) e++
        return if (s < e) TextRange(s, e) else null
    }
}
