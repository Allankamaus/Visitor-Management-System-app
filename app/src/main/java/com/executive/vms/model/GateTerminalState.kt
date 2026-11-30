package com.executive.vms.model

data class GateTerminalState(
    val terminalName: String = "Main Gate A • Terminal #04",
    val officerInfo: String = "Shift: Officer Tom Becker (ID: #GB-481)",
    val isLiveSync: Boolean = true,
    val queuedCount: Int = 3,
    val enteredPin: String = "4829",
    val torchEnabled: Boolean = false,
    val isRearCamera: Boolean = true
)
