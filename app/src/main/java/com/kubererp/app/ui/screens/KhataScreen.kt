package com.kubererp.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kubererp.app.data.model.*
import com.kubererp.app.ui.components.JamaPaymentDialog
import com.kubererp.app.ui.components.PartyDialog
import com.kubererp.app.ui.theme.*
import com.kubererp.app.util.Formatters

@Composable
fun KhataScreen(
    parties: List<Party>,
    vouchers: List<Voucher>,
    onSaveParty: (Party) -> Unit,
    onSaveVoucher: (Voucher) -> Unit,
    onPartyClick: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddParty by remember { mutableStateOf(false) }
    var showJamaDialog by remember { mutableStateOf(false) }

    val filtered = parties.filter { party ->
        searchQuery.isBlank() ||
            party.name.contains(searchQuery, ignoreCase = true) ||
            party.city.contains(searchQuery, ignoreCase = true) ||
            party.phone.contains(searchQuery, ignoreCase = true) ||
            party.gstin.contains(searchQuery, ignoreCase = true)
    }

    if (showAddParty) {
        PartyDialog(onDismiss = { showAddParty = false }, onSave = onSaveParty)
    }
    if (showJamaDialog) {
        JamaPaymentDialog(
            parties = parties,
            isReceipt = true,
            onDismiss = { showJamaDialog = false },
            onSave = onSaveVoucher
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text(
            "Party Khata",
            style = MaterialTheme.typography.headlineMedium,
            color = Navy,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search party by name, city, phone, GSTIN") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, "Search") }
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { showJamaDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.AccountBalanceWallet, "Jama", modifier = Modifier.size(16.dp))
                Text(" + Jama / Receipt", fontSize = 12.sp)
            }
            Button(
                onClick = { showAddParty = true },
                colors = ButtonDefaults.buttonColors(containerColor = Teal),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.PersonAdd, "Add", modifier = Modifier.size(16.dp))
                Text(" + Add Party", fontSize = 12.sp)
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(filtered, key = { it.id }) { party ->
                val partyVouchers = vouchers.filter { it.partyId == party.id }
                var balance = party.openingBal
                for (v in partyVouchers) {
                    when (v.type) {
                        VoucherType.SALE_CREDIT -> balance += v.grandTotal
                        VoucherType.PURCHASE -> balance -= v.grandTotal
                        VoucherType.RECEIPT -> balance -= v.grandTotal
                        VoucherType.PAYMENT -> balance += v.grandTotal
                        VoucherType.SALE_CASH -> { }
                    }
                }
                val (balText, isDr) = Formatters.formatBalance(balance)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onPartyClick(party.id) },
                    colors = CardDefaults.cardColors(containerColor = White)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(party.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "${party.type} | ${party.city} | ${party.phone}",
                                fontSize = 11.sp,
                                color = SlateGray
                            )
                            if (party.gstin != "URP") {
                                Text("GSTIN: ${party.gstin}", fontSize = 10.sp, color = SlateGray)
                            }
                        }
                        Text(
                            balText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (isDr) Rose else Emerald,
                            style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }
        }
    }
}
