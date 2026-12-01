package es.hugoalvarezajenjo.sproutstudio.features.settings

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.rememberWindowState
import es.hugoalvarezajenjo.sproutstudio.core.i18n.LanguageChoice
import es.hugoalvarezajenjo.sproutstudio.domain.plantuml.Templates
import es.hugoalvarezajenjo.sproutstudio.features.editor.Highlighter
import es.hugoalvarezajenjo.sproutstudio.features.workspace.WorkspaceDeps
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.IdeWindow
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.LocalEditorTextStyle
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.PumlTheme
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.ToolButton
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.ide
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.tr
import es.hugoalvarezajenjo.sproutstudio.resources.*

/** The app's Settings window: theme, language, diagram preview, editor font, saving and recents. */
@Composable
fun SettingsWindow(deps: WorkspaceDeps, onClose: () -> Unit) {
    val vm = remember(deps) { SettingsViewModel(deps) }
    IdeWindow(
        platform = deps.platform,
        onCloseRequest = onClose,
        title = tr(Res.string.settings_window_title),
        state = rememberWindowState(size = DpSize(760.dp, 540.dp)),
        dark = vm.darkTheme,
        onPreviewKeyEvent = { e -> if (e.type == KeyEventType.KeyDown && e.key == Key.Escape) { onClose(); true } else false },
        menus = { emptyList() },
    ) {
        PumlTheme(dark = vm.darkTheme, editorFontSize = vm.fontSize) {
            Surface(Modifier.fillMaxSize(), color = ide.editor) { SettingsContent(vm) }
        }
    }
}

internal enum class Section(val icon: ImageVector) {
    APPEARANCE(Icons.Outlined.Palette),
    EDITOR(Icons.Outlined.Code),
    GENERAL(Icons.Outlined.Tune);

    val title: String
        @Composable get() = tr(
            when (this) {
                APPEARANCE -> Res.string.settings_appearance
                EDITOR -> Res.string.settings_editor
                GENERAL -> Res.string.settings_general
            },
        )
}

@Composable
internal fun SettingsContent(vm: SettingsViewModel, initial: Section = Section.APPEARANCE) {
    val c = ide
    var section by rememberSaveable { mutableStateOf(initial) }
    Row(Modifier.fillMaxSize()) {
        // Left: the sections, IntelliJ-style.
        Column(
            Modifier.width(200.dp).fillMaxHeight().background(c.panel).padding(horizontal = 10.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Section.entries.forEach { s -> SectionRow(s, selected = s == section) { section = s } }
            Spacer(Modifier.weight(1f))
            ToolButton(null, label = tr(Res.string.settings_restore_defaults), enabled = !vm.allDefaults) { vm.resetToDefaults() }
        }
        Box(Modifier.width(1.dp).fillMaxHeight().background(c.border))
        // Right: the chosen section's settings.
        Column(
            Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
        ) {
            Text(section.title, style = MaterialTheme.typography.titleLarge, color = c.text)
            Spacer(Modifier.height(20.dp))
            when (section) {
                Section.APPEARANCE -> AppearanceSection(vm)
                Section.EDITOR -> EditorSection(vm)
                Section.GENERAL -> GeneralSection(vm)
            }
        }
    }
}

@Composable
private fun AppearanceSection(vm: SettingsViewModel) {
    SettingRow(tr(Res.string.settings_theme), tr(Res.string.settings_theme_hint)) {
        Segmented(
            listOf(Choice("Dark", tr(Res.string.settings_dark), Icons.Outlined.DarkMode), Choice("Light", tr(Res.string.settings_light), Icons.Outlined.LightMode)),
            selected = if (vm.darkTheme) 0 else 1,
            tag = "theme",
        ) { vm.setDarkTheme(it == 0) }
    }
    SettingRow(tr(Res.string.settings_language), tr(Res.string.settings_language_hint)) {
        val choices = LanguageChoice.entries
        Segmented(
            choices.map { ch ->
                Choice(ch.name, ch.language?.nativeName ?: tr(Res.string.settings_language_system, vm.systemLanguage.nativeName), Icons.Outlined.Language)
            },
            selected = choices.indexOf(vm.language),
            tag = "language",
        ) { vm.setLanguage(choices[it]) }
    }
    SettingRow(tr(Res.string.settings_diagram_preview), tr(Res.string.settings_diagram_preview_hint)) {
        Segmented(
            listOf(Choice("Light", tr(Res.string.settings_light), Icons.Outlined.LightMode), Choice("Dark", tr(Res.string.settings_dark), Icons.Outlined.DarkMode)),
            selected = if (vm.darkDiagram) 1 else 0,
            tag = "diagram",
        ) { vm.setDarkDiagram(it == 1) }
    }
}

@Composable
private fun EditorSection(vm: SettingsViewModel) {
    val c = ide
    SettingRow(tr(Res.string.settings_font_size), tr(Res.string.settings_font_size_hint)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            ToolButton(Icons.Outlined.Remove, tr(Res.string.settings_smaller), enabled = vm.canShrinkFont) { vm.changeFontSize(-1f) }
            Text(
                tr(Res.string.settings_points, vm.fontSize.toInt()), color = c.text, style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.widthIn(min = 44.dp).testTag("font-size"),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            ToolButton(Icons.Outlined.Add, tr(Res.string.settings_larger), enabled = vm.canGrowFont) { vm.changeFontSize(1f) }
        }
    }
    SettingRow(tr(Res.string.settings_soft_wrap), tr(Res.string.settings_soft_wrap_hint)) {
        Toggle(vm.softWrap, tag = "soft-wrap") { vm.setSoftWrap(it) }
    }
    // A live sample, in the editor's real font, colours and size.
    val sample = remember { Templates.all.first().previewSource.lines().take(6).joinToString("\n") }
    val highlighted = remember(sample, c) { Highlighter.highlight(sample, c.syntax, emptySet(), -1) }
    Box(
        Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 20.dp).clip(RoundedCornerShape(8.dp))
            .border(1.dp, c.popupBorder, RoundedCornerShape(8.dp)).background(c.editor).padding(14.dp),
    ) {
        Text(highlighted, style = LocalEditorTextStyle.current.copy(color = c.syntax.symbol), softWrap = false)
    }
}

@Composable
private fun GeneralSection(vm: SettingsViewModel) {
    SettingRow(tr(Res.string.settings_save_automatically), tr(Res.string.settings_save_automatically_hint)) {
        Toggle(vm.autoSave, tag = "autosave") { vm.setAutoSave(it) }
    }
    SettingRow(tr(Res.string.settings_restore_session), tr(Res.string.settings_restore_session_hint)) {
        Toggle(vm.restoreSession, tag = "restore-session") { vm.setRestoreSession(it) }
    }
    val n = vm.recentCount
    SettingRow(tr(Res.string.settings_recent_projects), if (n == 0) tr(Res.string.settings_recent_none) else tr(Res.plurals.settings_recent_count, n, n)) {
        ToolButton(null, label = tr(Res.string.settings_clear_list), enabled = n > 0) { vm.clearRecents() }
    }
}

/** One setting: title and explanation on the left, its control on the right. */
@Composable
private fun SettingRow(title: String, description: String, control: @Composable () -> Unit) {
    val c = ide
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.text)
            Spacer(Modifier.height(2.dp))
            Text(description, fontSize = 12.sp, color = c.textMuted)
        }
        control()
    }
}

@Composable
private fun SectionRow(s: Section, selected: Boolean, onClick: () -> Unit) {
    val c = ide
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Row(
        Modifier.fillMaxWidth().height(32.dp).clip(RoundedCornerShape(6.dp))
            .background(if (selected) c.selection else if (hovered) c.hover else Color.Transparent)
            .hoverable(interaction)
            .selectable(selected, interactionSource = interaction, indication = null, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag("section:${s.name}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(s.icon, null, tint = if (selected) c.text else c.textMuted, modifier = Modifier.size(16.dp))
        Text(s.title, style = MaterialTheme.typography.labelLarge, color = c.text)
    }
}

/** One option of a [Segmented] control. [key] names it in test tags, whatever the language. */
private class Choice(val key: String, val label: String, val icon: ImageVector)

/** A segmented control: one of a few options, the chosen one highlighted. */
@Composable
private fun Segmented(options: List<Choice>, selected: Int, tag: String, onSelect: (Int) -> Unit) {
    val c = ide
    Row(
        Modifier.clip(RoundedCornerShape(7.dp)).background(c.panel).border(1.dp, c.border, RoundedCornerShape(7.dp)).padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEachIndexed { i, o ->
            val on = i == selected
            Row(
                Modifier.height(26.dp).clip(RoundedCornerShape(5.dp))
                    .background(if (on) c.accent else Color.Transparent)
                    .selectable(on, role = Role.RadioButton) { onSelect(i) }
                    .padding(horizontal = 10.dp)
                    .testTag("$tag:${o.key}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val fg = if (on) c.onAccent else c.text
                Icon(o.icon, null, tint = fg, modifier = Modifier.size(14.dp))
                Text(o.label, style = MaterialTheme.typography.labelMedium, color = fg, fontWeight = FontWeight.Medium)
            }
        }
    }
}

/** An on/off switch. */
@Composable
private fun Toggle(checked: Boolean, tag: String, onChange: (Boolean) -> Unit) {
    val c = ide
    val x by animateDpAsState(if (checked) 16.dp else 2.dp)
    Box(
        Modifier.size(34.dp, 20.dp).clip(CircleShape)
            .background(if (checked) c.accent else c.hover)
            .border(1.dp, if (checked) c.accent else c.popupBorder, CircleShape)
            .toggleable(checked, role = Role.Switch, onValueChange = onChange)
            .testTag(tag),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.offset(x = x).size(16.dp).clip(CircleShape).background(if (checked) c.onAccent else c.textMuted))
    }
}
