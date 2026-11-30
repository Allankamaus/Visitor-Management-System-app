package com.executivevms.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.executivevms.app.data.VmsUiState
import com.executivevms.app.model.PassStatus
import com.executivevms.app.model.VisitorPass
import com.executivevms.app.theme.ExecutiveVmsTheme
import com.executivevms.app.theme.VmsColors

@Composable
fun GateVerifyScreen(
    uiState: VmsUiState,
    onVerifyPin: (String) -> VisitorPass?,
    onFlagVisitor: () -> Unit,
    onShowToast: (String) -> Unit
) {
    var pinDigits by remember { mutableStateOf("4829") }
    var torchOn by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VmsColors.Surface)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Terminal Header Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VmsColors.PrimaryContainer)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = VmsColors.SurfaceContainerHighest.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        "LIVE SYNC",
                        color = VmsColors.TertiaryFixed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Column {
                    Text(
                        "Main Gate A • Terminal #04",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Shift: Officer Tom Becker (ID: #GB-481)",
                        color = VmsColors.OnPrimaryContainer,
                        fontSize = 11.sp
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = { onShowToast("Terminal audio chimes enabled") },
                    modifier = Modifier
                        .size(36.dp)
                        .background(VmsColors.SurfaceContainerHighest.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                ) {
                    Icon(Icons.Outlined.VolumeUp, contentDescription = "Audio", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = { onShowToast("Lane A CameraX optical feed calibrated") },
                    modifier = Modifier
                        .size(36.dp)
                        .background(VmsColors.SurfaceContainerHighest.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                ) {
                    Icon(Icons.Outlined.Tune, contentDescription = "Settings", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Zone 1: Scan QR Code Viewfinder
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.QrCodeScanner, contentDescription = null)
                        Text("Scan QR Code", style = MaterialTheme.typography.headlineSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = if (torchOn) VmsColors.Primary else VmsColors.SurfaceContainer,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.clickable { torchOn = !torchOn }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.FlashlightOn,
                                    contentDescription = null,
                                    tint = if (torchOn) Color.White else VmsColors.Primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    "Torch",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (torchOn) Color.White else VmsColors.Primary
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(VmsColors.Primary)
                        .clickable {
                            val nextPin = uiState.passes.firstOrNull()?.pin ?: "482913"
                            pinDigits = nextPin
                            onVerifyPin(nextPin)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = "https://lh3.googleusercontent.com/aida-public/AB6AXuC3UQniIicLqQ_in6OBHgS03x4MhEwYRfqjFoPXS59oyEBg92mW8pNNN5FuwYr05Wni2nTpMgQpZsk8NzgoMcVqXp2-dAA9QR9l1BKW5ZTKcYyddjGitzfL6lhZCciBWXHKKDlz4ytlHKT_mEms__DKZM5VfDqhs1LLWW9QKJ1hOOJU7ICyBw54kcfSy9K7iR7HTIvvheZfsF0DkeiYoc4UMCy0GBrkGcfc5YlkimT3KZSQnATz-NeoGA",
                        contentDescription = "Gate Camera Viewfinder",
                        contentScale = ContentScale.Crop,
                        alpha = if (torchOn) 0.65f else 0.4f,
                        modifier = Modifier.fillMaxSize()
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.QrCode2,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            "ALIGN TARGET · TAP TO SIMULATE SCAN",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(10.dp)
                            .background(VmsColors.Primary.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Point camera at visitor badge, smartphone pass, or delivery receipt",
                            color = Color.White,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Zone 2: 6-Digit PIN Keypad
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Pin, contentDescription = null)
                        Text("Or Type 6-Digit Code", style = MaterialTheme.typography.headlineSmall)
                    }
                    Surface(color = VmsColors.SurfaceContainer, shape = RoundedCornerShape(4.dp)) {
                        Text("PIN Mode", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }

                // 6-digit boxes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(6) { idx ->
                        val ch = pinDigits.getOrNull(idx)?.toString() ?: ""
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(
                                    if (ch.isNotEmpty()) VmsColors.SurfaceContainerLow else VmsColors.SurfaceContainer,
                                    RoundedCornerShape(6.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (ch.isNotEmpty()) ch else if (idx == pinDigits.length) "—" else "",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("Clear", "0", "Del")
                )
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { key ->
                            val isClear = key == "Clear"
                            val isDel = key == "Del"
                            Surface(
                                color = when {
                                    isClear -> VmsColors.ErrorContainer
                                    isDel -> VmsColors.SurfaceContainerHigh
                                    else -> VmsColors.SurfaceContainerLow
                                },
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clickable {
                                        when {
                                            isClear -> pinDigits = ""
                                            isDel -> if (pinDigits.isNotEmpty()) pinDigits = pinDigits.dropLast(1)
                                            else -> if (pinDigits.length < 6) pinDigits += key
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isDel) {
                                        Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = "Delete", modifier = Modifier.size(20.dp))
                                    } else {
                                        Text(
                                            text = key,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = if (isClear) 14.sp else 16.sp,
                                            color = if (isClear) VmsColors.OnErrorContainer else VmsColors.Primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = { onVerifyPin(pinDigits) },
                    colors = ButtonDefaults.buttonColors(containerColor = VmsColors.Primary),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Outlined.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Verify Pass", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Clearance Result Banner
        uiState.lastVerifiedPass?.let { pass ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (pass.status == PassStatus.Flagged) VmsColors.ErrorContainer else VmsColors.SecondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (pass.status == PassStatus.Flagged) Icons.Outlined.Flag else Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = if (pass.status == PassStatus.Flagged) VmsColors.OnErrorContainer else VmsColors.OnSecondaryContainer
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Valid Pass • Checked In ${pass.checkedInAt ?: "16:02"}",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                "${pass.guestName} • ${pass.unit} • Vehicle Plate: ${pass.carPlate}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "Pre-authorized • Host: ${pass.hostName}",
                                fontSize = 11.sp,
                                color = VmsColors.Secondary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = onFlagVisitor,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Flag")
                        }
                        Button(
                            onClick = { pinDigits = "" },
                            colors = ButtonDefaults.buttonColors(containerColor = VmsColors.Primary),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Next Visitor")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Recent Clearances
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "RECENT CLEARANCES • LANE A",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = VmsColors.Secondary
            )
            uiState.clearanceLogs.take(4).forEach { entry ->
                Surface(color = Color.White, shape = RoundedCornerShape(6.dp), shadowElevation = 1.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(entry.visitorName, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("${entry.unitLabel} • ${entry.time}", fontSize = 11.sp, color = VmsColors.OnSurfaceVariant)
                        }
                        Icon(Icons.Outlined.TaskAlt, contentDescription = null, tint = VmsColors.Secondary)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PreviewGateVerifyScreen() {
    ExecutiveVmsTheme {
        GateVerifyScreen(
            uiState = VmsUiState(),
            onVerifyPin = { null },
            onFlagVisitor = {},
            onShowToast = {}
        )
    }
}
