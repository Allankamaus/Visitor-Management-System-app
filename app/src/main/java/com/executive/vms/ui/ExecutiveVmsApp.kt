package com.executive.vms.ui

import androidx.compose.runtime.*
import com.executive.vms.ui.components.NavItem
import com.executive.vms.ui.screens.CreateGuestPassScreen
import com.executive.vms.ui.screens.EstateDirectoryScreen
import com.executive.vms.ui.screens.GateVerifyScreen
import com.executive.vms.ui.screens.PassCreatedScreen
import com.executive.vms.ui.screens.PendingScreen
import com.executive.vms.ui.screens.PortalAuthScreen
import com.executive.vms.ui.screens.PrivacyAutoPurgeScreen
import com.executive.vms.ui.screens.RequestPassScreen

enum class AppScreen {
    ESTATE_DIRECTORY,
    PENDING_APPROVAL,
    REQUEST_PASS,
    PORTAL_AUTH,
    PASS_CREATED,
    PRIVACY_AUTO_PURGE,
    GATE_VERIFY,
    CREATE_GUEST_PASS
}

@Composable
fun ExecutiveVmsApp() {
    var currentScreen by remember { mutableStateOf(AppScreen.ESTATE_DIRECTORY) }

    when (currentScreen) {
        AppScreen.ESTATE_DIRECTORY -> {
            EstateDirectoryScreen(
                onRequestPass = {
                    currentScreen = AppScreen.REQUEST_PASS
                },
                onNavItemClicked = { navItem ->
                    when (navItem) {
                        NavItem.PENDING -> currentScreen = AppScreen.PENDING_APPROVAL
                        NavItem.REQUEST_PASS -> currentScreen = AppScreen.REQUEST_PASS
                        NavItem.CREATE_PASS -> currentScreen = AppScreen.CREATE_GUEST_PASS
                        NavItem.GATE_VERIFY -> currentScreen = AppScreen.GATE_VERIFY
                        NavItem.ADMIN -> currentScreen = AppScreen.PRIVACY_AUTO_PURGE
                        NavItem.VISITORS -> currentScreen = AppScreen.PORTAL_AUTH
                        NavItem.ESTATES -> currentScreen = AppScreen.ESTATE_DIRECTORY
                        else -> {}
                    }
                }
            )
        }
        AppScreen.PENDING_APPROVAL -> {
            PendingScreen(
                onNavItemClicked = { navItem ->
                    when (navItem) {
                        NavItem.ESTATES -> currentScreen = AppScreen.ESTATE_DIRECTORY
                        NavItem.REQUEST_PASS -> currentScreen = AppScreen.REQUEST_PASS
                        NavItem.CREATE_PASS -> currentScreen = AppScreen.CREATE_GUEST_PASS
                        NavItem.GATE_VERIFY -> currentScreen = AppScreen.GATE_VERIFY
                        NavItem.ADMIN -> currentScreen = AppScreen.PRIVACY_AUTO_PURGE
                        NavItem.VISITORS -> currentScreen = AppScreen.PORTAL_AUTH
                        NavItem.PENDING -> currentScreen = AppScreen.PENDING_APPROVAL
                        else -> {}
                    }
                }
            )
        }
        AppScreen.REQUEST_PASS -> {
            RequestPassScreen(
                onNavItemClicked = { navItem ->
                    when (navItem) {
                        NavItem.ESTATES -> currentScreen = AppScreen.ESTATE_DIRECTORY
                        NavItem.PENDING -> currentScreen = AppScreen.PENDING_APPROVAL
                        NavItem.GATE_VERIFY -> currentScreen = AppScreen.GATE_VERIFY
                        NavItem.ADMIN -> currentScreen = AppScreen.PRIVACY_AUTO_PURGE
                        NavItem.VISITORS -> currentScreen = AppScreen.PORTAL_AUTH
                        NavItem.REQUEST_PASS -> currentScreen = AppScreen.REQUEST_PASS
                        NavItem.CREATE_PASS -> currentScreen = AppScreen.CREATE_GUEST_PASS
                        else -> {}
                    }
                }
            )
        }
        AppScreen.PORTAL_AUTH -> {
            PortalAuthScreen(
                onBackToEstates = {
                    currentScreen = AppScreen.ESTATE_DIRECTORY
                }
            )
        }
        AppScreen.CREATE_GUEST_PASS -> {
            CreateGuestPassScreen(
                onCreatePassSuccess = {
                    currentScreen = AppScreen.PASS_CREATED
                },
                onNavItemClicked = { navItem ->
                    when (navItem) {
                        NavItem.ESTATES -> currentScreen = AppScreen.ESTATE_DIRECTORY
                        NavItem.PENDING -> currentScreen = AppScreen.PENDING_APPROVAL
                        NavItem.GATE_VERIFY -> currentScreen = AppScreen.GATE_VERIFY
                        NavItem.ADMIN -> currentScreen = AppScreen.PRIVACY_AUTO_PURGE
                        NavItem.VISITORS -> currentScreen = AppScreen.PORTAL_AUTH
                        NavItem.REQUEST_PASS -> currentScreen = AppScreen.REQUEST_PASS
                        NavItem.CREATE_PASS -> currentScreen = AppScreen.CREATE_GUEST_PASS
                        else -> {}
                    }
                }
            )
        }
        AppScreen.PASS_CREATED -> {
            PassCreatedScreen(
                onNavItemClicked = { navItem ->
                    when (navItem) {
                        NavItem.ESTATES -> currentScreen = AppScreen.ESTATE_DIRECTORY
                        NavItem.PENDING -> currentScreen = AppScreen.PENDING_APPROVAL
                        NavItem.GATE_VERIFY -> currentScreen = AppScreen.GATE_VERIFY
                        NavItem.ADMIN -> currentScreen = AppScreen.PRIVACY_AUTO_PURGE
                        NavItem.VISITORS -> currentScreen = AppScreen.PORTAL_AUTH
                        NavItem.REQUEST_PASS -> currentScreen = AppScreen.REQUEST_PASS
                        NavItem.CREATE_PASS -> currentScreen = AppScreen.CREATE_GUEST_PASS
                        else -> {}
                    }
                }
            )
        }
        AppScreen.PRIVACY_AUTO_PURGE -> {
            PrivacyAutoPurgeScreen(
                onNavItemClicked = { navItem ->
                    when (navItem) {
                        NavItem.ESTATES -> currentScreen = AppScreen.ESTATE_DIRECTORY
                        NavItem.PENDING -> currentScreen = AppScreen.PENDING_APPROVAL
                        NavItem.GATE_VERIFY -> currentScreen = AppScreen.GATE_VERIFY
                        NavItem.ADMIN -> currentScreen = AppScreen.PRIVACY_AUTO_PURGE
                        NavItem.VISITORS -> currentScreen = AppScreen.PORTAL_AUTH
                        NavItem.REQUEST_PASS -> currentScreen = AppScreen.REQUEST_PASS
                        NavItem.CREATE_PASS -> currentScreen = AppScreen.CREATE_GUEST_PASS
                        else -> {}
                    }
                }
            )
        }
        AppScreen.GATE_VERIFY -> {
            GateVerifyScreen(
                onNavItemClicked = { navItem ->
                    when (navItem) {
                        NavItem.ESTATES -> currentScreen = AppScreen.ESTATE_DIRECTORY
                        NavItem.PENDING -> currentScreen = AppScreen.PENDING_APPROVAL
                        NavItem.GATE_VERIFY -> currentScreen = AppScreen.GATE_VERIFY
                        NavItem.ADMIN -> currentScreen = AppScreen.PRIVACY_AUTO_PURGE
                        NavItem.VISITORS -> currentScreen = AppScreen.PORTAL_AUTH
                        NavItem.REQUEST_PASS -> currentScreen = AppScreen.REQUEST_PASS
                        NavItem.CREATE_PASS -> currentScreen = AppScreen.CREATE_GUEST_PASS
                        else -> {}
                    }
                }
            )
        }
    }
}
