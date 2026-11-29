package com.briomarftw.carvaluationke.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import com.briomarftw.carvaluationke.engine.CarValuationEngine
import com.briomarftw.carvaluationke.models.*

class CarYardsFragment : Fragment() {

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
                        CarYardsAndDutyScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun CarYardsAndDutyScreen() {
    val context = LocalContext.current
    val latestResult by CarValuationEngine.latestResultFlow.collectAsState()

    val yards = remember {
        listOf(
            CarYardLocation(
                name = "Jamhuri Car Bazaar",
                area = "Ngong Road, Nairobi",
                specialty = "Kenya's largest open-air used car market & showrooms",
                latitude = -1.3048,
                longitude = 36.7570,
                phone = "+254700111222"
            ),
            CarYardLocation(
                name = "Kai & Karo",
                area = "Kiambu Road, Nairobi",
                specialty = "Japanese & Euro imports, SUVs & trade-ins",
                latitude = -1.2295,
                longitude = 36.8398,
                phone = "+254700333444"
            ),
            CarYardLocation(
                name = "Maridady Motors",
                area = "Ridgeways, Kiambu Road, Nairobi",
                specialty = "Toyota, Subaru, Mazda & clean Grade 4.5 imports",
                latitude = -1.2248,
                longitude = 36.8404,
                phone = "+254700444555"
            ),
            CarYardLocation(
                name = "Port of Mombasa",
                area = "Kilindini Harbour, Mombasa",
                specialty = "Direct CIF vehicle arrival, KRA customs & KEBS clearance",
                latitude = -4.0435,
                longitude = 39.6682,
                phone = "+254700555666"
            ),
            CarYardLocation(
                name = "CFAO Mobility Kenya (Toyota Kenya)",
                area = "Uhuru Highway, Lusaka Rd, Nairobi",
                specialty = "Hilux, Prado, Corolla & official valuation/inspection",
                latitude = -1.3009,
                longitude = 36.8249,
                phone = "+254719029000"
            )
        )
    }

    val landedBasisKes = latestResult?.let {
        if (it.pricingMode == MarketPricingMode.KENYAN_LANDED) it.estimatedValue
        else it.estimatedValue * 2.25
    } ?: 2_250_000.0

    val taxBreakdown = remember(landedBasisKes) {
        CarValuationEngine.calculateKraTaxBreakdown(landedBasisKes)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("KRA Import Duty & Port Breakdown", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = latestResult?.let { "Based on ${it.year} ${it.modelName}" }
                            ?: "Sample Breakdown (KES 2.25M Landed Vehicle)",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    taxBreakdown.forEach { (label, kesAmount) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, fontSize = 13.sp, color = Color.LightGray)
                            Text(ValuationResult.formatKes(kesAmount), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Landed Estimate", fontWeight = FontWeight.Bold)
                        Text(
                            ValuationResult.formatKes(landedBasisKes),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Kenyan Inspection & Dealership Hubs (Google Maps)",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        items(yards) { yard ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(yard.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(yard.area, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Text(yard.specialty, fontSize = 12.sp, color = Color.LightGray)

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val placeQuery = Uri.encode("${yard.name}, ${yard.area}")
                                val geoUri = Uri.parse("geo:${yard.latitude},${yard.longitude}?q=$placeQuery")
                                val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
                                    setPackage("com.google.android.apps.maps")
                                }
                                if (mapIntent.resolveActivity(context.packageManager) != null) {
                                    context.startActivity(mapIntent)
                                } else {
                                    // Go to browser if app broadcast fails
                                    val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$placeQuery")
                                    context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Google Maps", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${yard.phone}"))
                                context.startActivity(dialIntent)
                            }
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Call", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}