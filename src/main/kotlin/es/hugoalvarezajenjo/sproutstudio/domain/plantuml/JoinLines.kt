package es.hugoalvarezajenjo.sproutstudio.domain.plantuml

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * ⌃⇧J (Ctrl+Shift+J): joins the caret line with the next one, or every line the selection
 * touches. Each joined line loses its indent and goes on after one space, as in IntelliJ.
 */
object JoinLines {

    fun join(v: TextFieldValue): TextFieldValue {
        val text = v.text
        var (s, e) = EditOps.selectedLineRange(v)
        if (text.indexOf('\n', s).let { it < 0 || it >= e }) {
            if (e >= text.length) return v
            e = TextLines.endAt(text, e + 1)
        }
        val lines = text.substring(s, e).split('\n')
        val first = lines.first().trimEnd()
        val joined = lines.drop(1).map { it.trim() }.fold(first) { acc, part ->
            if (acc.isEmpty() || part.isEmpty()) acc + part else "$acc $part"
        }
        val newText = text.substring(0, s) + joined + text.substring(e)
        val selection = if (v.selection.collapsed) TextRange(s + first.length) else TextRange(s, s + joined.length)
        return TextFieldValue(newText, selection)
    }
}
