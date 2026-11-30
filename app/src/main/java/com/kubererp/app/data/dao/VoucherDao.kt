package com.kubererp.app.data.dao

import androidx.room.*
import com.kubererp.app.data.model.Voucher
import com.kubererp.app.data.model.VoucherType
import kotlinx.coroutines.flow.Flow

@Dao
interface VoucherDao {
    @Query("SELECT * FROM vouchers ORDER BY date DESC, vchNo DESC")
    fun getAllVouchers(): Flow<List<Voucher>>

    @Query("SELECT * FROM vouchers WHERE type = :type ORDER BY date DESC, vchNo DESC")
    fun getVouchersByType(type: VoucherType): Flow<List<Voucher>>

    @Query("SELECT * FROM vouchers WHERE partyId = :partyId ORDER BY date ASC, vchNo ASC")
    fun getVouchersForParty(partyId: String): Flow<List<Voucher>>

    @Query("SELECT * FROM vouchers WHERE id = :id")
    suspend fun getVoucherById(id: String): Voucher?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVoucher(voucher: Voucher)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVouchers(vouchers: List<Voucher>)

    @Delete
    suspend fun deleteVoucher(voucher: Voucher)

    @Query("DELETE FROM vouchers")
    suspend fun deleteAll()

    @Query("SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'SALE_CREDIT' OR type = 'SALE_CASH'")
    fun getTotalSales(): Flow<Double>

    @Query("SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'PURCHASE'")
    fun getTotalBuying(): Flow<Double>

    @Query("SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE (type = 'SALE_CREDIT' OR type = 'SALE_CASH') AND date = :date")
    fun getTodaySales(date: String): Flow<Double>

    @Query("SELECT COUNT(*) FROM vouchers WHERE type = 'PURCHASE'")
    fun getBuyingCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'SALE_CASH'")
    fun getTotalCashSales(): Flow<Double>

    @Query("SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'RECEIPT' AND payMode = 'Cash'")
    fun getTotalCashReceipts(): Flow<Double>

    @Query("SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'PAYMENT' AND payMode = 'Cash'")
    fun getTotalCashPayments(): Flow<Double>

    @Query("SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'SALE_CREDIT'")
    fun getTotalCreditSales(): Flow<Double>

    @Query("SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'RECEIPT'")
    fun getTotalReceipts(): Flow<Double>
}
