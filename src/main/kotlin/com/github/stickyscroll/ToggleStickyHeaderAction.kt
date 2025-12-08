package com.github.stickyscroll

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.Project

class ToggleStickyHeaderAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val manager = StickyHeaderManager.getInstance(project)

        println("StickyHeader: Toggle action performed, current state: ${manager.isEnabled()}") // Debug

        manager.toggle()

        println("StickyHeader: New state: ${manager.isEnabled()}") // Debug
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        val presentation = e.presentation

        if (project == null) {
            presentation.isEnabled = false
            return
        }

        presentation.isEnabled = true
        val manager = StickyHeaderManager.getInstance(project)
        val isEnabled = manager.isEnabled()

        presentation.text = if (isEnabled) {
            "Disable Sticky Project Header"
        } else {
            "Enable Sticky Project Header"
        }

        // Add checkmark for enabled state
        presentation.description = if (isEnabled) {
            "Disable the sticky header in the Project Tool Window"
        } else {
            "Enable the sticky header in the Project Tool Window"
        }
    }
}
