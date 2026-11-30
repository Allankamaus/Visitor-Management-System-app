package com.executivevms.app.model

enum class VmsScreen(val route: String, val label: String) {
    Estates("estates", "Estates"),
    Auth("auth", "Portal Auth"),
    Visitors("visitors", "Visitors"),
    RequestPass("request_pass", "Request Pass"),
    CreatePass("create_pass", "Create Pass"),
    PassCreated("pass_created", "Pass Created"),
    Pending("pending", "Pending"),
    GateVerify("gate_verify", "Gate Verify"),
    Admin("admin", "Admin")
}

enum class UserRole(val title: String, val subtitle: String) {
    Resident("Resident", "Owner / Tenant"),
    Guard("Guard", "Gate & Desk"),
    Admin("Admin", "Ops & Security")
}

enum class PassType(val label: String) {
    OneTime("One-time"),
    MultiDay("Multi-day"),
    Delivery("Delivery")
}

enum class PassStatus(val label: String) {
    PendingGateArrival("Pending Gate Arrival"),
    CheckedIn("Checked In"),
    Completed("Completed"),
    Flagged("Flagged"),
    Scrubbed("Scrubbed")
}

enum class RetentionPolicy(val hours: Int, val label: String, val flowLabel: String) {
    Hours24(24, "24 hours", "auto-purge after 24 h (PII scrubbed)"),
    Hours48(48, "48 hours", "auto-purge after 48 h (PII scrubbed)"),
    Days7(168, "Custom (7d)", "auto-purge after 7 days (PII scrubbed)")
}

data class Estate(
    val id: String,
    val name: String,
    val shortName: String,
    val subtitle: String,
    val category: String,
    val gateInfo: String,
    val waitMetric: String,
    val badges: Pair<String, String>,
    val featureLabel: String,
    val unitLabel: String,
    val activeVisitors: Int
)

data class VisitorPass(
    val id: String,
    val pin: String,
    val estateId: String,
    val estateName: String,
    val unit: String,
    val guestName: String,
    val passType: PassType,
    val arrivalDate: String,
    val expectedTime: String,
    val arrivalDisplay: String,
    val carPlate: String,
    val status: PassStatus,
    val hostName: String,
    val shareWhatsapp: Boolean = true,
    val shareSms: Boolean = true,
    val checkedInAt: String? = null,
    val anonCode: String? = null
)

data class PendingRequest(
    val id: String,
    val fullName: String,
    val roleTitle: String?,
    val email: String,
    val mobile: String,
    val purpose: String,
    val purposeDetail: String?,
    val dateTime: String,
    val vehiclePlate: String?,
    val submittedAgo: String,
    val category: String,
    val statusLabel: String,
    val badgeLabel: String,
    val avatarUrl: String?,
    val hostName: String,
    val hostEmpId: String?,
    val hostEmail: String?,
    val hostMobile: String?,
    val hostDepartment: String?,
    val hostJobTitle: String?,
    val hostWorkLocation: String?,
    val hostAddress: String?,
    val hardwareAssets: String? = null,
    val internalNotes: List<String> = emptyList()
)

data class ClearanceLogEntry(
    val id: String,
    val visitorName: String,
    val unitLabel: String,
    val time: String,
    val plate: String?,
    val hostName: String,
    val authorized: Boolean = true
)

data class DailyTrafficStat(
    val day: String,
    val count: Int,
    val highlight: Boolean = false
)
