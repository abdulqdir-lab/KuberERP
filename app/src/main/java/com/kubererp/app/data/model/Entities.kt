package com.kubererp.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

enum class VoucherType {
    SALE_CREDIT, SALE_CASH, PURCHASE, RECEIPT, PAYMENT
}

@Entity(tableName = "items")
data class StockItem(
    @PrimaryKey val id: String,
    val name: String = "",
    val category: String = "General",
    val unit: String = "Pcs",
    val purRate: Double = 0.0,
    val saleRate: Double = 0.0,
    val gst: Int = 18,
    val hsn: String = "3209",
    val openingStock: Double = 0.0,
    val minStock: Double = 5.0
)

@Entity(tableName = "parties")
data class Party(
    @PrimaryKey val id: String,
    val name: String = "",
    val type: String = "Customer",
    val phone: String = "",
    val gstin: String = "URP",
    val city: String = "",
    val openingBal: Double = 0.0
)

data class LineItem(
    val itemId: String = "",
    val name: String = "",
    val unit: String = "",
    val hsn: String = "",
    val qty: Double = 0.0,
    val rate: Double = 0.0,
    val disc: Double = 0.0,
    val gst: Int = 0
) {
    val taxableAmt: Double get() {
        val base = qty * rate
        val afterDisc = base - (base * disc / 100.0)
        return afterDisc
    }
    val gstAmt: Double get() = taxableAmt * gst / 100.0
    val netAmt: Double get() = taxableAmt + gstAmt
}

class Converters {
    @TypeConverter
    fun fromVoucherType(value: VoucherType): String = value.name

    @TypeConverter
    fun toVoucherType(value: String): VoucherType = VoucherType.valueOf(value)

    @TypeConverter
    fun fromLineItems(value: List<LineItem>): String = Gson().toJson(value)

    @TypeConverter
    fun toLineItems(value: String): List<LineItem> {
        val listType = object : TypeToken<List<LineItem>>() {}.type
        return Gson().fromJson(value, listType) ?: emptyList()
    }
}

@Entity(tableName = "vouchers")
@TypeConverters(Converters::class)
data class Voucher(
    @PrimaryKey val id: String,
    val vchNo: String = "",
    val date: String = "",
    val type: VoucherType = VoucherType.SALE_CREDIT,
    val partyId: String = "",
    val partyName: String = "",
    val payMode: String = "Cash",
    val taxable: Double = 0.0,
    val gstTotal: Double = 0.0,
    val roundOff: Double = 0.0,
    val grandTotal: Double = 0.0,
    val note: String = "",
    val lines: List<LineItem> = emptyList()
)

data class FirmSettings(
    val name: String = "ERP Project",
    val gstin: String = "URP",
    val address: String = "Main Bazaar, Surendranagar, Gujarat",
    val nextInvoiceSeq: Int = 101,
    val cashInHandOpening: Double = 0.0
)

data class StockInfo(
    val item: StockItem,
    val totalBought: Double,
    val totalSold: Double
) {
    val stockLeft: Double get() = item.openingStock + totalBought - totalSold
    val isLow: Boolean get() = stockLeft <= item.minStock
    val isOut: Boolean get() = stockLeft <= 0.0
    val stockValue: Double get() = maxOf(0.0, stockLeft) * item.purRate
}

data class BackupData(
    val firm: FirmSettings = FirmSettings(),
    val items: List<StockItem> = emptyList(),
    val parties: List<Party> = emptyList(),
    val vouchers: List<Voucher> = emptyList()
)
