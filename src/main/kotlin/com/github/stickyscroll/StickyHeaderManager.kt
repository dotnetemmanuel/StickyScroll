package com.github.stickyscroll

import com.intellij.ide.util.PropertiesComponent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.text.StringUtil
import com.intellij.ui.JBColor
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import java.awt.BorderLayout
import java.awt.Component
import java.awt.Dimension
import java.awt.Font
import java.awt.event.AdjustmentEvent
import java.awt.event.AdjustmentListener
import javax.swing.JTree
import javax.swing.JScrollPane
import javax.swing.JPanel
import javax.swing.border.MatteBorder
import javax.swing.event.TreeModelEvent
import javax.swing.event.TreeModelListener
import javax.swing.event.TreeSelectionEvent
import javax.swing.event.TreeSelectionListener
import javax.swing.tree.DefaultMutableTreeNode
import javax.swing.tree.TreeCellRenderer
import javax.swing.tree.TreePath

@Service(Service.Level.PROJECT)
class StickyHeaderManager(private val project: Project) {

    companion object {
        private const val ENABLED_KEY = "StickyScroll.ProjectHeader.Enabled"
        private val HEADER_HEIGHT = JBUI.scale(32)

        fun getInstance(project: Project): StickyHeaderManager {
            return project.getService(StickyHeaderManager::class.java)
        }
    }

    private var tree: JTree? = null
    private var scrollPane: JScrollPane? = null
    private var headerPanel: JPanel? = null
    private var headerLabel: JBLabel? = null

    private val scrollListener = object : AdjustmentListener {
        override fun adjustmentValueChanged(e: AdjustmentEvent?) {
            if (isEnabled()) updateStickyHeader()
        }
    }

    private val treeModelListener = object : TreeModelListener {
        override fun treeNodesChanged(e: TreeModelEvent?) = updateStickyHeader()
        override fun treeNodesInserted(e: TreeModelEvent?) = updateStickyHeader()
        override fun treeNodesRemoved(e: TreeModelEvent?) = updateStickyHeader()
        override fun treeStructureChanged(e: TreeModelEvent?) = updateStickyHeader()
    }

    private val treeSelectionListener = object : TreeSelectionListener {
        override fun valueChanged(e: TreeSelectionEvent?) {
            if (isEnabled()) updateStickyHeader()
        }
    }

    @Synchronized
    fun initialize(projectTree: JTree, toolWindowName: String? = null) {
        if (tree === projectTree) return
        tree = projectTree
        scrollPane = findScrollPane(projectTree)
        if (scrollPane == null) {
            println("StickyHeader: Unable to find JScrollPane for project tree")
            return
        }
        ensureHeader()
        attachListeners()
        if (isEnabled()) showStickyHeader() else hideStickyHeader()
        updateStickyHeader()
    }

    private fun findScrollPane(component: Component?): JScrollPane? {
        var current = component
        while (current != null) {
            if (current is JScrollPane) return current
            current = current.parent
        }
        return null
    }

    private fun ensureHeader() {
        if (headerPanel != null) return
        headerLabel = JBLabel("Project").apply {
            font = font.deriveFont(Font.BOLD, font.size.toFloat())
            foreground = UIUtil.getLabelForeground()
            background = UIUtil.getPanelBackground()
            isOpaque = true
            border = JBUI.Borders.empty(6, 12)
        }
        headerPanel = JPanel(BorderLayout()).apply {
            add(headerLabel, BorderLayout.CENTER)
            background = UIUtil.getPanelBackground()
            border = MatteBorder(0, 0, 1, 0, JBColor.border())
            preferredSize = Dimension(0, HEADER_HEIGHT)
            minimumSize = Dimension(0, HEADER_HEIGHT)
            maximumSize = Dimension(Int.MAX_VALUE, HEADER_HEIGHT)
            isOpaque = true
        }
    }

    private fun attachListeners() {
        val treeComponent = tree ?: return
        val sp = scrollPane ?: return
        sp.verticalScrollBar.addAdjustmentListener(scrollListener)
        sp.horizontalScrollBar.addAdjustmentListener(scrollListener)
        treeComponent.model.addTreeModelListener(treeModelListener)
        treeComponent.addTreeSelectionListener(treeSelectionListener)
        treeComponent.addTreeExpansionListener(object : javax.swing.event.TreeExpansionListener {
            override fun treeExpanded(event: javax.swing.event.TreeExpansionEvent?) {
                if (isEnabled()) updateStickyHeader()
            }
            override fun treeCollapsed(event: javax.swing.event.TreeExpansionEvent?) {
                if (isEnabled()) updateStickyHeader()
            }
        })
        println("StickyHeader: Listeners attached")
    }

    private fun detachListeners() {
        val treeComponent = tree
        val sp = scrollPane
        if (treeComponent != null) {
            treeComponent.model.removeTreeModelListener(treeModelListener)
            treeComponent.removeTreeSelectionListener(treeSelectionListener)
        }
        sp?.verticalScrollBar?.removeAdjustmentListener(scrollListener)
        sp?.horizontalScrollBar?.removeAdjustmentListener(scrollListener)
    }

    fun isEnabled(): Boolean {
        return PropertiesComponent.getInstance(project).getBoolean(ENABLED_KEY, true)
    }

    fun toggle() {
        val enabled = !isEnabled()
        PropertiesComponent.getInstance(project).setValue(ENABLED_KEY, enabled, true)
        if (enabled) showStickyHeader() else hideStickyHeader()
    }

    private fun showStickyHeader() {
        ApplicationManager.getApplication().invokeLater {
            val sp = scrollPane ?: return@invokeLater
            ensureHeader()
            headerPanel?.let { panel ->
                try {
                    // Check if columnHeader exists, if not setColumnHeaderView will create it
                    val currentView = sp.columnHeader?.view
                    if (currentView != panel) {
                        sp.setColumnHeaderView(panel)
                        sp.revalidate()
                        sp.repaint()
                    }
                } catch (e: Exception) {
                    println("StickyHeader: Error showing header: ${e.message}")
                }
            }
        }
    }

    private fun hideStickyHeader() {
        ApplicationManager.getApplication().invokeLater {
            val sp = scrollPane ?: return@invokeLater
            try {
                if (sp.columnHeader?.view != null) {
                    sp.setColumnHeaderView(null)
                    sp.revalidate()
                    sp.repaint()
                }
            } catch (e: Exception) {
                println("StickyHeader: Error hiding header: ${e.message}")
            }
        }
    }

    private fun updateStickyHeader() {
        if (!isEnabled() || tree == null) return
        ApplicationManager.getApplication().invokeLater {
            val folderName = getCurrentVisibleFolderNameViaRenderer() ?: "Project"
            headerLabel?.text = folderName
            headerLabel?.revalidate()
            headerLabel?.repaint()
            println("StickyHeader: Updated to '$folderName'")
        }
    }

    // Prefer renderer text to derive the folder name for the topmost visible node
    private fun getCurrentVisibleFolderNameViaRenderer(): String? {
        val t = tree ?: return null
        val visibleRect = t.visibleRect
        if (visibleRect.height == 0) return null

        var topRow = -1
        for (y in 0..visibleRect.height step 5) {
            val row = t.getRowForLocation(visibleRect.x + 4, visibleRect.y + y)
            if (row >= 0) { topRow = row; break }
        }
        if (topRow < 0) topRow = t.getClosestRowForLocation(visibleRect.x + 4, visibleRect.y + 2)
        if (topRow < 0) return null

        val path = t.getPathForRow(topRow) ?: return null
        // Try to use the renderer text of this path
        val nameAtRow = getRendererText(t, path)?.trim()
        if (!nameAtRow.isNullOrEmpty()) {
            // If it looks like a folder, return it. If it looks like a file, use parent.
            if (!looksLikeFile(nameAtRow)) return nameAtRow
            // Fallback to parent
            val parentPath = path.parentPath
            val parentName = parentPath?.let { getRendererText(t, it)?.trim() }
            if (!parentName.isNullOrEmpty()) return parentName
        }

        // As last resort, fall back to previous heuristic parsing
        return getCurrentVisibleFolderName()
    }

    private fun getRendererText(tree: JTree, path: TreePath): String? {
        val value = path.lastPathComponent
        val row = tree.getRowForPath(path)
        val selected = tree.isPathSelected(path)
        val expanded = tree.isExpanded(path)
        val leaf = tree.model.isLeaf(value)
        val renderer: TreeCellRenderer = tree.cellRenderer ?: return null
        val comp = renderer.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, false)
        val text = when (comp) {
            is JBLabel -> comp.text
            is javax.swing.JLabel -> comp.text
            else -> comp?.accessibleContext?.accessibleName
        }
        println("StickyHeader: Renderer text for row=$row -> '$text'")
        return text
    }

    private fun looksLikeFile(name: String): Boolean {
        if (name.isEmpty()) return false
        // Common heuristics: has an extension or typical file indicators
        val dot = name.lastIndexOf('.')
        val hasExt = dot > 0 && dot < name.length - 1
        val isKnownBuckets = name.contains('.') && name.any { it.isLetterOrDigit() }
        // folders rarely contain dots, but modules can. Prefer treating dotted names as files unless capitalized with no extension
        return hasExt || isKnownBuckets && name.any { it.isLowerCase() }
    }

    private fun getCurrentVisibleFolderName(): String? {
        val currentTree = tree ?: return null
        val visibleRect = currentTree.visibleRect
        if (visibleRect.height == 0) return null
        var topRow = -1
        for (y in 0..visibleRect.height step 5) {
            val row = currentTree.getRowForLocation(visibleRect.x + 10, visibleRect.y + y)
            if (row >= 0) {
                topRow = row
                break
            }
        }
        if (topRow < 0) topRow = currentTree.getClosestRowForLocation(visibleRect.x + 10, visibleRect.y + 2)
        if (topRow < 0) return null
        val treePath = currentTree.getPathForRow(topRow) ?: return null
        return extractFolderName(treePath)
    }

    private fun extractFolderName(treePath: TreePath): String? {
        val node = unwrapNode(treePath.lastPathComponent) ?: return null
        return parseNodeName(node)
    }

    private fun unwrapNode(node: Any?): Any? {
        return when (node) {
            is DefaultMutableTreeNode -> node.userObject ?: node
            else -> node
        }
    }

    private fun parseNodeName(node: Any?): String? {
        val text = node?.toString()?.let { StringUtil.trimEnd(it, " @") } ?: return null
        return when {
            "PsiDirectory:" in text -> text.substringAfter("PsiDirectory:").substringBefore(' ').substringAfterLast('/').substringAfterLast('\\').ifEmpty { null }
            "PsiFile:" in text -> text.substringAfter("PsiFile:").substringBefore(' ').let {
                it.substringBeforeLast('/').substringAfterLast('/').ifEmpty { null }
            }
            '/' in text || '\\' in text -> {
                val cleaned = text.replace('\\', '/')
                cleaned.substringAfterLast('/').substringBefore(':').ifBlank { null }
            }
            else -> text.takeIf { it.isNotBlank() && !it.startsWith("com.intellij") }
        }
    }

    fun dispose() {
        detachListeners()
        hideStickyHeader()
        tree = null
        scrollPane = null
        headerPanel = null
        headerLabel = null
    }
}
