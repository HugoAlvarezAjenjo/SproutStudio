package es.hugoalvarezajenjo.sproutstudio.ui.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import es.hugoalvarezajenjo.sproutstudio.platform.MenuBarPlace
import es.hugoalvarezajenjo.sproutstudio.platform.Platform
import es.hugoalvarezajenjo.sproutstudio.platform.TitleBar
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent

/** Height of the title bar the app draws (Windows), and of its menu bar elsewhere off macOS. */
private const val TITLE_BAR_HEIGHT = 36
private const val MENU_BAR_HEIGHT = 30

/**
 * A top-level window with its menu bar where [platform] puts it ([Platform.menuBarPlace]): the
 * system menu bar on macOS, the window's title bar on Windows (drawn by the app in the theme's
 * colours, as IntelliJ does), and a strip at the top of the window elsewhere. Where the app
 * draws the menus it also runs their shortcuts, and Alt or F10 opens the first menu.
 *
 * [menus] is read on every composition, so it can follow state (a tick, an entry that turns
 * off) and the interface language. [dark] colours the strips the app draws.
 */
@Composable
fun IdeWindow(
    platform: Platform,
    onCloseRequest: () -> Unit,
    title: String,
    state: WindowState,
    dark: Boolean,
    visible: Boolean = true,
    onPreviewKeyEvent: (KeyEvent) -> Boolean = { false },
    menus: @Composable () -> List<AppMenu>,
    content: @Composable FrameWindowScope.() -> Unit,
) {
    val place = platform.menuBarPlace
    val drawn = place != MenuBarPlace.SYSTEM
    val bar = remember { MenuBarState() }
    val altTap = remember { AltTap() }
    // The latest menus, for the key handlers below, which are set up before the content composes.
    val current = remember { mutableStateOf(emptyList<AppMenu>()) }

    Window(
        onCloseRequest = onCloseRequest,
        state = state,
        visible = visible,
        title = title,
        icon = AppIcon.painter,
        onPreviewKeyEvent = { e ->
            when {
                drawn && altTap.onKey(e) -> { bar.openFirst(); true }
                // A menu opened with the mouse doesn't take the keyboard, so Esc arrives here.
                bar.open != null && e.type == KeyEventType.KeyDown && e.key == Key.Escape -> { bar.close(); true }
                else -> onPreviewKeyEvent(e)
            }
        },
        // After the focused content had its turn, as the system's menu bar does it: a shortcut
        // the editor uses itself stays the editor's.
        onKeyEvent = { e ->
            when {
                !drawn -> false
                e.type == KeyEventType.KeyDown && e.key == Key.F10 -> { bar.openFirst(); true }
                else -> KeyPress.of(e)?.let { current.value.runShortcut(it) } ?: false
            }
        },
    ) {
        val m = menus()
        SideEffect { current.value = m }
        when {
            // A window without menus (Settings) adds no menu bar; in the title bar it still gets
            // the app's icon and its title.
            place == MenuBarPlace.SYSTEM || (place == MenuBarPlace.WINDOW && m.isEmpty()) -> {
                if (m.isNotEmpty()) SystemMenuBar(m)
                content()
            }
            place == MenuBarPlace.WINDOW -> Column(Modifier.fillMaxSize()) {
                PumlTheme(dark = dark) {
                    MenuBarStrip(m, bar, Modifier.fillMaxWidth().height(MENU_BAR_HEIGHT.dp).background(ide.panel).padding(horizontal = 4.dp))
                    HLine()
                }
                Box(Modifier.weight(1f).fillMaxWidth()) { content() }
            }
            else -> Column(Modifier.fillMaxSize()) {
                PumlTheme(dark = dark) { TitleBarStrip(platform, m, bar, title, dark) }
                Box(Modifier.weight(1f).fillMaxWidth()) { content() }
            }
        }
    }
}

/** [menus] in the system's menu bar (macOS), which also runs their shortcuts. */
@Composable
private fun FrameWindowScope.SystemMenuBar(menus: List<AppMenu>) = MenuBar {
    for (m in menus) Menu(m.title) {
        for (e in m.entries) when (e) {
            is AppMenu.Command -> Item(e.label, shortcut = e.shortcut?.keyShortcut, enabled = e.enabled, onClick = e.onClick)
            is AppMenu.Toggle ->
                if (e.radio) RadioButtonItem(e.label, selected = e.checked, shortcut = e.shortcut?.keyShortcut, enabled = e.enabled) { e.onToggle(true) }
                else CheckboxItem(e.label, checked = e.checked, shortcut = e.shortcut?.keyShortcut, enabled = e.enabled, onCheckedChange = e.onToggle)
            AppMenu.Separator -> Separator()
        }
    }
}

/**
 * Alt pressed and released on its own, as Windows and Linux open the menu bar with it. Any other
 * key in between (Alt+F4, Alt+Z) makes it a combination instead.
 */
internal class AltTap {
    private var armed = false

    fun onKey(e: KeyEvent): Boolean = onKey(e.key, down = e.type == KeyEventType.KeyDown)

    /** True when this event ([key] going [down] or up) ends an Alt tap. */
    fun onKey(key: Key, down: Boolean): Boolean {
        val alt = key == Key.AltLeft || key == Key.AltRight
        return when {
            alt && down -> { armed = true; false }
            alt -> armed.also { armed = false }
            else -> { if (down) armed = false; false }
        }
    }
}

/**
 * The title bar on Windows: the app's icon, the menus and the window title, with the system's
 * window buttons on the right. Over the menus the app gets the mouse; anywhere else the strip
 * is the system's title bar (drag, double-click to maximise, snap). Same scheme as IntelliJ's
 * (JetBrains' Jewel library, `TitleBar.Windows.kt` and `ClientRegionHelper.kt`).
 */
@Composable
private fun FrameWindowScope.TitleBarStrip(platform: Platform, menus: List<AppMenu>, bar: MenuBarState, title: String, dark: Boolean) {
    val titleBar: TitleBar? = remember(window) { platform.titleBar(window) }
    var insets by remember { mutableStateOf(TitleBar.Insets(0f, 0f)) }
    // Where the menu titles are, in the window's pixels, for the hit test.
    val regions = remember { mutableStateMapOf<Int, Rect>() }

    DisposableEffect(titleBar, dark) {
        titleBar?.let { insets = it.apply(TITLE_BAR_HEIGHT.toFloat(), dark) }
        onDispose {}
    }
    DisposableEffect(window, titleBar) {
        val t = titleBar ?: return@DisposableEffect onDispose {}
        val listener = object : MouseAdapter() {
            override fun mousePressed(e: MouseEvent) = hitTest(e)
            override fun mouseReleased(e: MouseEvent) = hitTest(e)
            override fun mouseDragged(e: MouseEvent) = hitTest(e)
            override fun mouseMoved(e: MouseEvent) = hitTest(e)

            private fun hitTest(e: MouseEvent) {
                // AWT gives points, Compose lays out in pixels.
                val tx = window.graphicsConfiguration?.defaultTransform
                val p = Offset((e.x * (tx?.scaleX ?: 1.0)).toFloat(), (e.y * (tx?.scaleY ?: 1.0)).toFloat())
                t.hitTest(regions.values.any { it.contains(p) })
            }
        }
        window.addMouseListener(listener)
        window.addMouseMotionListener(listener)
        onDispose {
            window.removeMouseListener(listener)
            window.removeMouseMotionListener(listener)
        }
    }

    val c = ide
    Row(
        Modifier.fillMaxWidth().height(TITLE_BAR_HEIGHT.dp).background(c.panel)
            .padding(start = insets.left.dp + 10.dp, end = insets.right.dp).testTag("title-bar"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon.painter?.let { Image(it, null, Modifier.size(16.dp)) }
        Spacer(Modifier.size(6.dp))
        MenuBarStrip(menus, bar, Modifier.fillMaxHeight(), onRegion = { key, r ->
            if (r == null) regions.remove(key) else regions[key] = r
        })
        Box(Modifier.weight(1f).padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Text(title, color = c.textMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 600.dp))
        }
    }
}
