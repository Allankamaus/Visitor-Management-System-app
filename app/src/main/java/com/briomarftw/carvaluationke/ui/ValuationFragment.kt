package com.briomarftw.carvaluationke.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import com.briomarftw.carvaluationke.data.CloudValuationRepository
import com.briomarftw.carvaluationke.engine.CarValuationEngine
import com.briomarftw.carvaluationke.models.*
import com.briomarftw.carvaluationke.network.CarImageApiService
import com.briomarftw.carvaluationke.network.CarWikiMedia
import com.briomarftw.carvaluationke.receiver.ValuationActionReceiver
import kotlinx.coroutines.launch

class ValuationFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MaterialTheme(colorScheme = darkColorScheme()) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        ValuationFormScreen(
                            onViewTrajectory = {
                                (activity as? MainActivity)?.navigateToTrajectoryTab()
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ValuationFormScreen(onViewTrajectory: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { CloudValuationRepository(context) }

    val isOnline by CarValuationEngine.isOnlineFlow.collectAsState()

    var selectedBrand by remember { mutableStateOf("Toyota") }
    val models = remember(selectedBrand) { CarValuationEngine.BRAND_CATALOGUE[selectedBrand] ?: emptyList() }
    var selectedModel by remember(selectedBrand) { mutableStateOf(models.first()) }
    var year by remember { mutableIntStateOf(2018) }
    var mileage by remember { mutableIntStateOf(65_000) }
    var fuelType by remember { mutableStateOf(FuelType.PETROL) }
    var transmission by remember { mutableStateOf(Transmission.AUTOMATIC) }
    var pricingMode by remember { mutableStateOf(MarketPricingMode.KENYAN_LANDED) }
    var result by remember { mutableStateOf<ValuationResult?>(null) }

    var brandExpanded by remember { mutableStateOf(false) }
    var modelExpanded by remember { mutableStateOf(false) }

    var carMedia by remember { mutableStateOf<CarWikiMedia?>(null) }
    var loadingImage by remember { mutableStateOf(false) }

    // Fetch live car image with summary
    LaunchedEffect(selectedModel.wikiQuery, isOnline) {
        loadingImage = true
        carMedia = CarImageApiService.fetchCarMedia(context, selectedModel.wikiQuery)
        loadingImage = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live Car Photo
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .background(Color(0xFF1E1E26)),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = carMedia?.bitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = selectedModel.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else if (loadingImage) {
                        CircularProgressIndicator()
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.DirectionsCar,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isOnline) "Preview unavailable" else "Offline — Connect for live photo",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.68f),
                        shape = RoundedCornerShape(bottomEnd = 10.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = selectedModel.engineSpec,
                            color = Color.White,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(modifier = Modifier.padding(12.dp)) {
                    Text(selectedModel.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = carMedia?.summary ?: "Calibrated for Kenyan secondary & import market pricing.",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )
                }
            }
        }

        // Brand Dropdown
        ExposedDropdownMenuBox(
            expanded = brandExpanded,
            onExpandedChange = { brandExpanded = !brandExpanded }
        ) {
            OutlinedTextField(
                value = selectedBrand,
                onValueChange = {},
                readOnly = true,
                label = { Text("Make / Brand") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = brandExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = brandExpanded, onDismissRequest = { brandExpanded = false }) {
                CarValuationEngine.BRAND_CATALOGUE.keys.forEach { brand ->
                    DropdownMenuItem(
                        text = { Text(brand) },
                        onClick = {
                            selectedBrand = brand
                            brandExpanded = false
                        }
                    )
                }
            }
        }

        // Model Dropdown
        ExposedDropdownMenuBox(
            expanded = modelExpanded,
            onExpandedChange = { modelExpanded = !modelExpanded }
        ) {
            OutlinedTextField(
                value = selectedModel.name,
                onValueChange = {},
                readOnly = true,
                label = { Text("Model / Trim") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = modelExpanded, onDismissRequest = { modelExpanded = false }) {
                models.forEach { model ->
                    DropdownMenuItem(
                        text = { Text(model.name) },
                        onClick = {
                            selectedModel = model
                            modelExpanded = false
                        }
                    )
                }
            }
        }

        // Year Slider with KEBS 8-Year Import Eligibility Badge
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Year of Manufacture: $year", fontWeight = FontWeight.SemiBold)
                val eligibleDirectImport = year >= 2019
            }
            Slider(
                value = year.toFloat(),
                onValueChange = { year = it.toInt() },
                valueRange = 2005f..2026f,
                steps = 20
            )
        }

        // Mileage Slider
        Column {
            Text("Odometer Mileage: ${"%,d".format(mileage)} km", fontWeight = FontWeight.SemiBold)
            Slider(
                value = mileage.toFloat(),
                onValueChange = { mileage = (it.toInt() / 1000) * 1000 },
                valueRange = 10_000f..300_000f
            )
        }

        // Fuel Type Chips
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Fuel Type", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FuelType.entries.forEach { fuel ->
                    FilterChip(
                        selected = fuelType == fuel,
                        onClick = { fuelType = fuel },
                        label = { Text(fuel.label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Transmission Chips
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Transmission", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Transmission.entries.forEach { trans ->
                    FilterChip(
                        selected = transmission == trans,
                        onClick = { transmission = trans },
                        label = { Text(trans.label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Pricing Mode Radios
        Column {
            Text("Pricing Scope", fontWeight = FontWeight.SemiBold)
            MarketPricingMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = pricingMode == mode,
                        onClick = { pricingMode = mode }
                    )
                    Text(text = mode.displayName, fontSize = 14.sp)
                }
            }
        }

        // Calculate Button
        Button(
            onClick = {
                result = CarValuationEngine.calculateValuation(
                    brand = selectedBrand,
                    modelConfig = selectedModel,
                    yearOfManufacture = year,
                    mileageKm = mileage,
                    fuelType = fuelType,
                    transmission = transmission,
                    pricingMode = pricingMode
                )
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Calculate Valuation & Trajectory", fontWeight = FontWeight.Bold)
        }

        // Valuation Output Card with Save, Chart & Share Actions
        result?.let { res ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Estimated Fair Market Value", color = Color.Gray, fontSize = 12.sp)
                    Text(
                        text = ValuationResult.formatKes(res.estimatedValue),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Fair Deal Range: ${ValuationResult.formatKes(res.lowerDealRange)} – ${ValuationResult.formatKes(res.upperDealRange)}",
                        fontSize = 13.sp
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val record = SavedValuationRecord(
                                        brand = res.brand,
                                        modelName = res.modelName,
                                        year = res.year,
                                        mileageKm = res.mileageKm,
                                        fuelType = res.fuelType.label,
                                        transmission = res.transmission.label,
                                        pricingMode = if (res.pricingMode == MarketPricingMode.KENYAN_LANDED) "Kenyan Landed" else "Base CIF",
                                        estimatedKes = res.estimatedValue,
                                        lowerKes = res.lowerDealRange,
                                        upperKes = res.upperDealRange
                                    )
                                    val synced = repository.saveValuation(record, isOnline)
                                    ValuationActionReceiver.broadcastValuationSaved(context, res.modelName, synced)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Save")
                        }

                        OutlinedButton(
                            onClick = {
                                ValuationActionReceiver.broadcastShareReport(
                                    context,
                                    res.toShareableReport()
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share")
                        }
                    }

                    Button(
                        onClick = onViewTrajectory,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Timeline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open 5-Year Depreciation Curve →")
                    }
                }
            }
        }
    }
}