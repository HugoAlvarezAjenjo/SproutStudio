package es.hugoalvarezajenjo.sproutstudio.domain.plantuml

/**
 * The `@start…`/`@end…` blocks of a file, found the way PlantUML finds them, so a block number
 * here is the same diagram the preview shows as "1 of 2". PlantUML's rules (checked against the
 * bundled jar in `DiagramBlocksAgreeWithPlantUmlTest`):
 * - `@start` and `@end` are lower case and need a word after them (`@startuml`, `@endmindmap`);
 *   leading spaces are fine.
 * - Inside an open block another `@start…` is plain text, and any `@end…` closes it.
 * - A block that is never closed is not a diagram.
 */
object DiagramBlocks {

    /** One closed block: [kind] is what follows `@start` (`uml`, `mindmap`); lines are 0-based. */
    data class Block(val kind: String, val startLine: Int, val endLine: Int)

    /** The closed blocks of [text], in order. */
    fun of(text: String): List<Block> = scan(text).blocks

    /** Each closed block's `title` line, in order; null for a block without one. */
    fun titles(text: String): List<String?> {
        val lines = text.split('\n')
        return of(text).map { b -> titleIn(lines, b.startLine + 1 until b.endLine) }
    }

    /** The first `title` line among [lines] at [range] (0-based), or null. The Outline uses it too. */
    fun titleIn(lines: List<String>, range: IntRange): String? =
        range.firstNotNullOfOrNull { titleLine.find(lines[it])?.groupValues?.get(1) }

    /**
     * The file name, without extension, for diagram [index] of a file called [base] that has
     * [count] diagrams: `pizza` when it is the only one, else `pizza-2`, numbered as the preview
     * numbers them. The app and `sproutstudio --export` name their exports this way.
     */
    fun exportName(base: String, index: Int, count: Int): String = if (count <= 1) base else "$base-${index + 1}"

    /** The kind of the block still open at the end of [text] (it needs an `@end…`), or null. */
    fun unclosed(text: String): String? = scan(text).open?.first

    /** The 0-based line of the `@start…` that [unclosed] is about, or null. */
    fun unclosedLine(text: String): Int? = scan(text).open?.second

    private class Scan(val blocks: List<Block>, val open: Pair<String, Int>?)

    private val start = Regex("""^\s*@start(\w+)""")
    private val end = Regex("""^\s*@end\w+""")
    private val titleLine = Regex("""^\s*title\s+(.+?)\s*$""", RegexOption.IGNORE_CASE)

    private fun scan(text: String): Scan {
        val starts = TextLines.starts(text)
        val blocks = ArrayList<Block>()
        var open: Pair<String, Int>? = null
        for (line in starts.indices) {
            val l = text.substring(starts[line], TextLines.end(text, starts, line))
            val o = open
            if (o == null) {
                start.find(l)?.let { open = it.groupValues[1] to line }
            } else if (end.containsMatchIn(l)) {
                blocks += Block(o.first, o.second, line)
                open = null
            }
        }
        return Scan(blocks, open)
    }
}
