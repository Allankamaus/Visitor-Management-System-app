package com.executive.vms.model

enum class PassTypeOption(val label: String) {
    ONE_TIME("One-time"),
    MULTI_DAY("Multi-day"),
    DELIVERY("Delivery")
}

data class CreateGuestPassState(
    val location: String = "Greenfield Park Estate • Unit 12B",
    val passType: PassTypeOption = PassTypeOption.ONE_TIME,
    val guestName: String = "Marcus Vance",
    val arrivalDate: String = "18 / 10 / 2026",
    val expectedTime: String = "14:00 PM",
    val carPlate: String = "KDA 123A",
    val deliveryWhatsApp: Boolean = true,
    val deliverySms: Boolean = true
)
