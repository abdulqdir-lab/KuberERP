package com.kubererp.app.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kubererp.app.data.model.*
import com.kubererp.app.ui.components.JamaPaymentDialog
import com.kubererp.app.ui.theme.*
import com.kubererp.app.util.Formatters

private data class LedgerRow(
    val voucher: Voucher,
    val debit: Double,
    val credit: Double,
    val runningBal: Double
)

@Composable
fun PartyLedgerScreen(
    party: Party?,
    vouchers: List<Voucher>,
    allParties: List<Party>,
    firmSettings: FirmSettings,
    onSaveVoucher: (Voucher) -> Unit,
    onVoucherClick: (Voucher) -> Unit,
    onBack: () -> Unit
) {
    if (party == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Party not found")
        }
        return
    }

    var showJamaDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val partyVouchers = remember(party.id, vouchers) {
        vouchers.filter { it.partyId == party.id }.sortedWith(compareBy({ it.date }, { it.vchNo }))
    }

    val ledgerRows = remember(party.openingBal, partyVouchers) {
        var bal = party.openingBal
        partyVouchers.map { v ->
            val debit: Double
            val credit: Double
            when (v.type) {
                VoucherType.SALE_CREDIT -> {
                    debit = v.grandTotal; credit = 0.0; bal += v.grandTotal
                }
                VoucherType.PURCHASE -> {
                    debit = 0.0; credit = v.grandTotal; bal -= v.grandTotal
                }
                VoucherType.RECEIPT -> {
                    debit = 0.0; credit = v.grandTotal; bal -= v.grandTotal
                }
                VoucherType.PAYMENT -> {
                    debit = v.grandTotal; credit = 0.0; bal += v.grandTotal
                }
                VoucherType.SALE_CASH -> {
                    debit = 0.0; credit = 0.0
                }
            }
            LedgerRow(v, debit, credit, bal)
        }
    }

    val closingBal = ledgerRows.lastOrNull()?.runningBal ?: party.openingBal
    val (closingText, closingIsDr) = Formatters.formatBalance(closingBal)

    if (showJamaDialog) {
        JamaPaymentDialog(
            parties = allParties,
            isReceipt = true,
            onDismiss = { showJamaDialog = false },
            onSave = onSaveVoucher
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        // Party Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Navy)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(party.name, color = White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    "${party.type} | ${party.city} | ${party.phone}",
                    color = White.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
                if (party.gstin != "URP") {
                    Text("GSTIN: ${party.gstin}", color = White.copy(alpha = 0.7f), fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Closing Balance: $closingText",
                    color = if (closingIsDr) Rose else Emerald,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { showJamaDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                modifier = Modifier.weight(1f)
            ) {
                Text("Record Jama / Payment", fontSize = 12.sp)
            }
            Button(
                onClick = { sendWhatsAppReminder(context, party, closingText, firmSettings) },
                colors = ButtonDefaults.buttonColors(containerColor = Teal),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Send, "Send", modifier = Modifier.size(16.dp))
                Text(" Send Reminder", fontSize = 12.sp)
            }
        }

        // Table Header
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            colors = CardDefaults.cardColors(containerColor = NavyLight)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Date / Vch", color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Debit (Udhaar)", color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Credit (Jama)", color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Balance", color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
        }

        // Ledger Statement
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LightGray)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Opening Balance b/f", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        val (obText, obIsDr) = Formatters.formatBalance(party.openingBal)
                        Text(
                            obText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (obIsDr) Rose else Emerald,
                            style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }

            items(ledgerRows, key = { it.voucher.id }) { row ->
                val v = row.voucher
                val (runText, runIsDr) = Formatters.formatBalance(row.runningBal)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onVoucherClick(v) },
                    colors = CardDefaults.cardColors(containerColor = White)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(v.vchNo, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(v.date, fontSize = 10.sp, color = SlateGray)
                            Text(v.type.name.replace("_", " "), fontSize = 10.sp, color = SlateGray)
                        }
                        if (row.debit > 0) {
                            Text(
                                "₹${Formatters.formatAmount(row.debit)}",
                                fontSize = 12.sp,
                                color = Rose,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.Bold,
                                style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                            )
                        } else {
                            Text("-", modifier = Modifier.weight(1f), fontSize = 12.sp, color = SlateGray)
                        }
                        if (row.credit > 0) {
                            Text(
                                "₹${Formatters.formatAmount(row.credit)}",
                                fontSize = 12.sp,
                                color = Emerald,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.Bold,
                                style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                            )
                        } else {
                            Text("-", modifier = Modifier.weight(1f), fontSize = 12.sp, color = SlateGray)
                        }
                        Text(
                            runText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (runIsDr) Rose else Emerald,
                            modifier = Modifier.weight(1f),
                            style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }
        }
    }
}

private fun sendWhatsAppReminder(context: Context, party: Party, balanceText: String, firm: FirmSettings) {
    val message = buildString {
        append("*${firm.name}*\n")
        append("Balance Reminder\n\n")
        append("Dear ${party.name},\n")
        append("Your outstanding balance is: *$balanceText*\n\n")
        append("Kindly clear the dues at your earliest convenience.\n")
        append("Thank you for your business!\n\n")
        append("- ${firm.name}\n${firm.address}")
    }
    val phone = party.phone.replace("+", "").replace(" ", "")
    val url = if (phone.isNotBlank()) {
        "https://wa.me/$phone?text=${Uri.encode(message)}"
    } else {
        "https://wa.me/?text=${Uri.encode(message)}"
    }
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: Exception) { }
}
