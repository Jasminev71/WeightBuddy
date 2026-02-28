package com.example.project2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "app.db";
    private static final int DB_VERSION = 2;

    // user table
    private static final String TABLE_USERS = "users";
    private static final String U_COL_ID = "id";
    private static final String U_COL_USERNAME = "username";
    private static final String U_COL_PASSWORD = "password";

    // Weight table
    private static final String TABLE_WEIGHTS = "weights";
    private static final String W_COL_ID = "id";
    private static final String W_COL_DATE = "date";
    private static final String W_COL_WEIGHT = "weight";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create USERS
        String createUsers =
                "CREATE TABLE " + TABLE_USERS + " (" +
                        U_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        U_COL_USERNAME + " TEXT UNIQUE NOT NULL, " +
                        U_COL_PASSWORD + " TEXT NOT NULL" +
                        ");";
        db.execSQL(createUsers);

        // Create WEIGHTS
        String createWeights =
                "CREATE TABLE " + TABLE_WEIGHTS + " (" +
                        W_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        W_COL_DATE + " TEXT NOT NULL, " +
                        W_COL_WEIGHT + " REAL NOT NULL" +
                        ");";
        db.execSQL(createWeights);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // For class projects, easiest is rebuild tables
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WEIGHTS);
        onCreate(db);
    }

    //User
    public boolean addUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(U_COL_USERNAME, username);
        values.put(U_COL_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{U_COL_ID},
                U_COL_USERNAME + "=? AND " + U_COL_PASSWORD + "=?",
                new String[]{username, password},
                null, null, null
        );

        boolean found = cursor.moveToFirst();
        cursor.close();
        return found;
    }

    public boolean userExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{U_COL_ID},
                U_COL_USERNAME + "=?",
                new String[]{username},
                null, null, null
        );

        boolean found = cursor.moveToFirst();
        cursor.close();
        return found;
    }

    // Weight log CRUD
    public Cursor getAllWeightEntries() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_WEIGHTS,
                null,
                null,
                null,
                null,
                null,
                W_COL_DATE + " DESC"
        );
    }

    public boolean addWeightEntry(String date, double weight) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(W_COL_DATE, date);
        values.put(W_COL_WEIGHT, weight);
        long result = db.insert(TABLE_WEIGHTS, null, values);
        return result != -1;
    }

    public boolean updateWeightEntry(int id, String date, double weight) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(W_COL_DATE, date);
        values.put(W_COL_WEIGHT, weight);

        int rows = db.update(
                TABLE_WEIGHTS,
                values,
                W_COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
        return rows > 0;
    }

    public boolean deleteWeightEntry(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(
                TABLE_WEIGHTS,
                W_COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
        return rows > 0;
    }
}
