package com.kubererp.app.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.kubererp.app.data.model.StockItem;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ItemDao_Impl implements ItemDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<StockItem> __insertionAdapterOfStockItem;

  private final EntityDeletionOrUpdateAdapter<StockItem> __deletionAdapterOfStockItem;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public ItemDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfStockItem = new EntityInsertionAdapter<StockItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `items` (`id`,`name`,`category`,`unit`,`purRate`,`saleRate`,`gst`,`hsn`,`openingStock`,`minStock`) VALUES (?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final StockItem entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getUnit());
        statement.bindDouble(5, entity.getPurRate());
        statement.bindDouble(6, entity.getSaleRate());
        statement.bindLong(7, entity.getGst());
        statement.bindString(8, entity.getHsn());
        statement.bindDouble(9, entity.getOpeningStock());
        statement.bindDouble(10, entity.getMinStock());
      }
    };
    this.__deletionAdapterOfStockItem = new EntityDeletionOrUpdateAdapter<StockItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `items` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final StockItem entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM items";
        return _query;
      }
    };
  }

  @Override
  public Object upsertItem(final StockItem item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfStockItem.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertItems(final List<StockItem> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfStockItem.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteItem(final StockItem item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfStockItem.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<StockItem>> getAllItems() {
    final String _sql = "SELECT * FROM items ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"items"}, new Callable<List<StockItem>>() {
      @Override
      @NonNull
      public List<StockItem> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfPurRate = CursorUtil.getColumnIndexOrThrow(_cursor, "purRate");
          final int _cursorIndexOfSaleRate = CursorUtil.getColumnIndexOrThrow(_cursor, "saleRate");
          final int _cursorIndexOfGst = CursorUtil.getColumnIndexOrThrow(_cursor, "gst");
          final int _cursorIndexOfHsn = CursorUtil.getColumnIndexOrThrow(_cursor, "hsn");
          final int _cursorIndexOfOpeningStock = CursorUtil.getColumnIndexOrThrow(_cursor, "openingStock");
          final int _cursorIndexOfMinStock = CursorUtil.getColumnIndexOrThrow(_cursor, "minStock");
          final List<StockItem> _result = new ArrayList<StockItem>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final StockItem _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final double _tmpPurRate;
            _tmpPurRate = _cursor.getDouble(_cursorIndexOfPurRate);
            final double _tmpSaleRate;
            _tmpSaleRate = _cursor.getDouble(_cursorIndexOfSaleRate);
            final int _tmpGst;
            _tmpGst = _cursor.getInt(_cursorIndexOfGst);
            final String _tmpHsn;
            _tmpHsn = _cursor.getString(_cursorIndexOfHsn);
            final double _tmpOpeningStock;
            _tmpOpeningStock = _cursor.getDouble(_cursorIndexOfOpeningStock);
            final double _tmpMinStock;
            _tmpMinStock = _cursor.getDouble(_cursorIndexOfMinStock);
            _item = new StockItem(_tmpId,_tmpName,_tmpCategory,_tmpUnit,_tmpPurRate,_tmpSaleRate,_tmpGst,_tmpHsn,_tmpOpeningStock,_tmpMinStock);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getItemById(final String id, final Continuation<? super StockItem> $completion) {
    final String _sql = "SELECT * FROM items WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<StockItem>() {
      @Override
      @Nullable
      public StockItem call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfPurRate = CursorUtil.getColumnIndexOrThrow(_cursor, "purRate");
          final int _cursorIndexOfSaleRate = CursorUtil.getColumnIndexOrThrow(_cursor, "saleRate");
          final int _cursorIndexOfGst = CursorUtil.getColumnIndexOrThrow(_cursor, "gst");
          final int _cursorIndexOfHsn = CursorUtil.getColumnIndexOrThrow(_cursor, "hsn");
          final int _cursorIndexOfOpeningStock = CursorUtil.getColumnIndexOrThrow(_cursor, "openingStock");
          final int _cursorIndexOfMinStock = CursorUtil.getColumnIndexOrThrow(_cursor, "minStock");
          final StockItem _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final double _tmpPurRate;
            _tmpPurRate = _cursor.getDouble(_cursorIndexOfPurRate);
            final double _tmpSaleRate;
            _tmpSaleRate = _cursor.getDouble(_cursorIndexOfSaleRate);
            final int _tmpGst;
            _tmpGst = _cursor.getInt(_cursorIndexOfGst);
            final String _tmpHsn;
            _tmpHsn = _cursor.getString(_cursorIndexOfHsn);
            final double _tmpOpeningStock;
            _tmpOpeningStock = _cursor.getDouble(_cursorIndexOfOpeningStock);
            final double _tmpMinStock;
            _tmpMinStock = _cursor.getDouble(_cursorIndexOfMinStock);
            _result = new StockItem(_tmpId,_tmpName,_tmpCategory,_tmpUnit,_tmpPurRate,_tmpSaleRate,_tmpGst,_tmpHsn,_tmpOpeningStock,_tmpMinStock);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<Integer> getItemCount() {
    final String _sql = "SELECT COUNT(*) FROM items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"items"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
