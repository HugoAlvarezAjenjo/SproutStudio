package es.hugoalvarezajenjo.sproutstudio.features.editor

import es.hugoalvarezajenjo.sproutstudio.domain.plantuml.QuickFix
import es.hugoalvarezajenjo.sproutstudio.resources.Res
import es.hugoalvarezajenjo.sproutstudio.resources.quick_fix_close_diagram
import es.hugoalvarezajenjo.sproutstudio.resources.quick_fix_create_include
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.text

/** What a quick fix does, in the interface language (the Alt+Enter popup and the right-click menu). */
fun QuickFix.label(): String = when (this) {
    is QuickFix.CloseDiagram -> text(Res.string.quick_fix_close_diagram, kind)
    is QuickFix.CreateInclude -> text(Res.string.quick_fix_create_include, path)
}
