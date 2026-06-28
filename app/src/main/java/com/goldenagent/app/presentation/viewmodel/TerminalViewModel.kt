package com.goldenagent.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldenagent.app.terminal.TerminalSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TerminalViewModel @Inject constructor() : ViewModel() {
    private val session = TerminalSession()
    val output: StateFlow<String> = session.output.stateIn(viewModelScope, SharingStarted.Eagerly, "$ GoldenAgent Terminal\n")
    private val _command = MutableStateFlow("")
    val command: StateFlow<String> = _command
    fun setCommand(s: String) { _command.value = s }
    fun run() {
        val cmd = _command.value
        if (cmd.isBlank()) return
        _command.value = ""
        viewModelScope.launch { session.run(cmd) }
    }
}
