package com.executive.vms.model

data class DailyTrafficData(
    val day: String,
    val count: Int,
    val isHighlighted: Boolean = false
)

enum class RetentionOption(val label: String) {
    HOURS_24("24 hours"),
    HOURS_48("48 hours"),
    CUSTOM_7D("Custom (7d)")
}
