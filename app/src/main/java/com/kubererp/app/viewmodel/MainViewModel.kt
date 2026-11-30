package com.kubererp.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kubererp.app.data.db.AppDatabase
import com.kubererp.app.data.model.*
import com.kubererp.app.data.repository.SettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val itemDao = db.itemDao()
    private val partyDao = db.partyDao()
    private val voucherDao = db.voucherDao()
    val settingsRepo = SettingsRepository(application)

    val firmSettings: StateFlow<FirmSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, FirmSettings())

    val allItems: StateFlow<List<StockItem>> = itemDao.getAllItems()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val itemCount: StateFlow<Int> = itemDao.getItemCount()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val allParties: StateFlow<List<Party>> = partyDao.getAllParties()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allVouchers: StateFlow<List<Voucher>> = voucherDao.getAllVouchers()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val totalSales: StateFlow<Double> = voucherDao.getTotalSales()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    private val todayDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    val todaySales: StateFlow<Double> = voucherDao.getTodaySales(todayDate)
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val totalBuying: StateFlow<Double> = voucherDao.getTotalBuying()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val buyingCount: StateFlow<Int> = voucherDao.getBuyingCount()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val totalCashSales: StateFlow<Double> = voucherDao.getTotalCashSales()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val totalCashReceipts: StateFlow<Double> = voucherDao.getTotalCashReceipts()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val totalCashPayments: StateFlow<Double> = voucherDao.getTotalCashPayments()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val totalCreditSales: StateFlow<Double> = voucherDao.getTotalCreditSales()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val totalReceipts: StateFlow<Double> = voucherDao.getTotalReceipts()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val stockInfoList: StateFlow<List<StockInfo>> = combine(allItems, allVouchers) { items, vouchers ->
        items.map { item ->
            val bought = vouchers.filter { it.type == VoucherType.PURCHASE }
                .flatMap { it.lines }.filter { it.itemId == item.id }.sumOf { it.qty }
            val sold = vouchers.filter { it.type == VoucherType.SALE_CREDIT || it.type == VoucherType.SALE_CASH }
                .flatMap { it.lines }.filter { it.itemId == item.id }.sumOf { it.qty }
            StockInfo(item = item, totalBought = bought, totalSold = sold)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val lowStockCount: StateFlow<Int> = stockInfoList.map { list ->
        list.count { it.stockLeft <= it.item.minStock }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val lowStockItems: StateFlow<List<StockInfo>> = stockInfoList.map { list ->
        list.filter { it.stockLeft <= it.item.minStock }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val cashInHand: StateFlow<Double> = combine(
        firmSettings, totalCashSales, totalCashReceipts, totalCashPayments
    ) { settings, cashSales, cashReceipts, cashPayments ->
        settings.cashInHandOpening + cashSales + cashReceipts - cashPayments
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val totalReceivable: StateFlow<Double> = combine(totalCreditSales, totalReceipts) { creditSales, receipts ->
        creditSales - receipts
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val stockValuation: StateFlow<Double> = stockInfoList.map { list ->
        list.sumOf { it.stockValue }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    init {
        viewModelScope.launch {
            val cashParty = partyDao.getPartyById("CASH")
            if (cashParty == null) {
                partyDao.upsertParty(
                    Party(
                        id = "CASH",
                        name = "Walk-in Cash / Counter Party",
                        type = "Customer",
                        gstin = "URP",
                        city = "Local",
                        openingBal = 0.0
                    )
                )
            }
        }
    }

    fun saveItem(item: StockItem) {
        viewModelScope.launch { itemDao.upsertItem(item) }
    }

    fun deleteItem(item: StockItem) {
        viewModelScope.launch { itemDao.deleteItem(item) }
    }

    fun saveParty(party: Party) {
        viewModelScope.launch { partyDao.upsertParty(party) }
    }

    fun deleteParty(party: Party) {
        viewModelScope.launch { partyDao.deleteParty(party) }
    }

    fun getVouchersForParty(partyId: String): Flow<List<Voucher>> {
        return voucherDao.getVouchersForParty(partyId)
    }

    suspend fun getVoucherById(id: String): Voucher? {
        return voucherDao.getVoucherById(id)
    }

    // Calculate party net balance
    fun calculatePartyBalance(party: Party, vouchers: List<Voucher>): Double {
        var balance = party.openingBal
        for (v in vouchers) {
            when (v.type) {
                VoucherType.SALE_CREDIT -> balance += v.grandTotal
                VoucherType.PURCHASE -> balance -= v.grandTotal
                VoucherType.RECEIPT -> balance -= v.grandTotal
                VoucherType.PAYMENT -> balance += v.grandTotal
                VoucherType.SALE_CASH -> { /* no effect on party credit balance */ }
            }
        }
        return balance
    }

    fun saveVoucher(
        voucher: Voucher,
        onComplete: (Voucher) -> Unit = {}
    ) {
        viewModelScope.launch {
            val seq = settingsRepo.getNextSeqAndIncrement()
            val finalVoucher = if (voucher.vchNo.endsWith("-000")) {
                val prefix = voucher.vchNo.substringBefore("-")
                voucher.copy(vchNo = "$prefix-$seq")
            } else {
                voucher
            }
            voucherDao.upsertVoucher(finalVoucher)
            // Update item rates based on voucher type
            for (line in finalVoucher.lines) {
                val item = itemDao.getItemById(line.itemId)
                if (item != null) {
                    when (finalVoucher.type) {
                        VoucherType.PURCHASE -> itemDao.upsertItem(item.copy(purRate = line.rate))
                        VoucherType.SALE_CREDIT, VoucherType.SALE_CASH -> itemDao.upsertItem(item.copy(saleRate = line.rate))
                        else -> { }
                    }
                }
            }
            onComplete(finalVoucher)
        }
    }

    fun deleteVoucher(voucher: Voucher) {
        viewModelScope.launch { voucherDao.deleteVoucher(voucher) }
    }

    suspend fun getNextSeq(): Int {
        return settingsRepo.getNextSeqAndIncrement()
    }

    fun updateFirmInfo(name: String, gstin: String, address: String) {
        viewModelScope.launch { settingsRepo.updateFirmInfo(name, gstin, address) }
    }

    fun setCashOpening(value: Double) {
        viewModelScope.launch { settingsRepo.setCashOpening(value) }
    }

    suspend fun exportBackupData(): BackupData {
        val settings = firmSettings.value
        val items = allItems.value
        val parties = allParties.value
        val vouchers = allVouchers.value
        return BackupData(
            firm = settings,
            items = items,
            parties = parties,
            vouchers = vouchers
        )
    }

    fun restoreBackupData(data: BackupData) {
        viewModelScope.launch {
            // Clear existing data
            itemDao.deleteAll()
            partyDao.deleteAll()
            voucherDao.deleteAll()

            // Restore
            settingsRepo.restoreSettings(data.firm)
            itemDao.upsertItems(data.items)
            partyDao.upsertParties(data.parties)
            voucherDao.upsertVouchers(data.vouchers)

            // Ensure CASH party exists
            if (data.parties.none { it.id == "CASH" }) {
                partyDao.upsertParty(
                    Party(
                        id = "CASH", name = "Walk-in Cash / Counter Party",
                        type = "Customer", gstin = "URP", city = "Local", openingBal = 0.0
                    )
                )
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            itemDao.deleteAll()
            partyDao.deleteAll()
            voucherDao.deleteAll()
            settingsRepo.clearAll()
            // Re-create CASH party
            partyDao.upsertParty(
                Party(
                    id = "CASH", name = "Walk-in Cash / Counter Party",
                    type = "Customer", gstin = "URP", city = "Local", openingBal = 0.0
                )
            )
        }
    }

    // Helper to generate UUID
    fun newId(): String = UUID.randomUUID().toString()
}
