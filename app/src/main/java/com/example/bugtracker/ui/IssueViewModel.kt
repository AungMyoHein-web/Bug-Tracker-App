
package com.example.bugtracker.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class IssueViewModel(
    private val savedState: SavedStateHandle
) : ViewModel() {

    var title: String
        get() = savedState["title"] ?: ""
        set(value) {
            savedState["title"] = value
        }

    var description: String
        get() = savedState["description"] ?: ""
        set(value) {
            savedState["description"] = value
        }

    var priority: String
        get() = savedState["priority"] ?: "Medium"
        set(value) {
            savedState["priority"] = value
        }

    var status: String
        get() = savedState["status"] ?: "Open"
        set(value) {
            savedState["status"] = value
        }

    fun clearDraft() {
        title = ""
        description = ""
        priority = "Medium"
        status = "Open"
    }
}
