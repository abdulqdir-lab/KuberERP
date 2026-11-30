package com.kubererp.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kubererp.app.data.model.*
import com.kubererp.app.ui.components.ItemDialog
import com.kubererp.app.ui.components.PartyDialog
import com.kubererp.app.ui.theme.*
import com.kubererp.app.util.Formatters
import java.util.UUID

enum class BillingMode { SALE_CREDIT, SALE_CASH, PURCHASE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingScreen(
    initialMode: String,
    items: List<StockItem>,
    parties: List<Party>,
    stockInfoList: List<StockInfo>,
    nextSeq: Int,
    firmSettings: FirmSettings,
    onSaveVoucher: (Voucher) -> Unit,
    onSaveItem: (StockItem) -> Unit,
    onSaveParty: (Party) -> Unit,
    onNavigateToInvoice: (String) -> Unit
) {
    var mode by remember {
        mutableStateOf(
            when (initialMode) {
                "SALE_CASH" -> BillingMode.SALE_CASH
                "PURCHASE" -> BillingMode.PURCHASE
                else -> BillingMode.SALE_CREDIT
            }
        )
    }

    var selectedPartyId by remember { mutableStateOf("CASH") }
    var date by remember { mutableStateOf(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)) }
    var payMode by remember { mutableStateOf("Cash") }
    var searchQuery by remember { mutableStateOf("") }
    var lineItems by remember { mutableStateOf(listOf<LineItem>()) }
    var showItemDialog by remember { mutableStateOf(false) }
    var showPartyDialog by remember { mutableStateOf(false) }
    var partyExpanded by remember { mutableStateOf(false) }
    var payModeExpanded by remember { mutableStateOf(false) }

    val modeColor = when (mode) {
        BillingMode.SALE_CREDIT, BillingMode.SALE_CASH -> Blue
        BillingMode.PURCHASE -> Purple
    }

    val prefix = when (mode) {
        BillingMode.SALE_CREDIT, BillingMode.SALE_CASH -> "INV"
        BillingMode.PURCHASE -> "BUY"
    }

    val vchNo = "$prefix-$nextSeq"
    val selectedParty = parties.find { it.id == selectedPartyId }

    // Filtered items for search
    val filteredItems = remember(searchQuery, items) {
        if (searchQuery.isBlank()) items
        else items.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.unit.contains(searchQuery, ignoreCase = true) ||
            it.category.contains(searchQuery, ignoreCase = true)
        }
    }

    // Totals calculation
    val taxableValue = lineItems.sumOf { it.taxableAmt }
    val gstTotal = lineItems.sumOf { it.gstAmt }
    val exactTotal = taxableValue + gstTotal
    val roundOff = Formatters.roundOff(exactTotal)
    val grandTotal = kotlin.math.round(exactTotal)

    val payModes = listOf("Cash", "UPI / GPay", "NEFT / Bank")

    if (showItemDialog) {
        ItemDialog(
            item = null,
            onDismiss = { showItemDialog = false },
            onSave = { onSaveItem(it) }
        )
    }
    if (showPartyDialog) {
        PartyDialog(
            party = null,
            onDismiss = { showPartyDialog = false },
            onSave = { onSaveParty(it) }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Mode Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Navy)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FilterChip(
                selected = mode == BillingMode.SALE_CREDIT,
                onClick = { mode = BillingMode.SALE_CREDIT },
                label = { Text("Credit Sale", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Blue,
                    selectedLabelColor = White
                )
            )
            FilterChip(
                selected = mode == BillingMode.SALE_CASH,
                onClick = { mode = BillingMode.SALE_CASH },
                label = { Text("Cash Sale", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Blue,
                    selectedLabelColor = White
                )
            )
            FilterChip(
                selected = mode == BillingMode.PURCHASE,
                onClick = { mode = BillingMode.PURCHASE },
                label = { Text("Buying Bill", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Purple,
                    selectedLabelColor = White
                )
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            // Voucher Info Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = White)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = vchNo,
                                onValueChange = { },
                                label = { Text("Voucher No") },
                                modifier = Modifier.weight(1f),
                                readOnly = true, singleLine = true,
                                textStyle = LocalTextStyle.current.copy(fontWeight = FontWeight.Bold, color = modeColor)
                            )
                            OutlinedTextField(
                                value = date,
                                onValueChange = { date = it },
                                label = { Text("Date") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        // Party Selector
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = partyExpanded,
                                onExpandedChange = { partyExpanded = !partyExpanded },
                                modifier = Modifier.weight(1f)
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
                            IconButton(onClick = { showPartyDialog = true }) {
                                Icon(Icons.Default.PersonAdd, "Add Party", tint = Teal)
                            }
                        }

                        // Party info preview
                        if (selectedParty != null && selectedParty.id != "CASH") {
                            Text(
                                "GSTIN: ${selectedParty.gstin} | City: ${selectedParty.city}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateGray
                            )
                        }

                        // Pay mode
                        ExposedDropdownMenuBox(
                            expanded = payModeExpanded,
                            onExpandedChange = { payModeExpanded = !payModeExpanded }
                        ) {
                            OutlinedTextField(
                                value = payMode,
                                onValueChange = { },
                                label = { Text("Payment Mode") },
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = payModeExpanded) },
                                readOnly = true, singleLine = true
                            )
                            ExposedDropdownMenu(
                                expanded = payModeExpanded,
                                onDismissRequest = { payModeExpanded = false }
                            ) {
                                payModes.forEach { m ->
                                    DropdownMenuItem(
                                        text = { Text(m) },
                                        onClick = { payMode = m; payModeExpanded = false }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Search & Quick Chips
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search item by name/unit/category") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, "Clear")
                            }
                        }
                    }
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filteredItems.take(20)) { item ->
                        val stockInfo = stockInfoList.find { it.item.id == item.id }
                        val left = stockInfo?.stockLeft ?: item.openingStock
                        AssistChip(
                            onClick = {
                                val rate = when (mode) {
                                    BillingMode.PURCHASE -> item.purRate
                                    else -> item.saleRate
                                }
                                val newLine = LineItem(
                                    itemId = item.id,
                                    name = item.name,
                                    unit = item.unit,
                                    hsn = item.hsn,
                                    qty = 1.0,
                                    rate = rate,
                                    disc = 0.0,
                                    gst = item.gst
                                )
                                lineItems = lineItems + newLine
                            },
                            label = {
                                Text(
                                    "${item.name} (${left.toInt()} left)",
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { showItemDialog = true },
                            label = { Text("+ Add New Item", fontSize = 11.sp) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = AmberLight
                            )
                        )
                    }
                }
            }

            // Create item if not found
            if (searchQuery.isNotBlank() && filteredItems.isEmpty()) {
                item {
                    TextButton(onClick = { showItemDialog = true }) {
                        Text("+ Create \"$searchQuery\"", color = Amber)
                    }
                }
            }

            // Line Items header
            if (lineItems.isNotEmpty()) {
                item {
                    Text(
                        "Line Items (${lineItems.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Line items
            items(lineItems.size) { index ->
                val line = lineItems[index]
                LineItemCard(
                    line = line,
                    index = index,
                    onUpdate = { updated ->
                        lineItems = lineItems.toMutableList().also { it[index] = updated }
                    },
                    onDelete = {
                        lineItems = lineItems.toMutableList().also { it.removeAt(index) }
                    }
                )
            }

            // Spacer at bottom for footer
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }

        // Footer Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Navy)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Taxable:", color = White, fontSize = 12.sp)
                    Text(Formatters.formatIndianCurrency(taxableValue), color = White, fontSize = 12.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("CGST+SGST:", color = White, fontSize = 12.sp)
                    Text(Formatters.formatIndianCurrency(gstTotal), color = White, fontSize = 12.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Round Off:", color = White, fontSize = 12.sp)
                    Text(Formatters.formatAmount(roundOff), color = Amber, fontSize = 12.sp)
                }
                HorizontalDivider(color = SlateGray, modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Grand Total:",
                        color = Amber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        Formatters.formatIndianCurrency(grandTotal),
                        color = Amber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { lineItems = emptyList() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = White)
                    ) {
                        Text("Clear")
                    }
                    Button(
                        onClick = {
                            if (lineItems.isNotEmpty()) {
                                val voucherType = when (mode) {
                                    BillingMode.SALE_CREDIT -> VoucherType.SALE_CREDIT
                                    BillingMode.SALE_CASH -> VoucherType.SALE_CASH
                                    BillingMode.PURCHASE -> VoucherType.PURCHASE
                                }
                                val voucher = Voucher(
                                    id = UUID.randomUUID().toString(),
                                    vchNo = vchNo,
                                    date = date,
                                    type = voucherType,
                                    partyId = selectedPartyId,
                                    partyName = selectedParty?.name ?: "",
                                    payMode = payMode,
                                    taxable = taxableValue,
                                    gstTotal = gstTotal,
                                    roundOff = roundOff,
                                    grandTotal = grandTotal,
                                    note = "",
                                    lines = lineItems
                                )
                                onSaveVoucher(voucher)
                                onNavigateToInvoice(voucher.id)
                                lineItems = emptyList()
                            }
                        },
                        modifier = Modifier.weight(2f),
                        colors = ButtonDefaults.buttonColors(containerColor = modeColor)
                    ) {
                        Icon(Icons.Default.Save, "Save", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SAVE & PRINT", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LineItemCard(
    line: LineItem,
    index: Int,
    onUpdate: (LineItem) -> Unit,
    onDelete: () -> Unit
) {
    var qty by remember(line) { mutableStateOf(line.qty.toString()) }
    var rate by remember(line) { mutableStateOf(line.rate.toString()) }
    var disc by remember(line) { mutableStateOf(line.disc.toString()) }
    var gst by remember(line) { mutableStateOf(line.gst.toString()) }
    var gstExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${index + 1}. ${line.name}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${line.unit} | HSN: ${line.hsn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateGray
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, "Delete", tint = Rose, modifier = Modifier.size(20.dp))
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                OutlinedTextField(
                    value = qty,
                    onValueChange = {
                        qty = it
                        val q = it.toDoubleOrNull() ?: line.qty
                        onUpdate(line.copy(qty = q))
                    },
                    label = { Text("Qty", fontSize = 10.sp) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                )
                OutlinedTextField(
                    value = rate,
                    onValueChange = {
                        rate = it
                        val r = it.toDoubleOrNull() ?: line.rate
                        onUpdate(line.copy(rate = r))
                    },
                    label = { Text("Rate ₹", fontSize = 10.sp) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                )
                OutlinedTextField(
                    value = disc,
                    onValueChange = {
                        disc = it
                        val d = it.toDoubleOrNull() ?: line.disc
                        onUpdate(line.copy(disc = d))
                    },
                    label = { Text("Disc%", fontSize = 10.sp) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                )
                // GST dropdown
                ExposedDropdownMenuBox(
                    expanded = gstExpanded,
                    onExpandedChange = { gstExpanded = !gstExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = "${gst}%",
                        onValueChange = { },
                        label = { Text("GST", fontSize = 10.sp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        readOnly = true, singleLine = true,
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                    )
                    ExposedDropdownMenu(
                        expanded = gstExpanded,
                        onDismissRequest = { gstExpanded = false }
                    ) {
                        listOf("0", "5", "12", "18", "28").forEach { rate2 ->
                            DropdownMenuItem(
                                text = { Text("$rate2%") },
                                onClick = {
                                    gst = rate2
                                    onUpdate(line.copy(gst = rate2.toIntOrNull() ?: 18))
                                    gstExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Net amount
            val updatedLine = line.copy(
                qty = qty.toDoubleOrNull() ?: line.qty,
                rate = rate.toDoubleOrNull() ?: line.rate,
                disc = disc.toDoubleOrNull() ?: line.disc,
                gst = gst.toIntOrNull() ?: line.gst
            )
            Text(
                "Net: ${Formatters.formatIndianCurrency(updatedLine.netAmt)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Emerald,
                modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
            )
        }
    }
}
