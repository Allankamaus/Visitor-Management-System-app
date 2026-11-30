package com.executive.vms.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.executive.vms.model.Estate
import com.executive.vms.model.EstateCategory
import com.executive.vms.model.IconType
import com.executive.vms.theme.ExecutiveVmsTheme
import com.executive.vms.theme.SecondaryText
import com.executive.vms.theme.SurfaceBackground
import com.executive.vms.ui.components.*

@Composable
fun EstateDirectoryScreen(
    onRequestPass: (Estate) -> Unit = {},
    onInvitationCodeClick: () -> Unit = {},
    onNavItemClicked: (NavItem) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(EstateCategory.ALL) }
    var selectedNavItem by remember { mutableStateOf(NavItem.ESTATES) }

    val sampleEstates = remember {
        listOf(
            Estate(
                id = "1",
                title = "Greenfield Park Estate",
                subtitle = "Residential & Villas • 140 Units",
                category = EstateCategory.RESIDENTIAL,
                isOpenForVisitors = true,
                gateInfo = "Main Gate A (Fast Pass Enabled)",
                gateStatus = "Avg: < 2 min",
                tag1 = "GP A1",
                tag2 = "Kiosk ready",
                iconType = IconType.HOUSE
            ),
            Estate(
                id = "2",
                title = "Silverline Executive Towers",
                subtitle = "Mixed Corporate & Penthouse • 32 Floors",
                category = EstateCategory.CORPORATE_MIXED,
                isOpenForVisitors = true,
                gateInfo = "Gates 1 & 2 • Guard Verification Active",
                gateStatus = "ID Required",
                tag1 = "ST T2",
                tag2 = "Badge printing",
                iconType = IconType.BUILDING
            ),
            Estate(
                id = "3",
                title = "Highland Residences & CC",
                subtitle = "Gated Luxury Community & Club",
                category = EstateCategory.PRIVATE_VILLAS,
                isOpenForVisitors = true,
                gateInfo = "North & South Entry Gates",
                gateStatus = "Pre-clearance",
                tag1 = "HR CC",
                tag2 = "LPR Enabled",
                iconType = IconType.TREE_COMMUNITY
            )
        )
    }

    val filteredEstates = sampleEstates.filter { estate ->
        val matchesCategory = when (selectedCategory) {
            EstateCategory.ALL -> true
            EstateCategory.RESIDENTIAL -> estate.category == EstateCategory.RESIDENTIAL
            EstateCategory.CORPORATE_MIXED -> estate.category == EstateCategory.CORPORATE_MIXED
            EstateCategory.PRIVATE_VILLAS -> estate.category == EstateCategory.PRIVATE_VILLAS
        }
        val matchesQuery = estate.title.contains(searchQuery, ignoreCase = true) ||
                estate.subtitle.contains(searchQuery, ignoreCase = true) ||
                estate.gateInfo.contains(searchQuery, ignoreCase = true)

        matchesCategory && matchesQuery
    }

    Scaffold(
        topBar = {
            TopHeader()
        },
        bottomBar = {
            BottomNavBar(
                selectedItem = selectedNavItem,
                onItemSelected = {
                    selectedNavItem = it
                    onNavItemClicked(it)
                }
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
                LocationBanner()
            }

            item {
                // Title & Subtitle Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Welcome to Executive VMS",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select your destination estate to request a visitor pass, or access authorized staff & resident portals.",
                        fontSize = 13.sp,
                        color = SecondaryText,
                        lineHeight = 18.sp
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it }
                )
            }

            item {
                FilterTabs(
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it }
                )
            }

            item {
                // Section Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SELECT DESTINATION PROPERTY",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryText,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Live Clearance",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = SecondaryText
                    )
                }
            }

            items(filteredEstates, key = { it.id }) { estate ->
                EstateCard(
                    estate = estate,
                    onRequestPassClick = { onRequestPass(estate) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                InvitationCodeCard(
                    onCardClick = onInvitationCodeClick
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 840)
@Composable
fun EstateDirectoryScreenPreview() {
    ExecutiveVmsTheme {
        EstateDirectoryScreen()
    }
}
