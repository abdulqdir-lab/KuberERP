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
import com.kubererp.app.data.model.Converters;
import com.kubererp.app.data.model.LineItem;
import com.kubererp.app.data.model.Voucher;
import com.kubererp.app.data.model.VoucherType;
import java.lang.Class;
import java.lang.Double;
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
public final class VoucherDao_Impl implements VoucherDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Voucher> __insertionAdapterOfVoucher;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<Voucher> __deletionAdapterOfVoucher;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public VoucherDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfVoucher = new EntityInsertionAdapter<Voucher>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `vouchers` (`id`,`vchNo`,`date`,`type`,`partyId`,`partyName`,`payMode`,`taxable`,`gstTotal`,`roundOff`,`grandTotal`,`note`,`lines`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Voucher entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getVchNo());
        statement.bindString(3, entity.getDate());
        final String _tmp = __converters.fromVoucherType(entity.getType());
        statement.bindString(4, _tmp);
        statement.bindString(5, entity.getPartyId());
        statement.bindString(6, entity.getPartyName());
        statement.bindString(7, entity.getPayMode());
        statement.bindDouble(8, entity.getTaxable());
        statement.bindDouble(9, entity.getGstTotal());
        statement.bindDouble(10, entity.getRoundOff());
        statement.bindDouble(11, entity.getGrandTotal());
        statement.bindString(12, entity.getNote());
        final String _tmp_1 = __converters.fromLineItems(entity.getLines());
        statement.bindString(13, _tmp_1);
      }
    };
    this.__deletionAdapterOfVoucher = new EntityDeletionOrUpdateAdapter<Voucher>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `vouchers` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Voucher entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM vouchers";
        return _query;
      }
    };
  }

  @Override
  public Object upsertVoucher(final Voucher voucher, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfVoucher.insert(voucher);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertVouchers(final List<Voucher> vouchers,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfVoucher.insert(vouchers);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteVoucher(final Voucher voucher, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfVoucher.handle(voucher);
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
  public Flow<List<Voucher>> getAllVouchers() {
    final String _sql = "SELECT * FROM vouchers ORDER BY date DESC, vchNo DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vouchers"}, new Callable<List<Voucher>>() {
      @Override
      @NonNull
      public List<Voucher> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVchNo = CursorUtil.getColumnIndexOrThrow(_cursor, "vchNo");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfPartyId = CursorUtil.getColumnIndexOrThrow(_cursor, "partyId");
          final int _cursorIndexOfPartyName = CursorUtil.getColumnIndexOrThrow(_cursor, "partyName");
          final int _cursorIndexOfPayMode = CursorUtil.getColumnIndexOrThrow(_cursor, "payMode");
          final int _cursorIndexOfTaxable = CursorUtil.getColumnIndexOrThrow(_cursor, "taxable");
          final int _cursorIndexOfGstTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "gstTotal");
          final int _cursorIndexOfRoundOff = CursorUtil.getColumnIndexOrThrow(_cursor, "roundOff");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfLines = CursorUtil.getColumnIndexOrThrow(_cursor, "lines");
          final List<Voucher> _result = new ArrayList<Voucher>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Voucher _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpVchNo;
            _tmpVchNo = _cursor.getString(_cursorIndexOfVchNo);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final VoucherType _tmpType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfType);
            _tmpType = __converters.toVoucherType(_tmp);
            final String _tmpPartyId;
            _tmpPartyId = _cursor.getString(_cursorIndexOfPartyId);
            final String _tmpPartyName;
            _tmpPartyName = _cursor.getString(_cursorIndexOfPartyName);
            final String _tmpPayMode;
            _tmpPayMode = _cursor.getString(_cursorIndexOfPayMode);
            final double _tmpTaxable;
            _tmpTaxable = _cursor.getDouble(_cursorIndexOfTaxable);
            final double _tmpGstTotal;
            _tmpGstTotal = _cursor.getDouble(_cursorIndexOfGstTotal);
            final double _tmpRoundOff;
            _tmpRoundOff = _cursor.getDouble(_cursorIndexOfRoundOff);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final List<LineItem> _tmpLines;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfLines);
            _tmpLines = __converters.toLineItems(_tmp_1);
            _item = new Voucher(_tmpId,_tmpVchNo,_tmpDate,_tmpType,_tmpPartyId,_tmpPartyName,_tmpPayMode,_tmpTaxable,_tmpGstTotal,_tmpRoundOff,_tmpGrandTotal,_tmpNote,_tmpLines);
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
  public Flow<List<Voucher>> getVouchersByType(final VoucherType type) {
    final String _sql = "SELECT * FROM vouchers WHERE type = ? ORDER BY date DESC, vchNo DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromVoucherType(type);
    _statement.bindString(_argIndex, _tmp);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vouchers"}, new Callable<List<Voucher>>() {
      @Override
      @NonNull
      public List<Voucher> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVchNo = CursorUtil.getColumnIndexOrThrow(_cursor, "vchNo");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfPartyId = CursorUtil.getColumnIndexOrThrow(_cursor, "partyId");
          final int _cursorIndexOfPartyName = CursorUtil.getColumnIndexOrThrow(_cursor, "partyName");
          final int _cursorIndexOfPayMode = CursorUtil.getColumnIndexOrThrow(_cursor, "payMode");
          final int _cursorIndexOfTaxable = CursorUtil.getColumnIndexOrThrow(_cursor, "taxable");
          final int _cursorIndexOfGstTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "gstTotal");
          final int _cursorIndexOfRoundOff = CursorUtil.getColumnIndexOrThrow(_cursor, "roundOff");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfLines = CursorUtil.getColumnIndexOrThrow(_cursor, "lines");
          final List<Voucher> _result = new ArrayList<Voucher>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Voucher _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpVchNo;
            _tmpVchNo = _cursor.getString(_cursorIndexOfVchNo);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final VoucherType _tmpType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfType);
            _tmpType = __converters.toVoucherType(_tmp_1);
            final String _tmpPartyId;
            _tmpPartyId = _cursor.getString(_cursorIndexOfPartyId);
            final String _tmpPartyName;
            _tmpPartyName = _cursor.getString(_cursorIndexOfPartyName);
            final String _tmpPayMode;
            _tmpPayMode = _cursor.getString(_cursorIndexOfPayMode);
            final double _tmpTaxable;
            _tmpTaxable = _cursor.getDouble(_cursorIndexOfTaxable);
            final double _tmpGstTotal;
            _tmpGstTotal = _cursor.getDouble(_cursorIndexOfGstTotal);
            final double _tmpRoundOff;
            _tmpRoundOff = _cursor.getDouble(_cursorIndexOfRoundOff);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final List<LineItem> _tmpLines;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfLines);
            _tmpLines = __converters.toLineItems(_tmp_2);
            _item = new Voucher(_tmpId,_tmpVchNo,_tmpDate,_tmpType,_tmpPartyId,_tmpPartyName,_tmpPayMode,_tmpTaxable,_tmpGstTotal,_tmpRoundOff,_tmpGrandTotal,_tmpNote,_tmpLines);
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
  public Flow<List<Voucher>> getVouchersForParty(final String partyId) {
    final String _sql = "SELECT * FROM vouchers WHERE partyId = ? ORDER BY date ASC, vchNo ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, partyId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vouchers"}, new Callable<List<Voucher>>() {
      @Override
      @NonNull
      public List<Voucher> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVchNo = CursorUtil.getColumnIndexOrThrow(_cursor, "vchNo");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfPartyId = CursorUtil.getColumnIndexOrThrow(_cursor, "partyId");
          final int _cursorIndexOfPartyName = CursorUtil.getColumnIndexOrThrow(_cursor, "partyName");
          final int _cursorIndexOfPayMode = CursorUtil.getColumnIndexOrThrow(_cursor, "payMode");
          final int _cursorIndexOfTaxable = CursorUtil.getColumnIndexOrThrow(_cursor, "taxable");
          final int _cursorIndexOfGstTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "gstTotal");
          final int _cursorIndexOfRoundOff = CursorUtil.getColumnIndexOrThrow(_cursor, "roundOff");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfLines = CursorUtil.getColumnIndexOrThrow(_cursor, "lines");
          final List<Voucher> _result = new ArrayList<Voucher>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Voucher _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpVchNo;
            _tmpVchNo = _cursor.getString(_cursorIndexOfVchNo);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final VoucherType _tmpType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfType);
            _tmpType = __converters.toVoucherType(_tmp);
            final String _tmpPartyId;
            _tmpPartyId = _cursor.getString(_cursorIndexOfPartyId);
            final String _tmpPartyName;
            _tmpPartyName = _cursor.getString(_cursorIndexOfPartyName);
            final String _tmpPayMode;
            _tmpPayMode = _cursor.getString(_cursorIndexOfPayMode);
            final double _tmpTaxable;
            _tmpTaxable = _cursor.getDouble(_cursorIndexOfTaxable);
            final double _tmpGstTotal;
            _tmpGstTotal = _cursor.getDouble(_cursorIndexOfGstTotal);
            final double _tmpRoundOff;
            _tmpRoundOff = _cursor.getDouble(_cursorIndexOfRoundOff);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final List<LineItem> _tmpLines;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfLines);
            _tmpLines = __converters.toLineItems(_tmp_1);
            _item = new Voucher(_tmpId,_tmpVchNo,_tmpDate,_tmpType,_tmpPartyId,_tmpPartyName,_tmpPayMode,_tmpTaxable,_tmpGstTotal,_tmpRoundOff,_tmpGrandTotal,_tmpNote,_tmpLines);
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
  public Object getVoucherById(final String id, final Continuation<? super Voucher> $completion) {
    final String _sql = "SELECT * FROM vouchers WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Voucher>() {
      @Override
      @Nullable
      public Voucher call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVchNo = CursorUtil.getColumnIndexOrThrow(_cursor, "vchNo");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfPartyId = CursorUtil.getColumnIndexOrThrow(_cursor, "partyId");
          final int _cursorIndexOfPartyName = CursorUtil.getColumnIndexOrThrow(_cursor, "partyName");
          final int _cursorIndexOfPayMode = CursorUtil.getColumnIndexOrThrow(_cursor, "payMode");
          final int _cursorIndexOfTaxable = CursorUtil.getColumnIndexOrThrow(_cursor, "taxable");
          final int _cursorIndexOfGstTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "gstTotal");
          final int _cursorIndexOfRoundOff = CursorUtil.getColumnIndexOrThrow(_cursor, "roundOff");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfLines = CursorUtil.getColumnIndexOrThrow(_cursor, "lines");
          final Voucher _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpVchNo;
            _tmpVchNo = _cursor.getString(_cursorIndexOfVchNo);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final VoucherType _tmpType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfType);
            _tmpType = __converters.toVoucherType(_tmp);
            final String _tmpPartyId;
            _tmpPartyId = _cursor.getString(_cursorIndexOfPartyId);
            final String _tmpPartyName;
            _tmpPartyName = _cursor.getString(_cursorIndexOfPartyName);
            final String _tmpPayMode;
            _tmpPayMode = _cursor.getString(_cursorIndexOfPayMode);
            final double _tmpTaxable;
            _tmpTaxable = _cursor.getDouble(_cursorIndexOfTaxable);
            final double _tmpGstTotal;
            _tmpGstTotal = _cursor.getDouble(_cursorIndexOfGstTotal);
            final double _tmpRoundOff;
            _tmpRoundOff = _cursor.getDouble(_cursorIndexOfRoundOff);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final List<LineItem> _tmpLines;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfLines);
            _tmpLines = __converters.toLineItems(_tmp_1);
            _result = new Voucher(_tmpId,_tmpVchNo,_tmpDate,_tmpType,_tmpPartyId,_tmpPartyName,_tmpPayMode,_tmpTaxable,_tmpGstTotal,_tmpRoundOff,_tmpGrandTotal,_tmpNote,_tmpLines);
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
  public Flow<Double> getTotalSales() {
    final String _sql = "SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'SALE_CREDIT' OR type = 'SALE_CASH'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vouchers"}, new Callable<Double>() {
      @Override
      @NonNull
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final double _tmp;
            _tmp = _cursor.getDouble(0);
            _result = _tmp;
          } else {
            _result = 0.0;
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
  public Flow<Double> getTotalBuying() {
    final String _sql = "SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'PURCHASE'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vouchers"}, new Callable<Double>() {
      @Override
      @NonNull
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final double _tmp;
            _tmp = _cursor.getDouble(0);
            _result = _tmp;
          } else {
            _result = 0.0;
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
  public Flow<Double> getTodaySales(final String date) {
    final String _sql = "SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE (type = 'SALE_CREDIT' OR type = 'SALE_CASH') AND date = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, date);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vouchers"}, new Callable<Double>() {
      @Override
      @NonNull
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final double _tmp;
            _tmp = _cursor.getDouble(0);
            _result = _tmp;
          } else {
            _result = 0.0;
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
  public Flow<Integer> getBuyingCount() {
    final String _sql = "SELECT COUNT(*) FROM vouchers WHERE type = 'PURCHASE'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vouchers"}, new Callable<Integer>() {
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

  @Override
  public Flow<Double> getTotalCashSales() {
    final String _sql = "SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'SALE_CASH'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vouchers"}, new Callable<Double>() {
      @Override
      @NonNull
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final double _tmp;
            _tmp = _cursor.getDouble(0);
            _result = _tmp;
          } else {
            _result = 0.0;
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
  public Flow<Double> getTotalCashReceipts() {
    final String _sql = "SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'RECEIPT' AND payMode = 'Cash'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vouchers"}, new Callable<Double>() {
      @Override
      @NonNull
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final double _tmp;
            _tmp = _cursor.getDouble(0);
            _result = _tmp;
          } else {
            _result = 0.0;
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
  public Flow<Double> getTotalCashPayments() {
    final String _sql = "SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'PAYMENT' AND payMode = 'Cash'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vouchers"}, new Callable<Double>() {
      @Override
      @NonNull
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final double _tmp;
            _tmp = _cursor.getDouble(0);
            _result = _tmp;
          } else {
            _result = 0.0;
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
  public Flow<Double> getTotalCreditSales() {
    final String _sql = "SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'SALE_CREDIT'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vouchers"}, new Callable<Double>() {
      @Override
      @NonNull
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final double _tmp;
            _tmp = _cursor.getDouble(0);
            _result = _tmp;
          } else {
            _result = 0.0;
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
  public Flow<Double> getTotalReceipts() {
    final String _sql = "SELECT COALESCE(SUM(grandTotal), 0.0) FROM vouchers WHERE type = 'RECEIPT'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vouchers"}, new Callable<Double>() {
      @Override
      @NonNull
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final double _tmp;
            _tmp = _cursor.getDouble(0);
            _result = _tmp;
          } else {
            _result = 0.0;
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
