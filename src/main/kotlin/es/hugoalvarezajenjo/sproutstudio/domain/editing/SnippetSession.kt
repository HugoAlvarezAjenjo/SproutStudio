package es.hugoalvarezajenjo.sproutstudio.domain.editing

import androidx.compose.ui.text.TextRange

/**
 * Tab through the holes of a snippet just inserted ([stops], in order, [index] the one being
 * filled). Typing inside the current hole moves the holes after it; an edit anywhere else ends
 * the session, and so does reaching the last stop.
 */
class SnippetSession private constructor(val stops: List<TextRange>, val index: Int) {

    val current: TextRange get() = stops[index]

    /** The next hole to select, and the session after it (null once that hole is the last). */
    fun next(): Pair<TextRange, SnippetSession?> = step(index + 1)

    fun previous(): Pair<TextRange, SnippetSession?> = step((index - 1).coerceAtLeast(0))

    private fun step(i: Int): Pair<TextRange, SnippetSession?> =
        stops[i] to SnippetSession(stops, i).takeIf { i < stops.lastIndex }

    /** This session after the text went from [old] to [new]; null when the edit left the current hole. */
    fun follow(old: String, new: String): SnippetSession? {
        if (old == new) return this
        val prefix = old.commonPrefixWith(new).length
        val suffix = minOf(old.length, new.length).let { max ->
            var n = 0
            while (n < max - prefix && old[old.length - 1 - n] == new[new.length - 1 - n]) n++
            n
        }
        val changeStart = prefix
        val changeEnd = old.length - suffix
        val cur = current
        if (changeStart < cur.min || changeEnd > cur.max) return null
        val delta = new.length - old.length
        val moved = stops.mapIndexed { i, r ->
            when {
                i == index -> TextRange(cur.min, cur.max + delta)
                r.min >= cur.max -> TextRange(r.start + delta, r.end + delta)
                else -> r
            }
        }
        return SnippetSession(moved, index)
    }

    companion object {
        /** A session for [stops], or null when there is nothing to Tab to (no holes, or only the end). */
        fun of(stops: List<TextRange>): SnippetSession? = if (stops.size > 1) SnippetSession(stops, 0) else null
    }
}
