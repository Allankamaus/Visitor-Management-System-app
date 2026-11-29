package com.briomarftw.carvaluationke.engine

import com.briomarftw.carvaluationke.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

object CarValuationEngine {

    val BRAND_CATALOGUE: Map<String, List<VehicleModelConfig>> = mapOf(
        "Toyota" to listOf(
            VehicleModelConfig("Toyota Premio (NZT / ZRT)", 1_450_000.0, "Toyota_Premio", "1500–2000cc VVTi", 0.075),
            VehicleModelConfig("Toyota Corolla Axio", 1_350_000.0, "Toyota_Corolla_Axio", "1500cc VVT-i / Hybrid", 0.078),
            VehicleModelConfig("Toyota Corolla Fielder", 1_400_000.0, "Toyota_Corolla_Fielder", "1500cc Station Wagon", 0.076),
            VehicleModelConfig("Toyota Vitz / Yaris", 1_050_000.0, "Toyota_Vitz", "1000–1300cc Hatchback", 0.080),
            VehicleModelConfig("Toyota Probox / Succeed", 980_000.0, "Toyota_Probox", "1300–1500cc Commercial", 0.070),
            VehicleModelConfig("Toyota Harrier", 3_200_000.0, "Toyota_Harrier", "2000–2500cc Crossover SUV", 0.082),
            VehicleModelConfig("Toyota RAV4", 2_600_000.0, "Toyota_RAV4", "2000–2500cc AWD SUV", 0.080),
            VehicleModelConfig("Toyota Land Cruiser Prado", 4_200_000.0, "Toyota_Land_Cruiser_Prado", "2800cc GD-6 / 2700cc TX", 0.068),
            VehicleModelConfig("Toyota Hilux Double Cab", 3_500_000.0, "Toyota_Hilux", "2400–2800cc 4x4 Pickup", 0.065)
        ),
        "Honda" to listOf(
            VehicleModelConfig("Honda Fit / Jazz", 1_050_000.0, "Honda_Fit", "1300–1500cc i-VTEC / Hybrid", 0.085),
            VehicleModelConfig("Honda Vezel / HR-V", 2_150_000.0, "Honda_Vezel", "1500cc i-DCD Crossover", 0.084),
            VehicleModelConfig("Honda Civic", 1_550_000.0, "Honda_Civic", "1500cc VTEC Turbo / 1800cc", 0.088),
            VehicleModelConfig("Honda CR-V", 2_550_000.0, "Honda_CR-V", "2000–2400cc Family SUV", 0.086)
        ),
        "Mazda" to listOf(
            VehicleModelConfig("Mazda Demio (Mazda2)", 1_020_000.0, "Mazda2", "1300–1500cc SkyActiv", 0.088),
            VehicleModelConfig("Mazda Axela (Mazda3)", 1_520_000.0, "Mazda3", "1500–2000cc SkyActiv", 0.089),
            VehicleModelConfig("Mazda CX-5", 2_500_000.0, "Mazda_CX-5", "2000cc Petrol / 2200cc Diesel", 0.092),
            VehicleModelConfig("Mazda Atenza (Mazda6)", 1_850_000.0, "Mazda6", "2000–2200cc Executive Sedan", 0.094)
        ),
        "Nissan" to listOf(
            VehicleModelConfig("Nissan Note / e-POWER", 960_000.0, "Nissan_Note", "1200cc HR12DE / e-POWER", 0.092),
            VehicleModelConfig("Nissan Sylphy", 1_220_000.0, "Nissan_Sylphy", "1800cc CVT Sedan", 0.095),
            VehicleModelConfig("Nissan X-Trail", 2_150_000.0, "Nissan_X-Trail", "2000cc 4WD SUV", 0.093),
            VehicleModelConfig("Nissan Juke", 1_280_000.0, "Nissan_Juke", "1500–1600cc Compact Crossover", 0.095)
        ),
        "Subaru & Euro" to listOf(
            VehicleModelConfig("Subaru Forester", 2_400_000.0, "Subaru_Forester", "2000cc Symmetrical AWD / XT", 0.087),
            VehicleModelConfig("Subaru Outback", 2_550_000.0, "Subaru_Outback", "2500cc Boxer AWD", 0.088),
            VehicleModelConfig("Subaru Impreza", 1_500_000.0, "Subaru_Impreza", "1600–2000cc Boxer", 0.089),
            VehicleModelConfig("Volkswagen Golf TSI", 1_750_000.0, "Volkswagen_Golf", "1400cc TSI DSG Hatchback", 0.096),
            VehicleModelConfig("Mercedes-Benz C200", 3_100_000.0, "Mercedes-Benz_C-Class", "1800–2000cc Kompressor / CGI", 0.098)
        )
    )

    private val _latestResultFlow = MutableStateFlow<ValuationResult?>(null)
    val latestResultFlow: StateFlow<ValuationResult?> = _latestResultFlow.asStateFlow()

    var lastResult: ValuationResult?
        get() = _latestResultFlow.value
        set(value) { _latestResultFlow.value = value }

    private val _isOnlineFlow = MutableStateFlow(true)
    val isOnlineFlow: StateFlow<Boolean> = _isOnlineFlow.asStateFlow()

    private val _historyVersion = MutableStateFlow(0)
    val historyVersion: StateFlow<Int> = _historyVersion.asStateFlow()

    fun setOnlineStatus(isOnline: Boolean) {
        _isOnlineFlow.value = isOnline
    }

    fun notifyHistoryChanged() {
        _historyVersion.value += 1
    }

    fun calculateValuation(
        brand: String,
        modelConfig: VehicleModelConfig,
        yearOfManufacture: Int,
        mileageKm: Int,
        fuelType: FuelType = FuelType.PETROL,
        transmission: Transmission,
        pricingMode: MarketPricingMode,
        currentYear: Int = 2026
    ): ValuationResult {
        val yearsNewerThanAnchor = yearOfManufacture - 2014

        val yearMultiplier = if (yearsNewerThanAnchor >= 0) {
            (1.0 + modelConfig.annualDepreciationRate).pow(min(yearsNewerThanAnchor, 7).toDouble()) *
                    (if (yearsNewerThanAnchor > 7) 1.0 + (yearsNewerThanAnchor - 7) * 0.04 else 1.0)
        } else {
            (1.0 - modelConfig.annualDepreciationRate).pow((-yearsNewerThanAnchor).toDouble())
        }

        val expectedMileage = max((currentYear - yearOfManufacture) * 15_000, 30_000)
        val mileageDiff = mileageKm - expectedMileage
        val safeMileageFactor = (1.0 - (mileageDiff / 100_000.0) * 0.08).coerceIn(0.75, 1.20)

        val transmissionFactor = if (transmission == Transmission.AUTOMATIC) 1.0 else 0.94
        val fuelFactor = fuelType.marketMultiplier
        val taxFactor = if (pricingMode == MarketPricingMode.KENYAN_LANDED) 1.0 else (1.0 / 2.25)

        val estimatedValue = modelConfig.basePrice *
                yearMultiplier *
                safeMileageFactor *
                transmissionFactor *
                fuelFactor *
                taxFactor

        val trajectory = (0..5).map { step ->
            val projYear = currentYear + step
            val projMileage = mileageKm + (step * 15_000)
            val projectedVal = estimatedValue * (1.0 - modelConfig.annualDepreciationRate).pow(step.toDouble())
            val dropPct = if (step == 0) 0.0 else (1.0 - (projectedVal / estimatedValue)) * 100.0
            YearlyDepreciation(projYear, projectedVal, projMileage, dropPct)
        }

        val result = ValuationResult(
            brand = brand,
            modelName = modelConfig.name,
            year = yearOfManufacture,
            mileageKm = mileageKm,
            fuelType = fuelType,
            transmission = transmission,
            pricingMode = pricingMode,
            estimatedValue = estimatedValue,
            lowerDealRange = estimatedValue * 0.92,
            upperDealRange = estimatedValue * 1.08,
            trajectory = trajectory
        )
        _latestResultFlow.value = result
        return result
    }

    fun calculateKraTaxBreakdown(landedEquivalentKes: Double): List<Pair<String, Double>> {
        val cif = landedEquivalentKes / 2.25
        val importDuty = cif * 0.25
        val exciseBase = cif + importDuty
        val exciseDuty = exciseBase * 0.20
        val vatBase = exciseBase + exciseDuty
        val vat = vatBase * 0.16
        val idfAndRdl = cif * 0.055 // 3.5% IDF + 2.0% RDL
        val dealerAndPortMargin = max(0.0, landedEquivalentKes - (cif + importDuty + exciseDuty + vat + idfAndRdl))

        return listOf(
            "Estimated CIF (Mombasa Port)" to cif,
            "Import Duty (25%)" to importDuty,
            "Excise Duty (~20%)" to exciseDuty,
            "VAT (16%)" to vat,
            "IDF (3.5%) + RDL (2.0%)" to idfAndRdl,
            "Port Clearance, NTSA & Local Margin" to dealerAndPortMargin
        )
    }
}