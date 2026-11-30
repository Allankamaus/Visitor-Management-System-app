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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.executivevms.app.data.VmsUiState
import com.executivevms.app.model.PassType
import com.executivevms.app.model.VisitorPass
import com.executivevms.app.theme.ExecutiveVmsTheme
import com.executivevms.app.theme.VmsColors
import com.executivevms.app.ui.components.QrCodeCanvas

@Composable
fun CreatePassScreen(
    uiState: VmsUiState,
    onCreatePass: (
        guestName: String,
        passType: PassType,
        arrivalDate: String,
        expectedTime: String,
        carPlate: String,
        whatsapp: Boolean,
        sms: Boolean
    ) -> Unit
) {
    var passType by remember { mutableStateOf(PassType.OneTime) }
    var guestName by remember { mutableStateOf("Marcus Vance") }
    var arrivalDate by remember { mutableStateOf("18 / 10 / 2026") }
    var expectedTime by remember { mutableStateOf("14:00 PM") }
    var carPlate by remember { mutableStateOf("KDA 123A") }
    var shareWhatsapp by remember { mutableStateOf(true) }
    var shareSms by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VmsColors.Surface)
            .verticalScroll(rememberScrollState())
    ) {
        // Resident Context Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VmsColors.SurfaceContainer)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Villa, contentDescription = null, tint = VmsColors.Secondary, modifier = Modifier.size(18.dp))
                Text("${uiState.selectedEstate.name} • ${uiState.selectedEstate.unitLabel}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Surface(color = VmsColors.SecondaryContainer, shape = RoundedCornerShape(4.dp)) {
                Text(
                    "RESIDENT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VmsColors.OnSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Badge, contentDescription = null, tint = VmsColors.Primary)
                    Text("Create a guest pass", style = MaterialTheme.typography.headlineLarge)
                }
                Text(
                    "Make a one-time pass and send it instantly to your guest.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VmsColors.OnSurfaceVariant
                )
            }

            // Pass Type Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("PASS TYPE", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.Secondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(8.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PassType.entries.forEach { type ->
                        val active = passType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) VmsColors.Primary else Color.Transparent)
                                .clickable { passType = type }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = type.label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color.White else VmsColors.Secondary
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = guestName,
                onValueChange = { guestName = it },
                label = { Text("Guest name *") },
                trailingIcon = { Icon(Icons.Outlined.Contacts, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = arrivalDate,
                    onValueChange = { arrivalDate = it },
                    label = { Text("Arrival date *") },
                    trailingIcon = { Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = expectedTime,
                    onValueChange = { expectedTime = it },
                    label = { Text("Expected time *") },
                    trailingIcon = { Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = carPlate,
                onValueChange = { carPlate = it.uppercase() },
                label = { Text("Car plate number (Optional)") },
                prefix = {
                    Surface(
                        color = Color(0xFFCBDBF5),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            "VEH",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Security & Automated Cleanup Callout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(VmsColors.SecondaryContainer, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = VmsColors.OnSecondaryContainer, modifier = Modifier.size(18.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Security & Automated Cleanup", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Generates a one-time QR code and a 6-digit PIN code. Guest name and plate are deleted automatically after 24–48 hours for resident privacy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VmsColors.Secondary
                    )
                }
            }

            // Instant Guest Delivery Checkboxes
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("INSTANT GUEST DELIVERY", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.Secondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DeliveryChannelToggle(
                        label = "WhatsApp",
                        checked = shareWhatsapp,
                        onToggle = { shareWhatsapp = !shareWhatsapp },
                        modifier = Modifier.weight(1f)
                    )
                    DeliveryChannelToggle(
                        label = "SMS text",
                        checked = shareSms,
                        onToggle = { shareSms = !shareSms },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Button(
                onClick = {
                    onCreatePass(guestName, passType, arrivalDate, expectedTime, carPlate, shareWhatsapp, shareSms)
                },
                colors = ButtonDefaults.buttonColors(containerColor = VmsColors.Primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Create pass", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
private fun DeliveryChannelToggle(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 1.dp,
        modifier = modifier.clickable { onToggle() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Checkbox(checked = checked, onCheckedChange = { onToggle() })
        }
    }
}

@Composable
fun PassCreatedScreen(
    pass: VisitorPass,
    onShareToast: (String) -> Unit,
    onCreateAnother: () -> Unit,
    onViewActivePasses: () -> Unit
) {
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VmsColors.Surface)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = VmsColors.Secondary, modifier = Modifier.size(15.dp))
                    Text("RESIDENT AUTHORIZATION", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.Secondary)
                }
                Text("Pass Created", style = MaterialTheme.typography.headlineLarge)
            }
            Surface(color = VmsColors.SecondaryContainer, shape = RoundedCornerShape(4.dp)) {
                Text(
                    "${pass.passType.label} Pass • Active",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VmsColors.OnSecondaryFixed,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Digital Pass Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Badge, contentDescription = null, tint = VmsColors.Secondary, modifier = Modifier.size(18.dp))
                        Text("Single Entry Gate Pass", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Surface(color = VmsColors.Surface, shape = RoundedCornerShape(4.dp)) {
                        Text(
                            "ID: ${pass.id}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                QrCodeCanvas(payload = "EXEC-VMS|${pass.id}|${pass.pin}|${pass.carPlate}")
                Text("Valid for scanner at Gate A & B", fontSize = 11.sp, color = VmsColors.OnSurfaceVariant)

                Text("Or give the guard this code", fontSize = 13.sp, color = VmsColors.Secondary, fontWeight = FontWeight.Medium)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(VmsColors.SurfaceContainer)
                        .clickable {
                            clipboard.setText(AnnotatedString(pass.pin))
                            onShareToast("Code ${pass.pin} copied to clipboard!")
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = pass.pin.chunked(3).joinToString(" "),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy PIN", modifier = Modifier.size(16.dp))
                    }
                }

                HorizontalDivider(color = VmsColors.SurfaceContainerHigh)

                PassDetailRow("Guest", pass.guestName)
                PassDetailRow("Arrival", pass.arrivalDisplay)
                PassDetailRow("Car plate", pass.carPlate, mono = true)
                PassDetailRow("Unit / House", pass.unit)
                PassDetailRow("Status", pass.status.label)
            }
        }

        Button(
            onClick = { onShareToast("Shared pass ${pass.id} via WhatsApp to ${pass.guestName}") },
            colors = ButtonDefaults.buttonColors(containerColor = VmsColors.Primary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Outlined.Chat, contentDescription = null, tint = VmsColors.TertiaryFixed, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Share via WhatsApp", fontWeight = FontWeight.SemiBold)
        }

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(12.dp),
            shadowElevation = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable { onShareToast("SMS message queued for ${pass.guestName}") }
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Sms, contentDescription = null, tint = VmsColors.Secondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share via SMS / Message", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }

        // Privacy Guard Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(12.dp))
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Outlined.LockClock, contentDescription = null, tint = VmsColors.Secondary)
            Column {
                Text("AUTOMATED PRIVACY GUARD", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "Works once. Guest name and vehicle plate are automatically purged from estate records 24–48 hours after visit completion.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VmsColors.OnSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onCreateAnother) {
                Icon(Icons.Outlined.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Create Another Pass", fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = onViewActivePasses) {
                Text("View Active Passes", color = VmsColors.Secondary)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = VmsColors.Secondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun PassDetailRow(label: String, value: String, mono: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = VmsColors.Secondary, fontWeight = FontWeight.Medium)
        Text(
            value,
            fontSize = 14.sp,
            fontWeight = if (mono) FontWeight.Bold else FontWeight.SemiBold,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.SansSerif
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PreviewCreatePassScreen() {
    ExecutiveVmsTheme {
        CreatePassScreen(
            uiState = VmsUiState(),
            onCreatePass = { _, _, _, _, _, _, _ -> }
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PreviewPassCreatedScreen() {
    ExecutiveVmsTheme {
        PassCreatedScreen(
            pass = VmsUiState().activePass,
            onShareToast = {},
            onCreateAnother = {},
            onViewActivePasses = {}
        )
    }
}
