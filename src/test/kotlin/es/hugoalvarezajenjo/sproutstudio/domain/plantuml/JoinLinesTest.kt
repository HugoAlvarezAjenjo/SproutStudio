package es.hugoalvarezajenjo.sproutstudio.domain.plantuml

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class JoinLinesTest {

    private fun at(text: String, caret: Int) = TextFieldValue(text, TextRange(caret))

    @Test
    fun `joins the caret line with the next, dropping its indent`() {
        val r = JoinLines.join(at("A -> B\n  : hello\nC", 2))
        assertEquals("A -> B : hello\nC", r.text)
        assertEquals(TextRange(6), r.selection, "caret where the lines met")
    }

    @Test
    fun `trailing spaces before the join collapse into one`() {
        assertEquals("note left: one two", JoinLines.join(at("note left: one   \n   two", 0)).text)
    }

    @Test
    fun `an empty line joins without a space`() {
        assertEquals("A\n", JoinLines.join(at("A\n\n", 0)).text)
        assertEquals("B", JoinLines.join(at("\n  B", 0)).text)
    }

    @Test
    fun `a selection joins every line it touches and stays selected`() {
        val text = "@startuml\nclass A {\n  +name\n}\n@enduml"
        val start = text.indexOf("class")
        val end = text.indexOf("}") + 1
        val r = JoinLines.join(TextFieldValue(text, TextRange(start, end)))
        assertEquals("@startuml\nclass A { +name }\n@enduml", r.text)
        assertEquals("class A { +name }", r.text.substring(r.selection.min, r.selection.max))
    }

    @Test
    fun `a selection inside one line joins it with the next`() {
        assertEquals("AB CD", JoinLines.join(TextFieldValue("AB\nCD", TextRange(0, 1))).text)
    }

    @Test
    fun `the last line has nothing to join`() {
        val v = at("A\nB", 3)
        assertSame(v, JoinLines.join(v))
    }
}
