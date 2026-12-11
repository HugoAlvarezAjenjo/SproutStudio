package es.hugoalvarezajenjo.sproutstudio.domain.plantuml

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * A fix for a mistake the app finds itself (PlantUML's own errors say too little to fix):
 * a diagram never closed, or an `!include` of a file that doesn't exist.
 */
sealed interface QuickFix {
    /** Adds `@end[kind]` at the end of the text. */
    data class CloseDiagram(val kind: String) : QuickFix

    /** Creates the missing file [path] of an `!include`, as written there. */
    data class CreateInclude(val path: String) : QuickFix

    companion object {
        /**
         * The fixes for the caret's line: closing the diagram it is in, when that one is never
         * closed, and creating the file its `!include` names, when [exists] says it is missing.
         */
        fun at(text: String, caret: Int, exists: (String) -> Boolean): List<QuickFix> {
            val starts = TextLines.starts(text)
            val line = TextLines.of(starts, caret)
            val out = ArrayList<QuickFix>()
            SymbolIndex.of(text).includes
                .filter { it.isLocal && TextLines.of(starts, it.range.first) == line && !exists(it.path) }
                .forEach { out += CreateInclude(it.path) }
            val open = DiagramBlocks.unclosedLine(text)
            if (open != null && line >= open) out += CloseDiagram(DiagramBlocks.unclosed(text)!!)
            return out
        }

        /** [v] with `@end[kind]` on a line of its own at the end, the caret after it. */
        fun close(v: TextFieldValue, kind: String): TextFieldValue {
            val sep = if (v.text.isEmpty() || v.text.endsWith('\n')) "" else "\n"
            val text = v.text + sep + "@end$kind\n"
            return TextFieldValue(text, TextRange(text.length))
        }
    }
}
