package com.executivevms.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.executivevms.app.data.VmsUiState
import com.executivevms.app.model.UserRole
import com.executivevms.app.theme.ExecutiveVmsTheme
import com.executivevms.app.theme.VmsColors

@Composable
fun PortalAuthScreen(
    uiState: VmsUiState,
    onBackToEstates: () -> Unit,
    onSignInRole: (UserRole) -> Unit,
    onGuestRequestPass: () -> Unit
) {
    var selectedRole by remember { mutableStateOf(uiState.currentRole) }
    var residentContact by remember { mutableStateOf("+1 (555) 432-8891") }
    var residentUnit by remember { mutableStateOf("Building 3, Unit 4B") }
    var residentOtp by remember { mutableStateOf("789210") }
    var guardBadgeId by remember { mutableStateOf("GRD-2024-81") }
    var guardPin by remember { mutableStateOf("8472") }
    var adminEmail by remember { mutableStateOf("ops.director@greenfield.io") }
    var adminPassword by remember { mutableStateOf("SuperSec#2024!") }
    var adminMfa by remember { mutableStateOf("619 304") }
    var rememberDevice by remember { mutableStateOf(true) }

    val previewUrl = when (selectedRole) {
        UserRole.Resident -> "https://lh3.googleusercontent.com/aida-public/AB6AXuAyMoRFLVDVaW6OEU3X3G4its5KSSjsbLq4VYEGQQVUeafXvDJ8cwvAajwDyPIX2YWyIi7973R_nc-pAGYOh34eeqe60BmgdpwSpSwShnPGTldJYeO8hN5lNK2r5CYVZmVfjM08-mETTf0J3sd2_qoxKdgD4DGARgXZ64EQ_A1EPNNAq00r2OgI1ZjZF54DWqqidmxL78soY8HijW5PqVXPOTvMpVjUC_tzhyxRTzF_R_Ds7Q1yD1Im4HMkKVZtFMB-dGE"
        UserRole.Guard -> "https://lh3.googleusercontent.com/aida-public/AB6AXuAlZqfCAymTeBViRisUKQNDkrjkAKCXXJ6Q_lfIkoWg4kLIcktjCk_4gCYg-A3uu0pUAydHuxsSzrWA5rzIJ24cfkU21X25dVVFJhd1EmTUQqePoiz9a_rrYNlEHJRNApL_2fTsV6tQz7PQnTdJfNkeW1HZyAPNvjCBJn6CohrFEw95Gdeax2LJPIgr236DATnZPS7rje_SDC03iJpfFBSYALUbhE97I7XW2mlksl-exr7bm2HFb80dtKI-LEtuxho4Gd8"
        UserRole.Admin -> "https://lh3.googleusercontent.com/aida-public/AB6AXuCfZ9eb27HBo2wFPKxloq0iVR9ooMwVg7qfgT81lDX1Q-2d4zoE-CHsafDn-XZTaEEZ50QgQqeSndRH0tKsy9hsyJ7J2_nC-x0p4kG0qEr_VedqUQwfVFHgs6ffzO_sPZiaET5t_Oz-zNQV0OAb7I8Hd_TJZeqz-QVj15AzrAXLs3gv5m9V8wIEiI_Zm4T2GJTTMpuDeTlYc2n9Dxx-EGXvVgaCyfV8CvcRVN8FfAMulCfosYlweq-Mk6y0f08epLHJx38"
    }

    val bannerCopy = when (selectedRole) {
        UserRole.Resident -> "Manage guest invitations, view visitor requests & approve gate arrivals for your unit."
        UserRole.Guard -> "Fast barcode & QR verification, plate scanner, and guest check-in terminal."
        UserRole.Admin -> "Estate-wide visitor logs, privacy settings, audit trails & security config."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VmsColors.Surface)
            .verticalScroll(rememberScrollState())
    ) {
        // Wireframe Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VmsColors.Primary)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onBackToEstates() }
            ) {
                Icon(Icons.Outlined.ArrowBackIosNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Back to Estates", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Outlined.HelpOutline, contentDescription = "Help", tint = VmsColors.SurfaceContainerHigh)
                Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = VmsColors.SurfaceContainerHigh)
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            Text("Portal Authentication", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Choose your role to access clearance, resident passes, or guard controls.",
                style = MaterialTheme.typography.bodySmall,
                color = VmsColors.OnSurfaceVariant
            )
        }

        // Estate Context Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VmsColors.SurfaceContainerLow)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Apartment, contentDescription = null, tint = VmsColors.Secondary, modifier = Modifier.size(18.dp))
                Text(
                    "Estate: ${uiState.selectedEstate.name}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VmsColors.OnSurface
                )
            }
            Text(
                "Change",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = VmsColors.Secondary,
                modifier = Modifier.clickable { onBackToEstates() }
            )
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Segmented Role Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VmsColors.SurfaceContainerHighest, RoundedCornerShape(10.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                UserRole.entries.forEach { role ->
                    val active = selectedRole == role
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) VmsColors.Primary else Color.Transparent)
                            .clickable { selectedRole = role }
                            .padding(vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = when (role) {
                                UserRole.Resident -> Icons.Outlined.Home
                                UserRole.Guard -> Icons.Outlined.LocalPolice
                                UserRole.Admin -> Icons.Outlined.AdminPanelSettings
                            },
                            contentDescription = null,
                            tint = if (active) Color.White else VmsColors.Secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = role.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) Color.White else VmsColors.Secondary
                        )
                        Text(
                            text = role.subtitle,
                            fontSize = 10.sp,
                            color = if (active) Color.White.copy(alpha = 0.8f) else VmsColors.Secondary.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Role Summary Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = VmsColors.Secondary)
                Text(bannerCopy, style = MaterialTheme.typography.bodySmall, color = VmsColors.OnSurfaceVariant)
            }

            // Module Preview Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "MODULE PREVIEW · ${selectedRole.title.uppercase()} PORTAL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VmsColors.Secondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AsyncImage(
                        model = previewUrl,
                        contentDescription = "Module Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(124.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(VmsColors.SurfaceContainer)
                    )
                }
            }

            // Role-Specific Form Fields
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedRole) {
                        UserRole.Resident -> {
                            OutlinedTextField(
                                value = residentContact,
                                onValueChange = { residentContact = it },
                                label = { Text("Mobile Number or Email *") },
                                leadingIcon = { Icon(Icons.Outlined.PhoneIphone, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = residentUnit,
                                onValueChange = { residentUnit = it },
                                label = { Text("House / Unit Number *") },
                                leadingIcon = { Icon(Icons.Outlined.Domain, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = residentOtp,
                                onValueChange = { residentOtp = it },
                                label = { Text("One-Time Password (OTP) / PIN *") },
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        UserRole.Guard -> {
                            OutlinedTextField(
                                value = guardBadgeId,
                                onValueChange = { guardBadgeId = it },
                                label = { Text("Guard Badge ID *") },
                                leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = guardPin,
                                onValueChange = { guardPin = it },
                                label = { Text("Gate PIN & Terminal Key *") },
                                leadingIcon = { Icon(Icons.Outlined.VpnKey, contentDescription = null) },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        UserRole.Admin -> {
                            OutlinedTextField(
                                value = adminEmail,
                                onValueChange = { adminEmail = it },
                                label = { Text("Work Email *") },
                                leadingIcon = { Icon(Icons.Outlined.MarkEmailRead, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = adminPassword,
                                onValueChange = { adminPassword = it },
                                label = { Text("Master Security Password *") },
                                leadingIcon = { Icon(Icons.Outlined.Security, contentDescription = null) },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = adminMfa,
                                onValueChange = { adminMfa = it },
                                label = { Text("Hardware / App MFA Token (TOTP) *") },
                                leadingIcon = { Icon(Icons.Outlined.Password, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = rememberDevice, onCheckedChange = { rememberDevice = it })
                        Text(
                            "Remember this terminal / personal device for 30 days",
                            style = MaterialTheme.typography.bodySmall,
                            color = VmsColors.OnSurfaceVariant
                        )
                    }

                    Button(
                        onClick = { onSignInRole(selectedRole) },
                        colors = ButtonDefaults.buttonColors(containerColor = VmsColors.Primary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (selectedRole) {
                                UserRole.Resident -> "Sign In to Resident Portal"
                                UserRole.Guard -> "Open Guard Verification Desk"
                                UserRole.Admin -> "Sign In to Ops Management"
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Secondary Guest Flow Entry
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(10.dp))
                    .clickable { onGuestRequestPass() }
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Visiting ${uiState.selectedEstate.name}?", style = MaterialTheme.typography.headlineSmall)
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = VmsColors.Secondary)
                }
                Text(
                    "No login required. Submit pre-arrival clearance or show a visitor invitation barcode directly at the boom gate.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VmsColors.OnSurfaceVariant
                )
                Text(
                    "Request a visitor pass without logging in ->",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VmsColors.Primary
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PreviewPortalAuthScreen() {
    ExecutiveVmsTheme {
        PortalAuthScreen(
            uiState = VmsUiState(),
            onBackToEstates = {},
            onSignInRole = {},
            onGuestRequestPass = {}
        )
    }
}
