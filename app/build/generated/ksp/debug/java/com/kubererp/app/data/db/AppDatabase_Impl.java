package com.kubererp.app.data.db;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.kubererp.app.data.dao.ItemDao;
import com.kubererp.app.data.dao.ItemDao_Impl;
import com.kubererp.app.data.dao.PartyDao;
import com.kubererp.app.data.dao.PartyDao_Impl;
import com.kubererp.app.data.dao.VoucherDao;
import com.kubererp.app.data.dao.VoucherDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile ItemDao _itemDao;

  private volatile PartyDao _partyDao;

  private volatile VoucherDao _voucherDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `items` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `category` TEXT NOT NULL, `unit` TEXT NOT NULL, `purRate` REAL NOT NULL, `saleRate` REAL NOT NULL, `gst` INTEGER NOT NULL, `hsn` TEXT NOT NULL, `openingStock` REAL NOT NULL, `minStock` REAL NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `parties` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `type` TEXT NOT NULL, `phone` TEXT NOT NULL, `gstin` TEXT NOT NULL, `city` TEXT NOT NULL, `openingBal` REAL NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `vouchers` (`id` TEXT NOT NULL, `vchNo` TEXT NOT NULL, `date` TEXT NOT NULL, `type` TEXT NOT NULL, `partyId` TEXT NOT NULL, `partyName` TEXT NOT NULL, `payMode` TEXT NOT NULL, `taxable` REAL NOT NULL, `gstTotal` REAL NOT NULL, `roundOff` REAL NOT NULL, `grandTotal` REAL NOT NULL, `note` TEXT NOT NULL, `lines` TEXT NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'af4afd5ec79531bffd227412fe2f93ad')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `items`");
        db.execSQL("DROP TABLE IF EXISTS `parties`");
        db.execSQL("DROP TABLE IF EXISTS `vouchers`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsItems = new HashMap<String, TableInfo.Column>(10);
        _columnsItems.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("unit", new TableInfo.Column("unit", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("purRate", new TableInfo.Column("purRate", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("saleRate", new TableInfo.Column("saleRate", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("gst", new TableInfo.Column("gst", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("hsn", new TableInfo.Column("hsn", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("openingStock", new TableInfo.Column("openingStock", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("minStock", new TableInfo.Column("minStock", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysItems = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesItems = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoItems = new TableInfo("items", _columnsItems, _foreignKeysItems, _indicesItems);
        final TableInfo _existingItems = TableInfo.read(db, "items");
        if (!_infoItems.equals(_existingItems)) {
          return new RoomOpenHelper.ValidationResult(false, "items(com.kubererp.app.data.model.StockItem).\n"
                  + " Expected:\n" + _infoItems + "\n"
                  + " Found:\n" + _existingItems);
        }
        final HashMap<String, TableInfo.Column> _columnsParties = new HashMap<String, TableInfo.Column>(7);
        _columnsParties.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsParties.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsParties.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsParties.put("phone", new TableInfo.Column("phone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsParties.put("gstin", new TableInfo.Column("gstin", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsParties.put("city", new TableInfo.Column("city", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsParties.put("openingBal", new TableInfo.Column("openingBal", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysParties = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesParties = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoParties = new TableInfo("parties", _columnsParties, _foreignKeysParties, _indicesParties);
        final TableInfo _existingParties = TableInfo.read(db, "parties");
        if (!_infoParties.equals(_existingParties)) {
          return new RoomOpenHelper.ValidationResult(false, "parties(com.kubererp.app.data.model.Party).\n"
                  + " Expected:\n" + _infoParties + "\n"
                  + " Found:\n" + _existingParties);
        }
        final HashMap<String, TableInfo.Column> _columnsVouchers = new HashMap<String, TableInfo.Column>(13);
        _columnsVouchers.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVouchers.put("vchNo", new TableInfo.Column("vchNo", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVouchers.put("date", new TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVouchers.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVouchers.put("partyId", new TableInfo.Column("partyId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVouchers.put("partyName", new TableInfo.Column("partyName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVouchers.put("payMode", new TableInfo.Column("payMode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVouchers.put("taxable", new TableInfo.Column("taxable", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVouchers.put("gstTotal", new TableInfo.Column("gstTotal", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVouchers.put("roundOff", new TableInfo.Column("roundOff", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVouchers.put("grandTotal", new TableInfo.Column("grandTotal", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVouchers.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVouchers.put("lines", new TableInfo.Column("lines", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysVouchers = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesVouchers = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoVouchers = new TableInfo("vouchers", _columnsVouchers, _foreignKeysVouchers, _indicesVouchers);
        final TableInfo _existingVouchers = TableInfo.read(db, "vouchers");
        if (!_infoVouchers.equals(_existingVouchers)) {
          return new RoomOpenHelper.ValidationResult(false, "vouchers(com.kubererp.app.data.model.Voucher).\n"
                  + " Expected:\n" + _infoVouchers + "\n"
                  + " Found:\n" + _existingVouchers);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "af4afd5ec79531bffd227412fe2f93ad", "cc09710d2e5358addc216ceb861760f4");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "items","parties","vouchers");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `items`");
      _db.execSQL("DELETE FROM `parties`");
      _db.execSQL("DELETE FROM `vouchers`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(ItemDao.class, ItemDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PartyDao.class, PartyDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(VoucherDao.class, VoucherDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public ItemDao itemDao() {
    if (_itemDao != null) {
      return _itemDao;
    } else {
      synchronized(this) {
        if(_itemDao == null) {
          _itemDao = new ItemDao_Impl(this);
        }
        return _itemDao;
      }
    }
  }

  @Override
  public PartyDao partyDao() {
    if (_partyDao != null) {
      return _partyDao;
    } else {
      synchronized(this) {
        if(_partyDao == null) {
          _partyDao = new PartyDao_Impl(this);
        }
        return _partyDao;
      }
    }
  }

  @Override
  public VoucherDao voucherDao() {
    if (_voucherDao != null) {
      return _voucherDao;
    } else {
      synchronized(this) {
        if(_voucherDao == null) {
          _voucherDao = new VoucherDao_Impl(this);
        }
        return _voucherDao;
      }
    }
  }
}
