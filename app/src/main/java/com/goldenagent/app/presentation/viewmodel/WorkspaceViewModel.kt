package com.goldenagent.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.goldenagent.app.workspace.WorkspaceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import javax.inject.Inject

@HiltViewModel
class WorkspaceViewModel @Inject constructor(
    private val ws: WorkspaceManager
) : ViewModel() {
    private val _files = MutableStateFlow<List<File>>(emptyList())
    val files: StateFlow<List<File>> = _files
    private val _currentPath = MutableStateFlow("README.md")
    private val _currentContent = MutableStateFlow("")
    val currentContent: StateFlow<String> = _currentContent

    init { refresh(); open("README.md") }

    fun refresh() { _files.value = ws.list("") }
    fun open(name: String) {
        _currentPath.value = name
        _currentContent.value = runCatching { ws.read(name) }.getOrElse { "# GoldenAgent Workspace\n" }
    }
    fun edit(s: String) { _currentContent.value = s }
    fun save() {
        ws.write(_currentPath.value, _currentContent.value)
        refresh()
    }
}
