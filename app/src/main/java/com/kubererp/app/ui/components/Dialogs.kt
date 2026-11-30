package com.kubererp.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kubererp.app.data.model.*
import com.kubererp.app.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDialog(
    item: StockItem? = null,
    onDismiss: () -> Unit,
    onSave: (StockItem) -> Unit
) {
    var name by remember { mutableStateOf(item?.name ?: "") }
    var category by remember { mutableStateOf(item?.category ?: "General") }
    var unit by remember { mutableStateOf(item?.unit ?: "Pcs") }
    var purRate by remember { mutableStateOf(item?.purRate?.toString() ?: "") }
    var saleRate by remember { mutableStateOf(item?.saleRate?.toString() ?: "") }
    var gst by remember { mutableStateOf(item?.gst?.toString() ?: "18") }
    var hsn by remember { mutableStateOf(item?.hsn ?: "3209") }
    var openingStock by remember { mutableStateOf(item?.openingStock?.toString() ?: "0") }
    var minStock by remember { mutableStateOf(item?.minStock?.toString() ?: "5") }

    val categories = listOf("Emulsion Paint", "Primer & Putty", "Enamel & Wood", "Hardware & Tools", "General")
    val units = listOf("20L Bucket", "10L Bucket", "4L Tin", "1L Tin", "40Kg Bag", "20Kg Bag", "Pcs", "Box")
    val gstRates = listOf("0", "5", "12", "18", "28")

    var categoryExpanded by remember { mutableStateOf(false) }
    var unitExpanded by remember { mutableStateOf(false) }
    var gstExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "Add New Item" else "Edit Item") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Item Name & Shade/Code") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )

                // Category dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = category, onValueChange = { category = it },
                        label = { Text("Category") },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        readOnly = false, singleLine = true
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = { category = cat; categoryExpanded = false }
                            )
                        }
                    }
                }

                // Unit dropdown
                ExposedDropdownMenuBox(
                    expanded = unitExpanded,
                    onExpandedChange = { unitExpanded = !unitExpanded }
                ) {
                    OutlinedTextField(
                        value = unit, onValueChange = { unit = it },
                        label = { Text("Unit / Packing") },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                        readOnly = false, singleLine = true
                    )
                    ExposedDropdownMenu(
                        expanded = unitExpanded,
                        onDismissRequest = { unitExpanded = false }
                    ) {
                        units.forEach { u ->
                            DropdownMenuItem(
                                text = { Text(u) },
                                onClick = { unit = u; unitExpanded = false }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = purRate, onValueChange = { purRate = it },
                        label = { Text("Buy Rate ₹") },
                        modifier = Modifier.weight(1f), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = saleRate, onValueChange = { saleRate = it },
                        label = { Text("Sale Rate ₹") },
                        modifier = Modifier.weight(1f), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // GST dropdown
                    ExposedDropdownMenuBox(
                        expanded = gstExpanded,
                        onExpandedChange = { gstExpanded = !gstExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = "${gst}%", onValueChange = { },
                            label = { Text("GST %") },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = gstExpanded) },
                            readOnly = true, singleLine = true
                        )
                        ExposedDropdownMenu(
                            expanded = gstExpanded,
                            onDismissRequest = { gstExpanded = false }
                        ) {
                            gstRates.forEach { rate ->
                                DropdownMenuItem(
                                    text = { Text("$rate%") },
                                    onClick = { gst = rate; gstExpanded = false }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = hsn, onValueChange = { hsn = it },
                        label = { Text("HSN") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = openingStock, onValueChange = { openingStock = it },
                        label = { Text("Opening Stock") },
                        modifier = Modifier.weight(1f), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = minStock, onValueChange = { minStock = it },
                        label = { Text("Min Stock Alert") },
                        modifier = Modifier.weight(1f), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            StockItem(
                                id = item?.id ?: UUID.randomUUID().toString(),
                                name = name.trim(),
                                category = category.trim(),
                                unit = unit.trim(),
                                purRate = purRate.toDoubleOrNull() ?: 0.0,
                                saleRate = saleRate.toDoubleOrNull() ?: 0.0,
                                gst = gst.toIntOrNull() ?: 18,
                                hsn = hsn.trim(),
                                openingStock = openingStock.toDoubleOrNull() ?: 0.0,
                                minStock = minStock.toDoubleOrNull() ?: 5.0
                            )
                        )
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Amber)
            ) {
                Text("Save Item", color = Navy)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun PartyDialog(
    party: Party? = null,
    onDismiss: () -> Unit,
    onSave: (Party) -> Unit
) {
    var name by remember { mutableStateOf(party?.name ?: "") }
    var type by remember { mutableStateOf(party?.type ?: "Customer") }
    var phone by remember { mutableStateOf(party?.phone ?: "") }
    var gstin by remember { mutableStateOf(party?.gstin ?: "URP") }
    var city by remember { mutableStateOf(party?.city ?: "") }
    var openingBal by remember { mutableStateOf(kotlin.math.abs(party?.openingBal ?: 0.0).toString()) }
    var isDr by remember { mutableStateOf((party?.openingBal ?: 0.0) >= 0.0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (party == null) "Add New Party" else "Edit Party") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Party Name") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Type: ", style = MaterialTheme.typography.bodyMedium)
                    FilterChip(
                        selected = type == "Customer",
                        onClick = { type = "Customer" },
                        label = { Text("Customer") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    FilterChip(
                        selected = type == "Supplier",
                        onClick = { type = "Supplier" },
                        label = { Text("Supplier") }
                    )
                }
                OutlinedTextField(
                    value = phone, onValueChange = { phone = it },
                    label = { Text("Phone") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                OutlinedTextField(
                    value = gstin, onValueChange = { gstin = it },
                    label = { Text("GSTIN (URP if unregistered)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedTextField(
                    value = city, onValueChange = { city = it },
                    label = { Text("City") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = openingBal, onValueChange = { openingBal = it },
                        label = { Text("Opening Balance ₹") },
                        modifier = Modifier.weight(1f), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    FilterChip(
                        selected = isDr,
                        onClick = { isDr = true },
                        label = { Text("Dr") }
                    )
                    FilterChip(
                        selected = !isDr,
                        onClick = { isDr = false },
                        label = { Text("Cr") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val bal = openingBal.toDoubleOrNull() ?: 0.0
                        onSave(
                            Party(
                                id = party?.id ?: UUID.randomUUID().toString(),
                                name = name.trim(),
                                type = type,
                                phone = phone.trim(),
                                gstin = gstin.trim().ifBlank { "URP" },
                                city = city.trim(),
                                openingBal = if (isDr) bal else -bal
                            )
                        )
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Teal)
            ) {
                Text("Save Party", color = White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JamaPaymentDialog(
    parties: List<Party>,
    isReceipt: Boolean = true,
    onDismiss: () -> Unit,
    onSave: (Voucher) -> Unit
) {
    var selectedPartyId by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var payMode by remember { mutableStateOf("Cash") }
    var note by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)) }
    var isReceiptMode by remember { mutableStateOf(isReceipt) }
    var partyExpanded by remember { mutableStateOf(false) }
    var payModeExpanded by remember { mutableStateOf(false) }

    val payModes = listOf("Cash", "UPI / GPay", "NEFT / Bank")
    val selectedParty = parties.find { it.id == selectedPartyId }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isReceiptMode) "Record Jama / Receipt" else "Record Payment") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = isReceiptMode,
                        onClick = { isReceiptMode = true },
                        label = { Text("Receipt (Jama)") },
                        modifier = Modifier.padding(end = 8.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldLight
                        )
                    )
                    FilterChip(
                        selected = !isReceiptMode,
                        onClick = { isReceiptMode = false },
                        label = { Text("Payment") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoseLight
                        )
                    )
                }

                OutlinedTextField(
                    value = date, onValueChange = { date = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )

                // Party dropdown
                ExposedDropdownMenuBox(
                    expanded = partyExpanded,
                    onExpandedChange = { partyExpanded = !partyExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedParty?.name ?: "Select Party",
                        onValueChange = { },
                        label = { Text("Party") },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = partyExpanded) },
                        readOnly = true, singleLine = true
                    )
                    ExposedDropdownMenu(
                        expanded = partyExpanded,
                        onDismissRequest = { partyExpanded = false }
                    ) {
                        parties.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p.name) },
                                onClick = { selectedPartyId = p.id; partyExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amount, onValueChange = { amount = it },
                    label = { Text("Amount ₹") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                // Pay Mode
                ExposedDropdownMenuBox(
                    expanded = payModeExpanded,
                    onExpandedChange = { payModeExpanded = !payModeExpanded }
                ) {
                    OutlinedTextField(
                        value = payMode, onValueChange = { },
                        label = { Text("Payment Mode") },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = payModeExpanded) },
                        readOnly = true, singleLine = true
                    )
                    ExposedDropdownMenu(
                        expanded = payModeExpanded,
                        onDismissRequest = { payModeExpanded = false }
                    ) {
                        payModes.forEach { mode ->
                            DropdownMenuItem(
                                text = { Text(mode) },
                                onClick = { payMode = mode; payModeExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note, onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (selectedPartyId.isNotBlank() && amt > 0) {
                        val type = if (isReceiptMode) VoucherType.RECEIPT else VoucherType.PAYMENT
                        val prefix = if (isReceiptMode) "RCP" else "PMT"
                        onSave(
                            Voucher(
                                id = UUID.randomUUID().toString(),
                                vchNo = "$prefix-000",
                                date = date,
                                type = type,
                                partyId = selectedPartyId,
                                partyName = selectedParty?.name ?: "",
                                payMode = payMode,
                                taxable = amt,
                                gstTotal = 0.0,
                                roundOff = 0.0,
                                grandTotal = amt,
                                note = note.trim(),
                                lines = emptyList()
                            )
                        )
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isReceiptMode) Emerald else Rose
                )
            ) {
                Text("Save", color = White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun LowStockDialog(
    lowStockItems: List<StockInfo>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (lowStockItems.isEmpty()) "✅ All Stock Healthy"
                else "⚠️ ${lowStockItems.size} Item(s) Low Stock"
            )
        },
        text = {
            if (lowStockItems.isEmpty()) {
                Text("All items are above their minimum stock level.")
            } else {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    lowStockItems.forEach { info ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (info.isOut) RoseLight else AmberLight
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(info.item.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Stock: ${info.stockLeft} ${info.item.unit} | Min: ${info.item.minStock}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (info.isOut) Rose else Amber
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = { onConfirm(); onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = Rose)
            ) {
                Text("Confirm", color = White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
