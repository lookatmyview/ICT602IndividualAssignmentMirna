package com.example.indiv_assg_cdcs2405c_mirna;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DataHelper extends SQLiteOpenHelper {

    // Database name and version
    private static final String DATABASE_NAME = "electricitybill.db";
    private static final int DATABASE_VERSION = 1;

    // Column order
    // 0 id | 1 month | 2 units | 3 rebate_pct | 4 total | 5 rebate_amt | 6 final_cost

    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE bills(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "units REAL, " +
                "rebate_pct INTEGER, " +
                "total REAL, " +
                "rebate_amt REAL, " +
                "final_cost REAL);";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS bills");
        onCreate(db);
    }

    private ContentValues buildValues(String month, double units, int rebatePct,
                                      double total, double rebateAmt, double finalCost) {
        ContentValues v = new ContentValues();
        v.put("month", month);
        v.put("units", units);
        v.put("rebate_pct", rebatePct);
        v.put("total", total);
        v.put("rebate_amt", rebateAmt);
        v.put("final_cost", finalCost);
        return v;
    }

    public long insertBill(String month, double units, int rebatePct,
                           double total, double rebateAmt, double finalCost) {
        return getWritableDatabase().insert("bills", null,
                buildValues(month, units, rebatePct, total, rebateAmt, finalCost));
    }

    public int updateBill(long id, String month, double units, int rebatePct,
                          double total, double rebateAmt, double finalCost) {
        return getWritableDatabase().update("bills",
                buildValues(month, units, rebatePct, total, rebateAmt, finalCost),
                "id = ?", new String[]{String.valueOf(id)});
    }

    public int deleteBill(long id) {
        return getWritableDatabase().delete("bills", "id = ?", new String[]{String.valueOf(id)});
    }

    // Sort by newly added
    public Cursor getAllBills() {
        return getReadableDatabase().rawQuery("SELECT * FROM bills ORDER BY id DESC", null);
    }

    public Cursor getBill(long id) {
        return getReadableDatabase().rawQuery("SELECT * FROM bills WHERE id = ?",
                new String[]{String.valueOf(id)});
    }
}