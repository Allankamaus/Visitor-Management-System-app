package com.executive.vms.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.executive.vms.model.PendingFilter
import com.executive.vms.model.VisitorPassRequest
import com.executive.vms.theme.*
import com.executive.vms.ui.components.*

@Composable
fun PendingScreen(
    onNavItemClicked: (NavItem) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(PendingFilter.ALL_PENDING) }
    var selectedNavItem by remember { mutableStateOf(NavItem.PENDING) }

    val sampleRequest = remember {
        VisitorPassRequest(
            requestNumber = "#VR-84029",
            status = com.executive.vms.model.RequestStatus.AWAITING_REVIEW,
            submittedAgo = "Submitted 12m ago",
            isVipGuest = true,
            visitorName = "Elizabeth Victoria",
            visitorRole = "Lead Solutions Architect",
            visitorEmail = "elizabeth@zylker.com",
            visitorPhone = "+1 (313) 267-3279",
            purpose = "To Meet (Product Design Review)",
            visitDateTime = "17-Jan-2026 14:00:00",
            hostEmpId = "Emp #172",
            hostName = "Jack Ronald",
            hostEmail = "jack172@zylker.com",
            hostPhone = "+1 (313) 395-5786",
            hostDepartment = "App Deck • Wing 4B",
            hostJobTitle = "Principal Engineer",
            hostWorkLocation = "Warren City HQ",
            hostAddress = "4294, State Street,\nDetroit, Michigan, 48204,\nUnited States"
        )
    }

    val pendingNavItems = listOf(NavItem.VISITORS, NavItem.REQUEST_PASS, NavItem.PENDING, NavItem.ADMIN)

    Scaffold(
        topBar = {
            PendingTopHeader()
        },
        bottomBar = {
            BottomNavBar(
                selectedItem = selectedNavItem,
                onItemSelected = {
                    selectedNavItem = it
                    onNavItemClicked(it)
                },
                items = pendingNavItems
            )
        },
        containerColor = SurfaceBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                QueueStatusBanner(awaitingActionCount = 4)
            }

            item {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search visitor, host, department..."
                )
            }

            item {
                PendingFilterTabs(
                    selectedFilter = selectedFilter,
                    onFilterSelected = { selectedFilter = it }
                )
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                // Request Header Row: #VR-84029 • Awaiting Review | Submitted 12m ago
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = sampleRequest.requestNumber,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(LocationChipBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(StatusTextBlue)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = sampleRequest.status.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LocationChipText
                                )
                            }
                        }
                    }

                    Text(
                        text = sampleRequest.submittedAgo,
                        fontSize = 12.sp,
                        color = SecondaryText
                    )
                }
            }

            // VISITOR DETAILS SECTION
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Section Header Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFEBF3FE))
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "VISITOR DETAILS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusTextBlue,
                                letterSpacing = 0.5.sp
                            )
                            if (sampleRequest.isVipGuest) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = StatusTextBlue,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "VIP Guest",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusTextBlue
                                    )
                                }
                            }
                        }

                        // Detail Rows
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            // Name
                            DetailRow(label = "Name") {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFCBD5E1)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = sampleRequest.visitorName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryText
                                        )
                                        Text(
                                            text = sampleRequest.visitorRole,
                                            fontSize = 12.sp,
                                            color = SecondaryText
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = ChipUnselectedBg, modifier = Modifier.padding(vertical = 10.dp))

                            // Email
                            DetailRow(label = "Email") {
                                Text(
                                    text = sampleRequest.visitorEmail,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                            }
                            HorizontalDivider(color = ChipUnselectedBg, modifier = Modifier.padding(vertical = 10.dp))

                            // Mobile
                            DetailRow(label = "Mobile") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = sampleRequest.visitorPhone,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryText
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = "Call",
                                        tint = SecondaryText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = ChipUnselectedBg, modifier = Modifier.padding(vertical = 10.dp))

                            // Purpose
                            DetailRow(label = "Purpose") {
                                Text(
                                    text = sampleRequest.purpose,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                            }
                            HorizontalDivider(color = ChipUnselectedBg, modifier = Modifier.padding(vertical = 10.dp))

                            // Date & Time
                            DetailRow(label = "Date and time of visit") {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        tint = SecondaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = sampleRequest.visitDateTime,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryText
                                    )
                                }
                            }
                            HorizontalDivider(color = ChipUnselectedBg, modifier = Modifier.padding(vertical = 10.dp))

                            // Signature
                            DetailRow(label = "Signature") {
                                SignatureBox()
                            }
                        }
                    }
                }
            }

            // HOST OVERVIEW SECTION
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Section Header Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFEBF3FE))
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "HOST OVERVIEW",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusTextBlue,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = sampleRequest.hostEmpId,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusTextBlue
                            )
                        }

                        // Host Detail Rows
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            // Name
                            DetailRow(label = "Name") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = sampleRequest.hostName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryText
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy",
                                        tint = SecondaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = ChipUnselectedBg, modifier = Modifier.padding(vertical = 10.dp))

                            // Email
                            DetailRow(label = "Email") {
                                Text(
                                    text = sampleRequest.hostEmail,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                            }
                            HorizontalDivider(color = ChipUnselectedBg, modifier = Modifier.padding(vertical = 10.dp))

                            // Mobile
                            DetailRow(label = "Mobile") {
                                Text(
                                    text = sampleRequest.hostPhone,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                            }
                            HorizontalDivider(color = ChipUnselectedBg, modifier = Modifier.padding(vertical = 10.dp))

                            // Department
                            DetailRow(label = "Department") {
                                Text(
                                    text = sampleRequest.hostDepartment,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                            }
                            HorizontalDivider(color = ChipUnselectedBg, modifier = Modifier.padding(vertical = 10.dp))

                            // Job Title
                            DetailRow(label = "Job Title") {
                                Text(
                                    text = sampleRequest.hostJobTitle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                            }
                            HorizontalDivider(color = ChipUnselectedBg, modifier = Modifier.padding(vertical = 10.dp))

                            // Work Location
                            DetailRow(label = "Work Location") {
                                Text(
                                    text = sampleRequest.hostWorkLocation,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                            }
                            HorizontalDivider(color = ChipUnselectedBg, modifier = Modifier.padding(vertical = 10.dp))

                            // Address
                            DetailRow(label = "Address") {
                                Text(
                                    text = sampleRequest.hostAddress,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = PrimaryText,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = SecondaryText,
            modifier = Modifier.weight(0.35f)
        )
        Box(modifier = Modifier.weight(0.65f)) {
            content()
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 920)
@Composable
fun PendingScreenPreview() {
    ExecutiveVmsTheme {
        PendingScreen()
    }
}
