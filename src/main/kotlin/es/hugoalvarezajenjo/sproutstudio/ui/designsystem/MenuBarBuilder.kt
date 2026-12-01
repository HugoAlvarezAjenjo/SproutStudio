package es.hugoalvarezajenjo.sproutstudio.ui.designsystem

/** What [menuBar]'s block builds on: one [menu] per title, in order. */
class MenuBarBuilder {
    @PublishedApi internal val menus = ArrayList<AppMenu>()

    inline fun menu(title: String, block: Menu.() -> Unit) {
        menus += AppMenu(title, Menu().apply(block).entries)
    }

    /** The entries of one menu, in order. */
    class Menu {
        @PublishedApi internal val entries = ArrayList<AppMenu.Entry>()

        fun item(label: String, shortcut: Shortcut? = null, enabled: Boolean = true, onClick: () -> Unit) {
            entries += AppMenu.Command(label, shortcut, enabled, onClick)
        }

        /** [action] with its own shortcut and state, under [label] (its title, in the interface language). */
        fun item(action: Action, label: String) = item(label, action.shortcut, action.enabled, action.run)

        fun checkbox(label: String, checked: Boolean, shortcut: Shortcut? = null, enabled: Boolean = true, onToggle: (Boolean) -> Unit) {
            entries += AppMenu.Toggle(label, checked, shortcut, enabled, radio = false, onToggle = onToggle)
        }

        fun radio(label: String, selected: Boolean, shortcut: Shortcut? = null, enabled: Boolean = true, onSelect: () -> Unit) {
            entries += AppMenu.Toggle(label, selected, shortcut, enabled, radio = true) { onSelect() }
        }

        fun separator() {
            entries += AppMenu.Separator
        }
    }
}
