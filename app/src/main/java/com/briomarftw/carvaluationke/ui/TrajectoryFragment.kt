package com.briomarftw.carvaluationke.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import com.briomarftw.carvaluationke.engine.CarValuationEngine
import com.briomarftw.carvaluationke.models.ValuationResult
import com.briomarftw.carvaluationke.models.YearlyDepreciation
import com.briomarftw.carvaluationke.receiver.ValuationActionReceiver

class TrajectoryFragment : Fragment() {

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
                        TrajectoryListScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun TrajectoryListScreen() {
    val context = LocalContext.current
    val result by CarValuationEngine.latestResultFlow.collectAsState()

    val currentResult = result
    if (currentResult == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Calculate a vehicle valuation first in the Valuation tab.", color = Color.Gray)
        }
        return
    }

    val yr5 = currentResult.trajectory.last()
    val retentionPct = (yr5.projectedValueKes / currentResult.estimatedValue) * 100.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${currentResult.year} ${currentResult.modelName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "5-Year Depreciation Curve (15,000 km/yr)",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                FilledTonalButton(
                    onClick = {
                        ValuationActionReceiver.broadcastShareReport(
                            context,
                            currentResult.toShareableReport()
                        )
                    }
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share")
                }
            }
        }

        // Visual Line Chart Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DepreciationCurveCanvas(
                        points = currentResult.trajectory,
                        lineColor = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        currentResult.trajectory.forEach { pt ->
                            Text("${pt.year}", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // Retention Summary Strip
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1F2937))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("5-Yr Value Loss", fontSize = 11.sp, color = Color.Gray)
                        Text(
                            ValuationResult.formatKes(currentResult.estimatedValue - yr5.projectedValueKes),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF5350)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("5-Yr Retention", fontSize = 11.sp, color = Color.Gray)
                        Text(
                            "%.1f%% retained".format(retentionPct),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF81C784)
                        )
                    }
                }
            }
        }

        items(currentResult.trajectory) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Year ${item.year}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("${"%,d".format(item.mileageKm)} km projected", fontSize = 12.sp, color = Color.Gray)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = ValuationResult.formatKes(item.projectedValueKes),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (item.dropPercentage == 0.0) "Baseline" else "-%.1f%%".format(item.dropPercentage),
                            color = if (item.dropPercentage == 0.0) Color.Gray else Color(0xFFEF5350),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DepreciationCurveCanvas(
    points: List<YearlyDepreciation>,
    lineColor: Color
) {
    if (points.size < 2) return
    val maxVal = points.maxOf { it.projectedValueKes }
    val minVal = points.minOf { it.projectedValueKes } * 0.90
    val range = (maxVal - minVal).coerceAtLeast(1.0)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .padding(horizontal = 6.dp, vertical = 8.dp)
    ) {
        val w = size.width
        val h = size.height

        // Horizontal reference gridlines
        for (i in 0..3) {
            val y = h * (i / 3f)
            drawLine(
                color = Color.Gray.copy(alpha = 0.22f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val offsets = points.mapIndexed { idx, pt ->
            val x = (idx.toFloat() / (points.size - 1)) * w
            val normY = ((pt.projectedValueKes - minVal) / range).toFloat()
            val y = h - (normY * h)
            Offset(x, y)
        }

        // Shaded area under curve
        val fillPath = Path().apply {
            moveTo(offsets.first().x, h)
            offsets.forEach { lineTo(it.x, it.y) }
            lineTo(offsets.last().x, h)
            close()
        }
        drawPath(fillPath, color = lineColor.copy(alpha = 0.18f))

        // Trend line
        val strokePath = Path().apply {
            moveTo(offsets.first().x, offsets.first().y)
            offsets.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(strokePath, color = lineColor, style = Stroke(width = 3.dp.toPx()))

        // Data points
        offsets.forEach { center ->
            drawCircle(color = lineColor, radius = 5.dp.toPx(), center = center)
            drawCircle(color = Color(0xFF121212), radius = 2.dp.toPx(), center = center)
        }
    }
}