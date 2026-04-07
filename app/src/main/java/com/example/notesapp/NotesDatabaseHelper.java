package com.example.notesapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class NotesDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "NotesDB_28";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_NAME = "notes_28";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_DESC = "description";
    public static final String COL_IMAGE = "image_path";
    public static final String COL_DATE = "date";
    public static final String COL_TYPE = "note_type";

    public NotesDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT, " +
                COL_DESC + " TEXT, " +
                COL_IMAGE + " TEXT, " +
                COL_DATE + " TEXT, " +
                COL_TYPE + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long insertNote(String title, String desc, String imagePath, String date, String type) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, title);
        cv.put(COL_DESC, desc);
        cv.put(COL_IMAGE, imagePath);
        cv.put(COL_DATE, date);
        cv.put(COL_TYPE, type);
        long result = db.insert(TABLE_NAME, null, cv);
        db.close();
        return result;
    }

    public List<Note> getAllNotes() {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC", null);
        if(cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC));
                String image = cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE));

                notes.add(new Note(id, title, desc, image, date, type));
            } while(cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return notes;
    }
}
