package com.s4nj1th.yapnote

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File

class EditorViewModel(private val file: File?) : ViewModel() {
    var title by mutableStateOf("Untitled")
        private set

    var markdown by mutableStateOf("")
        private set

    init {
        file?.let {
            val text = try { it.readText() } catch (_: Exception) { "" }
            if (text.isNotBlank()) {
                val parts = text.lines()
                title = parts.firstOrNull()?.removePrefix("# ")?.removePrefix("#")?.trim() ?: "Untitled"
                markdown = parts.drop(1).joinToString("\n")
            }
        }
    }

    fun updateTitle(newTitle: String) {
        title = newTitle
    }

    fun updateMarkdown(newMarkdown: String) {
        markdown = newMarkdown
    }

    fun save() {
        file?.let {
            val firstLine = "# ${title.ifBlank { "Untitled" }}"
            val full = if (markdown.isBlank()) firstLine else "$firstLine\n$markdown"
            try { it.writeText(full) } catch (_: Exception) { }
        }
    }

    companion object {
        fun factory(file: File?) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return EditorViewModel(file) as T
            }
        }
    }
}
