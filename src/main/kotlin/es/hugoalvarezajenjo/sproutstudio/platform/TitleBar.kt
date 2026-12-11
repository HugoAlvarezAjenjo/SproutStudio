package es.hugoalvarezajenjo.sproutstudio.platform

import com.jetbrains.JBR
import com.jetbrains.WindowDecorations
import java.awt.Frame

/** Where a window's menu bar goes. */
enum class MenuBarPlace {
    /** The system's own menu bar (macOS: at the top of the screen). */
    SYSTEM,

    /** Drawn by the app in the window's title bar, next to the system's window buttons ([TitleBar]). */
    TITLE_BAR,

    /** Drawn by the app at the top of the window, under the system's title bar. */
    WINDOW,
}

/**
 * A window title bar the app draws itself, the way IntelliJ does on Windows: the system keeps the
 * window (snap, resizing from the edges, the shadow) and its minimise, maximise and close buttons,
 * and the app paints the rest of the strip.
 */
interface TitleBar {
    /**
     * Gives the strip [height] (in the same units as Compose's dp) and tells the system whether the
     * strip is [dark], so its buttons match. Returns the room the system's buttons take at each end.
     */
    fun apply(height: Float, dark: Boolean): Insets

    /**
     * For the mouse event being handled: true when it is over something of the app's (a menu), so
     * the app gets the click; false over the empty strip, which then drags the window, maximises
     * it on double-click and opens the system menu on right-click.
     */
    fun hitTest(overAppContent: Boolean)

    /** Room the system's window buttons take, at the left and at the right of the strip. */
    data class Insets(val left: Float, val right: Float)
}

/** [TitleBar] through the JetBrains Runtime's WindowDecorations, as IntelliJ uses it. */
internal class JbrTitleBar(private val frame: Frame) : TitleBar {
    private val decorations: WindowDecorations = JBR.getWindowDecorations()
    private val bar = decorations.createCustomTitleBar()

    override fun apply(height: Float, dark: Boolean): TitleBar.Insets {
        bar.height = height
        bar.putProperty("controls.dark", dark)
        decorations.setCustomTitleBar(frame, bar)
        return TitleBar.Insets(bar.leftInset, bar.rightInset)
    }

    override fun hitTest(overAppContent: Boolean) = bar.forceHitTest(overAppContent)

    companion object {
        /** False on any other JDK (`./gradlew run` with a plain one, say): the window keeps its system title bar. */
        val supported: Boolean by lazy { runCatching { JBR.isWindowDecorationsSupported() }.getOrDefault(false) }
    }
}
