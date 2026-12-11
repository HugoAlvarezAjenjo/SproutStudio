package es.hugoalvarezajenjo.sproutstudio.features.editor

import es.hugoalvarezajenjo.sproutstudio.TestGraph
import es.hugoalvarezajenjo.sproutstudio.core.os.Os
import es.hugoalvarezajenjo.sproutstudio.domain.plantuml.EditOps
import es.hugoalvarezajenjo.sproutstudio.domain.plantuml.Templates
import es.hugoalvarezajenjo.sproutstudio.features.document.Document
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.PumlTheme
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.ide
import androidx.compose.material3.Surface
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextRange
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals

/** The editor's own editing keys, pressed in the real editor. */
@OptIn(ExperimentalTestApi::class)
class EditorKeysUiTest {

    private val cmd = if (Os.isMac) Key.MetaLeft else Key.CtrlLeft

    private fun SemanticsNodeInteraction.undo() = performKeyInput { withKeyDown(cmd) { pressKey(Key.Z) } }

    private fun editor(doc: Document, block: (SemanticsNodeInteraction) -> Unit) = runComposeUiTest {
        setContent { PumlTheme(dark = true) { Surface(color = ide.panel) { CodeEditor(doc, errorLine = null) } } }
        waitForIdle()
        block(onNode(hasSetTextAction()).apply { requestFocus() })
        waitForIdle()
    }

    @Test
    fun controlShiftJJoinsLinesAsOneUndoStep() {
        val start = "A -> B\n  : hi\n"
        val doc = TestGraph.document(null, start)
        editor(doc) { field ->
            // Control on every OS, also on macOS (⌃⇧J), as in IntelliJ.
            field.performKeyInput { withKeyDown(Key.CtrlLeft) { withKeyDown(Key.ShiftLeft) { pressKey(Key.J) } } }
            assertEquals("A -> B : hi\n", doc.text)
            field.undo()
            assertEquals(start, doc.text)
        }
    }

    @Test
    fun tabGoesThroughTheHolesOfAnInsertedTemplate() {
        val doc = TestGraph.document(null, "")
        val loop = Templates.all.first { it.id == "block-loop" }
        EditOps.insertTemplate(doc.value, loop).let { doc.insert(it.value, it.stops) }
        editor(doc) { field ->
            field.performTextInput("each order")
            field.performKeyInput { pressKey(Key.Tab) }
            field.performTextInput("bake")
            field.performKeyInput { pressKey(Key.Tab) } // to the end: the session is over
            assertEquals("loop each order\n  A -> B: bake\nend\n", doc.text)
            assertEquals(TextRange(doc.text.length), doc.value.selection)
            assertEquals(null, doc.snippet)
        }
    }

    private fun SemanticsNodeInteraction.altEnter() = performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.Enter) } }

    @Test
    fun altEnterClosesAnUnclosedDiagram() {
        val doc = TestGraph.document(null, "@startyaml\nfruit: Apple\n").apply { value = value.copy(selection = TextRange(12)) }
        editor(doc) { field ->
            field.altEnter()
            field.performKeyInput { pressKey(Key.Enter) }
            assertEquals("@startyaml\nfruit: Apple\n@endyaml\n", doc.text)
        }
    }

    @Test
    fun altEnterCreatesAMissingIncludeAndOpensIt() {
        val dir = createTempDirectory("fix").toFile()
        val main = File(dir, "main.puml")
        val text = "@startuml\n!include parts/style.puml\n@enduml\n"
        main.writeText(text)
        val doc = TestGraph.document(main, text).apply { value = value.copy(selection = TextRange(text.indexOf("style"))) }
        var opened: File? = null
        runComposeUiTest {
            setContent { PumlTheme(dark = true) { Surface(color = ide.panel) { CodeEditor(doc, errorLine = null, onOpenFile = { opened = it.file }) } } }
            waitForIdle()
            onNode(hasSetTextAction()).apply { requestFocus() }.altEnter()
            onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Enter) }
            waitForIdle()
        }
        val created = File(dir, "parts/style.puml")
        assertEquals(true, created.isFile)
        assertEquals(created.absoluteFile.normalize(), opened?.absoluteFile?.normalize())
        dir.deleteRecursively()
    }

    @Test
    fun extendsAndShrinksTheSelectionFromTheKeyboard() {
        val doc = TestGraph.document(null, "class Pizza {\n  +slice()\n}\n").apply { value = value.copy(selection = TextRange(19)) }
        fun SemanticsNodeInteraction.selectionKey(arrow: Key) = performKeyInput {
            if (Os.isMac) withKeyDown(Key.CtrlLeft) { withKeyDown(Key.MetaLeft) { withKeyDown(Key.ShiftLeft) { pressKey(arrow) } } }
            else withKeyDown(Key.ShiftLeft) { withKeyDown(Key.AltLeft) { pressKey(arrow) } }
        }
        editor(doc) { field ->
            field.selectionKey(Key.DirectionRight)
            assertEquals("slice", doc.text.substring(doc.value.selection.min, doc.value.selection.max))
            field.selectionKey(Key.DirectionRight)
            assertEquals("+slice()", doc.text.substring(doc.value.selection.min, doc.value.selection.max))
            field.selectionKey(Key.DirectionLeft)
            assertEquals("slice", doc.text.substring(doc.value.selection.min, doc.value.selection.max))
        }
    }
}
