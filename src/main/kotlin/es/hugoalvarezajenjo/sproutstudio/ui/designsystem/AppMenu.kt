package es.hugoalvarezajenjo.sproutstudio.ui.designsystem

import androidx.compose.foundation.ContextMenuItem
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import es.hugoalvarezajenjo.sproutstudio.core.os.Os

/**
 * One menu of a window's menu bar (File, Edit…): what it holds, whatever draws it. On macOS the
 * system menu bar shows it; elsewhere the app draws it ([MenuBarStrip]) with the right-click
 * menus' look and runs its shortcuts itself ([runShortcut]). See [IdeWindow].
 */
class AppMenu(val title: String, val entries: List<Entry>) {
    sealed interface Entry

    class Command(val label: String, val shortcut: Shortcut?, val enabled: Boolean, val onClick: () -> Unit) : Entry

    /** A tick that turns on and off; [radio]: one choice of a group (the same tick when drawn). */
    class Toggle(
        val label: String,
        val checked: Boolean,
        val shortcut: Shortcut?,
        val enabled: Boolean,
        val radio: Boolean,
        val onToggle: (Boolean) -> Unit,
    ) : Entry

    data object Separator : Entry
}

/**
 * Builds a menu bar: `menuBar { menu(tr(Res.string.menu_file)) { item(…) { … } } }`. Inline, so
 * the blocks can call composables such as [tr] where the caller can.
 */
inline fun menuBar(block: MenuBarBuilder.() -> Unit): List<AppMenu> = MenuBarBuilder().apply(block).menus

/** A key press, as far as shortcuts care: the key and the modifiers held. */
data class KeyPress(val key: Key, val ctrl: Boolean = false, val meta: Boolean = false, val alt: Boolean = false, val shift: Boolean = false) {
    companion object {
        /** [e] when it is a press, null for a release. */
        fun of(e: KeyEvent): KeyPress? =
            if (e.type != KeyEventType.KeyDown) null
            else KeyPress(e.key, e.isCtrlPressed, e.isMetaPressed, e.isAltPressed, e.isShiftPressed)
    }
}

/** Whether [p] is this shortcut, modifiers included: Ctrl+S is not Ctrl+Shift+S. */
fun Shortcut.matches(p: KeyPress, mac: Boolean = Os.isMac): Boolean =
    p.key == key && p.ctrl == (command && !mac) && p.meta == (command && mac) && p.alt == alt && p.shift == shift

/**
 * Runs the enabled entry whose shortcut [p] is, as the system menu bar would. For the menu bars
 * the app draws, which the system doesn't know about. True when one ran.
 */
fun List<AppMenu>.runShortcut(p: KeyPress, mac: Boolean = Os.isMac): Boolean {
    for (m in this) for (entry in m.entries) when (entry) {
        is AppMenu.Command -> if (entry.enabled && entry.shortcut?.matches(p, mac) == true) { entry.onClick(); return true }
        is AppMenu.Toggle -> if (entry.enabled && entry.shortcut?.matches(p, mac) == true) { entry.onToggle(!entry.checked); return true }
        AppMenu.Separator -> {}
    }
    return false
}

/** An entry the way the right-click menus take it. */
internal fun AppMenu.Entry.toMenuItem(): ContextMenuItem = when (this) {
    is AppMenu.Command -> MenuItem(label, shortcut = shortcut?.hint, isEnabled = enabled, onClick = onClick)
    is AppMenu.Toggle -> MenuItem(label, shortcut = shortcut?.hint, checked = checked, isEnabled = enabled) { onToggle(!checked) }
    AppMenu.Separator -> MenuSeparator
}
