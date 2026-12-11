package es.hugoalvarezajenjo.sproutstudio.domain.editing

import androidx.compose.ui.text.TextRange
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class SnippetSessionTest {

    // "loop item\n  A -> B: step\nend\n": hole 1 is "item", hole 2 "step", then the end.
    private val text = "loop item\n  A -> B: step\nend\n"
    private val stops = listOf(TextRange(5, 9), TextRange(20, 24), TextRange(text.length))

    @Test
    fun `typing in a hole moves the holes after it`() {
        val s = SnippetSession.of(stops)!!
        val typed = text.replaceRange(5, 9, "each order")
        val after = assertNotNull(s.follow(text, typed))
        assertEquals(TextRange(5, 15), after.current)
        val (hole2, _) = after.next()
        assertEquals("step", typed.substring(hole2.min, hole2.max))
    }

    @Test
    fun `an edit outside the hole ends the session`() {
        val s = SnippetSession.of(stops)!!
        assertNull(s.follow(text, text.replaceRange(20, 24, "go")))
    }

    @Test
    fun `tab reaches the end and the session is over`() {
        val (hole2, s2) = SnippetSession.of(stops)!!.next()
        assertEquals(TextRange(20, 24), hole2)
        val (end, s3) = s2!!.next()
        assertEquals(TextRange(text.length), end)
        assertNull(s3)
    }

    @Test
    fun `shift-tab goes back`() {
        val (_, s2) = SnippetSession.of(stops)!!.next()
        assertEquals(TextRange(5, 9), s2!!.previous().first)
    }

    @Test
    fun `nothing to tab through without holes`() {
        assertNull(SnippetSession.of(listOf(TextRange(3))))
        assertNull(SnippetSession.of(emptyList()))
    }
}
