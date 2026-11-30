package com.executivevms.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.executivevms.app.data.VmsViewModel
import com.executivevms.app.model.VmsScreen
import com.executivevms.app.theme.ExecutiveVmsTheme
import com.executivevms.app.theme.VmsColors
import com.executivevms.app.ui.screens.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExecutiveVmsTheme {
                ExecutiveVmsRoot()
            }
        }
    }
}

@Composable
fun ExecutiveVmsRoot(vmsViewModel: VmsViewModel = viewModel()) {
    val uiState by vmsViewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: VmsScreen.Estates.route
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vmsViewModel.clearToast()
        }
    }

    val navigateTo: (VmsScreen) -> Unit = { screen ->
        navController.navigate(screen.route) {
            launchSingleTop = true
        }
    }

    val showBottomBar = currentRoute != VmsScreen.Auth.route

    Scaffold(
        containerColor = VmsColors.Surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (currentRoute != VmsScreen.Auth.route) {
                VmsTopAppBar(
                    estateShortName = uiState.selectedEstate.shortName,
                    pageTitle = VmsScreen.entries.firstOrNull { it.route == currentRoute }?.label ?: "Executive VMS",
                    onNotificationsClick = { navigateTo(VmsScreen.Pending) },
                    onProfileClick = { navigateTo(VmsScreen.Auth) }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                VmsBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = navigateTo
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = VmsScreen.Estates.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(VmsScreen.Estates.route) {
                EstatesDirectoryScreen(
                    uiState = uiState,
                    onSelectEstateAndRequest = { estateId ->
                        vmsViewModel.selectEstate(estateId)
                        navigateTo(VmsScreen.RequestPass)
                    },
                    onVerifyInvitePin = { pin ->
                        val found = vmsViewModel.verifyPin(pin)
                        if (found != null) navigateTo(VmsScreen.GateVerify)
                    },
                    onOpenPortalAuth = { navigateTo(VmsScreen.Auth) },
                    onOpenGateVerify = { navigateTo(VmsScreen.GateVerify) }
                )
            }
            composable(VmsScreen.Auth.route) {
                PortalAuthScreen(
                    uiState = uiState,
                    onBackToEstates = { navigateTo(VmsScreen.Estates) },
                    onSignInRole = { role ->
                        vmsViewModel.switchRole(role)
                        when (role) {
                            com.executivevms.app.model.UserRole.Resident -> navigateTo(VmsScreen.CreatePass)
                            com.executivevms.app.model.UserRole.Guard -> navigateTo(VmsScreen.GateVerify)
                            com.executivevms.app.model.UserRole.Admin -> navigateTo(VmsScreen.Admin)
                        }
                    },
                    onGuestRequestPass = { navigateTo(VmsScreen.RequestPass) }
                )
            }
            composable(VmsScreen.Visitors.route) {
                VisitorsDirectoryScreen(
                    uiState = uiState,
                    onOpenPass = { passId ->
                        vmsViewModel.selectActivePass(passId)
                        navigateTo(VmsScreen.PassCreated)
                    },
                    onOpenRequestPass = { navigateTo(VmsScreen.RequestPass) },
                    onOpenPending = { navigateTo(VmsScreen.Pending) }
                )
            }
            composable(VmsScreen.RequestPass.route) {
                RequestPassScreen(
                    uiState = uiState,
                    onSubmitRequest = { first, last, email, mobile, host, purpose, dt, plate ->
                        vmsViewModel.submitSelfServiceRequest(first, last, email, mobile, host, purpose, dt, plate)
                        navigateTo(VmsScreen.Pending)
                    },
                    onCancel = { navigateTo(VmsScreen.Estates) }
                )
            }
            composable(VmsScreen.CreatePass.route) {
                CreatePassScreen(
                    uiState = uiState,
                    onCreatePass = { guest, type, date, time, plate, wa, sms ->
                        vmsViewModel.createPass(guest, type, date, time, plate, wa, sms)
                        navigateTo(VmsScreen.PassCreated)
                    }
                )
            }
            composable(VmsScreen.PassCreated.route) {
                PassCreatedScreen(
                    pass = uiState.activePass,
                    onShareToast = { vmsViewModel.showToast(it) },
                    onCreateAnother = { navigateTo(VmsScreen.CreatePass) },
                    onViewActivePasses = { navigateTo(VmsScreen.Visitors) }
                )
            }
            composable(VmsScreen.Pending.route) {
                PendingApprovalsScreen(
                    uiState = uiState,
                    onApprove = { reqId -> vmsViewModel.approvePendingRequest(reqId) },
                    onDecline = { reqId -> vmsViewModel.declinePendingRequest(reqId) },
                    onAddNote = { reqId, note -> vmsViewModel.addInternalNote(reqId, note) }
                )
            }
            composable(VmsScreen.GateVerify.route) {
                GateVerifyScreen(
                    uiState = uiState,
                    onVerifyPin = { pin -> vmsViewModel.verifyPin(pin) },
                    onFlagVisitor = { vmsViewModel.flagLastVerified() },
                    onShowToast = { vmsViewModel.showToast(it) }
                )
            }
            composable(VmsScreen.Admin.route) {
                AdminPrivacyScreen(
                    uiState = uiState,
                    onSelectPolicy = { vmsViewModel.setRetentionPolicy(it) },
                    onRunPurge = { vmsViewModel.runImmediatePurge() },
                    onExportAudit = {
                        vmsViewModel.showToast("Compliance audit report (CSV) exported.")
                    }
                )
            }
        }
    }
}

@Composable
fun VmsTopAppBar(
    estateShortName: String,
    pageTitle: String,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        color = VmsColors.Primary,
        contentColor = VmsColors.OnPrimary,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .background(VmsColors.PrimaryContainer, RoundedCornerShape(4.dp))
                        .border(1.dp, VmsColors.OutlineVariant.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Domain,
                        contentDescription = null,
                        tint = VmsColors.TertiaryFixed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = estateShortName,
                        color = VmsColors.TertiaryFixed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
                Text(
                    text = pageTitle,
                    color = VmsColors.OnPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNotificationsClick) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = VmsColors.OnPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(VmsColors.PrimaryContainer)
                        .border(1.dp, VmsColors.OutlineVariant.copy(alpha = 0.4f), CircleShape)
                        .clickable { onProfileClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Profile & Role Switcher",
                        tint = VmsColors.OnPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun VmsBottomBar(
    currentRoute: String,
    onNavigate: (VmsScreen) -> Unit
) {
    val tabs = listOf(
        Triple(VmsScreen.Estates, Icons.Outlined.LocationCity, "Estates"),
        Triple(VmsScreen.Visitors, Icons.Outlined.Group, "Visitors"),
        Triple(VmsScreen.CreatePass, Icons.Outlined.AddBox, "Create Pass"),
        Triple(VmsScreen.GateVerify, Icons.Outlined.QrCodeScanner, "Gate Verify"),
        Triple(VmsScreen.Admin, Icons.Outlined.AdminPanelSettings, "Admin")
    )

    NavigationBar(
        containerColor = VmsColors.Surface.copy(alpha = 0.96f),
        tonalElevation = 4.dp
    ) {
        tabs.forEach { (screen, icon, label) ->
            val selected = currentRoute == screen.route ||
                (screen == VmsScreen.CreatePass && currentRoute == VmsScreen.PassCreated.route) ||
                (screen == VmsScreen.Visitors && (currentRoute == VmsScreen.RequestPass.route || currentRoute == VmsScreen.Pending.route))
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(screen) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VmsColors.Primary,
                    selectedTextColor = VmsColors.Primary,
                    unselectedIconColor = VmsColors.OnSurfaceVariant,
                    unselectedTextColor = VmsColors.OnSurfaceVariant,
                    indicatorColor = VmsColors.SecondaryContainer.copy(alpha = 0.55f)
                )
            )
        }
    }
}
