package es.hugoalvarezajenjo.sproutstudio.domain.plantuml

import androidx.compose.ui.text.input.TextFieldValue
import kotlin.test.Test
import kotlin.test.assertEquals

class QuickFixTest {

    private val none: (String) -> Boolean = { false }
    private val all: (String) -> Boolean = { true }

    @Test
    fun `an unclosed diagram offers its own @end from inside it`() {
        val text = "@startuml\nA -> B\n@enduml\n@startyaml\nfruit: Apple\n"
        assertEquals(listOf(QuickFix.CloseDiagram("yaml")), QuickFix.at(text, text.indexOf("Apple"), all))
        assertEquals(emptyList(), QuickFix.at(text, text.indexOf("A ->"), all), "the closed diagram before it is fine")
    }

    @Test
    fun `closing adds the line at the end`() {
        assertEquals("@startyaml\na: 1\n@endyaml\n", QuickFix.close(TextFieldValue("@startyaml\na: 1"), "yaml").text)
        assertEquals("@startyaml\na: 1\n@endyaml\n", QuickFix.close(TextFieldValue("@startyaml\na: 1\n"), "yaml").text)
    }

    @Test
    fun `a missing local include offers to create it, on its line only`() {
        val text = "@startuml\n!include common/style.puml\nA -> B\n@enduml\n"
        assertEquals(listOf(QuickFix.CreateInclude("common/style.puml")), QuickFix.at(text, text.indexOf("style"), none))
        assertEquals(emptyList(), QuickFix.at(text, text.indexOf("A ->"), none))
        assertEquals(emptyList(), QuickFix.at(text, text.indexOf("style"), all), "the file is there")
    }

    @Test
    fun `stdlib and remote includes are not files to create`() {
        val text = "@startuml\n!include <C4/C4_Context>\n!include https://example.com/x.puml\n@enduml\n"
        assertEquals(emptyList(), QuickFix.at(text, text.indexOf("C4_"), none))
        assertEquals(emptyList(), QuickFix.at(text, text.indexOf("example"), none))
    }
}
