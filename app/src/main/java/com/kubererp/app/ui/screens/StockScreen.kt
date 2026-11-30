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
import com.kubererp.app.ui.components.ConfirmDialog
import com.kubererp.app.ui.components.ItemDialog
import com.kubererp.app.ui.theme.*
import com.kubererp.app.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(
    stockInfoList: List<StockInfo>,
    onSaveItem: (StockItem) -> Unit,
    onDeleteItem: (StockItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<StockItem?>(null) }
    var deletingItem by remember { mutableStateOf<StockItem?>(null) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val categories = listOf(
        "All", "Emulsion Paint", "Primer & Putty", "Enamel & Wood", "Hardware & Tools", "General"
    )

    val filtered = stockInfoList.filter { info ->
        val matchesSearch = searchQuery.isBlank() ||
            info.item.name.contains(searchQuery, ignoreCase = true) ||
            info.item.unit.contains(searchQuery, ignoreCase = true) ||
            info.item.hsn.contains(searchQuery, ignoreCase = true)
        val matchesCategory = categoryFilter == "All" || info.item.category == categoryFilter
        matchesSearch && matchesCategory
    }

    if (showAddDialog) {
        ItemDialog(onDismiss = { showAddDialog = false }, onSave = onSaveItem)
    }
    editingItem?.let {
        ItemDialog(item = it, onDismiss = { editingItem = null }, onSave = onSaveItem)
    }
    deletingItem?.let { item ->
        ConfirmDialog(
            title = "Delete Item",
            message = "Delete \"${item.name}\"? This cannot be undone.",
            onConfirm = { onDeleteItem(item); deletingItem = null },
            onDismiss = { deletingItem = null }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text(
            "Stock Register",
            style = MaterialTheme.typography.headlineMedium,
            color = Navy,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, "Search") }
            )
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded }
            ) {
                FilterChip(
                    selected = categoryFilter != "All",
                    onClick = { categoryExpanded = true },
                    label = { Text(categoryFilter, fontSize = 11.sp) },
                    modifier = Modifier.menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = { categoryFilter = cat; categoryExpanded = false }
                        )
                    }
                }
            }
            FilledTonalButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, "Add", modifier = Modifier.size(18.dp))
                Text(" Add", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No items found. Tap + Add to create one.", color = SlateGray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(filtered, key = { it.item.id }) { info ->
                    StockItemCard(
                        info = info,
                        onEdit = { editingItem = info.item },
                        onDelete = { deletingItem = info.item }
                    )
                }
            }
        }
    }
}

@Composable
private fun StockItemCard(
    info: StockInfo,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = when {
        info.isOut -> Rose
        info.isLow -> Amber
        else -> Emerald
    }
    val statusText = when {
        info.isOut -> "Out of Stock"
        info.isLow -> "Low Stock"
        else -> "Healthy"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        info.item.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "HSN: ${info.item.hsn} | GST: ${info.item.gst}% | ${info.item.unit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateGray
                    )
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, "Edit", tint = Blue, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, "Delete", tint = Rose, modifier = Modifier.size(18.dp))
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Buy: ₹${Formatters.formatAmount(info.item.purRate)}",
                        fontSize = 12.sp,
                        color = Purple,
                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                    )
                    Text(
                        "Sale: ₹${Formatters.formatAmount(info.item.saleRate)}",
                        fontSize = 12.sp,
                        color = Blue,
                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "Bought: +${(info.item.openingStock + info.totalBought).toInt()}",
                        fontSize = 12.sp,
                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                    )
                    Text(
                        "Sold: -${info.totalSold.toInt()}",
                        fontSize = 12.sp,
                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "Left: ${info.stockLeft.toInt()}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                    )
                    Surface(
                        color = statusColor.copy(alpha = 0.15f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            statusText,
                            fontSize = 10.sp,
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
