package es.hugoalvarezajenjo.sproutstudio.domain.plantuml

import androidx.compose.ui.text.TextRange
import es.hugoalvarezajenjo.sproutstudio.domain.editing.SelectionSteps
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ExpandSelectionTest {

    private val text = "@startuml\nclass Pizza {\n  +slice()\n  +bake()\n}\n@enduml"

    /** The texts a caret at [at] expands through, one step at a time. */
    private fun steps(at: Int): List<String> {
        val out = ArrayList<String>()
        var sel = TextRange(at)
        while (true) {
            sel = ExpandSelection.expand(text, sel) ?: break
            out += text.substring(sel.min, sel.max)
        }
        return out
    }

    @Test
    fun `grows from the word to the whole text`() {
        assertEquals(
            listOf(
                "slice",
                "+slice()",
                "+slice()\n  +bake()",
                "class Pizza {\n  +slice()\n  +bake()\n}",
                text, // the diagram, which is the whole text here
            ),
            steps(text.indexOf("lice")),
        )
    }

    @Test
    fun `nothing is larger than the whole text`() =
        assertNull(ExpandSelection.expand(text, TextRange(0, text.length)))

    @Test
    fun `shrink walks back the steps expand took`() {
        val s = SelectionSteps()
        val caret = TextRange(text.indexOf("bake"))
        val word = s.expand(text, caret)!!
        val line = s.expand(text, word)!!
        assertEquals("+bake()", text.substring(line.min, line.max))
        assertEquals(word, s.shrink(text, line))
        assertEquals(caret, s.shrink(text, word))
        assertNull(s.shrink(text, caret))
    }

    @Test
    fun `a selection changed by hand starts over`() {
        val s = SelectionSteps()
        val word = s.expand(text, TextRange(text.indexOf("bake")))!!
        assertNull(s.shrink(text, TextRange(word.min, word.max - 1)))
    }
}
