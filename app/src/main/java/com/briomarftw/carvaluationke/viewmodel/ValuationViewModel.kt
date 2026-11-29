package com.briomarftw.carvaluationke.viewmodel

import androidx.lifecycle.ViewModel
import com.briomarftw.carvaluationke.engine.CarValuationEngine
import com.briomarftw.carvaluationke.models.MarketPricingMode
import com.briomarftw.carvaluationke.models.Transmission
import com.briomarftw.carvaluationke.models.ValuationResult
import com.briomarftw.carvaluationke.models.VehicleModelConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ValuationUiState(
    val selectedBrand: String = "Toyota",
    val availableModels: List<VehicleModelConfig> = CarValuationEngine.BRAND_CATALOGUE["Toyota"] ?: emptyList(),
    val selectedModel: VehicleModelConfig = CarValuationEngine.BRAND_CATALOGUE["Toyota"]!!.first(),

    val yearOfManufacture: Int = 2014,
    val mileageKm: Int = 65_000,
    val transmission: Transmission = Transmission.AUTOMATIC,
    val pricingMode: MarketPricingMode = MarketPricingMode.KENYAN_LANDED,
    val result: ValuationResult? = null
)

class ValuationViewModel: ViewModel() {

    private val _uiState = MutableStateFlow(ValuationUiState())

    val uiState: StateFlow<ValuationUiState> = _uiState.asStateFlow()

    fun onBrandSelected(brand: String){
        val models = CarValuationEngine.BRAND_CATALOGUE[brand] ?: emptyList()
        _uiState.update {
            it.copy(
                selectedBrand = brand,
                availableModels = models,
                selectedModel = models.firstOrNull() ?: it.selectedModel
            )
        }
    }

    fun onModelSelected(model: VehicleModelConfig) {
        _uiState.update { it.copy(selectedModel = model ) }
    }

    fun onYearChanged(year: Int) {
        _uiState.update { it.copy(yearOfManufacture = year) }
    }
    fun onMileageChanged(mileage: Int) {
        _uiState.update { it.copy(mileageKm = mileage) }
    }
    fun onTransmissionChanged(transmission: Transmission) {
        _uiState.update { it.copy(transmission = transmission) }
    }
    fun onPricingModeChanged(mode: MarketPricingMode) {
        _uiState.update { it.copy(pricingMode = mode) }
    }

    fun calculateValuation() {
        val current = _uiState.value
        val result = CarValuationEngine.calculateValuation(
            modelConfig = current.selectedModel,
            yearOfManufacture = current.yearOfManufacture,
            mileageKm = current.mileageKm,
            transmission = current.transmission,
            brand = current.selectedBrand,
            pricingMode = current.pricingMode
        )
        _uiState.update { it.copy(result = result) }
    }
}