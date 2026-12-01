package com.ainin.voltwise;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper
 * --------------
 * Imagine a small notebook kept inside the phone. This class is the
 * "librarian" who knows how to open that notebook and Create, Read,
 * Update and Delete (CRUD) rows in it.
 *
 * The data is stored OFFLINE using SQLite, so it stays even after
 * the app is closed.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Database file name and version. Increase the version if you change the table.
    private static final String DATABASE_NAME = "voltwise.db";
    private static final int DATABASE_VERSION = 1;

    // Table and column names (kept as constants so we never mistype them)
    public static final String TABLE_BILLS = "bills";
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL = "total_charges";
    public static final String COL_FINAL = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /** Runs ONLY the first time the app is opened: creates the table. */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BILLS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " TEXT NOT NULL, "
                + COL_UNITS + " INTEGER NOT NULL, "
                + COL_REBATE + " REAL NOT NULL, "
                + COL_TOTAL + " REAL NOT NULL, "
                + COL_FINAL + " REAL NOT NULL)";
        db.execSQL(createTable);
    }

    /** Runs when DATABASE_VERSION goes up. Here we simply rebuild the table. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // ===================== CREATE =====================

    /** Saves a new bill. Returns the new row id, or -1 if it failed. */
    public long insertBill(Bill bill) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_BILLS, null, toContentValues(bill));
    }

    // ===================== READ =====================

    /** Gets every saved bill, oldest first. Used by the ListView. */
    public List<Bill> getAllBills() {
        List<Bill> bills = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        // Same as: SELECT * FROM bills ORDER BY id ASC
        Cursor cursor = db.query(TABLE_BILLS, null, null, null,
                null, null, COL_ID + " ASC");

        // A Cursor is like a finger pointing at one row at a time
        while (cursor.moveToNext()) {
            bills.add(cursorToBill(cursor));
        }
        cursor.close(); // always close the cursor when done
        return bills;
    }

    /** Gets ONE bill by its id. Returns null if not found. */
    public Bill getBill(int id) {
        SQLiteDatabase db = getReadableDatabase();

        // Same as: SELECT * FROM bills WHERE id = ?
        Cursor cursor = db.query(TABLE_BILLS, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        Bill bill = null;
        if (cursor.moveToFirst()) {
            bill = cursorToBill(cursor);
        }
        cursor.close();
        return bill;
    }

    // ===================== UPDATE =====================

    /** Saves changes to an existing bill. Returns how many rows changed (1 = success). */
    public int updateBill(Bill bill) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_BILLS, toContentValues(bill), COL_ID + " = ?",
                new String[]{String.valueOf(bill.getId())});
    }

    // ===================== DELETE =====================

    /** Removes a bill. Returns how many rows were deleted (1 = success). */
    public int deleteBill(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_BILLS, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    // ===================== HELPERS =====================

    /** Packs a Bill into ContentValues (a "column name -> value" bag) for insert/update. */
    private ContentValues toContentValues(Bill bill) {
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, bill.getMonth());
        values.put(COL_UNITS, bill.getUnits());
        values.put(COL_REBATE, bill.getRebate());
        values.put(COL_TOTAL, bill.getTotalCharges());
        values.put(COL_FINAL, bill.getFinalCost());
        return values;
    }

    /** Reads the row the cursor is pointing at and turns it into a Bill object. */
    private Bill cursorToBill(Cursor cursor) {
        return new Bill(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_UNITS)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_REBATE)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FINAL))
        );
    }
}
