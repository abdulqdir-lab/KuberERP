package com.kubererp.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.kubererp.app.data.model.Voucher
import com.kubererp.app.ui.components.*
import com.kubererp.app.ui.navigation.NavRoute
import com.kubererp.app.ui.screens.*
import com.kubererp.app.ui.theme.*
import com.kubererp.app.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KuberERPTheme {
                KuberErpAppScaffold()
            }
        }
    }
}

private data class BottomTab(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KuberErpAppScaffold(vm: MainViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val firmSettings by vm.firmSettings.collectAsState()
    val allItems by vm.allItems.collectAsState()
    val itemCount by vm.itemCount.collectAsState()
    val allParties by vm.allParties.collectAsState()
    val allVouchers by vm.allVouchers.collectAsState()
    val stockInfoList by vm.stockInfoList.collectAsState()
    val lowStockCount by vm.lowStockCount.collectAsState()
    val lowStockItems by vm.lowStockItems.collectAsState()

    val totalSales by vm.totalSales.collectAsState()
    val todaySales by vm.todaySales.collectAsState()
    val totalBuying by vm.totalBuying.collectAsState()
    val buyingCount by vm.buyingCount.collectAsState()
    val cashInHand by vm.cashInHand.collectAsState()
    val totalReceivable by vm.totalReceivable.collectAsState()
    val stockValuation by vm.stockValuation.collectAsState()

    var showAddItemDialog by remember { mutableStateOf(false) }
    var showJamaDialog by remember { mutableStateOf(false) }
    var showLowStockDialog by remember { mutableStateOf(false) }
    var previewVoucher by remember { mutableStateOf<Voucher?>(null) }
    var alertBannerDismissed by remember { mutableStateOf(false) }

    val bottomTabs = listOf(
        BottomTab("Shortcuts", Icons.Default.Home, NavRoute.Home.route),
        BottomTab("Sale/Buy", Icons.Default.Receipt, NavRoute.Billing.createRoute("SALE_CREDIT")),
        BottomTab("Stock", Icons.Default.Inventory, NavRoute.Stock.route),
        BottomTab("Reports", Icons.Default.Assessment, NavRoute.Reports.route),
        BottomTab("Khata", Icons.Default.People, NavRoute.Khata.route)
    )

    val isHome = currentRoute == NavRoute.Home.route

    if (showAddItemDialog) {
        ItemDialog(
            onDismiss = { showAddItemDialog = false },
            onSave = { vm.saveItem(it) }
        )
    }

    if (showJamaDialog) {
        JamaPaymentDialog(
            parties = allParties,
            isReceipt = true,
            onDismiss = { showJamaDialog = false },
            onSave = { v ->
                vm.saveVoucher(v) { saved -> previewVoucher = saved }
            }
        )
    }

    if (showLowStockDialog) {
        LowStockDialog(
            lowStockItems = lowStockItems,
            onDismiss = { showLowStockDialog = false }
        )
    }

    previewVoucher?.let { voucher ->
        val party = allParties.find { it.id == voucher.partyId }
        InvoicePreviewDialog(
            voucher = voucher,
            party = party,
            firm = firmSettings,
            onDismiss = { previewVoucher = null }
        )
    }

    Scaffold(
        containerColor = LightGray,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Navy,
                    titleContentColor = White
                ),
                navigationIcon = {
                    if (!isHome) {
                        IconButton(onClick = {
                            if (!navController.popBackStack()) {
                                navController.navigate(NavRoute.Home.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                                }
                            }
                        }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = White
                            )
                        }
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Amber),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("E", color = Navy, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    firmSettings.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    color = Amber.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        "FY 26-27",
                                        color = Amber,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Emerald)
                                )
                                Text(
                                    "Offline SQLite DB Saved",
                                    fontSize = 9.sp,
                                    color = EmeraldLight
                                )
                            }
                        }
                    }
                },
                actions = {
                    // Low-Stock Bell with Badge
                    IconButton(onClick = { showLowStockDialog = true }) {
                        BadgedBox(
                            badge = {
                                if (lowStockCount > 0) {
                                    Badge(containerColor = Rose, contentColor = White) {
                                        Text(lowStockCount.toString(), fontSize = 9.sp)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = "Low Stock Reminder",
                                tint = White
                            )
                        }
                    }
                    // Settings gear
                    IconButton(onClick = {
                        navController.navigate(NavRoute.Settings.route) {
                            launchSingleTop = true
                        }
                    }) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = White
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Navy) {
                bottomTabs.forEach { tab ->
                    val selected = when {
                        tab.route == NavRoute.Home.route -> currentRoute == NavRoute.Home.route
                        tab.route.startsWith("billing") -> currentRoute?.startsWith("billing") == true
                        else -> currentRoute == tab.route
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = false
                                }
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 10.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Navy,
                            selectedTextColor = Amber,
                            indicatorColor = Amber,
                            unselectedIconColor = White.copy(alpha = 0.7f),
                            unselectedTextColor = White.copy(alpha = 0.7f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // Dismissible Floating Low-Stock Alert Banner
            AnimatedVisibility(visible = lowStockCount > 0 && !alertBannerDismissed) {
                Surface(
                    color = RoseLight,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Warning, "Low stock", tint = Rose, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "$lowStockCount item(s) low on stock!",
                                color = Rose,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        TextButton(
                            onClick = { showLowStockDialog = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("View & Restock Now", color = Rose, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        IconButton(
                            onClick = { alertBannerDismissed = true },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, "Dismiss", tint = Rose, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            NavHost(
                navController = navController,
                startDestination = NavRoute.Home.route,
                modifier = Modifier.weight(1f)
            ) {
                composable(NavRoute.Home.route) {
                    HomeScreen(
                        itemCount = itemCount,
                        lowStockCount = lowStockCount,
                        onSaleBill = {
                            navController.navigate(NavRoute.Billing.createRoute("SALE_CREDIT"))
                        },
                        onBuyingBill = {
                            navController.navigate(NavRoute.Billing.createRoute("PURCHASE"))
                        },
                        onAddItem = { showAddItemDialog = true },
                        onStockRegister = { navController.navigate(NavRoute.Stock.route) },
                        onReports = { navController.navigate(NavRoute.Reports.route) },
                        onPartyKhata = { navController.navigate(NavRoute.Khata.route) },
                        onJamaPayment = { showJamaDialog = true },
                        onSmartReminder = { showLowStockDialog = true }
                    )
                }

                composable(
                    route = NavRoute.Billing.route,
                    arguments = listOf(navArgument("mode") { type = NavType.StringType })
                ) { entry ->
                    val mode = entry.arguments?.getString("mode") ?: "SALE_CREDIT"
                    BillingScreen(
                        initialMode = mode,
                        items = allItems,
                        parties = allParties,
                        stockInfoList = stockInfoList,
                        nextSeq = firmSettings.nextInvoiceSeq,
                        firmSettings = firmSettings,
                        onSaveVoucher = { voucher ->
                            vm.saveVoucher(voucher) { saved ->
                                previewVoucher = saved
                            }
                        },
                        onSaveItem = { vm.saveItem(it) },
                        onSaveParty = { vm.saveParty(it) },
                        onNavigateToInvoice = { /* Handled in onSaveVoucher callback */ }
                    )
                }

                composable(NavRoute.Stock.route) {
                    StockScreen(
                        stockInfoList = stockInfoList,
                        onSaveItem = { vm.saveItem(it) },
                        onDeleteItem = { vm.deleteItem(it) }
                    )
                }

                composable(NavRoute.Reports.route) {
                    ReportsScreen(
                        totalSales = totalSales,
                        todaySales = todaySales,
                        totalBuying = totalBuying,
                        buyingCount = buyingCount,
                        cashInHand = cashInHand,
                        totalReceivable = totalReceivable,
                        stockValuation = stockValuation,
                        lowStockCount = lowStockCount,
                        stockInfoList = stockInfoList,
                        vouchers = allVouchers,
                        onVoucherClick = { voucher -> previewVoucher = voucher }
                    )
                }

                composable(NavRoute.Khata.route) {
                    KhataScreen(
                        parties = allParties,
                        vouchers = allVouchers,
                        onSaveParty = { vm.saveParty(it) },
                        onSaveVoucher = { v ->
                            vm.saveVoucher(v) { saved -> previewVoucher = saved }
                        },
                        onPartyClick = { partyId ->
                            navController.navigate(NavRoute.PartyLedger.createRoute(partyId))
                        }
                    )
                }

                composable(
                    route = NavRoute.PartyLedger.route,
                    arguments = listOf(navArgument("partyId") { type = NavType.StringType })
                ) { entry ->
                    val partyId = entry.arguments?.getString("partyId") ?: ""
                    val party = allParties.find { it.id == partyId }
                    PartyLedgerScreen(
                        party = party,
                        vouchers = allVouchers,
                        allParties = allParties,
                        firmSettings = firmSettings,
                        onSaveVoucher = { v ->
                            vm.saveVoucher(v) { saved -> previewVoucher = saved }
                        },
                        onVoucherClick = { v -> previewVoucher = v },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoute.Settings.route) {
                    SettingsScreen(
                        firmSettings = firmSettings,
                        onUpdateFirmInfo = { name, gstin, addr -> vm.updateFirmInfo(name, gstin, addr) },
                        onSetCashOpening = { vm.setCashOpening(it) },
                        onExportBackup = { vm.exportBackupData() },
                        onRestoreBackup = { vm.restoreBackupData(it) },
                        onClearAllData = { vm.clearAllData() }
                    )
                }
            }
        }
    }
}
