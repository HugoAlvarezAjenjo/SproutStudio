package es.hugoalvarezajenjo.sproutstudio.domain.editing

import androidx.compose.ui.text.TextRange
import es.hugoalvarezajenjo.sproutstudio.domain.plantuml.ExpandSelection

/**
 * The selections Extend Selection went through, so Shrink Selection can walk back down them.
 * Any other change of selection or text starts over.
 */
class SelectionSteps {
    private val steps = ArrayList<TextRange>()
    private var last: Pair<String, TextRange>? = null

    fun expand(text: String, sel: TextRange): TextRange? {
        if (last != text to sel) steps.clear()
        val next = ExpandSelection.expand(text, sel) ?: return null
        steps += sel
        last = text to next
        return next
    }

    fun shrink(text: String, sel: TextRange): TextRange? {
        if (last != text to sel || steps.isEmpty()) return null
        val prev = steps.removeAt(steps.lastIndex)
        last = text to prev
        return prev
    }
}
