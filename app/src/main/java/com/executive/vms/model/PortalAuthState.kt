package com.executive.vms.model

enum class PortalRole(val title: String, val subtitle: String) {
    RESIDENT("Resident", "Owner / Tenant"),
    GUARD("Guard", "Gate & Desk"),
    ADMIN("Admin", "Ops & Security")
}

data class PortalAuthState(
    val estateName: String = "Greenfield Park Estate",
    val selectedRole: PortalRole = PortalRole.RESIDENT,
    val mobileOrEmail: String = "+1 (555) 432-8891",
    val unitNumber: String = "Building 3, Unit 4B",
    val otpPin: String = "123456",
    val rememberDevice: Boolean = true
)
