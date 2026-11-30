package com.executivevms.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.executivevms.app.data.VmsUiState
import com.executivevms.app.model.Estate
import com.executivevms.app.theme.ExecutiveVmsTheme
import com.executivevms.app.theme.VmsColors

@Composable
fun EstatesDirectoryScreen(
    uiState: VmsUiState,
    onSelectEstateAndRequest: (String) -> Unit,
    onVerifyInvitePin: (String) -> Unit,
    onOpenPortalAuth: () -> Unit,
    onOpenGateVerify: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }
    var inviteExpanded by remember { mutableStateOf(false) }
    var inviteCode by remember { mutableStateOf("") }

    val filteredEstates = remember(uiState.estates, searchQuery, selectedCategory) {
        uiState.estates.filter { estate ->
            val matchesSearch = searchQuery.isBlank() ||
                estate.name.contains(searchQuery, ignoreCase = true) ||
                estate.gateInfo.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == "all" || estate.category == selectedCategory
            matchesSearch && matchesCategory
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VmsColors.Surface),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = VmsColors.SurfaceContainer,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NearMe,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = VmsColors.Primary
                            )
                            Text(
                                text = "Location: North District",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VmsColors.OnSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        color = VmsColors.SurfaceContainerHigh,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "Gateways Active",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VmsColors.Secondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Welcome to Executive VMS",
                    style = MaterialTheme.typography.headlineLarge,
                    color = VmsColors.OnSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select your destination estate to request a visitor pass, or access authorized staff & resident portals.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VmsColors.OnSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search estate, complex or gate...", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Cancel, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = VmsColors.Primary.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
                val categories = listOf(
                    "all" to "All Estates (${uiState.estates.size})",
                    "residential" to "Residential",
                    "corporate" to "Corporate & Mixed",
                    "luxury" to "Private Villas"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { (key, label) ->
                        val active = selectedCategory == key
                        Surface(
                            color = if (active) VmsColors.Primary else VmsColors.SurfaceContainer,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.clickable { selectedCategory = key }
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else VmsColors.OnSurfaceVariant,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VmsColors.SurfaceContainer)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "SELECT DESTINATION PROPERTY",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VmsColors.OnSurfaceVariant
                )
                Text(
                    text = "Live Clearance",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VmsColors.OnSurfaceVariant
                )
            }
        }

        items(filteredEstates, key = { it.id }) { estate ->
            EstateDirectoryCard(
                estate = estate,
                onRequestPass = { onSelectEstateAndRequest(estate.id) }
            )
        }

        // Invitation Code Accordion
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(6.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { inviteExpanded = !inviteExpanded },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(VmsColors.SurfaceContainer, RoundedCornerShape(4.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ConfirmationNumber,
                                    contentDescription = null,
                                    tint = VmsColors.Primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text("Have an invitation code?", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "Direct pass check-in with a 6-digit PIN",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VmsColors.OnSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = if (inviteExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = "Toggle"
                        )
                    }

                    AnimatedVisibility(visible = inviteExpanded) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            HorizontalDivider(color = VmsColors.SurfaceContainer)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                "ENTER 6-DIGIT GUEST TOKEN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VmsColors.OnSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = inviteCode,
                                    onValueChange = { if (it.length <= 6) inviteCode = it.filter(Char::isDigit) },
                                    placeholder = { Text("482913", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                                    singleLine = true,
                                    textStyle = LocalTextStyle.current.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        letterSpacing = 4.sp
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { onVerifyInvitePin(inviteCode) },
                                    shape = RoundedCornerShape(4.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = VmsColors.Primary),
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Text("Verify Code")
                                }
                            }
                        }
                    }
                }
            }
        }

        // VMS Clearance Protocol Cards
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(6.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "VMS CLEARANCE PROTOCOL",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VmsColors.OnSurfaceVariant
                        )
                        Text(
                            "Visual Guides",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VmsColors.Secondary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProtocolGuideTile(
                            title = "1. Self-Service",
                            subtitle = "Submit photo & ID",
                            footer = "Visitor Request",
                            imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAyMoRFLVDVaW6OEU3X3G4its5KSSjsbLq4VYEGQQVUeafXvDJ8cwvAajwDyPIX2YWyIi7973R_nc-pAGYOh34eeqe60BmgdpwSpSwShnPGTldJYeO8hN5lNK2r5CYVZmVfjM08-mETTf0J3sd2_qoxKdgD4DGARgXZ64EQ_A1EPNNAq00r2OgI1ZjZF54DWqqidmxL78soY8HijW5PqVXPOTvMpVjUC_tzhyxRTzF_R_Ds7Q1yD1Im4HMkKVZtFMB-dGE",
                            onClick = { onSelectEstateAndRequest(uiState.selectedEstateId) },
                            modifier = Modifier.weight(1f)
                        )
                        ProtocolGuideTile(
                            title = "2. Gate Clearance",
                            subtitle = "Guard barcode scan",
                            footer = "Guard Verification",
                            imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAfCJYkdx1AC3vsIPj-VMHy-uFCYedAmtcQKQX766bzaRMhBnhu_AJbHCSbqaOALrZhYMUb7ubFYfbs_tlvG3DUwiJyzs-FDoW-Xz-TafLnwcqR4wjMrBgjgUDpmgM9qMkfHqQrj71AJHpUpK4aoyCM1PtJlmgTFiSZhIbV9DWhd3gvpmxUZ5I2WGapxAJ3wjpYES8HvqEW9DfQqwjuaL8h9J8vai3Lsw1FHe_YaLWcRCbNi_Mk3DxPJU2dj_-2R505AmQ",
                            onClick = onOpenGateVerify,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Privileged Portals CTA Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VmsColors.Primary),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AdminPanelSettings,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                        Column {
                            Text(
                                "Resident, Security Guard, or Estate Admin?",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Sign in with authorized corporate credentials to manage gate entries, resident approvals, or audit registers.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VmsColors.OutlineVariant
                            )
                        }
                    }

                    Button(
                        onClick = onOpenPortalAuth,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = VmsColors.Primary
                        ),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text("Sign In to Management Portal", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EstateDirectoryCard(
    estate: Estate,
    onRequestPass: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 7.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(VmsColors.SurfaceContainer, RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Domain,
                            contentDescription = null,
                            tint = VmsColors.Primary
                        )
                    }
                    Column {
                        Text(
                            text = estate.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = VmsColors.OnSurface
                        )
                        Text(
                            text = estate.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = VmsColors.OnSurfaceVariant
                        )
                    }
                }
                Surface(
                    color = VmsColors.EmeraldBadgeBg,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "Open for visitors",
                        color = VmsColors.EmeraldBadgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(4.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MeetingRoom,
                        contentDescription = null,
                        tint = VmsColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = estate.gateInfo,
                        style = MaterialTheme.typography.bodySmall,
                        color = VmsColors.OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = estate.waitMetric,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VmsColors.Secondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(VmsColors.SurfaceContainerHighest),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(estate.badges.first, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = (-6).dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(VmsColors.SecondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(estate.badges.second, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = VmsColors.Secondary)
                    }
                    Text(
                        text = estate.featureLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = VmsColors.OnSurfaceVariant
                    )
                }

                Button(
                    onClick = onRequestPass,
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VmsColors.Primary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("Request Pass", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ProtocolGuideTile(
    title: String,
    subtitle: String,
    footer: String,
    imageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(VmsColors.SurfaceContainer)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.8f)
                .background(VmsColors.PrimaryContainer)
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(VmsColors.Primary.copy(alpha = 0.8f))
                    .padding(8.dp)
            ) {
                Column {
                    Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, color = VmsColors.OutlineVariant, fontSize = 11.sp)
                }
            }

        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(VmsColors.SurfaceContainerLow)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(footer, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.OnSurface)
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PreviewEstatesDirectoryScreen() {
    ExecutiveVmsTheme {
        EstatesDirectoryScreen(
            uiState = VmsUiState(),
            onSelectEstateAndRequest = {},
            onVerifyInvitePin = {},
            onOpenPortalAuth = {},
            onOpenGateVerify = {}
        )
    }
}
