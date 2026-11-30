package com.kubererp.app.ui.navigation

sealed class NavRoute(val route: String) {
    data object Home : NavRoute("home")
    data object Billing : NavRoute("billing/{mode}") {
        fun createRoute(mode: String) = "billing/$mode"
    }
    data object Stock : NavRoute("stock")
    data object Reports : NavRoute("reports")
    data object Khata : NavRoute("khata")
    data object PartyLedger : NavRoute("party_ledger/{partyId}") {
        fun createRoute(partyId: String) = "party_ledger/$partyId"
    }
    data object Settings : NavRoute("settings")
    data object InvoicePreview : NavRoute("invoice_preview/{voucherId}") {
        fun createRoute(voucherId: String) = "invoice_preview/$voucherId"
    }
}
