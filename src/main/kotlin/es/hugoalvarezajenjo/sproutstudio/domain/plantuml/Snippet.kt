package es.hugoalvarezajenjo.sproutstudio.domain.plantuml

import androidx.compose.ui.text.TextRange

/**
 * A template or completion body with its holes, in VS Code's snippet syntax: `${1:User}` is hole 1
 * with `User` filled in, `$2` an empty hole 2, `$0` where the caret ends. Tab goes through the
 * holes in number order and then to `$0`, or to the end when there is none.
 *
 * [stops] are in that order, as ranges of [text]; empty when the body has no markers at all.
 */
data class Snippet(val text: String, val stops: List<TextRange>) {

    /** The stops once [text] is put at [offset] of a longer text. */
    fun stopsAt(offset: Int): List<TextRange> = stops.map { TextRange(it.start + offset, it.end + offset) }

    companion object {
        private val marker = Regex("""\$\{(\d+):([^}]*)}|\$(\d+)""")

        fun parse(body: String): Snippet {
            val out = StringBuilder()
            val holes = ArrayList<Pair<Int, TextRange>>()
            var last = 0
            for (m in marker.findAll(body)) {
                out.append(body, last, m.range.first)
                val number = (m.groups[1] ?: m.groups[3])!!.value.toInt()
                val default = m.groups[2]?.value.orEmpty()
                holes += number to TextRange(out.length, out.length + default.length)
                out.append(default)
                last = m.range.last + 1
            }
            out.append(body, last, body.length)
            if (holes.isEmpty()) return Snippet(out.toString(), emptyList())
            val numbered = holes.filter { it.first > 0 }.sortedBy { it.first }.map { it.second }
            val end = holes.firstOrNull { it.first == 0 }?.second ?: TextRange(out.length)
            return Snippet(out.toString(), numbered + end)
        }
    }
}
