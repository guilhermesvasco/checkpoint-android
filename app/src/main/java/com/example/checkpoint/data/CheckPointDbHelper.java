package com.example.checkpoint.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.example.checkpoint.model.ActivityItem;
import com.example.checkpoint.model.ActivityStatus;
import com.example.checkpoint.model.CheckPointEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class CheckPointDbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "checkpoint.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_ACTIVITIES = "activities";
    public static final String COL_ACTIVITY_ID = "id";
    public static final String COL_ACTIVITY_TITLE = "title";
    public static final String COL_ACTIVITY_CATEGORY = "category";
    public static final String COL_ACTIVITY_START_DATE = "start_date";
    public static final String COL_ACTIVITY_STATUS = "status";
    public static final String COL_ACTIVITY_FINAL_COMMENT = "final_comment";

    public static final String TABLE_ENTRIES = "checkpoint_entries";
    public static final String COL_ENTRY_ID = "id";
    public static final String COL_ENTRY_ACTIVITY_ID = "activity_id";
    public static final String COL_ENTRY_DATE = "entry_date";
    public static final String COL_ENTRY_PROGRESS_NOTE = "progress_note";
    public static final String COL_ENTRY_COMMENT = "comment";

    public CheckPointDbHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createActivitiesTable = "CREATE TABLE " + TABLE_ACTIVITIES + " ("
                + COL_ACTIVITY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ACTIVITY_TITLE + " TEXT NOT NULL, "
                + COL_ACTIVITY_CATEGORY + " TEXT NOT NULL, "
                + COL_ACTIVITY_START_DATE + " TEXT NOT NULL, "
                + COL_ACTIVITY_STATUS + " TEXT NOT NULL, "
                + COL_ACTIVITY_FINAL_COMMENT + " TEXT"
                + ")";

        String createEntriesTable = "CREATE TABLE " + TABLE_ENTRIES + " ("
                + COL_ENTRY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ENTRY_ACTIVITY_ID + " INTEGER NOT NULL, "
                + COL_ENTRY_DATE + " TEXT NOT NULL, "
                + COL_ENTRY_PROGRESS_NOTE + " TEXT NOT NULL, "
                + COL_ENTRY_COMMENT + " TEXT, "
                + "FOREIGN KEY(" + COL_ENTRY_ACTIVITY_ID + ") REFERENCES "
                + TABLE_ACTIVITIES + "(" + COL_ACTIVITY_ID + ") ON DELETE CASCADE"
                + ")";

        db.execSQL(createActivitiesTable);
        db.execSQL(createEntriesTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ENTRIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ACTIVITIES);
        onCreate(db);
    }

    public long insertActivity(ActivityItem item) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ACTIVITY_TITLE, item.getTitle());
        values.put(COL_ACTIVITY_CATEGORY, item.getCategory());
        values.put(COL_ACTIVITY_START_DATE, item.getStartDate());
        values.put(COL_ACTIVITY_STATUS, item.getStatus().name());
        values.put(COL_ACTIVITY_FINAL_COMMENT, item.getFinalComment());

        long id = db.insert(TABLE_ACTIVITIES, null, values);
        item.setId(id);
        return id;
    }

    public List<ActivityItem> getAllActivities() {
        List<ActivityItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_ACTIVITIES,
                null,
                null,
                null,
                null,
                null,
                COL_ACTIVITY_ID + " DESC"
        );

        try {
            while (cursor.moveToNext()) {
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COL_ACTIVITY_TITLE));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COL_ACTIVITY_CATEGORY));
                String startDate = cursor.getString(cursor.getColumnIndexOrThrow(COL_ACTIVITY_START_DATE));
                String statusName = cursor.getString(cursor.getColumnIndexOrThrow(COL_ACTIVITY_STATUS));
                String finalComment = cursor.getString(cursor.getColumnIndexOrThrow(COL_ACTIVITY_FINAL_COMMENT));

                ActivityItem item = new ActivityItem(title, category, startDate);
                item.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_ACTIVITY_ID)));
                item.setStatus(ActivityStatus.valueOf(statusName));
                item.setFinalComment(finalComment);
                list.add(item);
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    public int updateActivityStatus(long activityId, ActivityStatus newStatus, String finalComment) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ACTIVITY_STATUS, newStatus.name());
        if (finalComment != null) {
            values.put(COL_ACTIVITY_FINAL_COMMENT, finalComment.trim());
        }

        return db.update(
                TABLE_ACTIVITIES,
                values,
                COL_ACTIVITY_ID + " = ?",
                new String[]{String.valueOf(activityId)}
        );
    }

    public int updateActivityDetails(long activityId, String newTitle, String newCategory) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ACTIVITY_TITLE, newTitle.trim());
        values.put(COL_ACTIVITY_CATEGORY,
                (newCategory == null || newCategory.trim().isEmpty()) ? "Geral" : newCategory.trim());

        return db.update(
                TABLE_ACTIVITIES,
                values,
                COL_ACTIVITY_ID + " = ?",
                new String[]{String.valueOf(activityId)}
        );
    }

    public int deleteActivity(long activityId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(
                TABLE_ACTIVITIES,
                COL_ACTIVITY_ID + " = ?",
                new String[]{String.valueOf(activityId)}
        );
    }

    public long insertEntry(CheckPointEntry entry) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ENTRY_ACTIVITY_ID, entry.getActivityId());
        values.put(COL_ENTRY_DATE, entry.getEntryDate());
        values.put(COL_ENTRY_PROGRESS_NOTE, entry.getProgressNote());
        values.put(COL_ENTRY_COMMENT, entry.getComment());

        long id = db.insert(TABLE_ENTRIES, null, values);
        entry.setId(id);
        return id;
    }

    public List<CheckPointEntry> getEntriesByActivityId(long activityId) {
        List<CheckPointEntry> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_ENTRIES,
                null,
                COL_ENTRY_ACTIVITY_ID + " = ?",
                new String[]{String.valueOf(activityId)},
                null,
                null,
                COL_ENTRY_ID + " ASC"
        );

        try {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ENTRY_ID));
                long actId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ENTRY_ACTIVITY_ID));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_ENTRY_DATE));
                String note = cursor.getString(cursor.getColumnIndexOrThrow(COL_ENTRY_PROGRESS_NOTE));
                String comment = cursor.getString(cursor.getColumnIndexOrThrow(COL_ENTRY_COMMENT));

                CheckPointEntry entry = new CheckPointEntry(actId, date, note, comment);
                entry.setId(id);
                list.add(entry);
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    public java.util.Map<Long, Integer> getEntryCountsByActivity() {
        java.util.Map<Long, Integer> counts = new java.util.HashMap<>();
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT " + COL_ENTRY_ACTIVITY_ID + ", COUNT(*) AS total "
                + "FROM " + TABLE_ENTRIES + " "
                + "GROUP BY " + COL_ENTRY_ACTIVITY_ID;

        Cursor cursor = db.rawQuery(query, null);
        try {
            while (cursor.moveToNext()) {
                long activityId = cursor.getLong(0);
                int total = cursor.getInt(1);
                counts.put(activityId, total);
            }
        } finally {
            cursor.close();
        }
        return counts;
    }
}