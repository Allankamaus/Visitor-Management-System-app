package com.executivevms.app.data

import androidx.lifecycle.ViewModel
import com.executivevms.app.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class VmsUiState(
    val currentRole: UserRole = UserRole.Resident,
    val selectedEstateId: String = "pinecrest",
    val estates: List<Estate> = SeedData.estates,
    val passes: List<VisitorPass> = SeedData.passes,
    val activePassId: String = "#PV-8409",
    val pendingRequests: List<PendingRequest> = SeedData.pendingRequests,
    val clearanceLogs: List<ClearanceLogEntry> = SeedData.clearances,
    val lastVerifiedPass: VisitorPass? = SeedData.passes.first(),
    val retentionPolicy: RetentionPolicy = RetentionPolicy.Hours24,
    val trafficStats: List<DailyTrafficStat> = SeedData.trafficStats,
    val scrubbedCount: Int = 14,
    val lastPurgeLabel: String = "Thu 15 Oct, 02:00",
    val snackbarMessage: String? = null
) {
    val selectedEstate: Estate
        get() = estates.firstOrNull { it.id == selectedEstateId } ?: estates.first()

    val activePass: VisitorPass
        get() = passes.firstOrNull { it.id == activePassId } ?: passes.first()
}

class VmsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(VmsUiState())
    val uiState: StateFlow<VmsUiState> = _uiState.asStateFlow()

    fun selectEstate(estateId: String) {
        _uiState.update { it.copy(selectedEstateId = estateId) }
    }

    fun switchRole(role: UserRole) {
        _uiState.update {
            it.copy(
                currentRole = role,
                snackbarMessage = "Signed in as ${role.title} (${role.subtitle})"
            )
        }
    }

    fun selectActivePass(passId: String) {
        _uiState.update { it.copy(activePassId = passId) }
    }

    fun createPass(
        guestName: String,
        passType: PassType,
        arrivalDate: String,
        expectedTime: String,
        carPlate: String,
        shareWhatsapp: Boolean,
        shareSms: Boolean
    ): VisitorPass {
        val idNum = Random.nextInt(8411, 9999)
        val pin = (100000 + Random.nextInt(899999)).toString()
        val estate = _uiState.value.selectedEstate
        val newPass = VisitorPass(
            id = "#PV-$idNum",
            pin = pin,
            estateId = estate.id,
            estateName = estate.name,
            unit = estate.unitLabel,
            guestName = guestName.ifBlank { "Guest Visitor" },
            passType = passType,
            arrivalDate = arrivalDate,
            expectedTime = expectedTime,
            arrivalDisplay = "Scheduled • $expectedTime",
            carPlate = carPlate.uppercase().ifBlank { "WALK-IN" },
            status = PassStatus.PendingGateArrival,
            hostName = "Elena Vance",
            shareWhatsapp = shareWhatsapp,
            shareSms = shareSms
        )
        _uiState.update { state ->
            state.copy(
                passes = listOf(newPass) + state.passes,
                activePassId = newPass.id,
                snackbarMessage = "Pass ${newPass.id} authorized (PIN ${pin.chunked(3).joinToString(" ")})"
            )
        }
        return newPass
    }

    fun submitSelfServiceRequest(
        firstName: String,
        lastName: String,
        email: String,
        mobile: String,
        hostName: String,
        purpose: String,
        dateTime: String,
        vehiclePlate: String
    ) {
        val reqId = "VR-${Random.nextInt(84032, 89999)}"
        val fullName = "${firstName.trim()} ${lastName.trim()}".trim().ifBlank { "Guest Visitor" }
        val newReq = PendingRequest(
            id = reqId,
            fullName = fullName,
            roleTitle = email,
            email = email,
            mobile = mobile,
            purpose = purpose,
            purposeDetail = "Self-Service Gate Request",
            dateTime = dateTime,
            vehiclePlate = vehiclePlate.uppercase().ifBlank { null },
            submittedAgo = "Just now",
            category = "host",
            statusLabel = "Awaiting Host Confirmation",
            badgeLabel = "Self-Service",
            avatarUrl = null,
            hostName = hostName,
            hostEmpId = null,
            hostEmail = null,
            hostMobile = null,
            hostDepartment = "Resident Host",
            hostJobTitle = null,
            hostWorkLocation = _uiState.value.selectedEstate.name,
            hostAddress = null
        )
        _uiState.update { state ->
            state.copy(
                pendingRequests = listOf(newReq) + state.pendingRequests,
                snackbarMessage = "Request #$reqId submitted to host for clearance."
            )
        }
    }

    fun approvePendingRequest(requestId: String) {
        val req = _uiState.value.pendingRequests.firstOrNull { it.id == requestId } ?: return
        val pin = (100000 + Random.nextInt(899999)).toString()
        val idNum = Random.nextInt(8450, 9999)
        val estate = _uiState.value.selectedEstate
        val mintedPass = VisitorPass(
            id = "#PV-$idNum",
            pin = pin,
            estateId = estate.id,
            estateName = estate.name,
            unit = estate.unitLabel,
            guestName = req.fullName,
            passType = PassType.OneTime,
            arrivalDate = req.dateTime.take(11),
            expectedTime = req.dateTime.takeLast(8).take(5),
            arrivalDisplay = req.dateTime,
            carPlate = req.vehiclePlate ?: "WALK-IN",
            status = PassStatus.PendingGateArrival,
            hostName = req.hostName
        )
        _uiState.update { state ->
            state.copy(
                pendingRequests = state.pendingRequests.filterNot { it.id == requestId },
                passes = listOf(mintedPass) + state.passes,
                activePassId = mintedPass.id,
                snackbarMessage = "Approved #$requestId. PIN ${pin.chunked(3).joinToString(" ")} issued."
            )
        }
    }

    fun declinePendingRequest(requestId: String) {
        _uiState.update { state ->
            state.copy(
                pendingRequests = state.pendingRequests.filterNot { it.id == requestId },
                snackbarMessage = "Request #$requestId declined."
            )
        }
    }

    fun addInternalNote(requestId: String, note: String) {
        if (note.isBlank()) return
        _uiState.update { state ->
            state.copy(
                pendingRequests = state.pendingRequests.map {
                    if (it.id == requestId) it.copy(internalNotes = it.internalNotes + note.trim()) else it
                },
                snackbarMessage = "Security note attached to #$requestId"
            )
        }
    }

    fun verifyPin(pin: String): VisitorPass? {
        val cleanPin = pin.replace(" ", "")
        val match = _uiState.value.passes.firstOrNull { it.pin == cleanPin }
        if (match == null) {
            _uiState.update { it.copy(snackbarMessage = "No active pass found for PIN $cleanPin") }
            return null
        }
        val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val updated = match.copy(status = PassStatus.CheckedIn, checkedInAt = nowTime)
        val newLog = ClearanceLogEntry(
            id = "clr-${System.currentTimeMillis()}",
            visitorName = "${match.guestName} (${match.passType.label})",
            unitLabel = match.unit,
            time = nowTime,
            plate = match.carPlate,
            hostName = match.hostName,
            authorized = true
        )
        _uiState.update { state ->
            val updatedTraffic = state.trafficStats.mapIndexed { idx, stat ->
                if (idx == 3) stat.copy(count = stat.count + 1) else stat
            }
            state.copy(
                passes = state.passes.map { if (it.id == match.id) updated else it },
                lastVerifiedPass = updated,
                clearanceLogs = listOf(newLog) + state.clearanceLogs,
                trafficStats = updatedTraffic,
                snackbarMessage = "Valid Pass • ${match.guestName} checked in at $nowTime"
            )
        }
        return updated
    }

    fun flagLastVerified() {
        val current = _uiState.value.lastVerifiedPass ?: return
        _uiState.update { state ->
            state.copy(
                passes = state.passes.map {
                    if (it.id == current.id) it.copy(status = PassStatus.Flagged) else it
                },
                lastVerifiedPass = current.copy(status = PassStatus.Flagged),
                snackbarMessage = "Pass ${current.id} flagged for secondary gate check."
            )
        }
    }

    fun setRetentionPolicy(policy: RetentionPolicy) {
        _uiState.update {
            it.copy(
                retentionPolicy = policy,
                snackbarMessage = "Retention policy updated to ${policy.label}"
            )
        }
    }

    fun runImmediatePurge() {
        _uiState.update { state ->
            var newlyScrubbed = 0
            val scrubbedPasses = state.passes.map { pass ->
                if (pass.status == PassStatus.Completed || pass.status == PassStatus.CheckedIn) {
                    newlyScrubbed++
                    pass.copy(
                        guestName = "Redacted Visitor",
                        carPlate = "SCRUBBED",
                        status = PassStatus.Scrubbed,
                        anonCode = pass.anonCode ?: "ANON-${Random.nextInt(1000, 9999)}"
                    )
                } else {
                    pass
                }
            }
            val delta = if (newlyScrubbed > 0) newlyScrubbed else 2
            state.copy(
                passes = scrubbedPasses,
                scrubbedCount = state.scrubbedCount + delta,
                lastPurgeLabel = "Just now",
                snackbarMessage = "Purge complete: $delta visitor identities permanently sanitized."
            )
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}

object SeedData {
    val estates = listOf(
        Estate(
            id = "greenfield",
            name = "Greenfield Park Estate",
            shortName = "GREENFIELD PARK",
            subtitle = "Residential & Villas • 140 Units",
            category = "residential",
            gateInfo = "Main Gate A (Fast Pass Enabled)",
            waitMetric = "Avg: < 2 min",
            badges = "GP" to "A1",
            featureLabel = "Kiosk ready",
            unitLabel = "House 12 (Greenfield)",
            activeVisitors = 14
        ),
        Estate(
            id = "pinecrest",
            name = "Pinecrest Estate",
            shortName = "PINECREST ESTATE",
            subtitle = "Private Residences & Courtyard • 84 Units",
            category = "residential",
            gateInfo = "Gate A & B Optical Terminals",
            waitMetric = "Avg: < 1 min",
            badges = "PE" to "G1",
            featureLabel = "LPR & QR active",
            unitLabel = "Unit 12B (Pinecrest)",
            activeVisitors = 9
        ),
        Estate(
            id = "silverline",
            name = "Silverline Executive Towers",
            shortName = "SILVERLINE TOWERS",
            subtitle = "Mixed Corporate & Penthouse • 32 Floors",
            category = "corporate",
            gateInfo = "Gates 1 & 2 • Guard Verification Active",
            waitMetric = "ID Required",
            badges = "ST" to "T2",
            featureLabel = "Badge printing",
            unitLabel = "Suite 402 (Tower 2)",
            activeVisitors = 27
        ),
        Estate(
            id = "highland",
            name = "Highland Residences & CC",
            shortName = "HIGHLAND CC",
            subtitle = "Gated Luxury Community & Club",
            category = "luxury",
            gateInfo = "North & South Entry Gates",
            waitMetric = "Pre-clearance",
            badges = "HR" to "CC",
            featureLabel = "LPR Enabled",
            unitLabel = "Villa 08 (Highland)",
            activeVisitors = 6
        )
    )

    val passes = listOf(
        VisitorPass(
            id = "#PV-8409",
            pin = "482913",
            estateId = "pinecrest",
            estateName = "Pinecrest Estate",
            unit = "House 12 (Greenfield)",
            guestName = "Sam Rivera",
            passType = PassType.OneTime,
            arrivalDate = "15 / 10 / 2026",
            expectedTime = "16:00",
            arrivalDisplay = "Thu 15 Oct, 16:00",
            carPlate = "KDA 123A",
            status = PassStatus.PendingGateArrival,
            hostName = "Elena Vance"
        ),
        VisitorPass(
            id = "#PV-8410",
            pin = "481902",
            estateId = "greenfield",
            estateName = "Greenfield Park Estate",
            unit = "Unit 12B",
            guestName = "Marcus Vance",
            passType = PassType.OneTime,
            arrivalDate = "18 / 10 / 2026",
            expectedTime = "14:00",
            arrivalDisplay = "Sun 18 Oct, 14:00",
            carPlate = "KDA 123A",
            status = PassStatus.PendingGateArrival,
            hostName = "Elena Vance"
        )
    )

    val pendingRequests = listOf(
        PendingRequest(
            id = "VR-84029",
            fullName = "Elizabeth Victoria",
            roleTitle = "Lead Solutions Architect",
            email = "elizabeth@zylker.com",
            mobile = "+1 (313) 267-3279",
            purpose = "To Meet",
            purposeDetail = "Product Design Review",
            dateTime = "17-Jan-2026 14:00:00",
            vehiclePlate = "KDC 492F",
            submittedAgo = "Submitted 12m ago",
            category = "host",
            statusLabel = "Awaiting Review",
            badgeLabel = "VIP Guest",
            avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDYvBMR6NCFBMOlrWbm7tJBuLy7n3O9-njMxO0Qyrp4_lHX30HLYN_RgQIRPby--6JAM-X9StS1xMbljUs1NSrHv9LuMN9oaF6m4eYSw5afVfOyzFcUeAGvFsBOkGtTNVaHi5urie009oV_oxsdSsAN49Tb7aaWuNQ9MxQ1PBwxUjc7QJmFTn-BZCoHnQCndpSPPgUa391tUQWx3wK6L-y4nRfJeT43dWa5uDQJ2RwrI-MFDciEq4GFDg",
            hostName = "Jack Ronald",
            hostEmpId = "Emp #172",
            hostEmail = "jack172@zylker.com",
            hostMobile = "+1 (313) 395-5786",
            hostDepartment = "App Deck • Wing 4B",
            hostJobTitle = "Principal Engineer",
            hostWorkLocation = "Warren City HQ",
            hostAddress = "4294, State Street,\nDetroit, Michigan, 48204,\nUnited States"
        ),
        PendingRequest(
            id = "VR-84030",
            fullName = "Laura Austin",
            roleTitle = "laura@zylker.com",
            email = "laura@zylker.com",
            mobile = "+1 (313) 264-7934",
            purpose = "Client Consultation",
            purposeDetail = null,
            dateTime = "18-Jan-2026 16:00:00",
            vehiclePlate = "KDA 123A",
            submittedAgo = "45m ago",
            category = "host",
            statusLabel = "Awaiting Host Confirmation",
            badgeLabel = "External Vendor",
            avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCIUKlUmccFd7-TUPI5H9jAxoxjqBUMnaZ9sWXgU3R_MJbcoXTDN_lVkc4fKQVNFpPX_6Du_AWz1dLb6RFkzFBZNPmldPSuwetpkTUSLtnbmQtUFS8lW5-kfSvlt2yXg30hgjf12A5gJTMrrpjKwjLrUSknHJ6ftemq0A1kLTtyU6BmQJuIh3BfWPmql0fyrvDCx52IkfZWbSYyT99qP1h-bTTINPZzoE0KP2ugK2WcMx7pG0f2vztUAg",
            hostName = "Elizabeth Olivia",
            hostEmpId = null,
            hostEmail = null,
            hostMobile = null,
            hostDepartment = "Executive VP • Suite 402",
            hostJobTitle = "HR Lead",
            hostWorkLocation = null,
            hostAddress = null
        ),
        PendingRequest(
            id = "VR-84031",
            fullName = "Marcus Vance",
            roleTitle = null,
            email = "mvance@datacenter-ops.io",
            mobile = "+1 (313) 890-1122",
            purpose = "Hardware Maintenance",
            purposeDetail = null,
            dateTime = "18-Jan-2026 17:30:00",
            vehiclePlate = null,
            submittedAgo = "2h ago",
            category = "security",
            statusLabel = "Security Review",
            badgeLabel = "Clearance Required",
            avatarUrl = null,
            hostName = "David Chen (Data Center)",
            hostEmpId = null,
            hostEmail = null,
            hostMobile = null,
            hostDepartment = "Infrastructure Ops",
            hostJobTitle = null,
            hostWorkLocation = null,
            hostAddress = null,
            hardwareAssets = "Server Rack Tooling Kit (x2)"
        )
    )

    val clearances = listOf(
        ClearanceLogEntry("clr-1", "Marcus Brody (Delivery)", "House 4", "15:54", "KCD 209B", "Claire Sterling"),
        ClearanceLogEntry("clr-2", "Sarah Jenkins (Guest)", "House 88", "15:48", "KDA 991Z", "R. Jenkins"),
        ClearanceLogEntry("clr-3", "Dr. Kenneth Lau", "House 19", "15:32", "KDB 884M", "Arthur Lau")
    )

    val trafficStats = listOf(
        DailyTrafficStat("Mon", 18),
        DailyTrafficStat("Tue", 22),
        DailyTrafficStat("Wed", 14),
        DailyTrafficStat("Thu", 29, highlight = true),
        DailyTrafficStat("Fri", 20),
        DailyTrafficStat("Sat", 35, highlight = true),
        DailyTrafficStat("Sun", 26)
    )
}
