package com.kubererp.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.kubererp.app.data.dao.ItemDao
import com.kubererp.app.data.dao.PartyDao
import com.kubererp.app.data.dao.VoucherDao
import com.kubererp.app.data.model.Converters
import com.kubererp.app.data.model.StockItem
import com.kubererp.app.data.model.Party
import com.kubererp.app.data.model.Voucher

@Database(
    entities = [StockItem::class, Party::class, Voucher::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao
    abstract fun partyDao(): PartyDao
    abstract fun voucherDao(): VoucherDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kuber_erp.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }

        fun destroyInstance() {
            INSTANCE = null
        }
    }
}
