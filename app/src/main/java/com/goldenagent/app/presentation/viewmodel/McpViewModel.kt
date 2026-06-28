package com.goldenagent.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.goldenagent.app.agent.ToolRegistry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class McpViewModel @Inject constructor(
    toolRegistry: ToolRegistry
) : ViewModel() {
    private val _tools = MutableStateFlow(toolRegistry.list().map { it.name to it.description })
    val tools: StateFlow<List<Pair<String,String>>> = _tools
}
