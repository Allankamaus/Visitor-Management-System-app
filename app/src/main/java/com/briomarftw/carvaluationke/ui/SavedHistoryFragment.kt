package com.briomarftw.carvaluationke.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.briomarftw.carvaluationke.data.CloudValuationRepository
import com.briomarftw.carvaluationke.engine.CarValuationEngine
import com.briomarftw.carvaluationke.models.ValuationResult
import com.briomarftw.carvaluationke.receiver.ValuationActionReceiver
import kotlinx.coroutines.launch

class SavedHistoryFragment : Fragment() {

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
                        SavedHistoryScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun SavedHistoryScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { CloudValuationRepository(context) }

    val historyVersion by CarValuationEngine.historyVersion.collectAsState()

    var records by remember(historyVersion) { mutableStateOf(repository.getLocalValuations()) }
    val pendingCount = records.count { !it.isSynced }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Storage Summary & Cloud Sync Controls
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("SQLite Records: ${records.size}", fontWeight = FontWeight.Bold)
                    Text(
                        text = if (pendingCount == 0) "All Synced" else "$pendingCount Pending Offline",
                        fontSize = 12.sp,
                        color = if (pendingCount == 0) Color(0xFF81C784) else Color(0xFFFFB74D)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                if (!repository.isFirebaseConfigured) {
                                    Toast.makeText(
                                        context,
                                        "Add your Firebase URL in CloudValuationRepository.kt to push offline records.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    val pushed = repository.syncUnsyncedRecords()
                                    records = repository.getLocalValuations()
                                    Toast.makeText(context, "Synced $pushed record(s) to Firebase.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Push Cloud", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                if (!repository.isFirebaseConfigured) {
                                    Toast.makeText(
                                        context,
                                        "Add your Firebase URL in CloudValuationRepository.kt to pull cloud records.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    val pulled = repository.pullCloudRecordsToSQLite()
                                    records = repository.getLocalValuations()
                                    Toast.makeText(context, "Pulled $pulled record(s) into SQLite.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pull Cloud", fontSize = 12.sp)
                    }
                }
            }
        }

        if (records.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No saved valuations in SQLite yet.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(records, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.year} ${item.modelName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (item.isSynced) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                        contentDescription = null,
                                        tint = if (item.isSynced) Color(0xFF81C784) else Color(0xFFFFB74D),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (item.isSynced) "Cloud" else "SQLite",
                                        fontSize = 11.sp,
                                        color = if (item.isSynced) Color(0xFF81C784) else Color(0xFFFFB74D)
                                    )
                                }
                            }

                            Text(
                                text = "${item.fuelType} • ${item.transmission} • ${"%,d".format(item.mileageKm)} km • ${item.pricingMode}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = ValuationResult.formatKes(item.estimatedKes),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Range: ${ValuationResult.formatKes(item.lowerKes)} – ${ValuationResult.formatKes(item.upperKes)}",
                                        fontSize = 11.sp,
                                        color = Color.LightGray
                                    )
                                }

                                Row {
                                    IconButton(
                                        onClick = {
                                            val text = "*Saved Valuation (Kenya)*\n" +
                                                    "${item.year} ${item.modelName} (${"%,d".format(item.mileageKm)} km)\n" +
                                                    "Estimated Value: *${ValuationResult.formatKes(item.estimatedKes)}*\n" +
                                                    "Fair Range: ${ValuationResult.formatKes(item.lowerKes)} – ${ValuationResult.formatKes(item.upperKes)}"
                                            ValuationActionReceiver.broadcastShareReport(context, text)
                                        }
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "Share")
                                    }
                                    IconButton(
                                        onClick = {
                                            repository.deleteLocalValuation(item.id)
                                            records = repository.getLocalValuations()
                                        }
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF5350))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}