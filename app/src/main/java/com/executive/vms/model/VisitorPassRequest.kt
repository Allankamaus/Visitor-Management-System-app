package com.executive.vms.model

data class VisitorPassRequest(
    val requestNumber: String,
    val status: RequestStatus,
    val submittedAgo: String,
    val isVipGuest: Boolean,

    // Visitor Details
    val visitorName: String,
    val visitorRole: String,
    val visitorEmail: String,
    val visitorPhone: String,
    val purpose: String,
    val visitDateTime: String,
    val isSignedOnDevice: Boolean = true,
    val signatureToken: String = "VERIFIED TOKEN",

    // Host Details
    val hostEmpId: String,
    val hostName: String,
    val hostEmail: String,
    val hostPhone: String,
    val hostDepartment: String,
    val hostJobTitle: String,
    val hostWorkLocation: String,
    val hostAddress: String
)

enum class RequestStatus(val label: String) {
    AWAITING_REVIEW("Awaiting Review"),
    AWAITING_HOST("Awaiting Host"),
    SECURITY_REVIEW("Security Review"),
    APPROVED("Approved")
}

enum class PendingFilter(val label: String, val count: Int) {
    ALL_PENDING("All Pending", 4),
    AWAITING_HOST("Awaiting Host", 3),
    SECURITY_REVIEW("Security Review", 1)
}
