package es.hugoalvarezajenjo.sproutstudio.domain.plantuml

import androidx.compose.ui.text.TextRange
import kotlin.test.Test
import kotlin.test.assertEquals

class SnippetTest {

    @Test
    fun `holes come in number order, then the end marker`() {
        val s = Snippet.parse("alt \${2:b}\n\${1:a} $0!")
        assertEquals("alt b\na !", s.text)
        assertEquals(listOf(TextRange(6, 7), TextRange(4, 5), TextRange(8)), s.stops)
    }

    @Test
    fun `without an end marker the caret ends after the text`() {
        val s = Snippet.parse("note \${1:right}\n")
        assertEquals(listOf(TextRange(5, 10), TextRange(11)), s.stops)
    }

    @Test
    fun `a lone end marker is just where the caret goes`() {
        val s = Snippet.parse("class $0Animal")
        assertEquals("class Animal", s.text)
        assertEquals(listOf(TextRange(6)), s.stops)
    }

    @Test
    fun `plain text has no stops`() = assertEquals(Snippet("A -> B", emptyList()), Snippet.parse("A -> B"))

    @Test
    fun `stops move with the text`() =
        assertEquals(listOf(TextRange(13, 14)), Snippet.parse("\${1:x}").stopsAt(13).take(1))
}
