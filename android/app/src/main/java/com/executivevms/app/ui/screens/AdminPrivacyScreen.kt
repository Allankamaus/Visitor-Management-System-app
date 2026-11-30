package com.executivevms.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.executivevms.app.data.VmsUiState
import com.executivevms.app.model.RetentionPolicy
import com.executivevms.app.theme.ExecutiveVmsTheme
import com.executivevms.app.theme.VmsColors

@Composable
fun AdminPrivacyScreen(
    uiState: VmsUiState,
    onSelectPolicy: (RetentionPolicy) -> Unit,
    onRunPurge: () -> Unit,
    onExportAudit: () -> Unit
) {
    val maxTraffic = (uiState.trafficStats.maxOfOrNull { it.count } ?: 35).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VmsColors.Surface)
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Outlined.Policy, contentDescription = null, tint = VmsColors.OnSecondaryContainer, modifier = Modifier.size(15.dp))
                Text("GDPR & SECURITY COMPLIANCE", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.OnSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Privacy & auto-purge", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Personal details and vehicle plates are removed automatically per community governance and privacy compliance standards.",
                style = MaterialTheme.typography.bodySmall,
                color = VmsColors.Secondary
            )
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card 1: Retention Policy
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("RETENTION POLICY", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Surface(color = VmsColors.SecondaryContainer, shape = RoundedCornerShape(999.dp)) {
                            Text(
                                "Active Enforced",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VmsColors.OnSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text("Delete visitor name and plate after:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(8.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RetentionPolicy.entries.forEach { policy ->
                            val selected = uiState.retentionPolicy == policy
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selected) VmsColors.Primary else Color.Transparent)
                                    .clickable { onSelectPolicy(policy) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = policy.label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (selected) Color.White else VmsColors.Secondary
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = VmsColors.Secondary, modifier = Modifier.size(16.dp))
                        Text(
                            "Applies automatically to all completed & checked-out visits.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VmsColors.OnSurfaceVariant
                        )
                    }
                }
            }

            // Card 2: Lifecycle Architecture
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("LIFECYCLE ARCHITECTURE", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Step-by-step", fontSize = 11.sp, color = VmsColors.OnSurfaceVariant)
                    }
                    Text("What happens to a visit record", style = MaterialTheme.typography.headlineSmall)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("1. During the visit", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Surface(color = VmsColors.ErrorContainer, shape = RoundedCornerShape(4.dp)) {
                                Text("ACTIVE PII", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = VmsColors.OnErrorContainer, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                        Surface(color = Color.White, shape = RoundedCornerShape(6.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Text("Sam Rivera • KDA 123A", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("House 12 • 16:02 • Full driver identification & plate visible to guards", fontSize = 12.sp, color = VmsColors.OnSurfaceVariant)
                            }
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Surface(color = VmsColors.SurfaceContainer, shape = RoundedCornerShape(999.dp)) {
                            Text(
                                text = uiState.retentionPolicy.flowLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("2. Kept for estate records", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Surface(color = VmsColors.SecondaryContainer, shape = RoundedCornerShape(4.dp)) {
                                Text("SAFE AUDIT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = VmsColors.OnSecondaryContainer, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                        Surface(color = Color.White, shape = RoundedCornerShape(6.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Thu 15 Oct • 1 visit", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("ANON-9042", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = VmsColors.Secondary)
                                }
                                Text("Anonymous timestamp & unit code only. Identity permanently overwritten.", fontSize = 12.sp, color = VmsColors.OnSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Card 3: Aggregated Traffic Chart
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("AGGREGATED TRAFFIC", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("Anonymous visits per day", style = MaterialTheme.typography.headlineSmall)
                        }
                        Surface(color = VmsColors.SurfaceContainerHigh, shape = RoundedCornerShape(4.dp)) {
                            Text("This week", fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                            .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        uiState.trafficStats.forEach { stat ->
                            val fraction = (stat.count.toFloat() / maxTraffic.toFloat()).coerceIn(0.15f, 1f)
                            Column(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Text(stat.count.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(26.dp)
                                        .fillMaxHeight(fraction * 0.72f)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(if (stat.highlight) VmsColors.Primary else VmsColors.Secondary)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(stat.day, fontSize = 11.sp, color = VmsColors.Secondary)
                            }
                        }
                    }

                    Text(
                        "Last purge: ${uiState.lastPurgeLabel} • ${uiState.scrubbedCount} records scrubbed • Zero PII retained",
                        fontSize = 12.sp,
                        color = VmsColors.OnSurfaceVariant
                    )
                }
            }

            // Card 4: Administrative Controls
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ADMINISTRATIVE CONTROLS", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Authorized Guard/Admin", fontSize = 11.sp, color = VmsColors.Secondary)
                    }

                    Button(
                        onClick = onRunPurge,
                        colors = ButtonDefaults.buttonColors(containerColor = VmsColors.Primary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Icon(Icons.Outlined.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Run Immediate Purge Now", fontWeight = FontWeight.Medium)
                    }

                    Button(
                        onClick = onExportAudit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VmsColors.SurfaceContainerHigh,
                            contentColor = VmsColors.OnSurface
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Icon(Icons.Outlined.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export Compliance Audit Log", fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PreviewAdminPrivacyScreen() {
    ExecutiveVmsTheme {
        AdminPrivacyScreen(
            uiState = VmsUiState(),
            onSelectPolicy = {},
            onRunPurge = {},
            onExportAudit = {}
        )
    }
}
