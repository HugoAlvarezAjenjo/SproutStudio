package es.hugoalvarezajenjo.sproutstudio.features.workspace

import es.hugoalvarezajenjo.sproutstudio.resources.menu_exit
import es.hugoalvarezajenjo.sproutstudio.resources.Res
import es.hugoalvarezajenjo.sproutstudio.resources.dialog_cancel
import es.hugoalvarezajenjo.sproutstudio.resources.dialog_dont_save
import es.hugoalvarezajenjo.sproutstudio.resources.dialog_save_changes
import es.hugoalvarezajenjo.sproutstudio.resources.dialog_unsaved_changes
import es.hugoalvarezajenjo.sproutstudio.resources.menu_close_project
import es.hugoalvarezajenjo.sproutstudio.resources.menu_close_tab
import es.hugoalvarezajenjo.sproutstudio.resources.menu_code
import es.hugoalvarezajenjo.sproutstudio.resources.menu_commit
import es.hugoalvarezajenjo.sproutstudio.resources.menu_create_git_repo
import es.hugoalvarezajenjo.sproutstudio.resources.menu_dark_diagram_preview
import es.hugoalvarezajenjo.sproutstudio.resources.menu_install_command
import es.hugoalvarezajenjo.sproutstudio.resources.menu_soft_wrap
import es.hugoalvarezajenjo.sproutstudio.resources.menu_dark_theme
import es.hugoalvarezajenjo.sproutstudio.resources.menu_edit
import es.hugoalvarezajenjo.sproutstudio.resources.menu_file
import es.hugoalvarezajenjo.sproutstudio.resources.menu_find_action
import es.hugoalvarezajenjo.sproutstudio.resources.menu_git
import es.hugoalvarezajenjo.sproutstudio.resources.menu_help
import es.hugoalvarezajenjo.sproutstudio.resources.menu_new_diagram
import es.hugoalvarezajenjo.sproutstudio.resources.menu_new_from_template
import es.hugoalvarezajenjo.sproutstudio.resources.menu_new_window
import es.hugoalvarezajenjo.sproutstudio.resources.menu_open_diagram
import es.hugoalvarezajenjo.sproutstudio.resources.menu_open_folder
import es.hugoalvarezajenjo.sproutstudio.resources.menu_refresh_files
import es.hugoalvarezajenjo.sproutstudio.resources.menu_refresh_git_status
import es.hugoalvarezajenjo.sproutstudio.resources.menu_save
import es.hugoalvarezajenjo.sproutstudio.resources.menu_save_as
import es.hugoalvarezajenjo.sproutstudio.resources.menu_save_automatically
import es.hugoalvarezajenjo.sproutstudio.resources.menu_settings
import es.hugoalvarezajenjo.sproutstudio.resources.menu_show_commit_panel
import es.hugoalvarezajenjo.sproutstudio.resources.menu_show_outline_panel
import es.hugoalvarezajenjo.sproutstudio.resources.menu_show_preview
import es.hugoalvarezajenjo.sproutstudio.resources.menu_show_problems
import es.hugoalvarezajenjo.sproutstudio.resources.menu_show_project_panel
import es.hugoalvarezajenjo.sproutstudio.resources.menu_show_templates_panel
import es.hugoalvarezajenjo.sproutstudio.resources.menu_stash_changes
import es.hugoalvarezajenjo.sproutstudio.resources.menu_undo_last_commit
import es.hugoalvarezajenjo.sproutstudio.resources.menu_view
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.tr

import es.hugoalvarezajenjo.sproutstudio.domain.plantuml.Template
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue

import es.hugoalvarezajenjo.sproutstudio.core.os.Os

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.Action
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.AppMenu
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.MenuBarBuilder
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.IdeWindow
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.Shortcut
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.menuBar
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.rememberWindowState
import es.hugoalvarezajenjo.sproutstudio.features.editor.findNext
import es.hugoalvarezajenjo.sproutstudio.features.editor.foldAll
import es.hugoalvarezajenjo.sproutstudio.features.editor.unfoldAll
import es.hugoalvarezajenjo.sproutstudio.features.palette.CommandPalette
import es.hugoalvarezajenjo.sproutstudio.features.palette.DoubleShiftDetector
import es.hugoalvarezajenjo.sproutstudio.features.palette.projectCommands
import es.hugoalvarezajenjo.sproutstudio.features.templates.TemplateGallery
import es.hugoalvarezajenjo.sproutstudio.features.workspace.EditorLayout
import es.hugoalvarezajenjo.sproutstudio.features.workspace.WorkspaceViewModel
import es.hugoalvarezajenjo.sproutstudio.features.workspace.SidebarTool
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.PumlTheme
import es.hugoalvarezajenjo.sproutstudio.ui.designsystem.ide
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent

/** ⌘[label] on macOS, Ctrl+[label] elsewhere. */
private fun cmd(key: Key, label: String, shift: Boolean = false) = Shortcut(key, label, shift = shift)

@Composable
fun ProjectWindow(p: WorkspaceViewModel, revealed: Boolean, onClose: () -> Unit) {
    // Autosave: 1 s after you stop typing, and whenever you switch tab. Runs in p's own scope.
    LaunchedEffect(p) { p.startAutoSave(); p.startSessionTracking() }

    DisposableEffect(p) { onDispose { p.close() } }

    var paletteOpen by remember { mutableStateOf(false) }
    var galleryOpen by remember { mutableStateOf(false) }
    fun pickTemplate(t: Template) {
        galleryOpen = false
        p.insertTemplate(t)
    }
    val doubleShift = remember { DoubleShiftDetector() }


    val title = buildString {
        p.active?.let { append(if (it.dirty) "● " else ""); append(it.name); append(" — ") }
        append(p.root?.name ?: "SproutStudio")
    }

    val windowState = rememberWindowState(size = DpSize(1320.dp, 840.dp))

    IdeWindow(
        platform = p.deps.platform,
        onCloseRequest = { p.requestClose(p.docs.toList()) { onClose() } },
        title = title,
        state = windowState,
        dark = p.deps.theme.dark.value,
        visible = revealed,
        menus = { projectMenus(p, openPalette = { paletteOpen = true }, openGallery = { galleryOpen = true }) },
        onPreviewKeyEvent = { e ->
            val isShift = e.key == Key.ShiftLeft || e.key == Key.ShiftRight
            when {
                doubleShift.onKey(isShift, down = e.type == KeyEventType.KeyDown) -> { paletteOpen = true; true }
                // ⇧⌘A (IntelliJ's Find Action) as a second way in; ⇧⌘P is on the menu item.
                e.type == KeyEventType.KeyDown && e.key == Key.A && e.isShiftPressed &&
                    (if (Os.isMac) e.isMetaPressed else e.isCtrlPressed) -> { paletteOpen = true; true }
                else -> false
            }
        },
    ) {
        // ...and when the window loses focus (you go to another app), like IntelliJ.
        DisposableEffect(window) {
            val l = object : WindowAdapter() {
                override fun windowLostFocus(e: WindowEvent?) { p.flushAutoSave() }
                // Back from the terminal (a commit, a checkout...): re-read git status.
                override fun windowGainedFocus(e: WindowEvent?) = p.git.requestRefresh()
            }
            window.addWindowFocusListener(l)
            onDispose { window.removeWindowFocusListener(l) }
        }
        // Full screen: leave empty the strip at the top the OS keeps for itself (macOS menu bar),
        // or the tab bar's buttons sit where clicks don't arrive. Placement and size are state,
        // so this is re-read when the window enters or leaves full screen.
        val topInset = if (windowState.placement == WindowPlacement.Fullscreen && windowState.size.isSpecified) {
            p.deps.platform.fullScreenTopInset(window.y, window.graphicsConfiguration?.bounds?.y ?: window.y)
        } else 0

        PumlTheme(dark = p.deps.theme.dark.value, editorFontSize = p.deps.editor.currentFontSize) {
            Box(Modifier.fillMaxSize().background(ide.panel).padding(top = topInset.dp)) {
            Surface(color = ide.panel) {
                if (p.root == null && p.docs.isEmpty()) {
                    Welcome(p)
                } else {
                    Workspace(p, onSave = { d -> p.save(d) }, onCloseTab = { d -> p.requestCloseTab(d) })
                }
            }

            if (paletteOpen) {
                val commands = projectCommands(
                    p,
                    onSave = { p.save(p.active) },
                    onSaveAs = { p.active?.let { p.saveAs(it) } },
                    onCloseTab = { p.active?.let { p.requestCloseTab(it) } },
                    onOpenGallery = { paletteOpen = false; galleryOpen = true },
                    onCloseProject = { p.requestCloseProject() },
                )
                CommandPalette(
                    commands,
                    recentIds = remember { p.deps.paletteHistory.ids() },
                    onDismiss = { paletteOpen = false; p.active?.requestFocus() },
                    onRun = { cmd ->
                        paletteOpen = false
                        p.deps.paletteHistory.add(cmd.id)
                        cmd.run()
                        // Hand the keyboard back to the (possibly new) active editor.
                        if (cmd.restoresFocus) p.active?.requestFocus()
                    },
                )
            }

            if (galleryOpen) {
                TemplateGallery(p.deps.thumbnails, onDismiss = { galleryOpen = false; p.active?.requestFocus() }, onPick = { pickTemplate(it) })
            }
            }

            p.installCommand?.let { InstallCommandDialog(it) }

            p.pendingClose?.let { pc ->
                AlertDialog(
                    onDismissRequest = { p.cancelClose() },
                    containerColor = ide.popup,
                    shape = RoundedCornerShape(10.dp),
                    title = { Text(tr(Res.string.dialog_save_changes), style = MaterialTheme.typography.titleMedium) },
                    text = { Text(tr(Res.string.dialog_unsaved_changes, pc.docs.joinToString { it.name }), style = MaterialTheme.typography.bodyMedium) },
                    confirmButton = {
                        TextButton(onClick = { p.saveAndClose() }) { Text(tr(Res.string.menu_save)) }
                    },
                    dismissButton = {
                        Row {
                            TextButton(onClick = { p.cancelClose() }) { Text(tr(Res.string.dialog_cancel)) }
                            TextButton(onClick = { p.discardAndClose() }) { Text(tr(Res.string.dialog_dont_save), color = ide.error) }
                        }
                    },
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Welcome — modelled on the JetBrains "Welcome to IntelliJ IDEA" screen
// ─────────────────────────────────────────────────────────────────────────────

// ─────────────────────────────────────────────────────────────────────────────
// Workspace: project panel | tabs + editor | preview
// ─────────────────────────────────────────────────────────────────────────────

/** [action] as a menu bar entry: its words (following a language change live), shortcut and state. */
@Composable
private fun MenuBarBuilder.Menu.item(action: Action) = item(action, tr(action.title))

/** The project window's menu bar: File, Edit, Code, View, Git and Help. */
@Composable
private fun projectMenus(p: WorkspaceViewModel, openPalette: () -> Unit, openGallery: () -> Unit): List<AppMenu> = menuBar {
    menu(tr(Res.string.menu_file)) {
        item(tr(Res.string.menu_new_diagram), cmd(Key.N, "N")) { p.newDocument() }
        item(tr(Res.string.menu_new_from_template), cmd(Key.N, "N", shift = true)) { openGallery() }
        item(tr(Res.string.menu_open_diagram), cmd(Key.O, "O", shift = true)) { p.openDiagramDialog() }
        item(tr(Res.string.menu_open_folder), cmd(Key.O, "O")) { p.chooseFolder()?.let { p.openRoot(it) } }
        item(tr(Res.string.menu_new_window)) { p.deps.windows.newProjectWindow() }
        separator()
        item(tr(Res.string.menu_save), cmd(Key.S, "S"), enabled = p.active != null) { p.save(p.active) }
        checkbox(tr(Res.string.menu_save_automatically), checked = p.deps.autoSaver.enabled) { p.setAutoSave(it) }
        item(tr(Res.string.menu_save_as), cmd(Key.S, "S", shift = true), enabled = p.active != null) {
            p.active?.let { p.saveAs(it) }
        }
        item(tr(Res.string.menu_close_tab), cmd(Key.W, "W"), enabled = p.active != null) {
            p.active?.let { p.requestCloseTab(it) }
        }
        separator()
        // On macOS Settings… (⌘,) lives in the app menu (see Main); elsewhere it goes here.
        item(tr(Res.string.menu_settings), if (Os.isMac) null else cmd(Key.Comma, ",")) { p.deps.windows.openSettings() }
        item(tr(Res.string.menu_close_project), enabled = p.root != null || p.docs.isNotEmpty()) { p.requestCloseProject() }
        // macOS quits from the app menu (⌘Q); elsewhere File → Exit does the same.
        if (!Os.isMac) {
            separator()
            item(tr(Res.string.menu_exit), cmd(Key.Q, "Q")) { p.deps.windows.quit() }
        }
    }
    menu(tr(Res.string.menu_edit)) {
        val a = p.actions
        item(a.find); item(a.replace); item(a.findNext); item(a.findPrevious); item(a.findInFiles)
    }
    menu(tr(Res.string.menu_code)) {
        val a = p.actions
        item(a.foldBlock); item(a.unfoldBlock); item(a.foldAll); item(a.unfoldAll)
        separator()
        item(a.reformat)
        separator()
        item(a.goToDeclaration); item(a.findUsages); item(a.renameSymbol); item(a.navigateBack); item(a.navigateForward)
    }
    menu(tr(Res.string.menu_view)) {
        EditorLayout.entries.forEach { l ->
            radio(tr(l.label), selected = p.layout == l, Shortcut(l.shortcutKey, "${l.ordinal + 1}", alt = true)) { p.changeLayout(l) }
        }
        checkbox(tr(Res.string.menu_show_preview), checked = p.previewVisible, cmd(Key.P, "P")) { p.togglePreview() }
        separator()
        checkbox(tr(Res.string.menu_show_project_panel), checked = p.isShowing(SidebarTool.PROJECT), cmd(Key.One, "1")) { p.toggleTool(SidebarTool.PROJECT) }
        checkbox(tr(Res.string.menu_show_commit_panel), checked = p.isShowing(SidebarTool.COMMIT), cmd(Key.Zero, "0")) { p.toggleTool(SidebarTool.COMMIT) }
        checkbox(tr(Res.string.menu_show_outline_panel), checked = p.isShowing(SidebarTool.OUTLINE), cmd(Key.Seven, "7")) { p.toggleTool(SidebarTool.OUTLINE) }
        checkbox(tr(Res.string.menu_show_templates_panel), checked = p.isShowing(SidebarTool.TEMPLATES)) { p.toggleTool(SidebarTool.TEMPLATES) }
        checkbox(tr(Res.string.menu_show_problems), checked = p.problemsExpanded, cmd(Key.Six, "6")) { p.toggleProblems() }
        checkbox(tr(Res.string.menu_dark_theme), checked = p.deps.theme.dark.value) { p.deps.theme.toggle() }
        checkbox(tr(Res.string.menu_dark_diagram_preview), checked = p.deps.diagram.dark.value) { p.deps.diagram.toggle() }
        checkbox(tr(Res.string.menu_soft_wrap), checked = p.deps.editor.softWrap.value, Shortcut(Key.Z, "Z", command = false, alt = true)) { p.deps.editor.toggleSoftWrap() }
        separator()
        item(tr(Res.string.menu_refresh_files), Shortcut(Key.Y, "Y", alt = true)) { p.explorer.refreshTree() }
    }
    menu(tr(Res.string.menu_git)) {
        val g = p.git
        item(tr(Res.string.menu_commit), cmd(Key.K, "K"), enabled = p.root != null) { p.focusCommit() }
        val a = p.actions
        item(a.compareWithHead); item(a.rollbackLines); item(a.showDiff); item(a.showHistory)
        separator()
        item(tr(Res.string.menu_undo_last_commit), enabled = (g.lastCommit?.parents ?: 0) > 0) {
            p.gitFlow.undoLastCommit(showCommitPanel = true)
        }
        item(tr(Res.string.menu_stash_changes), enabled = g.status.head != null) { p.showTool(SidebarTool.COMMIT); g.requestStashPopup() }
        separator()
        if (!g.isRepo) item(tr(Res.string.menu_create_git_repo), enabled = p.root != null) { p.gitFlow.init() }
        item(tr(Res.string.menu_refresh_git_status), enabled = g.isRepo) { g.requestRefresh() }
    }
    menu(tr(Res.string.menu_help)) {
        item(tr(Res.string.menu_find_action), cmd(Key.P, "P", shift = true)) { openPalette() }
        p.installCommand?.let { ic -> item(tr(Res.string.menu_install_command), enabled = !ic.running) { ic.install() } }
    }
}
