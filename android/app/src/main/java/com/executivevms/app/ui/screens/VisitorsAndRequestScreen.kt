package com.executivevms.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.executivevms.app.data.VmsUiState
import com.executivevms.app.theme.ExecutiveVmsTheme
import com.executivevms.app.theme.VmsColors

@Composable
fun VisitorsDirectoryScreen(
    uiState: VmsUiState,
    onOpenPass: (String) -> Unit,
    onOpenRequestPass: () -> Unit,
    onOpenPending: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VmsColors.Surface),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenRequestPass,
                    colors = ButtonDefaults.buttonColors(containerColor = VmsColors.Primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.AddModerator, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Request Pass", fontSize = 13.sp)
                }
                FilledTonalButton(
                    onClick = onOpenPending,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.PendingActions, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pending (${uiState.pendingRequests.size})", fontSize = 13.sp)
                }
            }
        }

        item {
            Text(
                "ACTIVE & RECENT VISITOR PASSES",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = VmsColors.Secondary
            )
        }

        items(uiState.passes, key = { it.id }) { pass ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPass(pass.id) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pass.guestName, style = MaterialTheme.typography.headlineSmall)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "${pass.id} • ${pass.unit} • ${pass.carPlate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = VmsColors.OnSurfaceVariant
                        )
                        Text(
                            "${pass.passType.label} • ${pass.status.label}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VmsColors.Secondary
                        )
                    }
                    Surface(
                        color = VmsColors.SurfaceContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = pass.pin.chunked(3).joinToString(" "),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RequestPassScreen(
    uiState: VmsUiState,
    onSubmitRequest: (
        first: String,
        last: String,
        email: String,
        mobile: String,
        host: String,
        purpose: String,
        dateTime: String,
        plate: String
    ) -> Unit,
    onCancel: () -> Unit
) {
    var firstName by remember { mutableStateOf("Laura") }
    var lastName by remember { mutableStateOf("Austin") }
    var email by remember { mutableStateOf("laura@zylker.com") }
    var mobile by remember { mutableStateOf("3132647934") }
    val hosts = remember { listOf("Elizabeth Olivia", "Grace Charlotte", "Jack Ronald") }
    var hostIndex by remember { mutableIntStateOf(0) }
    var purpose by remember { mutableStateOf("To meet") }
    var dateTime by remember { mutableStateOf("18-Jan-2026 16:00:00") }
    var vehiclePlate by remember { mutableStateOf("KDA 123A") }
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var activeStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VmsColors.Surface)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Context Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VmsColors.SurfaceContainerHigh)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Domain, contentDescription = null, tint = VmsColors.Secondary, modifier = Modifier.size(16.dp))
                Text(
                    "${uiState.selectedEstate.shortName} • GATE B",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VmsColors.Secondary
                )
            }
            Surface(color = Color.White, shape = RoundedCornerShape(999.dp)) {
                Text(
                    "Self-Service Pass",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VmsColors.OnSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        // Section 1: Visitor's Overview
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VmsColors.SurfaceContainer)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("VISITOR'S OVERVIEW", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.Secondary)
            Text("* Required info", fontSize = 11.sp, color = VmsColors.Secondary)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("First Name *") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("Last Name *") },
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email *") },
                trailingIcon = { Icon(Icons.Outlined.Verified, contentDescription = null, tint = VmsColors.Secondary) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = mobile,
                onValueChange = { mobile = it },
                label = { Text("Mobile (+1) *") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Section 2: Visit Specifications
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VmsColors.SurfaceContainer)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("VISIT SPECIFICATIONS", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.Secondary)
            Text("Step 2 of 3", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.Secondary)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = VmsColors.SurfaceContainerLow,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { hostIndex = (hostIndex + 1) % hosts.size }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Host / Meet *", fontSize = 11.sp, color = VmsColors.OnSurfaceVariant)
                        Text(hosts[hostIndex], fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Cycle Host")
                }
            }
            OutlinedTextField(
                value = purpose,
                onValueChange = { purpose = it },
                label = { Text("Purpose *") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = dateTime,
                onValueChange = { dateTime = it },
                label = { Text("Date & Time *") },
                leadingIcon = { Icon(Icons.Outlined.DateRange, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vehiclePlate,
                onValueChange = { vehiclePlate = it.uppercase() },
                label = { Text("Vehicle Plate (Optional)") },
                leadingIcon = { Icon(Icons.Outlined.DirectionsCar, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Section 3: Signature Pad
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VmsColors.SurfaceContainer)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("VERIFICATION & ACKNOWLEDGMENT", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.Secondary)
            Text("Step 3 of 3", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.Secondary)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Signature *", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = VmsColors.OnSurfaceVariant)
                Text(
                    "Clear signature",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VmsColors.Secondary,
                    modifier = Modifier.clickable { strokes.clear() }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(VmsColors.SurfaceContainerLow)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset -> activeStroke = listOf(offset) },
                            onDrag = { change, _ ->
                                change.consume()
                                activeStroke = activeStroke + change.position
                            },
                            onDragEnd = {
                                if (activeStroke.isNotEmpty()) {
                                    strokes.add(activeStroke)
                                    activeStroke = emptyList()
                                }
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val all = strokes + listOf(activeStroke)
                    all.forEach { pts ->
                        if (pts.size > 1) {
                            val p = Path().apply {
                                moveTo(pts.first().x, pts.first().y)
                                pts.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(
                                path = p,
                                color = Color.Black,
                                style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }
                if (strokes.isEmpty() && activeStroke.isEmpty()) {
                    Text(
                        "Tap & draw to sign",
                        fontSize = 11.sp,
                        color = VmsColors.Outline,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    onSubmitRequest(
                        firstName,
                        lastName,
                        email,
                        "+1 $mobile",
                        hosts[hostIndex],
                        purpose,
                        dateTime,
                        vehiclePlate
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = VmsColors.Primary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Submit & Generate Pass", fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onCancel) {
                    Text("Cancel", color = VmsColors.OnSurfaceVariant)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PreviewVisitorsDirectoryScreen() {
    ExecutiveVmsTheme {
        VisitorsDirectoryScreen(
            uiState = VmsUiState(),
            onOpenPass = {},
            onOpenRequestPass = {},
            onOpenPending = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PreviewRequestPassScreen() {
    ExecutiveVmsTheme {
        RequestPassScreen(
            uiState = VmsUiState(),
            onSubmitRequest = { _, _, _, _, _, _, _, _ -> },
            onCancel = {}
        )
    }
}
