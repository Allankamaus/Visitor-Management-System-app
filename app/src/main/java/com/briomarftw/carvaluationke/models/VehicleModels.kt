package com.briomarftw.carvaluationke.models

import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

enum class FuelType (val label: String, val marketMultiplier: Double){
    PETROL("Petrol",1.00),
    DIESEL("Diesel",1.06),
    HYBRID("Hybrid",1.08)
}
enum class Transmission(val label: String){
    AUTOMATIC("Automatic"),
    MANUAL("Manual")
}

enum class MarketPricingMode(val label: String, val tax: Double) {
    KENYAN_LANDED("Kenyan Landed (KRA Duty, VAT & Port Fees)", 2.25),
    BASE_PRICE("Base Price (Before Import Taxes)", 1.0);

    val displayName: String get() = label
    val taxFactor: Double get() = tax
}

data class VehicleModelConfig(
    val name: String,
    val basePrice: Double,
    val wikiQuery: String,
    val engineSpec: String,
    val annualDepreciationRate: Double = 0.085
) {
    val basePriceKes: Double get() = basePrice
}

data class YearlyDepreciation(
    val year: Int,
    val projectedValueKes: Double,
    val mileageKm: Int,
    val dropPercentage: Double = 0.0
)

data class ValuationResult(
    val brand: String,
    val modelName: String,
    val year: Int,
    val mileageKm: Int,
    val fuelType: FuelType,
    val transmission: Transmission,
    val pricingMode: MarketPricingMode,
    val estimatedValue: Double,
    val lowerDealRange: Double,
    val upperDealRange: Double,
    val trajectory: List<YearlyDepreciation>
) {

    fun toShareableReport(): String {
        val sb = StringBuilder()
        sb.appendLine("*Used Car Valuation Report (Kenya)*")
        sb.appendLine("Vehicle: *$year $modelName*")
        sb.appendLine("Specs: ${fuelType.label} | ${transmission.label} | ${"%,d".format(mileageKm)} km")
        sb.appendLine("Mode: ${pricingMode.displayName}")
        sb.appendLine("────────────────────")
        sb.appendLine("Estimated Value: *${formatKes(estimatedValue)}*")
        sb.appendLine("Fair Deal Range: ${formatKes(lowerDealRange)} – ${formatKes(upperDealRange)}")
        sb.appendLine("")
        sb.appendLine("*5-Year Depreciation Trajectory (15,000 km/yr):*")
        trajectory.forEach { step ->
            val dropTag = if (step.dropPercentage == 0.0) "(Current)" else "(-${"%.1f".format(step.dropPercentage)}%)"
            sb.appendLine("• ${step.year}: ${formatKes(step.projectedValueKes)} $dropTag")
        }
        sb.appendLine("────────────────────")
        sb.append("Generated via CarValuationKE App")
        return sb.toString()
    }

    companion object {
        fun formatKes(amount: Double): String {
            val rounded = kotlin.math.round(amount / 1000.0) * 1000.0
            val formatter = NumberFormat.getNumberInstance(Locale.US)
            formatter.maximumFractionDigits = 0
            return "KES ${formatter.format(amount)}"
        }
    }
}

data class SavedValuationRecord(
    val id: String = UUID.randomUUID().toString(),
    val brand: String,
    val modelName: String,
    val year: Int,
    val mileageKm: Int,
    val fuelType: String,
    val transmission: String,
    val pricingMode: String,
    val estimatedKes: Double,
    val lowerKes: Double,
    val upperKes: Double,
    val isSynced: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class CarYardLocation(
    val name: String,
    val area: String,
    val specialty: String,
    val latitude: Double,
    val longitude: Double,
    val phone: String
)