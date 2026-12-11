package es.hugoalvarezajenjo.sproutstudio.ui.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties

/**
 * Which menu of a drawn menu bar is open, and whether the keyboard opened it (Alt, F10): then
 * the menu takes the keyboard, for the arrows and Enter. Opened with the mouse it doesn't, so
 * pointing at another title can still open that one, as in a native menu bar.
 */
@Stable
internal class MenuBarState {
    var open by mutableStateOf<Int?>(null)
        private set
    var byKeyboard by mutableStateOf(false)
        private set

    /** When the last menu closed, so the click that closed it by landing on its own title doesn't open it again. */
    private var closedAt = 0L

    fun openFirst() { open = 0; byKeyboard = true }

    /** Opens menu [index] in the way the current one was opened (by keyboard or mouse). */
    fun switchTo(index: Int) { open = index }

    /** A click on title [index]: opens it, or closes it when it is the open one. */
    fun click(index: Int) {
        val justClosed = System.currentTimeMillis() - closedAt < 250
        if (open == index || justClosed) close() else { open = index; byKeyboard = false }
    }

    fun close() {
        if (open != null) closedAt = System.currentTimeMillis()
        open = null
    }
}

/**
 * The menu titles in a row, each opening its menu below it, as Windows and Linux apps have them.
 * Once one is open, pointing at another title opens that one; ← and → move between them.
 * [onRegion] gets where each title is drawn (null when it goes), for the title bar's hit test.
 */
@Composable
internal fun MenuBarStrip(
    menus: List<AppMenu>,
    state: MenuBarState,
    modifier: Modifier = Modifier,
    onRegion: (key: Int, Rect?) -> Unit = { _, _ -> },
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        menus.forEachIndexed { i, m -> MenuTitle(m, i, menus.size, state, onRegion) }
    }
}

@Composable
private fun MenuTitle(menu: AppMenu, index: Int, count: Int, state: MenuBarState, onRegion: (Int, Rect?) -> Unit) {
    val c = ide
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val open = state.open == index
    LaunchedEffect(hovered) { if (hovered && state.open != null && !open) state.switchTo(index) }
    DisposableEffect(index) { onDispose { onRegion(index, null) } }
    Box(
        Modifier.fillMaxHeight().padding(vertical = 4.dp).clip(RoundedCornerShape(5.dp))
            .background(if (open || hovered) c.hover else Color.Transparent)
            .onGloballyPositioned { onRegion(index, Rect(it.positionInWindow(), it.size.toSize())) }
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null) { state.click(index) }
            .padding(horizontal = 8.dp)
            .testTag("menu-bar:${menu.title}"),
        contentAlignment = Alignment.Center,
    ) {
        Text(menu.title, color = c.text, fontSize = 13.sp, maxLines = 1)
        if (open) {
            fun move(by: Int) = state.switchTo((index + by + count) % count)
            Popup(
                popupPositionProvider = BelowAnchor,
                onDismissRequest = { state.close() },
                properties = PopupProperties(focusable = state.byKeyboard),
                onKeyEvent = { e ->
                    if (e.type != KeyEventType.KeyDown) false
                    else when (e.key) {
                        Key.Escape -> { state.close(); true }
                        Key.DirectionRight -> { move(1); true } // a row with a submenu took → already
                        else -> false
                    }
                },
            ) {
                // With the keyboard, the first row takes it, and ← on the menu goes to the previous one.
                MenuPanel(
                    menu.entries.map { it.toMenuItem() }.tidy(),
                    onPicked = { state.close() },
                    onBack = if (state.byKeyboard) ({ move(-1) }) else null,
                )
            }
        }
    }
}
