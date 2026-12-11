package es.hugoalvarezajenjo.sproutstudio.platform

import es.hugoalvarezajenjo.sproutstudio.core.os.Os
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.Test
import kotlin.test.assertEquals

class MenuBarPlaceTest {

    @Test fun `macOS keeps the system menu bar`() =
        assertEquals(MenuBarPlace.SYSTEM, MacPlatform().menuBarPlace)

    @Test fun `Linux draws it at the top of the window`() =
        assertEquals(MenuBarPlace.WINDOW, LinuxPlatform().menuBarPlace)

    /**
     * The tests run on the build's toolchain, the JetBrains Runtime, so on the Windows CI runner
     * this checks that the runtime the app ships really lets it draw the title bar.
     */
    @Test fun `Windows on the JetBrains Runtime draws it in the title bar`() {
        assumeTrue(Os.family == Os.Family.WINDOWS, "only a Windows machine can tell")
        assertEquals(MenuBarPlace.TITLE_BAR, WindowsPlatform().menuBarPlace)
    }
}
