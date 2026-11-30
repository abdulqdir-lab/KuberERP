package com.kubererp.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kubererp.app.ui.theme.*

data class QuickAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    itemCount: Int,
    lowStockCount: Int,
    onSaleBill: () -> Unit,
    onBuyingBill: () -> Unit,
    onAddItem: () -> Unit,
    onStockRegister: () -> Unit,
    onReports: () -> Unit,
    onPartyKhata: () -> Unit,
    onJamaPayment: () -> Unit,
    onSmartReminder: () -> Unit
) {
    val actions = listOf(
        QuickAction("+ Sale Bill", "Credit / Cash Sale", Icons.Default.Receipt, Blue, onSaleBill),
        QuickAction("+ Buying Bill", "Purchase Inward", Icons.Default.ShoppingCart, Purple, onBuyingBill),
        QuickAction("+ Add New Item", "Create Product", Icons.Default.AddBox, DarkSlate, onAddItem),
        QuickAction("Stock Register", "$itemCount Products in DB", Icons.Default.Inventory, Amber, onStockRegister),
        QuickAction("Sale & Item Reports", "Verification & KPIs", Icons.Default.Assessment, Indigo, onReports),
        QuickAction("Party Khata", "Ledgers & Balances", Icons.Default.People, Teal, onPartyKhata),
        QuickAction("+ Jama / Payment", "Receipt & Payment", Icons.Default.AccountBalanceWallet, Emerald, onJamaPayment),
        QuickAction(
            "Smart Reminder",
            if (lowStockCount > 0) "$lowStockCount Item(s) Low!" else "All Stock Healthy",
            Icons.Default.NotificationsActive,
            if (lowStockCount > 0) Rose else Emerald,
            onSmartReminder
        )
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "ERP Project Quick Action Pad",
            style = MaterialTheme.typography.headlineMedium,
            color = Navy,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(actions.size) { index ->
                val action = actions[index]
                ActionCard(action)
            }
        }
    }
}

@Composable
private fun ActionCard(action: QuickAction) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable { action.onClick() },
        colors = CardDefaults.cardColors(containerColor = action.color),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = action.title,
                tint = White,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = action.title,
                color = White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = action.subtitle,
                color = White.copy(alpha = 0.85f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
