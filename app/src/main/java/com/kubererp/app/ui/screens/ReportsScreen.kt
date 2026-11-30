package com.kubererp.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kubererp.app.data.model.*
import com.kubererp.app.ui.theme.*
import com.kubererp.app.util.Formatters

@Composable
fun ReportsScreen(
    totalSales: Double,
    todaySales: Double,
    totalBuying: Double,
    buyingCount: Int,
    cashInHand: Double,
    totalReceivable: Double,
    stockValuation: Double,
    lowStockCount: Int,
    stockInfoList: List<StockInfo>,
    vouchers: List<Voucher>,
    onVoucherClick: (Voucher) -> Unit
) {
    var voucherFilter by remember { mutableStateOf("All Vouchers") }

    val filteredVouchers = when (voucherFilter) {
        "Only Sale Bills" -> vouchers.filter { it.type == VoucherType.SALE_CREDIT || it.type == VoucherType.SALE_CASH }
        "Only Buying Bills" -> vouchers.filter { it.type == VoucherType.PURCHASE }
        "Receipts & Payments" -> vouchers.filter { it.type == VoucherType.RECEIPT || it.type == VoucherType.PAYMENT }
        else -> vouchers
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                "Sale & Item Reports",
                style = MaterialTheme.typography.headlineMedium,
                color = Navy
            )
        }

        // KPI Cards Row
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            ) {
                KpiCard(
                    "Total Sales",
                    Formatters.formatIndianCurrency(totalSales),
                    "Today: ${Formatters.formatIndianCurrency(todaySales)}",
                    Blue
                )
                KpiCard(
                    "Total Buying",
                    Formatters.formatIndianCurrency(totalBuying),
                    "$buyingCount Buying Bills",
                    Purple
                )
                KpiCard(
                    "Cash in Hand",
                    Formatters.formatIndianCurrency(cashInHand),
                    "Recv: ${Formatters.formatIndianCurrency(totalReceivable)}",
                    Emerald
                )
                KpiCard(
                    "Stock Valuation",
                    Formatters.formatIndianCurrency(stockValuation),
                    "$lowStockCount Low Stock",
                    Amber
                )
            }
        }

        // Stock Verification Audit Table
        item {
            Text(
                "Product Stock Verification Audit",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (stockInfoList.isEmpty()) {
            item {
                Text("No products in inventory yet.", fontSize = 12.sp, color = SlateGray)
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Navy)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Product / Unit", color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f))
                        Text("Op / +Buy", color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("-Sold / =Left", color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("Value", color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                }
            }

            items(stockInfoList) { info ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = White)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.5f)) {
                            Text(info.item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(info.item.unit, fontSize = 11.sp, color = SlateGray)
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text("Op: ${info.item.openingStock.toInt()}", fontSize = 11.sp, style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"))
                            Text("+${info.totalBought.toInt()}", fontSize = 11.sp, color = Emerald, style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"))
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text("-${info.totalSold.toInt()}", fontSize = 11.sp, color = Rose, style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"))
                            Text(
                                "=${info.stockLeft.toInt()}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (info.isLow) Rose else Emerald,
                                style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                            )
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text(
                                Formatters.formatIndianCurrency(info.stockValue),
                                fontSize = 11.sp,
                                style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
            }
        }

        // Voucher Register
        item {
            Text(
                "All Vouchers Register (Rozmel)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                listOf("All Vouchers", "Only Sale Bills", "Only Buying Bills", "Receipts & Payments").forEach { filter ->
                    FilterChip(
                        selected = voucherFilter == filter,
                        onClick = { voucherFilter = filter },
                        label = { Text(filter, fontSize = 11.sp) }
                    )
                }
            }
        }

        if (filteredVouchers.isEmpty()) {
            item {
                Text("No vouchers recorded yet.", fontSize = 12.sp, color = SlateGray)
            }
        } else {
            items(filteredVouchers, key = { it.id }) { voucher ->
                VoucherListCard(voucher = voucher, onClick = { onVoucherClick(voucher) })
            }
        }
    }
}

@Composable
private fun KpiCard(title: String, value: String, subtitle: String, color: Color) {
    Card(
        modifier = Modifier.width(168.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, color = White.copy(alpha = 0.85f), fontSize = 11.sp)
            Text(
                value,
                color = White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
            )
            Text(subtitle, color = White.copy(alpha = 0.75f), fontSize = 10.sp)
        }
    }
}

@Composable
fun VoucherListCard(voucher: Voucher, onClick: () -> Unit) {
    val typeColor = when (voucher.type) {
        VoucherType.SALE_CREDIT, VoucherType.SALE_CASH -> Blue
        VoucherType.PURCHASE -> Purple
        VoucherType.RECEIPT -> Emerald
        VoucherType.PAYMENT -> Rose
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Row(
            modifier = Modifier.padding(10.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(voucher.vchNo, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = typeColor)
                Text("${voucher.date} | ${voucher.partyName}", fontSize = 11.sp, color = SlateGray)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    Formatters.formatIndianCurrency(voucher.grandTotal),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                )
                Text(voucher.type.name.replace("_", " "), fontSize = 10.sp, color = typeColor)
            }
        }
    }
}
