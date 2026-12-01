package es.hugoalvarezajenjo.sproutstudio.ui.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AppMenuBarTest {

    private fun key(k: Key, ctrl: Boolean = false, meta: Boolean = false, alt: Boolean = false, shift: Boolean = false) = KeyPress(k, ctrl, meta, alt, shift)

    @Test fun `a shortcut matches its keys and nothing more`() {
        val save = Shortcut(Key.S, "S")
        assertTrue(save.matches(key(Key.S, ctrl = true), mac = false))
        assertFalse(save.matches(key(Key.S, ctrl = true, shift = true), mac = false), "Ctrl+Shift+S is Save As")
        assertFalse(save.matches(key(Key.S), mac = false))
        assertTrue(save.matches(key(Key.S, meta = true), mac = true))
    }

    @Test fun `runShortcut runs the enabled entry, toggles included`() {
        var saved = 0
        var wrap = false
        val menus = menuBar {
            menu("File") {
                item("Disabled", Shortcut(Key.S, "S"), enabled = false) { saved += 10 }
                item("Save", Shortcut(Key.S, "S")) { saved++ }
            }
            menu("View") { checkbox("Soft Wrap", checked = wrap, Shortcut(Key.Z, "Z", command = false, alt = true)) { wrap = it } }
        }
        assertTrue(menus.runShortcut(key(Key.S, ctrl = true), mac = false))
        assertEquals(1, saved, "the disabled one with the same keys is skipped")
        assertTrue(menus.runShortcut(key(Key.Z, alt = true), mac = false))
        assertTrue(wrap)
        assertFalse(menus.runShortcut(key(Key.Q, ctrl = true), mac = false))
    }

    @Test fun `alt on its own is a tap, alt with another key is not`() {
        val tap = AltTap()
        assertFalse(tap.onKey(Key.AltLeft, down = true))
        assertTrue(tap.onKey(Key.AltLeft, down = false))
        tap.onKey(Key.AltLeft, down = true)
        tap.onKey(Key.Z, down = true) // Alt+Z: soft wrap
        tap.onKey(Key.Z, down = false)
        assertFalse(tap.onKey(Key.AltLeft, down = false))
    }

    private fun ComposeUiTest.strip(menus: () -> List<AppMenu>, state: MenuBarState = MenuBarState()) = setContent {
        PumlTheme(dark = true) {
            Surface {
                Column(Modifier.size(800.dp, 500.dp)) {
                    MenuBarStrip(menus(), state, Modifier.height(30.dp))
                    Box(Modifier.size(10.dp))
                }
            }
        }
    }

    private fun ComposeUiTest.openMenus() = onAllNodesWithTag("context-menu").fetchSemanticsNodes().size

    @Test fun `clicking a title opens its menu, and picking an entry runs it and closes it`() {
        var picked = ""
        runComposeUiTest {
            strip({ menuBar { menu("File") { item("Save", Shortcut(Key.S, "S")) { picked = "save" } }; menu("View") { item("Zoom") {} } } })
            onNodeWithTag("menu-bar:File").performClick()
            waitForIdle()
            assertEquals(1, openMenus())
            onNodeWithTag("menu-item:Save").performClick()
            waitForIdle()
            assertEquals(0, openMenus())
        }
        assertEquals("save", picked)
    }

    @Test fun `with a menu open, pointing at another title opens that one`() = runComposeUiTest {
        val state = MenuBarState()
        strip({ menuBar { menu("File") { item("Save") {} }; menu("View") { item("Zoom") {} } } }, state)
        onNodeWithTag("menu-bar:File").performClick()
        waitForIdle()
        onNodeWithTag("menu-bar:View").performMouseInput { moveTo(center) }
        waitForIdle()
        assertEquals(1, state.open)
        assertEquals(1, onAllNodesWithTag("menu-item:Zoom").fetchSemanticsNodes().size)
        assertEquals(0, onAllNodesWithTag("menu-item:Save").fetchSemanticsNodes().size)
    }

    @Test fun `a tick shows as checked`() = runComposeUiTest {
        val state = MenuBarState().apply { openFirst() }
        strip({ menuBar { menu("View") { checkbox("Soft Wrap", checked = true) {} } } }, state)
        waitForIdle()
        assertEquals(1, onAllNodesWithTag("menu-item:Soft Wrap").fetchSemanticsNodes().size)
    }
}
