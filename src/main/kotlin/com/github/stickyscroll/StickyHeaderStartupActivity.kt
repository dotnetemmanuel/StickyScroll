package com.github.stickyscroll

import com.intellij.ide.projectView.ProjectView
import com.intellij.ide.projectView.impl.AbstractProjectViewPane
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.StartupActivity
import com.intellij.openapi.wm.ToolWindowManager
import java.awt.Component
import java.awt.Container
import javax.swing.JTree
import javax.swing.SwingUtilities
import javax.swing.Timer

class StickyHeaderStartupActivity : StartupActivity.DumbAware {

    override fun runActivity(project: Project) {
        ApplicationManager.getApplication().invokeLater {
            SwingUtilities.invokeLater {
                // Add a small delay to ensure UI is fully ready
                Timer(500) {
                    initializeStickyHeader(project)
                }.apply {
                    isRepeats = false
                    start()
                }
            }
        }
    }

    private fun initializeStickyHeader(project: Project) {
        println("StickyHeader: Initializing for project: ${project.name}") // Debug

        val toolWindowManager = ToolWindowManager.getInstance(project)
        val projectToolWindow = toolWindowManager.getToolWindow("Project")

        if (projectToolWindow == null) {
            println("StickyHeader: Project tool window not found, retrying...") // Debug
            // Retry after a delay
            Timer(1000) {
                initializeStickyHeader(project)
            }.apply {
                isRepeats = false
                start()
            }
            return
        }

        projectToolWindow.let { toolWindow ->
            val projectView = ProjectView.getInstance(project)
            val currentPane = projectView.currentProjectViewPane as? AbstractProjectViewPane

            if (currentPane == null) {
                println("StickyHeader: Project view pane not ready, retrying...") // Debug
                // Retry after a delay
                Timer(1000) {
                    initializeStickyHeader(project)
                }.apply {
                    isRepeats = false
                    start()
                }
                return
            }

            currentPane.let { pane ->
                val tree = findJTree(pane.componentToFocus)
                if (tree == null) {
                    println("StickyHeader: Project tree not found, retrying...") // Debug
                    // Retry after a delay
                    Timer(1000) {
                        initializeStickyHeader(project)
                    }.apply {
                        isRepeats = false
                        start()
                    }
                    return
                }

                tree.let { projectTree ->
                    println("StickyHeader: Found project tree, initializing manager...") // Debug
                    StickyHeaderManager.getInstance(project).initialize(projectTree)
                }
            }
        }
    }

    private fun findJTree(component: Component?): JTree? {
        if (component == null) return null
        if (component is JTree) return component
        if (component is Container) {
            for (child in component.components) {
                val result = findJTree(child)
                if (result != null) return result
            }
        }
        return null
    }
}
